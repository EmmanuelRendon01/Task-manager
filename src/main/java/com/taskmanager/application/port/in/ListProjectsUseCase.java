package com.taskmanager.application.port.in;

import com.taskmanager.domain.model.Project;

import java.util.List;

/**
 * Use case for listing projects of the current user.
 */
public interface ListProjectsUseCase {

    List<Project> execute();
}
