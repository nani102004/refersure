package com.webapp.refermart.controller;

import com.webapp.refermart.controller.response.NotificationDTO;
import com.webapp.refermart.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.webapp.refermart.constant.SecurityConstants.NOTIFICATION_ENDPOINT_PREFIX;

@RestController
@RequestMapping(NOTIFICATION_ENDPOINT_PREFIX)
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getNotifications() {
        List<NotificationDTO> notifications = notificationService.getNotifications();
        return ResponseEntity.ok(notifications);
    }

    @PatchMapping
    public ResponseEntity<Void> markNotificationsAsRead(@RequestBody List<String> notificationIds) {
        notificationService.markNotificationsAsRead(notificationIds);
        return ResponseEntity.ok().build();
    }
}
