package com.taskmanager.domain.exception;

/**
 * Thrown when an entity is not found in the repository.
 */
public class EntityNotFoundException extends DomainException {

    public EntityNotFoundException(String entityName, String id) {
        super(entityName + " not found with id: " + id);
    }

    public EntityNotFoundException(String message) {
        super(message);
    }
}
