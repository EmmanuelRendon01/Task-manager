package com.taskmanager.infrastructure.mapper;

import com.taskmanager.domain.model.Notification;
import com.taskmanager.infrastructure.adapter.out.persistence.entity.NotificationEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    NotificationEntity toEntity(Notification notification);

    Notification toDomain(NotificationEntity entity);
}
