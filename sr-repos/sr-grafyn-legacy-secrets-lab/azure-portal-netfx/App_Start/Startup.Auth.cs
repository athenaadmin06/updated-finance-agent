using System.Configuration;
using Microsoft.Owin.Security.OpenIdConnect;
using Owin;

namespace PolicyPortal
{
    public partial class Startup
    {
        public void ConfigureAuth(IAppBuilder app)
        {
            var s = ConfigurationManager.AppSettings;
            app.UseOpenIdConnectAuthentication(new OpenIdConnectAuthenticationOptions
            {
                Authority = "https://login.microsoftonline.com/" + s["ida:Tenant"] + "/v2.0",
                ClientId = s["ida:ClientId"],
                ClientSecret = s["ida:ClientSecret"],
                RedirectUri = "https://portal.acme.example/signin-oidc",
            });
        }
    }
}
