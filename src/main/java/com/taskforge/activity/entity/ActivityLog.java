package com.taskforge.activity.entity;

import com.taskforge.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;

/**
 * Base class for activity logs.
 *
 * Activity logs track important actions performed inside the system.
 * This class uses JPA inheritance so different log types can share
 * common fields while still representing specific domain events.
 */
@Entity
@Table(name = "activity_logs")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "log_type", discriminatorType = DiscriminatorType.STRING)
public abstract class ActivityLog {

    /**
     * Primary key of the activity log.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User who performed the action.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;

    /**
     * Action performed by the user.
     *
     * Example: TASK_CREATED, PROJECT_UPDATED, ATTACHMENT_UPLOADED.
     */
    @Column(nullable = false, length = 80)
    private String action;

    /**
     * Human-readable description of the event.
     */
    @Column(nullable = false, length = 500)
    private String message;

    /**
     * Timestamp of the logged action.
     */
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    private void onCreate() {
        this.createdAt = Instant.now();
    }

    // -------- getters / setters --------

    public Long getId() {
        return id;
    }

    public User getActor() {
        return actor;
    }

    public void setActor(User actor) {
        this.actor = actor;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}