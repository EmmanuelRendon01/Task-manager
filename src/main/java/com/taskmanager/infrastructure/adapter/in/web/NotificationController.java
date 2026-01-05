package com.taskmanager.infrastructure.adapter.in.web;

import com.taskmanager.application.dto.NotificationResponse;
import com.taskmanager.application.port.out.CurrentUserPort;
import com.taskmanager.application.port.out.NotificationPort;
import com.taskmanager.domain.model.Notification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationPort notificationPort;
    private final CurrentUserPort currentUserPort;

    public NotificationController(NotificationPort notificationPort, CurrentUserPort currentUserPort) {
        this.notificationPort = notificationPort;
        this.currentUserPort = currentUserPort;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications() {
        UUID userId = currentUserPort.getCurrentUserId();
        List<NotificationResponse> notifications = notificationPort.getNotificationsByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications() {
        UUID userId = currentUserPort.getCurrentUserId();
        List<NotificationResponse> notifications = notificationPort.getUnreadNotificationsByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        UUID userId = currentUserPort.getCurrentUserId();
        long count = notificationPort.countUnreadByUserId(userId);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable UUID id) {
        notificationPort.markAsRead(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead() {
        UUID userId = currentUserPort.getCurrentUserId();
        notificationPort.markAllAsRead(userId);
        return ResponseEntity.noContent().build();
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
