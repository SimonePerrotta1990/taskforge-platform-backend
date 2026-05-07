package com.taskforge.activity.dto;

import java.time.Instant;

/**
 * Response DTO used to expose activity log data through the REST API.
 *
 * It returns common log information and optional task/project references
 * depending on the specific activity log type. Snapshot fields preserve
 * readable audit data even when the original task or project has been deleted.
 */
public class ActivityLogResponse {

    private Long id;
    private String type;
    private String action;
    private String message;
    private Long actorId;
    private String actorEmail;
    private Long taskId;
    private String taskTitle;
    private Long projectId;
    private String projectName;
    private Instant createdAt;

    public ActivityLogResponse(
            Long id,
            String type,
            String action,
            String message,
            Long actorId,
            String actorEmail,
            Long taskId,
            String taskTitle,
            Long projectId,
            String projectName,
            Instant createdAt
    ) {
        this.id = id;
        this.type = type;
        this.action = action;
        this.message = message;
        this.actorId = actorId;
        this.actorEmail = actorEmail;
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.projectId = projectId;
        this.projectName = projectName;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getAction() {
        return action;
    }

    public String getMessage() {
        return message;
    }

    public Long getActorId() {
        return actorId;
    }

    public String getActorEmail() {
        return actorEmail;
    }

    public Long getTaskId() {
        return taskId;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}