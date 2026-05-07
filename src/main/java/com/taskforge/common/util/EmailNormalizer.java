package com.taskforge.common.util;

/**
 * Utility class for normalizing emails consistently across the application.
 */
public final class EmailNormalizer {

    private EmailNormalizer() {
        // Utility class
    }

    public static String normalize(String rawEmail) {
        if (rawEmail == null) {
            throw new IllegalArgumentException("Email cannot be null");
        }
        return rawEmail.trim().toLowerCase();
    }
}