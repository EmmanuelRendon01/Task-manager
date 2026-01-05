package com.taskmanager.application.port.out;

import java.util.UUID;

/**
 * Port for audit logging operations.
 */
public interface AuditLogPort {

    void register(UUID userId, String action, String entityType, UUID entityId, String details);
}
