package com.taskmanager.infrastructure.adapter.in.web;

import com.taskmanager.application.dto.CreateProjectRequest;
import com.taskmanager.application.dto.ProjectResponse;
import com.taskmanager.application.port.in.ActivateProjectUseCase;
import com.taskmanager.application.port.in.CreateProjectUseCase;
import com.taskmanager.application.port.in.ListProjectsUseCase;
import com.taskmanager.domain.model.Project;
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
 * REST Controller for project management operations.
 * Handles creation, listing, and activation of projects.
 * All endpoints require JWT authentication.
 
 */
@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects", description = "Project management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;
    private final ListProjectsUseCase listProjectsUseCase;
    private final ActivateProjectUseCase activateProjectUseCase;

    /**
     * Constructs the ProjectController with required use cases.
     *
     * @param createProjectUseCase   use case for creating projects
     * @param listProjectsUseCase    use case for listing user's projects
     * @param activateProjectUseCase use case for activating projects
     */
    public ProjectController(CreateProjectUseCase createProjectUseCase,
                              ListProjectsUseCase listProjectsUseCase,
                              ActivateProjectUseCase activateProjectUseCase) {
        this.createProjectUseCase = createProjectUseCase;
        this.listProjectsUseCase = listProjectsUseCase;
        this.activateProjectUseCase = activateProjectUseCase;
    }

    /**
     * Creates a new project for the authenticated user.
     * The project is created with DRAFT status.
     *
     * @param request the project creation request containing the project name
     * @return ResponseEntity with the created project information
     */
    @PostMapping
    @Operation(summary = "Create a new project", description = "Creates a new project in DRAFT status")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request) {
        var command = new CreateProjectUseCase.CreateProjectCommand(request.name());
        Project project = createProjectUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ProjectResponse.fromDomain(project));
    }

    /**
     * Lists all projects belonging to the authenticated user.
     * Only returns non-deleted projects.
     *
     * @return ResponseEntity with the list of projects
     */
    @GetMapping
    @Operation(summary = "List all projects", description = "Returns all projects for the authenticated user")
    public ResponseEntity<List<ProjectResponse>> listProjects() {
        List<Project> projects = listProjectsUseCase.execute();

        List<ProjectResponse> response = projects.stream()
                .map(ProjectResponse::fromDomain)
                .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * Activates a project, changing its status from DRAFT to ACTIVE.
     * Requires at least one active (non-completed, non-deleted) task.
     * Only the project owner can activate it.
     *
     * @param id the UUID of the project to activate
     * @return ResponseEntity with the activated project information
     * @throws com.taskmanager.domain.exception.ProjectActivationException if project has no active tasks
     * @throws com.taskmanager.domain.exception.AccessDeniedException      if user is not the owner
     */
    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activate a project", description = "Activates a project (requires at least one active task)")
    public ResponseEntity<ProjectResponse> activateProject(@PathVariable UUID id) {
        Project project = activateProjectUseCase.execute(id);

        return ResponseEntity.ok(ProjectResponse.fromDomain(project));
    }
}
