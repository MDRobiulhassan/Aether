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
    private final S3Presigner s3Presigner;
    private final StorageProperties storageProperties;

    @Override
    public URI presignUpload(String key, String contentType, long size) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
            .bucket(storageProperties.bucket())
            .key(key)
            .contentType(contentType)
            .contentLength(size)
            .build();
        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
            .signatureDuration(storageProperties.uploadUrlTtl())
            .putObjectRequest(putObjectRequest)
            .build();
        return URI.create(s3Presigner.presignPutObject(presignRequest).url().toExternalForm());
    }

    @Override
    public boolean existsObject(String key) {
        try {
            s3Client.headObject(headRequest -> headRequest.bucket(storageProperties.bucket()).key(key));
            return true;
        } catch (NoSuchKeyException exception) {
            return false;
        }
    }

    @Override
    public URI presignDownload(String key) {
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
            .signatureDuration(storageProperties.downloadUrlTtl())
            .getObjectRequest(getRequest -> getRequest.bucket(storageProperties.bucket()).key(key))
            .build();
        return URI.create(s3Presigner.presignGetObject(presignRequest).url().toExternalForm());
    }

    @Override
    public void deleteObject(String key) {
        try {
            s3Client.deleteObject(deleteRequest -> deleteRequest.bucket(storageProperties.bucket()).key(key));
        } catch (SdkException exception) {
            log.warn("Could not delete object {}", key, exception);
        }
    }
}
