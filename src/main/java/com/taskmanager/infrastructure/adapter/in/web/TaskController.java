package com.taskmanager.infrastructure.adapter.in.web;

import com.taskmanager.application.dto.CreateTaskRequest;
import com.taskmanager.application.dto.TaskResponse;
import com.taskmanager.application.port.in.CompleteTaskUseCase;
import com.taskmanager.application.port.in.CreateTaskUseCase;
import com.taskmanager.application.port.in.ListTasksUseCase;
import com.taskmanager.domain.model.Task;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for task management operations.
 * Handles creation and completion of tasks within projects.
 * All endpoints require JWT authentication.
 
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Tasks", description = "Task management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final CreateTaskUseCase createTaskUseCase;
    private final CompleteTaskUseCase completeTaskUseCase;
    private final ListTasksUseCase listTasksUseCase;

    /**
     * Constructs the TaskController with required use cases.
     *
     * @param createTaskUseCase   use case for creating tasks
     * @param completeTaskUseCase use case for completing tasks
     * @param listTasksUseCase    use case for listing tasks
     */
    public TaskController(CreateTaskUseCase createTaskUseCase, 
                         CompleteTaskUseCase completeTaskUseCase,
                         ListTasksUseCase listTasksUseCase) {
        this.createTaskUseCase = createTaskUseCase;
        this.completeTaskUseCase = completeTaskUseCase;
        this.listTasksUseCase = listTasksUseCase;
    }

    /**
     * Lists all tasks for a specific project.
     * Only the project owner can view tasks.
     *
     * @param projectId the UUID of the project
     * @return ResponseEntity with the list of tasks
     */
    @GetMapping("/projects/{projectId}/tasks")
    @Operation(summary = "List tasks", description = "Returns all tasks for the specified project")
    public ResponseEntity<List<TaskResponse>> listTasks(@PathVariable UUID projectId) {
        List<Task> tasks = listTasksUseCase.execute(projectId);
        
        List<TaskResponse> response = tasks.stream()
                .map(TaskResponse::fromDomain)
                .toList();
        
        return ResponseEntity.ok(response);
    }

    /**
     * Creates a new task within a specified project.
     * Only the project owner can add tasks.
     *
     * @param projectId the UUID of the project to add the task to
     * @param request   the task creation request containing the task title
     * @return ResponseEntity with the created task information
     * @throws com.taskmanager.domain.exception.AccessDeniedException if user is not the project owner
     */
    @PostMapping("/projects/{projectId}/tasks")
    @Operation(summary = "Create a new task", description = "Creates a new task in the specified project")
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateTaskRequest request) {

        var command = new CreateTaskUseCase.CreateTaskCommand(projectId, request.title());
        Task task = createTaskUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(TaskResponse.fromDomain(task));
    }

    /**
     * Marks a task as completed.
     * A completed task cannot be modified afterwards.
     * Only the project owner can complete tasks.
     * Generates audit log and notification upon completion.
     *
     * @param id the UUID of the task to complete
     * @return ResponseEntity with the completed task information
     * @throws com.taskmanager.domain.exception.TaskAlreadyCompletedException if task is already completed
     * @throws com.taskmanager.domain.exception.AccessDeniedException         if user is not the project owner
     */
    @PatchMapping("/tasks/{id}/complete")
    @Operation(summary = "Complete a task", description = "Marks a task as completed")
    public ResponseEntity<TaskResponse> completeTask(@PathVariable UUID id) {
        Task task = completeTaskUseCase.execute(id);

        return ResponseEntity.ok(TaskResponse.fromDomain(task));
    }
}
