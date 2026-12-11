package com.acme.policy;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.common.StorageSharedKeyCredential;
import java.io.InputStream;

public class AttachmentStore {
    private final BlobContainerClient container = new BlobServiceClientBuilder()
        .endpoint("https://acmepolicydocs.blob.core.windows.net")
        .credential(new StorageSharedKeyCredential("acmepolicydocs", "c8SzdR+kOkXIJV38cGrHDTAwNZ6VwjDXcwoFZfn/Sz2qwJKGmC+19cwSRX1dOmq1"))
        .buildClient()
        .getBlobContainerClient("attachments");

    public void save(String name, InputStream data, long length) {
        container.getBlobClient(name).upload(data, length, true);
    }
}
