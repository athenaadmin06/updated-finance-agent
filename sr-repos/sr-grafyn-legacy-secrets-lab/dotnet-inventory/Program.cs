using Azure.Storage.Blobs;
using Microsoft.Data.SqlClient;

var builder = WebApplication.CreateBuilder(args);
var cfg = builder.Configuration;

builder.Services.AddScoped(_ => new SqlConnection(cfg.GetConnectionString("InventoryDb")));
builder.Services.AddSingleton(_ => new BlobServiceClient(cfg.GetConnectionString("BlobStorage")));

var app = builder.Build();
app.MapGet("/health", () => "ok");
app.Run();
