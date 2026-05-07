package com.taskforge.attachment.entity;

import com.taskforge.task.entity.Task;
import com.taskforge.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;

/**
 * Represents a file uploaded by a user and attached to a task.
 *
 * The physical file is stored on disk, while this entity stores
 * the metadata needed to retrieve and manage it.
 */
@Entity
@Table(name = "attachments")
public class Attachment {

    /**
     * Primary key of the attachment.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The original file name uploaded by the user.
     */
    @Column(nullable = false, length = 255)
    private String originalFileName;

    /**
     * The generated file name used to store the file safely on disk.
     */
    @Column(nullable = false, unique = true, length = 255)
    private String storedFileName;

    /**
     * MIME type of the uploaded file, for example image/png or application/pdf.
     */
    @Column(nullable = false, length = 120)
    private String contentType;

    /**
     * File size in bytes.
     */
    @Column(nullable = false)
    private Long size;

    /**
     * Public relative URL used to access the uploaded file.
     */
    @Column(nullable = false, length = 500)
    private String url;

    /**
     * The task this attachment belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    /**
     * The user who uploaded the attachment.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by_id", nullable = false)
    private User uploadedBy;

    /**
     * Timestamp of attachment creation.
     */
    @Column(nullable = false, updatable = false)
    private Instant uploadedAt;

    @PrePersist
    private void onCreate() {
        this.uploadedAt = Instant.now();
    }

    // -------- getters / setters --------

    public Long getId() {
        return id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public void setStoredFileName(String storedFileName) {
        this.storedFileName = storedFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getSize() {
        return size;
    }

    public void setSize(Long size) {
        this.size = size;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public User getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(User uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }
}