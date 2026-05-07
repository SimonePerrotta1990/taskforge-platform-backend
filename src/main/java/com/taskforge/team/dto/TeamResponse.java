package com.taskforge.team.dto;

import java.time.Instant;

/**
 * Response DTO used to expose team data through the REST API.
 */
public record TeamResponse(
        Long id,
        String name,
        String description,
        int memberCount,
        Instant createdAt
) {}