package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class NotificationDAO extends AbstractDBDAO<Notification> {
    @Autowired
    public NotificationDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(Notification.class));
    }

    public List<Notification> getUnreadNotificationsByUserIdSince(String userId, Instant since) {
        QueryConditional queryConditional = QueryConditional
            .sortGreaterThanOrEqualTo(Key.builder()
                .partitionValue(userId)
                .sortValue(String.valueOf(since))
                .build());

        Map<String, String> expressionNames = Map.of("#isRead", "isRead");
        Map<String, AttributeValue> expressionValues = Map.of(
            ":false", AttributeValue.fromBool(false)
        );

        Expression filterExpression = Expression.builder()
            .expression("#isRead = :false")
            .expressionNames(expressionNames)
            .expressionValues(expressionValues)
            .build();

        List<Notification> notifications = dbStore.queryByIndex(
            "userId-createdAt-index",
            queryConditional,
            filterExpression
        );

        Collections.reverse(notifications);

        return notifications;
    }
}

