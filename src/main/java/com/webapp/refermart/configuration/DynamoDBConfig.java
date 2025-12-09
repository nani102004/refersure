package com.webapp.refermart.configuration;

import com.webapp.refermart.model.ddb.*;
import com.webapp.refermart.tableMetadata.*;
import com.webapp.refermart.tableMetadata.ApplicationMetadata;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

@Configuration
public class DynamoDBConfig {

    @Bean(name = UserProfileMetadata.userProfileDynamoDBTableQualifier)
    public DynamoDbTable<UserProfile> userProfileDynamoDBTable(final DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(UserProfileMetadata.tableName, TableSchema.fromBean(UserProfile.class));
    }

    @Bean(name = RefreshTokenMetadata.refreshTokenDynamoDBTableQualifier)
    public DynamoDbTable<RefreshToken> refreshTokenDynamoDBTable(final DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(RefreshTokenMetadata.tableName, TableSchema.fromBean(RefreshToken.class));
    }

    @Bean(name = OtpVerificationMetadata.otpVerificationDynamoDBTableQualifier)
    public DynamoDbTable<OtpVerification> otpVerificationTable(DynamoDbEnhancedClient dynamoDbEnhancedClient) {
        return dynamoDbEnhancedClient.table(OtpVerificationMetadata.tableName, TableSchema.fromBean(OtpVerification.class));
    }

    @Bean(name = ApplicationMetadata.applicationDynamoDBTableQualifier)
    public DynamoDbTable<Application> applicationDynamoDBTable(final DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(ApplicationMetadata.tableName, TableSchema.fromBean(Application.class));
    }
    @Bean(name = FeatureFlagMetadata.FEATURE_FLAG_TABLE_QUALIFIER)
    public DynamoDbTable<FeatureFlag> featureFlagTable(final DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(FeatureFlagMetadata.TABLE_NAME, TableSchema.fromBean(FeatureFlag.class));
    }

}
