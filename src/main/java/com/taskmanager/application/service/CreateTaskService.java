package com.taskmanager.application.service;

import com.taskmanager.application.port.in.CreateTaskUseCase;
import com.taskmanager.application.port.out.CurrentUserPort;
import com.taskmanager.application.port.out.ProjectRepositoryPort;
import com.taskmanager.application.port.out.TaskRepositoryPort;
import com.taskmanager.domain.exception.AccessDeniedException;
import com.taskmanager.domain.exception.EntityNotFoundException;
import com.taskmanager.domain.model.Project;
import com.taskmanager.domain.model.Task;

import java.util.UUID;

/**
 * Service implementation for creating a task.
 */
public class CreateTaskService implements CreateTaskUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public CreateTaskService(TaskRepositoryPort taskRepository,
                              ProjectRepositoryPort projectRepository,
                              CurrentUserPort currentUserPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public Task execute(CreateTaskCommand command) {
        Project project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new EntityNotFoundException("Project", command.projectId().toString()));

        UUID currentUserId = currentUserPort.getCurrentUserId();

        // Check ownership
        if (!project.isOwnedBy(currentUserId)) {
            throw new AccessDeniedException("You don't have permission to add tasks to this project");
        }

        Task task = Task.create(command.projectId(), command.title());

        return taskRepository.save(task);
    }
}
