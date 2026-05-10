package com.gymtracker.service.impl;

import com.gymtracker.config.S3Config;
import com.gymtracker.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.io.InputStream;
import java.net.URI;
import java.time.Duration;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "s3")
public class S3FileStorageServiceImpl implements FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(S3FileStorageServiceImpl.class);

    private final S3Client s3Client;
    private final String bucket;
    private final URI endpoint;
    private final Region region;
    private final AwsBasicCredentials credentials;

    public S3FileStorageServiceImpl(S3Config s3Config) {
        this.bucket = s3Config.getBucket();
        this.endpoint = URI.create(s3Config.getEndpoint());
        this.region = Region.of(s3Config.getRegion());
        this.credentials = AwsBasicCredentials.create(
                s3Config.getAccessKey(), s3Config.getSecretKey()
        );

        this.s3Client = S3Client.builder()
                .endpointOverride(endpoint)
                .region(region)
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .forcePathStyle(true)
                .build();

        ensureBucketExists();
    }

    private void ensureBucketExists() {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
            log.info("Created bucket: {}", bucket);
        }
    }

    @Override
    public String upload(String fileName, InputStream inputStream, long contentLength, String contentType) {
        String fileKey = UUID.randomUUID() + "-" + fileName;

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(fileKey)
                .contentType(contentType)
                .build();

        s3Client.putObject(request, RequestBody.fromInputStream(inputStream, contentLength));

        log.info("Uploaded file: {} ({} bytes)", fileKey, contentLength);
        return fileKey;
    }

    @Override
    public InputStream download(String fileKey) {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucket)
                .key(fileKey)
                .build();

        return s3Client.getObject(request);
    }

    @Override
    public void delete(String fileKey) {
        DeleteObjectRequest request = DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(fileKey)
                .build();

        s3Client.deleteObject(request);
        log.info("Deleted file: {}", fileKey);
    }

    @Override
    public String getFileUrl(String fileKey) {
        try (S3Presigner presigner = S3Presigner.builder()
                .region(region)
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .endpointOverride(endpoint)
                .build()) {

            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(fileKey)
                    .build();

            software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest presignRequest =
                    software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest.builder()
                            .getObjectRequest(getObjectRequest)
                            .signatureDuration(Duration.ofHours(1))
                            .build();

            return presigner.presignGetObject(presignRequest).url().toString();
        }
    }
}
