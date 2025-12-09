package com.webapp.refermart.model.ddb;

import com.webapp.refermart.model.Status;
import com.webapp.refermart.tableMetadata.ApplicationMetadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class Application {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String applicationId;

    @Getter(onMethod = @__({
        @DynamoDbSecondaryPartitionKey(indexNames = ApplicationMetadata.applicationReferenceIdIndexName),
    }))
    private String applicationReferenceId;

    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = ApplicationMetadata.candidateIdIndexName)}))
    private String candidateId;

    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = ApplicationMetadata.referrerIdIndexName)}))
    private String referrerId;

    @Getter(onMethod = @__({
        @DynamoDbSecondarySortKey(indexNames = {
            ApplicationMetadata.referrerIdIndexName,
            ApplicationMetadata.applicationReferenceIdIndexName
        })
    }))
    private Long createdTimestamp;

    @Builder.Default
    private Integer retryCount = 0;

    public static final int MAX_RETRY_LIMIT = 3;

    private String companyId;
    private Status status;
    private String jobLink;
    private String resumeId;
    private String writeUp;

    public boolean hasExceededRetryLimit() {
        return (retryCount + 1) > MAX_RETRY_LIMIT;
    }

    private String source;
}
