package com.taskmanager.application.port.out;

import com.taskmanager.domain.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port for task persistence operations.
 */
public interface TaskRepositoryPort {

    Task save(Task task);

    Optional<Task> findById(UUID id);

    List<Task> findByProjectId(UUID projectId);

    List<Task> findByProjectIdAndDeletedFalse(UUID projectId);

    List<Task> findActiveTasksByProjectId(UUID projectId);
}
