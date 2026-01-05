package com.taskmanager.application.port.in;

import com.taskmanager.domain.model.Task;

import java.util.List;
import java.util.UUID;

/**
 * Use case for listing tasks of a project.
 */
public interface ListTasksUseCase {

    List<Task> execute(UUID projectId);
}
