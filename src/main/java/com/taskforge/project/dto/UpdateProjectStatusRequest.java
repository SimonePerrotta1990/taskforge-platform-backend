package com.taskforge.project.dto;

import com.taskforge.project.entity.ProjectStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO used to update only the lifecycle status of a project.
 */
public record UpdateProjectStatusRequest(

        @NotNull(message = "Project status is required")
        ProjectStatus status
) {}