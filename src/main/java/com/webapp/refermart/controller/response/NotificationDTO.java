package com.webapp.refermart.controller.response;

import com.webapp.refermart.model.NotificationType;
import com.webapp.refermart.model.ddb.Notification;
import com.webapp.refermart.model.ddb.NotificationAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    private String notificationId;
    private NotificationType type;
    private String title;
    private String message;
    private String redirectUrl;
    private Boolean isRead;
    private List<NotificationAction> actions;
    private Instant createdAt;

    public static NotificationDTO fromNotification(Notification notification) {
        return NotificationDTO.builder()
            .notificationId(notification.getNotificationId())
            .type(notification.getType())
            .title(notification.getTitle())
            .message(notification.getMessage())
            .redirectUrl(notification.getRedirectUrl())
            .isRead(notification.getIsRead())
            .actions(notification.getActions())
            .createdAt(notification.getCreatedAt())
            .build();
    }
}
