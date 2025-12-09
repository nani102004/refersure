package com.webapp.refermart.model.ddb;

import com.webapp.refermart.model.ActionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
@Builder(toBuilder = true)
public class NotificationAction {
    private String label;
    private String value;
    private ActionType actionType;
    private String actionPayload;
}
