package com.taskmanager.domain.exception;

/**
 * Thrown when trying to register a user with an email that already exists.
 */
public class UserAlreadyExistsException extends DomainException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }

    public UserAlreadyExistsException() {
        super("User with this email already exists");
    }
}
