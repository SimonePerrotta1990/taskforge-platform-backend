package com.taskforge.team.dto;

import java.time.Instant;
import java.util.Set;

/**
 * Response DTO used to expose basic information about a team member.
 */
public record TeamMemberResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String profileImageUrl,
        Set<String> roles
) {}