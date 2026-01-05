package com.taskmanager.application.service;

import com.taskmanager.application.port.out.*;
import com.taskmanager.domain.exception.AccessDeniedException;
import com.taskmanager.domain.exception.ProjectActivationException;
import com.taskmanager.domain.model.Project;
import com.taskmanager.domain.model.ProjectStatus;
import com.taskmanager.domain.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ActivateProjectService}.
 * <p>
 * These are pure unit tests that do NOT load the Spring context.
 * All dependencies (ports) are mocked using Mockito.
 * </p>
 * <p>
 * Tests cover the following business rules:
 * <ul>
 *   <li>A project can only be activated if it has at least one active task</li>
 *   <li>Only the project owner can activate the project</li>
 *   <li>Activation must generate audit log and notification</li>
 * </ul>
 * </p>
 *
 * @see ActivateProjectService
 */
@ExtendWith(MockitoExtension.class)
class ActivateProjectServiceTest {

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private CurrentUserPort currentUserPort;

    @Mock
    private AuditLogPort auditLogPort;

    @Mock
    private NotificationPort notificationPort;

    private ActivateProjectService activateProjectService;

    private UUID ownerId;
    private UUID otherUserId;
    private UUID projectId;
    private Project project;

    @BeforeEach
    void setUp() {
        activateProjectService = new ActivateProjectService(
                projectRepository,
                taskRepository,
                currentUserPort,
                auditLogPort,
                notificationPort
        );

        ownerId = UUID.randomUUID();
        otherUserId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        project = new Project(projectId, ownerId, "Test Project", ProjectStatus.DRAFT, false);
    }

    /**
     * Tests successful project activation when project has active tasks.
     * <p>
     * Given: A project with at least one active task, owned by the current user
     * When: The owner activates the project
     * Then: Project status changes to ACTIVE, audit and notification are generated
     * </p>
     */
    @Test
    @DisplayName("ActivateProject_WithTasks_ShouldSucceed")
    void activateProject_WithTasks_ShouldSucceed() {
        // Arrange
        Task activeTask = Task.create(projectId, "Task 1");
        List<Task> activeTasks = List.of(activeTask);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.findActiveTasksByProjectId(projectId)).thenReturn(activeTasks);
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Project result = activateProjectService.execute(projectId);

        // Assert
        assertNotNull(result);
        assertEquals(ProjectStatus.ACTIVE, result.getStatus());
        verify(auditLogPort).register(eq(ownerId), eq("PROJECT_ACTIVATED"), eq("PROJECT"), eq(projectId), anyString());
        verify(notificationPort).send(eq(ownerId), contains("activado"));
        verify(projectRepository).save(any(Project.class));
    }

    /**
     * Tests that project activation fails when project has no active tasks.
     * <p>
     * Given: A project without any active tasks
     * When: The owner attempts to activate the project
     * Then: ProjectActivationException is thrown, no audit or notification generated
     * </p>
     */
    @Test
    @DisplayName("ActivateProject_WithoutTasks_ShouldFail")
    void activateProject_WithoutTasks_ShouldFail() {
        // Arrange
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.findActiveTasksByProjectId(projectId)).thenReturn(Collections.emptyList());

        // Act & Assert
        ProjectActivationException exception = assertThrows(
                ProjectActivationException.class,
                () -> activateProjectService.execute(projectId)
        );

        assertTrue(exception.getMessage().contains("at least one active task"));
        verify(auditLogPort, never()).register(any(UUID.class), anyString(), anyString(), any(UUID.class), anyString());
        verify(notificationPort, never()).send(any(UUID.class), anyString());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * Tests that project activation fails when attempted by a non-owner.
     * <p>
     * Given: A project owned by user A
     * When: User B (not the owner) attempts to activate the project
     * Then: AccessDeniedException is thrown, no audit or notification generated
     * </p>
     */
    @Test
    @DisplayName("ActivateProject_ByNonOwner_ShouldFail")
    void activateProject_ByNonOwner_ShouldFail() {
        // Arrange
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(otherUserId);

        // Act & Assert
        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> activateProjectService.execute(projectId)
        );

        assertTrue(exception.getMessage().contains("permission"));
        verify(taskRepository, never()).findActiveTasksByProjectId(any(UUID.class));
        verify(auditLogPort, never()).register(any(UUID.class), anyString(), anyString(), any(UUID.class), anyString());
        verify(notificationPort, never()).send(any(UUID.class), anyString());
    }
}
