package com.taskmanager.application.port.in;

import com.taskmanager.domain.model.Project;

import java.util.UUID;

/**
 * Use case for activating a project.
 * A project can only be activated if it has at least one active task.
 */
public interface ActivateProjectUseCase {

    Project execute(UUID projectId);
}
