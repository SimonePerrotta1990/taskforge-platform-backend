package com.taskforge.integration.email.controller;

import com.taskforge.integration.email.dto.TaskEmailReminderResponse;
import com.taskforge.integration.email.service.EmailIntegrationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Email API integrations.
 *
 * It exposes task reminder operations that use an external Email API.
 */
@RestController
@RequestMapping("/api/projects/{projectId}/tasks/{taskId}/email")
public class EmailIntegrationController {

    private final EmailIntegrationService emailIntegrationService;

    /**
     * Creates the controller with the required email integration service.
     *
     * @param emailIntegrationService service used to send task reminder emails
     */
    public EmailIntegrationController(EmailIntegrationService emailIntegrationService) {
        this.emailIntegrationService = emailIntegrationService;
    }

    /**
     * Sends a reminder email to the user assigned to the selected task.
     *
     * Example:
     * POST /api/projects/1/tasks/5/email/reminder
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param authentication current authenticated user
     * @return email reminder response
     */
    @PostMapping("/reminder")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TaskEmailReminderResponse sendReminder(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            Authentication authentication
    ) {
        return emailIntegrationService.sendTaskReminder(projectId, taskId, authentication);
    }
}