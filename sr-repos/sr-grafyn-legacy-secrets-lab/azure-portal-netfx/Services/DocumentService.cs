using System.Configuration;
using System.IO;
using Azure.Storage.Blobs;

namespace PolicyPortal.Services
{
    public class DocumentService
    {
        private readonly BlobContainerClient _container = new BlobServiceClient(
                ConfigurationManager.AppSettings["StorageConnectionString"])
            .GetBlobContainerClient("policy-documents");

        public void Upload(string name, Stream content)
        {
            _container.GetBlobClient(name).Upload(content, overwrite: true);
        }
    }
}
