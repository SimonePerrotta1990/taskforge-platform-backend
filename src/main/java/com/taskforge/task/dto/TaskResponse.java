package com.taskforge.task.dto;

import com.taskforge.task.entity.TaskPriority;
import com.taskforge.task.entity.TaskStatus;

import java.time.Instant;

/**
 * Response payload returned to clients for task resources.
 */
public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        Long projectId,
        Instant dueDate,
        Long assigneeId,
        Instant createdAt,
        Instant updatedAt
) {}