package com.webapp.refermart.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.scheduler.SchedulerClient;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.ssm.SsmClient;

@Configuration
public class AWSServiceConfig {

    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient() {
        final DynamoDbClient dynamoDbClient = DynamoDbClient.create();
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }

    @Bean
    public SsmClient ssmClient() {
        return SsmClient.builder().build();
    }

    @Bean
    public SesClient sesClient() {
        return SesClient.create();
    }

    @Bean
    public S3Presigner s3Presigner() {
        return S3Presigner.create();
    }

    @Bean
    public S3Client s3Client() {
        return S3Client.create();
    }
    @Bean
    public SqsClient sqsClient() {
        return SqsClient.create();
    }

    @Bean
    public SchedulerClient schedulerClient() {return SchedulerClient.create();}

}
