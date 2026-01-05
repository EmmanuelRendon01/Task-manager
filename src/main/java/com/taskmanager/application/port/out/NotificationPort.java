package com.taskmanager.application.port.out;

import com.taskmanager.domain.model.Notification;

import java.util.List;
import java.util.UUID;

/**
 * Port for notification operations.
 */
public interface NotificationPort {

    void send(UUID userId, String message);

    List<Notification> getNotificationsByUserId(UUID userId);

    List<Notification> getUnreadNotificationsByUserId(UUID userId);

    long countUnreadByUserId(UUID userId);

    void markAsRead(UUID notificationId);

    void markAllAsRead(UUID userId);
}
