package com.webapp.refermart.model.ddb;

import com.webapp.refermart.model.InvestigationStatus;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class Investigation {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String userId;

    private Instant createdAt;

    private List<ApplicationMetadata> applicationRequests;

    private InvestigationStatus status;

    private Instant updatedAt;
}
