package com.taskmanager.application.port.in;

import com.taskmanager.domain.model.Task;

import java.util.UUID;

/**
 * Use case for completing a task.
 * A completed task cannot be modified.
 */
public interface CompleteTaskUseCase {

    Task execute(UUID taskId);
}
