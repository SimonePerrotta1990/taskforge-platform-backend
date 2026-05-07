package com.taskforge.task.dto;

import com.taskforge.task.entity.TaskPriority;
import com.taskforge.task.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Request payload to create a new task within a project.
 */
public record CreateTaskRequest(
        @NotBlank
        @Size(max = 160)
        String title,

        @Size(max = 4000)
        String description,

        // Optional: if null, defaults defined in the entity will apply
        TaskStatus status,
        TaskPriority priority,

        Instant dueDate,
        Long assigneeId
) {}