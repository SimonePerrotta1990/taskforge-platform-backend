package com.taskforge.team.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used to update an existing team.
 */
public record UpdateTeamRequest(

        @NotBlank(message = "Team name is required")
        @Size(max = 120, message = "Team name must not exceed 120 characters")
        String name,

        @Size(max = 1000, message = "Team description must not exceed 1000 characters")
        String description
) {}