package com.taskmanager.application.port.in;

import com.taskmanager.domain.model.Project;

/**
 * Use case for creating a new project.
 */
public interface CreateProjectUseCase {

    Project execute(CreateProjectCommand command);

    record CreateProjectCommand(String name) {
    }
}
