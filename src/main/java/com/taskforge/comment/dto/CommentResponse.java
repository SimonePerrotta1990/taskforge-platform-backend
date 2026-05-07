package com.taskforge.comment.dto;

import java.time.Instant;

/**
 * API response for a comment.
 */
public record CommentResponse(
        Long id,
        Long taskId,
        Long authorId,
        String authorEmail,
        String content,
        Instant createdAt
) {}