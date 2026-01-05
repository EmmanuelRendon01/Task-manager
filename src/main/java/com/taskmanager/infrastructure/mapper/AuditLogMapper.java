package com.taskmanager.infrastructure.mapper;

import com.taskmanager.domain.model.AuditLog;
import com.taskmanager.infrastructure.adapter.out.persistence.entity.AuditLogEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {

    AuditLogEntity toEntity(AuditLog auditLog);

    AuditLog toDomain(AuditLogEntity entity);
}
