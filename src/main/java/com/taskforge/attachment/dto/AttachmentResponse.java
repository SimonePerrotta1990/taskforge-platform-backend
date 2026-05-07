package com.taskforge.attachment.dto;

import java.time.Instant;

/**
 * Response DTO returned when an attachment is uploaded or listed.
 *
 * It exposes only safe attachment metadata, without leaking internal
 * persistence details or filesystem paths.
 */
public class AttachmentResponse {

    private Long id;
    private String originalFileName;
    private String contentType;
    private Long size;
    private String url;
    private Long taskId;
    private Long uploadedById;
    private String uploadedByEmail;
    private Instant uploadedAt;

    public AttachmentResponse(
            Long id,
            String originalFileName,
            String contentType,
            Long size,
            String url,
            Long taskId,
            Long uploadedById,
            String uploadedByEmail,
            Instant uploadedAt
    ) {
        this.id = id;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.size = size;
        this.url = url;
        this.taskId = taskId;
        this.uploadedById = uploadedById;
        this.uploadedByEmail = uploadedByEmail;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getSize() {
        return size;
    }

    public String getUrl() {
        return url;
    }

    public Long getTaskId() {
        return taskId;
    }

    public Long getUploadedById() {
        return uploadedById;
    }

    public String getUploadedByEmail() {
        return uploadedByEmail;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }
}