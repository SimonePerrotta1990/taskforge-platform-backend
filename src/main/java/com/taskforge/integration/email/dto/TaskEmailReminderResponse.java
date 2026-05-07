package com.taskforge.integration.email.dto;

/**
 * Response DTO returned after sending a task reminder email.
 */
public class TaskEmailReminderResponse {

    private Long taskId;
    private String taskTitle;
    private String recipientEmail;
    private boolean sent;
    private String message;

    public TaskEmailReminderResponse(
            Long taskId,
            String taskTitle,
            String recipientEmail,
            boolean sent,
            String message
    ) {
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.recipientEmail = recipientEmail;
        this.sent = sent;
        this.message = message;
    }

    public Long getTaskId() {
        return taskId;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public boolean isSent() {
        return sent;
    }

    public String getMessage() {
        return message;
    }
}