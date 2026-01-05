package com.taskmanager.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain model for Notifications.
 * Stores user notifications that can be read/unread.
 */
public class Notification {

    private UUID id;
    private UUID userId;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;

    public Notification() {
    }

    public Notification(UUID id, UUID userId, String message, boolean read, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public static Notification create(UUID userId, String message) {
        return new Notification(
                UUID.randomUUID(),
                userId,
                message,
                false,
                LocalDateTime.now()
        );
    }

    public void markAsRead() {
        this.read = true;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
