package com.xinyirun.fs.filemanager.impl.open;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.net.URI;

/**
 * MinIO 上传工具（按需构建，不注册为 Spring Bean）
 * 根据 config_data 动态创建 S3 客户端
 */
@Slf4j
public class MinioStorageUploader {

    private final S3Client s3Client;
    private final String bucketName;

    public MinioStorageUploader(String endpoint, String accessKey, String secretKey, String bucketName) {
        this.bucketName = bucketName;
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        S3Configuration s3Config = S3Configuration.builder()
                .pathStyleAccessEnabled(true)  // MinIO 必须开启
                .build();
        this.s3Client = S3Client.builder()
                .region(Region.US_EAST_1)
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .serviceConfiguration(s3Config)
                .httpClient(UrlConnectionHttpClient.builder().build())
                .build();
    }

    /**
     * 上传文件，返回 objectKey
     */
    public String upload(MultipartFile file, String objectKey) throws IOException {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .contentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream")
                .contentLength(file.getSize())
                .build();
        s3Client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        log.info("MinIO upload success: bucket={}, key={}", bucketName, objectKey);
        return objectKey;
    }

    public void close() {
        s3Client.close();
    }
}
