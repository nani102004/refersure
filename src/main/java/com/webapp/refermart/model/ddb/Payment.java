package com.webapp.refermart.model.ddb;

import com.webapp.refermart.model.PaymentStatus;
import com.webapp.refermart.tableMetadata.PaymentMetadata;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class Payment {
    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String paymentId;

    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = PaymentMetadata.orderIdIndexName)}))
    private String orderId;

    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = PaymentMetadata.transactionIdIndexName)}))
    private String transactionId;

    private String userId;
    private PaymentStatus status;
    private String planId;
    private Double amount;
    private String currency;
    private Instant createdAt;
    private Instant updatedAt;
}
