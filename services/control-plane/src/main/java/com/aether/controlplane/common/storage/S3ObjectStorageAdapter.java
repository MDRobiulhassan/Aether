package com.aether.controlplane.common.storage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URI;

@Slf4j
@Component
@RequiredArgsConstructor
class S3ObjectStorageAdapter implements ObjectStoragePort {

    private final S3Client s3Client;
    private final S3Presigner presigner;
    private final StorageProperties storageProperties;

    @Override
    public URI presignUpload(String key, String contentType, long size) {
        PutObjectRequest put = PutObjectRequest.builder()
            .bucket(storageProperties.bucket())
            .key(key)
            .contentType(contentType)
            .contentLength(size)
            .build();
        PutObjectPresignRequest request = PutObjectPresignRequest.builder()
            .signatureDuration(storageProperties.uploadUrlTtl())
            .putObjectRequest(put)
            .build();
        return URI.create(presigner.presignPutObject(request).url().toExternalForm());
    }

    @Override
    public boolean existsObject(String key) {
        try {
            s3Client.headObject(b -> b.bucket(storageProperties.bucket()).key(key));
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    @Override
    public URI presignDownload(String key) {
        GetObjectPresignRequest request = GetObjectPresignRequest.builder()
            .signatureDuration(storageProperties.downloadUrlTtl())
            .getObjectRequest(get -> get.bucket(storageProperties.bucket()).key(key))
            .build();
        return URI.create(presigner.presignGetObject(request).url().toExternalForm());
    }

    @Override
    public void deleteObject(String key) {
        try {
            s3Client.deleteObject(b -> b.bucket(storageProperties.bucket()).key(key));
        } catch (SdkException e) {
            log.warn("Could not deleteObject object {}", key, e);
        }
    }
}
