package com.taskmanager.domain.model;

import java.util.UUID;

/**
 * Domain model representing a project.
 * Pure POJO without framework dependencies.
 */
public class Project {

    private UUID id;
    private UUID ownerId;
    private String name;
    private ProjectStatus status;
    private boolean deleted;

    public Project() {
    }

    public Project(UUID id, UUID ownerId, String name, ProjectStatus status, boolean deleted) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
        this.status = status;
        this.deleted = deleted;
    }

    public static Project create(UUID ownerId, String name) {
        return new Project(UUID.randomUUID(), ownerId, name, ProjectStatus.DRAFT, false);
    }

    public void activate() {
        this.status = ProjectStatus.ACTIVE;
    }

    public boolean isActive() {
        return this.status == ProjectStatus.ACTIVE;
    }

    public boolean isOwnedBy(UUID userId) {
        return this.ownerId.equals(userId);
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

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
