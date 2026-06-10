package com.carry.springbootinit.config;

import io.minio.MinioClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Component
@ConfigurationProperties(prefix = "minio")
@Data
@Slf4j
public class MinioConfig {
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String api;       // 可忽略，一般为 s3v4
    private boolean pathStyle; // 是否强制 path style

    @Bean
    public MinioClient minioClient() {
        MinioClient minioClient=MinioClient.builder()
                .endpoint(this.getEndpoint())
                .credentials(this.getAccessKey(), this.getSecretKey())
                .build();
        log.info("MinIO 客户端初始化成功");
        return minioClient;
    }
}
