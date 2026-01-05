package com.taskmanager.application.service;

import com.taskmanager.application.port.in.CompleteTaskUseCase;
import com.taskmanager.application.port.out.AuditLogPort;
import com.taskmanager.application.port.out.CurrentUserPort;
import com.taskmanager.application.port.out.NotificationPort;
import com.taskmanager.application.port.out.ProjectRepositoryPort;
import com.taskmanager.application.port.out.TaskRepositoryPort;
import com.taskmanager.domain.exception.AccessDeniedException;
import com.taskmanager.domain.exception.EntityNotFoundException;
import com.taskmanager.domain.exception.TaskAlreadyCompletedException;
import com.taskmanager.domain.model.Project;
import com.taskmanager.domain.model.Task;

import java.util.UUID;

/**
 * Service implementation for completing a task.
 * A completed task cannot be modified.
 */
public class CompleteTaskService implements CompleteTaskUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;

    public CompleteTaskService(TaskRepositoryPort taskRepository,
                                ProjectRepositoryPort projectRepository,
                                CurrentUserPort currentUserPort,
                                AuditLogPort auditLogPort,
                                NotificationPort notificationPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
        this.auditLogPort = auditLogPort;
        this.notificationPort = notificationPort;
    }

    @Override
    public Task execute(UUID taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task", taskId.toString()));

        // Check if task is already completed
        if (task.isCompleted()) {
            throw new TaskAlreadyCompletedException("Task is already completed and cannot be modified");
        }

        Project project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new EntityNotFoundException("Project", task.getProjectId().toString()));

        UUID currentUserId = currentUserPort.getCurrentUserId();

        // Check ownership through project
        if (!project.isOwnedBy(currentUserId)) {
            throw new AccessDeniedException("You don't have permission to complete this task");
        }

        // Complete task
        task.complete();
        Task savedTask = taskRepository.save(task);

        // Generate audit and notification
        auditLogPort.register(currentUserId, "TASK_COMPLETED", "TASK", taskId, 
                "Task '" + task.getTitle() + "' completed");
        notificationPort.send(currentUserId, "Tarea '" + task.getTitle() + "' ha sido completada exitosamente");

        return savedTask;
    }
}
