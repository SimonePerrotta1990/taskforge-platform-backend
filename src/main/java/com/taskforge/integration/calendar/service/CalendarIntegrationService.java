package com.taskforge.integration.calendar.service;

import com.taskforge.common.exception.NotFoundException;
import com.taskforge.integration.calendar.client.CalendarApiClient;
import com.taskforge.integration.calendar.dto.PublicHolidayResponse;
import com.taskforge.integration.calendar.dto.TaskCalendarCheckResponse;
import com.taskforge.project.service.ProjectAccessService;
import com.taskforge.task.entity.Task;
import com.taskforge.task.repository.TaskRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Business service that integrates TaskForge tasks with an external Calendar/Holiday API.
 *
 * It checks whether a task due date falls on a public holiday for a selected country.
 * Calendar checks are project-scoped operations, so access is checked before calling the external API.
 */
@Service
public class CalendarIntegrationService {

    private final CalendarApiClient calendarApiClient;
    private final TaskRepository taskRepository;
    private final ProjectAccessService projectAccessService;

    public CalendarIntegrationService(
            CalendarApiClient calendarApiClient,
            TaskRepository taskRepository,
            ProjectAccessService projectAccessService
    ) {
        this.calendarApiClient = calendarApiClient;
        this.taskRepository = taskRepository;
        this.projectAccessService = projectAccessService;
    }

    /**
     * Checks whether a task due date falls on a public holiday.
     *
     * @param projectId project identifier used to validate task scope
     * @param taskId task identifier
     * @param countryCode ISO country code, for example IT, NL, US
     * @param authentication current authenticated user
     * @return task calendar check response
     */
    @Transactional(readOnly = true)
    public TaskCalendarCheckResponse checkTaskDueDate(
            Long projectId,
            Long taskId,
            String countryCode,
            Authentication authentication
    ) {
        projectAccessService.getAccessibleProjectOrThrow(authentication, projectId);

        Task task = taskRepository.findByIdAndProjectId(taskId, projectId)
                .orElseThrow(() -> new NotFoundException("Task not found."));

        if (task.getDueDate() == null) {
            return new TaskCalendarCheckResponse(
                    task.getId(),
                    task.getTitle(),
                    null,
                    normalizeCountryCode(countryCode),
                    false,
                    null,
                    "Task has no due date."
            );
        }

        String normalizedCountryCode = normalizeCountryCode(countryCode);

        LocalDate dueDate = task.getDueDate()
                .atZone(ZoneOffset.UTC)
                .toLocalDate();

        List<PublicHolidayResponse> holidays = calendarApiClient.getPublicHolidays(
                dueDate.getYear(),
                normalizedCountryCode
        );

        PublicHolidayResponse matchingHoliday = holidays.stream()
                .filter(holiday -> dueDate.equals(holiday.getDate()))
                .findFirst()
                .orElse(null);

        if (matchingHoliday == null) {
            return new TaskCalendarCheckResponse(
                    task.getId(),
                    task.getTitle(),
                    task.getDueDate(),
                    normalizedCountryCode,
                    false,
                    null,
                    "Task due date does not fall on a public holiday."
            );
        }

        return new TaskCalendarCheckResponse(
                task.getId(),
                task.getTitle(),
                task.getDueDate(),
                normalizedCountryCode,
                true,
                matchingHoliday.getName(),
                "Task due date falls on a public holiday."
        );
    }

    /**
     * Normalizes country codes before calling the external API.
     *
     * @param countryCode raw country code
     * @return uppercase country code
     */
    private String normalizeCountryCode(String countryCode) {
        if (countryCode == null || countryCode.isBlank()) {
            return "IT";
        }

        return countryCode.trim().toUpperCase();
    }
}