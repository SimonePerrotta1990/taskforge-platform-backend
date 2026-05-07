package com.taskforge.user.dto;

import java.util.Set;

/**
 * Safe response for the authenticated user profile ("me").
 * Never expose internal fields like passwordHash.
 */
public record UserMeResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String profileImageUrl,
        Set<String> roles
) {}