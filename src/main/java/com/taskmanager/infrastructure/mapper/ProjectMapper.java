package com.taskmanager.infrastructure.mapper;

import com.taskmanager.domain.model.Project;
import com.taskmanager.infrastructure.adapter.out.persistence.entity.ProjectEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    ProjectEntity toEntity(Project project);

    Project toDomain(ProjectEntity entity);
}
