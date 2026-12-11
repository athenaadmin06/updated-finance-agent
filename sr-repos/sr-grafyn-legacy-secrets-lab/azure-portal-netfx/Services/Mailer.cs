using System.Configuration;
using System.Net;
using System.Net.Mail;

namespace PolicyPortal.Services
{
    public class Mailer
    {
        public void Send(string to, string subject, string body)
        {
            var s = ConfigurationManager.AppSettings;
            using (var client = new SmtpClient(s["Smtp:Host"], 587))
            {
                client.EnableSsl = true;
                client.Credentials = new NetworkCredential(s["Smtp:User"], s["Smtp:Password"]);
                client.Send(s["Smtp:User"], to, subject, body);
            }
        }
    }
}
