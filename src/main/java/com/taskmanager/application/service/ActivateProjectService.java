package com.taskmanager.application.service;

import com.taskmanager.application.port.in.ActivateProjectUseCase;
import com.taskmanager.application.port.out.AuditLogPort;
import com.taskmanager.application.port.out.CurrentUserPort;
import com.taskmanager.application.port.out.NotificationPort;
import com.taskmanager.application.port.out.ProjectRepositoryPort;
import com.taskmanager.application.port.out.TaskRepositoryPort;
import com.taskmanager.domain.exception.AccessDeniedException;
import com.taskmanager.domain.exception.EntityNotFoundException;
import com.taskmanager.domain.exception.ProjectActivationException;
import com.taskmanager.domain.model.Project;
import com.taskmanager.domain.model.Task;

import java.util.List;
import java.util.UUID;

/**
 * Service implementation for activating a project.
 * A project can only be activated if:
 * - It has at least one active task
 * - The current user is the owner
 */
public class ActivateProjectService implements ActivateProjectUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final TaskRepositoryPort taskRepository;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;

    public ActivateProjectService(ProjectRepositoryPort projectRepository,
                                   TaskRepositoryPort taskRepository,
                                   CurrentUserPort currentUserPort,
                                   AuditLogPort auditLogPort,
                                   NotificationPort notificationPort) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.currentUserPort = currentUserPort;
        this.auditLogPort = auditLogPort;
        this.notificationPort = notificationPort;
    }

    @Override
    public Project execute(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project", projectId.toString()));

        UUID currentUserId = currentUserPort.getCurrentUserId();

        // Check ownership
        if (!project.isOwnedBy(currentUserId)) {
            throw new AccessDeniedException("You don't have permission to activate this project");
        }

        // Check for active tasks
        List<Task> activeTasks = taskRepository.findActiveTasksByProjectId(projectId);
        if (activeTasks.isEmpty()) {
            throw new ProjectActivationException("Project cannot be activated without at least one active task");
        }

        // Activate project
        project.activate();
        Project savedProject = projectRepository.save(project);

        // Generate audit and notification
        auditLogPort.register(currentUserId, "PROJECT_ACTIVATED", "PROJECT", projectId, 
                "Project '" + project.getName() + "' activated");
        notificationPort.send(currentUserId, "Proyecto '" + project.getName() + "' ha sido activado exitosamente");

        return savedProject;
    }
}
