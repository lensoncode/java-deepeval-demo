package com.example.deepevaldemo.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.bedrock.anthropic.BedrockAnthropicChatModel;
import org.springframework.ai.bedrock.anthropic.api.AnthropicChatBedrockApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;

/**
 * Configuration for AWS Bedrock integration using Spring AI.
 *
 * This class sets up the ChatModel bean that connects to AWS Bedrock's Claude models.
 *
 * Key configuration points:
 * - Supports explicit AWS credentials from application.yml (access-key, secret-key)
 * - Falls back to AWS Default Credentials Provider Chain if credentials not in config
 * - Region is configurable via application.yml or AWS_REGION env var
 * - Model ID can be swapped (Claude, Titan, Llama) via BEDROCK_MODEL_ID env var
 *
 * Example model IDs:
 * - anthropic.claude-3-5-sonnet-20240620-v1:0
 * - amazon.titan-text-express-v1
 * - meta.llama3-70b-instruct-v1:0
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class BedrockConfig {

    private final AwsBedrockProperties bedrockProperties;
    private final ObjectMapper objectMapper;

    @Value("${spring.ai.bedrock.anthropic.claude.chat.model}")
    private String modelId;

    /**
     * Creates a ChatModel bean for AWS Bedrock using the Anthropic Claude model.
     *
     * Credential resolution order:
     * 1. Explicit credentials from application.yml (access-key, secret-key)
     * 2. AWS Default Credentials Provider Chain:
     *    - Environment variables (AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY)
     *    - Java system properties
     *    - AWS credentials profile file (~/.aws/credentials)
     *    - IAM role for EC2/ECS/Lambda
     */
    @Bean
    public BedrockAnthropicChatModel chatModel() {
        // Build credentials provider based on configuration
        AwsCredentialsProvider credentialsProvider = buildCredentialsProvider();

        log.info("Initializing Bedrock API with model: {} in region: {}",
            modelId, bedrockProperties.getRegion());

        // Initialize the Bedrock API client
        // Constructor: (String model, AwsCredentialsProvider credentialsProvider,
        //               String region, ObjectMapper objectMapper)
        var api = new AnthropicChatBedrockApi(
            modelId,
            credentialsProvider,
            bedrockProperties.getRegion(),
            objectMapper
        );

        // Create the chat model with default options
        // Options can be overridden per request
        return new BedrockAnthropicChatModel(api);
    }

    /**
     * Builds the appropriate AWS credentials provider.
     * If access-key and secret-key are provided in application.yml, use those.
     * Otherwise, fall back to the default credentials provider chain.
     */
    private AwsCredentialsProvider buildCredentialsProvider() {
        String accessKey = bedrockProperties.getAccessKey();
        String secretKey = bedrockProperties.getSecretKey();

        if (accessKey != null && !accessKey.isBlank() &&
            secretKey != null && !secretKey.isBlank()) {
            log.info("Using explicit AWS credentials from application.yml");
            // Use explicit credentials from application.yml
            return StaticCredentialsProvider.create(
                AwsBasicCredentials.create(accessKey, secretKey)
            );
        } else {
            log.info("Using AWS Default Credentials Provider Chain");
            // Fall back to default credentials provider chain
            return DefaultCredentialsProvider.create();
        }
    }
}
