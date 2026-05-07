package com.taskforge.task.entity;

import com.taskforge.attachment.entity.Attachment;
import com.taskforge.comment.entity.Comment;
import com.taskforge.project.entity.Project;
import com.taskforge.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a task belonging to a project.
 *
 * A task is the main operational unit of the application.
 * It can contain comments for discussion and attachments for supporting files.
 */
@Entity
@Table(name = "tasks")
public class Task {

    /**
     * Primary key of the task.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Short title of the task.
     */
    @Column(nullable = false, length = 160)
    private String title;

    /**
     * Optional detailed description of the work to be done.
     */
    @Column(length = 4000)
    private String description;

    /**
     * Current status of the task.
     *
     * Stored as a readable string in the database instead of an ordinal number.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskStatus status = TaskStatus.TODO;

    /**
     * Priority level of the task.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskPriority priority = TaskPriority.MEDIUM;

    /**
     * Project to which this task belongs.
     *
     * Many tasks can belong to one project.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    /**
     * Optional due date for the task.
     *
     * When set, it represents the moment the task is expected to be completed by.
     */
    @Column
    private Instant dueDate;

    /**
     * Optional user assigned to the task.
     *
     * Many tasks can be assigned to the same user.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    /**
     * Comments that belong to this task.
     *
     * Inverse side of Comment.task.
     * If a task is deleted, its comments are deleted as well.
     */
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Comment> comments = new ArrayList<>();

    /**
     * Attachments uploaded to this task.
     *
     * Inverse side of Attachment.task.
     * If a task is deleted, its attachments metadata are deleted as well.
     */
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Attachment> attachments = new ArrayList<>();

    /**
     * Timestamp of task creation.
     *
     * This value is set once and never updated.
     */
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Timestamp of the last task update.
     *
     * Automatically updated every time the entity is modified.
     */
    @Column(nullable = false)
    private Instant updatedAt;

    // -------- lifecycle callbacks --------

    @PrePersist
    private void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = Instant.now();
    }

    // -------- relationship helpers --------

    public List<Comment> getComments() {
        return comments;
    }

    public void addComment(Comment comment) {
        comments.add(comment);
        comment.setTask(this);
    }

    public void removeComment(Comment comment) {
        comments.remove(comment);
        comment.setTask(null);
    }

    public List<Attachment> getAttachments() {
        return attachments;
    }

    public void addAttachment(Attachment attachment) {
        attachments.add(attachment);
        attachment.setTask(this);
    }

    public void removeAttachment(Attachment attachment) {
        attachments.remove(attachment);
        attachment.setTask(null);
    }

    // -------- getters / setters --------

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Instant getDueDate() {
        return dueDate;
    }

    public void setDueDate(Instant dueDate) {
        this.dueDate = dueDate;
    }

    public User getAssignee() {
        return assignee;
    }

    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}