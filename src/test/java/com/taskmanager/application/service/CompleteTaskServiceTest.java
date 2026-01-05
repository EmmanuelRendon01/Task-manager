package com.taskmanager.application.service;

import com.taskmanager.application.port.out.*;
import com.taskmanager.domain.exception.AccessDeniedException;
import com.taskmanager.domain.exception.TaskAlreadyCompletedException;
import com.taskmanager.domain.model.Project;
import com.taskmanager.domain.model.ProjectStatus;
import com.taskmanager.domain.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CompleteTaskService}.
 * <p>
 * These are pure unit tests that do NOT load the Spring context.
 * All dependencies (ports) are mocked using Mockito.
 * </p>
 * <p>
 * Tests cover the following business rules:
 * <ul>
 *   <li>A completed task cannot be modified</li>
 *   <li>Only the project owner can complete tasks</li>
 *   <li>Task completion must generate audit log and notification</li>
 * </ul>
 * </p>

 * @see CompleteTaskService
 */
@ExtendWith(MockitoExtension.class)
class CompleteTaskServiceTest {

    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private CurrentUserPort currentUserPort;

    @Mock
    private AuditLogPort auditLogPort;

    @Mock
    private NotificationPort notificationPort;

    private CompleteTaskService completeTaskService;

    private UUID ownerId;
    private UUID otherUserId;
    private UUID projectId;
    private UUID taskId;
    private Project project;
    private Task task;

    @BeforeEach
    void setUp() {
        completeTaskService = new CompleteTaskService(
                taskRepository,
                projectRepository,
                currentUserPort,
                auditLogPort,
                notificationPort
        );

        ownerId = UUID.randomUUID();
        otherUserId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        taskId = UUID.randomUUID();
        project = new Project(projectId, ownerId, "Test Project", ProjectStatus.DRAFT, false);
        task = new Task(taskId, projectId, "Test Task", false, false);
    }

    /**
     * Tests that completing an already completed task fails.
     * <p>
     * Given: A task that is already marked as completed
     * When: An attempt is made to complete it again
     * Then: TaskAlreadyCompletedException is thrown, no audit or notification generated
     * </p>
     */
    @Test
    @DisplayName("CompleteTask_AlreadyCompleted_ShouldFail")
    void completeTask_AlreadyCompleted_ShouldFail() {
        // Arrange
        Task completedTask = new Task(taskId, projectId, "Completed Task", true, false);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(completedTask));

        // Act & Assert
        TaskAlreadyCompletedException exception = assertThrows(
                TaskAlreadyCompletedException.class,
                () -> completeTaskService.execute(taskId)
        );

        assertTrue(exception.getMessage().contains("already completed"));
        verify(projectRepository, never()).findById(any(UUID.class));
        verify(auditLogPort, never()).register(any(UUID.class), anyString(), anyString(), any(UUID.class), anyString());
        verify(notificationPort, never()).send(any(UUID.class), anyString());
    }

    /**
     * Tests that completing a task generates audit log and notification.
     * <p>
     * Given: An active task owned by the current user
     * When: The owner completes the task
     * Then: Task is marked as completed, audit is registered, notification is sent
     * </p>
     */
    @Test
    @DisplayName("CompleteTask_ShouldGenerateAuditAndNotification")
    void completeTask_ShouldGenerateAuditAndNotification() {
        // Arrange
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Task result = completeTaskService.execute(taskId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isCompleted());

        // Verify audit was registered
        verify(auditLogPort, times(1)).register(eq(ownerId), eq("TASK_COMPLETED"), eq("TASK"), eq(taskId), anyString());

        // Verify notification was sent
        verify(notificationPort, times(1)).send(eq(ownerId), contains("completada"));

        // Verify task was saved
        verify(taskRepository).save(any(Task.class));
    }

    /**
     * Tests that completing a task fails when attempted by a non-owner.
     * <p>
     * Given: A task belonging to a project owned by user A
     * When: User B (not the owner) attempts to complete the task
     * Then: AccessDeniedException is thrown, no audit or notification generated
     * </p>
     */
    @Test
    @DisplayName("CompleteTask_ByNonOwner_ShouldFail")
    void completeTask_ByNonOwner_ShouldFail() {
        // Arrange
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(otherUserId);

        // Act & Assert
        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> completeTaskService.execute(taskId)
        );

        assertTrue(exception.getMessage().contains("permission"));
        verify(auditLogPort, never()).register(any(UUID.class), anyString(), anyString(), any(UUID.class), anyString());
        verify(notificationPort, never()).send(any(UUID.class), anyString());
        verify(taskRepository, never()).save(any(Task.class));
    }
}
