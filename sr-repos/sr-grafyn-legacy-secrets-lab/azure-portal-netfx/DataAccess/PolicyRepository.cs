using System.Configuration;
using System.Data.SqlClient;

namespace PolicyPortal.DataAccess
{
    public class PolicyRepository
    {
        private readonly string _connectionString =
            ConfigurationManager.ConnectionStrings["PolicyDb"].ConnectionString;

        public int CountActivePolicies()
        {
            using (var conn = new SqlConnection(_connectionString))
            using (var cmd = new SqlCommand("SELECT COUNT(*) FROM policies WHERE active = 1", conn))
            {
                conn.Open();
                return (int)cmd.ExecuteScalar();
            }
        }
    }
}
