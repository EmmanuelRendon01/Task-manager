package com.taskmanager.domain.exception;

/**
 * Thrown when trying to activate a project without any active tasks.
 */
public class ProjectActivationException extends DomainException {

    public ProjectActivationException(String message) {
        super(message);
    }

    public ProjectActivationException() {
        super("Project cannot be activated without at least one active task");
    }
}
