package com.taskmanager.infrastructure.mapper;

import com.taskmanager.domain.model.Task;
import com.taskmanager.infrastructure.adapter.out.persistence.entity.TaskEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    TaskEntity toEntity(Task task);

    Task toDomain(TaskEntity entity);
}
