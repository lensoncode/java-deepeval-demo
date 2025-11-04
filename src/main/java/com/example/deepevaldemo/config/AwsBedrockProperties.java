package com.example.deepevaldemo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for AWS Bedrock credentials.
 * These properties can be set in application.yml or via environment variables.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "spring.ai.bedrock.aws")
public class AwsBedrockProperties {

    /**
     * AWS region for Bedrock service
     */
    private String region;

    /**
     * AWS access key ID (optional - falls back to default provider chain if not set)
     */
    private String accessKey;

    /**
     * AWS secret access key (optional - falls back to default provider chain if not set)
     */
    private String secretKey;
}
