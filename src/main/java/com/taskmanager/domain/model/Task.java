package com.taskmanager.domain.model;

import java.util.UUID;

/**
 * Domain model representing a task.
 * Pure POJO without framework dependencies.
 */
public class Task {

    private UUID id;
    private UUID projectId;
    private String title;
    private boolean completed;
    private boolean deleted;

    public Task() {
    }

    public Task(UUID id, UUID projectId, String title, boolean completed, boolean deleted) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.completed = completed;
        this.deleted = deleted;
    }

    public static Task create(UUID projectId, String title) {
        return new Task(UUID.randomUUID(), projectId, title, false, false);
    }

    public void complete() {
        this.completed = true;
    }

    public boolean isActive() {
        return !this.completed && !this.deleted;
    }

    public void markAsDeleted() {
        this.deleted = true;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
