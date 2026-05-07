package com.taskforge.task.dto;

import com.taskforge.task.entity.TaskPriority;
import com.taskforge.task.entity.TaskStatus;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * DTO used to partially update an existing Task (PATCH-style).
 * All fields are optional.
 */
public record UpdateTaskRequest(
        @Size(max = 160) String title,
        @Size(max = 4000) String description,
        TaskStatus status,
        TaskPriority priority,
        Instant dueDate,
        Long assigneeId
) {}