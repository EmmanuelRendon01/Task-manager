package com.taskmanager.application.port.out;

import com.taskmanager.domain.model.Project;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port for project persistence operations.
 */
public interface ProjectRepositoryPort {

    Project save(Project project);

    Optional<Project> findById(UUID id);

    List<Project> findByOwnerId(UUID ownerId);

    List<Project> findByOwnerIdAndDeletedFalse(UUID ownerId);
}
