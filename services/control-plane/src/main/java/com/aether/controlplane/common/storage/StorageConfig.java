package com.aether.controlplane.common.storage;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class StorageConfig {

    private static StaticCredentialsProvider buildCredentialsProvider(StorageProperties storageProperties) {
        return StaticCredentialsProvider.create(
            AwsBasicCredentials.create(storageProperties.accessKey(), storageProperties.secretKey()));
    }

    @Bean
    S3Client s3Client(StorageProperties storageProperties) {
        return S3Client.builder()
            .endpointOverride(storageProperties.endpoint())
            .region(Region.of(storageProperties.region()))
            .credentialsProvider(buildCredentialsProvider(storageProperties))
            .forcePathStyle(true)
            .build();
    }

    @Bean
    S3Presigner s3Presigner(StorageProperties storageProperties) {
        return S3Presigner.builder()
            .endpointOverride(storageProperties.endpoint())
            .region(Region.of(storageProperties.region()))
            .credentialsProvider(buildCredentialsProvider(storageProperties))
            .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
            .build();
    }
}
