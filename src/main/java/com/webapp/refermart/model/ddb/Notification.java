package com.webapp.refermart.model.ddb;

import com.webapp.refermart.model.NotificationType;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class Notification {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String notificationId;

    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = "userId-createdAt-index")}))
    private String userId;

    @Getter(onMethod = @__({@DynamoDbSecondarySortKey(indexNames = "userId-createdAt-index")}))
    private Instant createdAt;

    private NotificationType type;

    private String title;

    private String message;

    private String redirectUrl;

    private Boolean isRead;

    private List<NotificationAction> actions;

    private Map<String, String> context;
}
