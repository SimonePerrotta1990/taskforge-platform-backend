package com.taskforge.project.dto;

import java.time.Instant;

/**
 * Response DTO used to expose teams assigned to a project.
 */
public record ProjectTeamResponse(
        Long id,
        String name,
        String description,
        int memberCount,
        Instant createdAt
) {}