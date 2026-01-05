package com.taskmanager.application.dto;

import com.taskmanager.domain.model.Task;

import java.util.UUID;

public record TaskResponse(
        UUID id,
        UUID projectId,
        String title,
        boolean completed
) {
    public static TaskResponse fromDomain(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getProjectId(),
                task.getTitle(),
                task.isCompleted()
        );
    }
}
