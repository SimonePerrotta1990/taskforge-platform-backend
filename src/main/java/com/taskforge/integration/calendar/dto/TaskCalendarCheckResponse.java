package com.taskforge.integration.calendar.dto;

import java.time.Instant;

/**
 * Response DTO returned by TaskForge after checking a task due date
 * against the external Calendar/Holiday API.
 */
public class TaskCalendarCheckResponse {

    private Long taskId;
    private String taskTitle;
    private Instant dueDate;
    private String countryCode;
    private boolean publicHoliday;
    private String holidayName;
    private String message;

    public TaskCalendarCheckResponse(
            Long taskId,
            String taskTitle,
            Instant dueDate,
            String countryCode,
            boolean publicHoliday,
            String holidayName,
            String message
    ) {
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.dueDate = dueDate;
        this.countryCode = countryCode;
        this.publicHoliday = publicHoliday;
        this.holidayName = holidayName;
        this.message = message;
    }

    public Long getTaskId() {
        return taskId;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public Instant getDueDate() {
        return dueDate;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public boolean isPublicHoliday() {
        return publicHoliday;
    }

    public String getHolidayName() {
        return holidayName;
    }

    public String getMessage() {
        return message;
    }
}