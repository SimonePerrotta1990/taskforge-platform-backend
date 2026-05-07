package com.taskforge.project.dto;

import com.taskforge.project.entity.ProjectStatus;

import java.time.Instant;

/**
 * Response DTO used to expose project data through the REST API.
 */
public record ProjectResponse(
        Long id,
        String name,
        String description,
        ProjectStatus status,
        Instant createdAt
) {}