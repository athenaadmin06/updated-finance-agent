using Azure.Messaging.ServiceBus;
using Microsoft.Data.SqlClient;
using Microsoft.Identity.Web;

var builder = WebApplication.CreateBuilder(args);
var cfg = builder.Configuration;

builder.Services.AddMicrosoftIdentityWebApiAuthentication(cfg, "AzureAd");
builder.Services.AddScoped(_ => new SqlConnection(cfg.GetConnectionString("ClaimsDb")));
builder.Services.AddSingleton(_ => new ServiceBusClient(cfg.GetConnectionString("ServiceBus")));

var app = builder.Build();
app.UseAuthentication();
app.UseAuthorization();

app.MapGet("/claims/open-count", async (SqlConnection conn) =>
{
    await conn.OpenAsync();
    await using var cmd = new SqlCommand("SELECT COUNT(*) FROM claims WHERE status = 'OPEN'", conn);
    return (int)(await cmd.ExecuteScalarAsync())!;
}).RequireAuthorization();

app.MapPost("/claims/{id}/submit", async (string id, ServiceBusClient bus) =>
{
    await using var sender = bus.CreateSender("claim-submitted");
    await sender.SendMessageAsync(new ServiceBusMessage(id));
    return Results.Accepted();
}).RequireAuthorization();

app.Run();
