package com.taskmanager.domain.exception;

/**
 * Thrown when a user tries to access a resource they don't own.
 */
public class AccessDeniedException extends DomainException {

    public AccessDeniedException(String message) {
        super(message);
    }

    public AccessDeniedException() {
        super("You don't have permission to access this resource");
    }
}
