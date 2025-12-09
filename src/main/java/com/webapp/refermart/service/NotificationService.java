package com.webapp.refermart.service;

import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.response.NotificationDTO;
import com.webapp.refermart.dao.NotificationDAO;
import com.webapp.refermart.model.ddb.Notification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {
    private static final Integer HOURS_SINCE = 24;
    private final NotificationDAO notificationDAO;

    public NotificationService(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    private String generateNewNotificationId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public void create(Notification notification) {
        notification.setNotificationId(generateNewNotificationId());
        notification.setCreatedAt(Instant.now());
        notification.setIsRead(Boolean.FALSE);
        notificationDAO.create(notification);
    }

    public List<NotificationDTO> getNotifications() {
        String userId = UserContextProvider.getUserIdOrException();
        return notificationDAO.getUnreadNotificationsByUserIdSince(userId, Instant.now().minus(HOURS_SINCE, ChronoUnit.HOURS))
            .stream()
            .map(NotificationDTO::fromNotification)
            .toList();
    }


    public void markNotificationsAsRead(List<String> notificationIds) {
        if (notificationIds.isEmpty()) {
            return;
        }

        List<Notification> notificationsToUpdate = notificationDAO.getItemsByKeys(
            notificationIds.stream()
                .filter(id -> !id.isBlank())
                .toList()
        );

        List<Notification> unreadNotifications = notificationsToUpdate.stream()
            .filter(notification -> Boolean.FALSE.equals(notification.getIsRead()))
            .peek(notification -> notification.setIsRead(true))
            .toList();

        if (!unreadNotifications.isEmpty()) {
            notificationDAO.updateItems(unreadNotifications);
        }
    }
}
