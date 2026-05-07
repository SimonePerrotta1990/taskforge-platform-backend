package com.taskforge.integration.calendar.controller;

import com.taskforge.integration.calendar.dto.TaskCalendarCheckResponse;
import com.taskforge.integration.calendar.service.CalendarIntegrationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Calendar/Holiday API integrations.
 *
 * It exposes task planning checks based on external public holiday data.
 */
@RestController
@RequestMapping("/api/projects/{projectId}/tasks/{taskId}/calendar")
public class CalendarIntegrationController {

    private final CalendarIntegrationService calendarIntegrationService;

    /**
     * Creates the controller with the required calendar integration service.
     *
     * @param calendarIntegrationService service used to check task due dates
     */
    public CalendarIntegrationController(CalendarIntegrationService calendarIntegrationService) {
        this.calendarIntegrationService = calendarIntegrationService;
    }

    /**
     * Checks whether the selected task due date falls on a public holiday.
     *
     * Example:
     * GET /api/projects/1/tasks/5/calendar/holiday-check?countryCode=IT
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param countryCode ISO country code, defaults to IT
     * @param authentication current authenticated user
     * @return task calendar check response
     */
    @GetMapping("/holiday-check")
    public TaskCalendarCheckResponse checkHoliday(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @RequestParam(defaultValue = "IT") String countryCode,
            Authentication authentication
    ) {
        return calendarIntegrationService.checkTaskDueDate(
                projectId,
                taskId,
                countryCode,
                authentication
        );
    }
}