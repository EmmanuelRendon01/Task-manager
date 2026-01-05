package com.taskmanager.domain.exception;

/**
 * Thrown when trying to modify a task that is already completed.
 */
public class TaskAlreadyCompletedException extends DomainException {

    public TaskAlreadyCompletedException(String message) {
        super(message);
    }

    public TaskAlreadyCompletedException() {
        super("Cannot modify a completed task");
    }
}
