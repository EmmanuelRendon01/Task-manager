package com.taskmanager.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        String message,
        boolean read,
        LocalDateTime createdAt
) {}
