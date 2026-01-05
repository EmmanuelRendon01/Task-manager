package com.taskmanager.application.dto;

import com.taskmanager.domain.model.Project;
import com.taskmanager.domain.model.ProjectStatus;

import java.util.UUID;

public record ProjectResponse(
        UUID id,
        UUID ownerId,
        String name,
        ProjectStatus status
) {
    public static ProjectResponse fromDomain(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getOwnerId(),
                project.getName(),
                project.getStatus()
        );
    }
}
