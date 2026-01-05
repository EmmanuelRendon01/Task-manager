package com.taskmanager.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AuditLogResponse(
        UUID id,
        String action,
        String entityType,
        UUID entityId,
        String details,
        LocalDateTime createdAt
) {}
