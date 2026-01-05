package com.taskmanager.application.service;

import com.taskmanager.application.port.in.ListTasksUseCase;
import com.taskmanager.application.port.out.CurrentUserPort;
import com.taskmanager.application.port.out.ProjectRepositoryPort;
import com.taskmanager.application.port.out.TaskRepositoryPort;
import com.taskmanager.domain.exception.AccessDeniedException;
import com.taskmanager.domain.exception.EntityNotFoundException;
import com.taskmanager.domain.model.Project;
import com.taskmanager.domain.model.Task;

import java.util.List;
import java.util.UUID;

/**
 * Service implementation for listing tasks of a project.
 */
public class ListTasksService implements ListTasksUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public ListTasksService(TaskRepositoryPort taskRepository, 
                           ProjectRepositoryPort projectRepository,
                           CurrentUserPort currentUserPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public List<Task> execute(UUID projectId) {
        UUID currentUserId = currentUserPort.getCurrentUserId();
        
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));
        
        if (!project.getOwnerId().equals(currentUserId)) {
            throw new AccessDeniedException("You don't have access to this project");
        }
        
        return taskRepository.findByProjectIdAndDeletedFalse(projectId);
    }
}
