package com.taskmanager.infrastructure.config;

import com.taskmanager.application.port.in.*;
import com.taskmanager.application.port.out.*;
import com.taskmanager.application.service.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Bean configuration for dependency injection.
 * Registers use cases (application services) connecting Port IN interfaces
 * with their implementations, and injecting Port OUT adapters.
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public RegisterUserUseCase registerUserUseCase(UserRepositoryPort userRepository,
                                                    PasswordEncoderPort passwordEncoder) {
        return new RegisterUserService(userRepository, passwordEncoder);
    }

    @Bean
    public LoginUserUseCase loginUserUseCase(UserRepositoryPort userRepository,
                                              PasswordEncoderPort passwordEncoder,
                                              JwtTokenPort jwtTokenPort) {
        return new LoginUserService(userRepository, passwordEncoder, jwtTokenPort);
    }

    @Bean
    public CreateProjectUseCase createProjectUseCase(ProjectRepositoryPort projectRepository,
                                                      CurrentUserPort currentUserPort) {
        return new CreateProjectService(projectRepository, currentUserPort);
    }

    @Bean
    public ListProjectsUseCase listProjectsUseCase(ProjectRepositoryPort projectRepository,
                                                    CurrentUserPort currentUserPort) {
        return new ListProjectsService(projectRepository, currentUserPort);
    }

    @Bean
    public ActivateProjectUseCase activateProjectUseCase(ProjectRepositoryPort projectRepository,
                                                          TaskRepositoryPort taskRepository,
                                                          CurrentUserPort currentUserPort,
                                                          AuditLogPort auditLogPort,
                                                          NotificationPort notificationPort) {
        return new ActivateProjectService(projectRepository, taskRepository, currentUserPort, auditLogPort, notificationPort);
    }

    @Bean
    public CreateTaskUseCase createTaskUseCase(TaskRepositoryPort taskRepository,
                                                ProjectRepositoryPort projectRepository,
                                                CurrentUserPort currentUserPort) {
        return new CreateTaskService(taskRepository, projectRepository, currentUserPort);
    }

    @Bean
    public CompleteTaskUseCase completeTaskUseCase(TaskRepositoryPort taskRepository,
                                                    ProjectRepositoryPort projectRepository,
                                                    CurrentUserPort currentUserPort,
                                                    AuditLogPort auditLogPort,
                                                    NotificationPort notificationPort) {
        return new CompleteTaskService(taskRepository, projectRepository, currentUserPort, auditLogPort, notificationPort);
    }

    @Bean
    public ListTasksUseCase listTasksUseCase(TaskRepositoryPort taskRepository,
                                              ProjectRepositoryPort projectRepository,
                                              CurrentUserPort currentUserPort) {
        return new ListTasksService(taskRepository, projectRepository, currentUserPort);
    }
}
