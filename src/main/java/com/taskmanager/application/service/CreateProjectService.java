package com.taskmanager.application.service;

import com.taskmanager.application.port.in.CreateProjectUseCase;
import com.taskmanager.application.port.out.CurrentUserPort;
import com.taskmanager.application.port.out.ProjectRepositoryPort;
import com.taskmanager.domain.model.Project;

import java.util.UUID;

/**
 * Service implementation for creating a project.
 */
public class CreateProjectService implements CreateProjectUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public CreateProjectService(ProjectRepositoryPort projectRepository, CurrentUserPort currentUserPort) {
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public Project execute(CreateProjectCommand command) {
        UUID currentUserId = currentUserPort.getCurrentUserId();
        Project project = Project.create(currentUserId, command.name());

        return projectRepository.save(project);
    }
}
