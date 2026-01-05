package com.taskmanager.application.service;

import com.taskmanager.application.port.in.ListProjectsUseCase;
import com.taskmanager.application.port.out.CurrentUserPort;
import com.taskmanager.application.port.out.ProjectRepositoryPort;
import com.taskmanager.domain.model.Project;

import java.util.List;
import java.util.UUID;

/**
 * Service implementation for listing projects of the current user.
 */
public class ListProjectsService implements ListProjectsUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public ListProjectsService(ProjectRepositoryPort projectRepository, CurrentUserPort currentUserPort) {
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public List<Project> execute() {
        UUID currentUserId = currentUserPort.getCurrentUserId();
        return projectRepository.findByOwnerIdAndDeletedFalse(currentUserId);
    }
}
