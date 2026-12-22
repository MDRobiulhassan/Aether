package com.aether.controlplane.common.storage;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URI;

@Component
@RequiredArgsConstructor
class S3ObjectStorageAdapter implements ObjectStoragePort {

    private final S3Client s3;
    private final S3Presigner presigner;
    private final StorageProperties props;

    @Override
    public URI presignUpload(String key, String contentType, long size) {
        PutObjectRequest put = PutObjectRequest.builder()
            .bucket(props.bucket())
            .key(key)
            .contentType(contentType)
            .contentLength(size)
            .build();
        PutObjectPresignRequest request = PutObjectPresignRequest.builder()
            .signatureDuration(props.uploadUrlTtl())
            .putObjectRequest(put)
            .build();
        return URI.create(presigner.presignPutObject(request).url().toExternalForm());
    }

    @Override
    public boolean exists(String key) {
        try {
            s3.headObject(b -> b.bucket(props.bucket()).key(key));
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    @Override
    public URI presignDownload(String key) {
        GetObjectPresignRequest request = GetObjectPresignRequest.builder()
            .signatureDuration(props.downloadUrlTtl())
            .getObjectRequest(get -> get.bucket(props.bucket()).key(key))
            .build();
        return URI.create(presigner.presignGetObject(request).url().toExternalForm());
    }
}
