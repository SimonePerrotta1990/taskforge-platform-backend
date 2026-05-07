package com.taskforge.user.dto;

import java.util.Set;

/**
 * Safe admin response used to list users without exposing sensitive data.
 */
public record AdminUserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String profileImageUrl,
        Set<String> roles
) {}