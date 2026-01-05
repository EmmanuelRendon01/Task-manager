package com.taskmanager.application.port.in;

import com.taskmanager.domain.model.Task;

import java.util.UUID;

/**
 * Use case for creating a new task in a project.
 */
public interface CreateTaskUseCase {

    Task execute(CreateTaskCommand command);

    record CreateTaskCommand(UUID projectId, String title) {
    }
}
