package com.taskforge.project.dto;

import com.taskforge.project.entity.ProjectStatus;

import java.time.Instant;

/**
 * Lightweight response DTO used when listing projects.
 */
public class ProjectListItemResponse {

    private final Long id;
    private final String name;
    private final String description;
    private final ProjectStatus status;
    private final Instant createdAt;

    public ProjectListItemResponse(
            Long id,
            String name,
            String description,
            ProjectStatus status,
            Instant createdAt
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}