package com.taskmanager.infrastructure.adapter.out.audit;

import com.taskmanager.application.port.out.AuditLogPort;
import com.taskmanager.domain.model.AuditLog;
import com.taskmanager.infrastructure.adapter.out.persistence.repository.JpaAuditLogRepository;
import com.taskmanager.infrastructure.mapper.AuditLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuditLogAdapter implements AuditLogPort {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogAdapter.class);

    private final JpaAuditLogRepository auditLogRepository;
    private final AuditLogMapper auditLogMapper;

    public AuditLogAdapter(JpaAuditLogRepository auditLogRepository, AuditLogMapper auditLogMapper) {
        this.auditLogRepository = auditLogRepository;
        this.auditLogMapper = auditLogMapper;
    }

    @Override
    public void register(UUID userId, String action, String entityType, UUID entityId, String details) {
        AuditLog auditLog = AuditLog.create(userId, action, entityType, entityId, details);
        auditLogRepository.save(auditLogMapper.toEntity(auditLog));
        logger.info("[AUDIT] User: {} - Action: {} - Entity: {} ({}) - Details: {}", 
                userId, action, entityType, entityId, details);
    }
}
