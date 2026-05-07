package com.taskforge.integration.email.service;

import com.taskforge.common.exception.NotFoundException;
import com.taskforge.integration.email.client.EmailApiClient;
import com.taskforge.integration.email.dto.TaskEmailReminderResponse;
import com.taskforge.project.service.ProjectAccessService;
import com.taskforge.task.entity.Task;
import com.taskforge.task.repository.TaskRepository;
import com.taskforge.user.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business service that integrates TaskForge tasks with an external Email API.
 *
 * It sends task reminder emails to assigned users.
 * Email reminders are project-scoped actions, so access is checked before sending.
 */
@Service
public class EmailIntegrationService {

    private final EmailApiClient emailApiClient;
    private final TaskRepository taskRepository;
    private final ProjectAccessService projectAccessService;

    public EmailIntegrationService(
            EmailApiClient emailApiClient,
            TaskRepository taskRepository,
            ProjectAccessService projectAccessService
    ) {
        this.emailApiClient = emailApiClient;
        this.taskRepository = taskRepository;
        this.projectAccessService = projectAccessService;
    }

    /**
     * Sends a reminder email to the user assigned to the selected task.
     *
     * @param projectId project identifier used to validate task scope
     * @param taskId task identifier
     * @param authentication current authenticated user
     * @return email reminder response
     */
    @Transactional(readOnly = true)
    public TaskEmailReminderResponse sendTaskReminder(
            Long projectId,
            Long taskId,
            Authentication authentication
    ) {
        projectAccessService.getAccessibleProjectOrThrow(authentication, projectId);

        Task task = taskRepository.findByIdAndProjectId(taskId, projectId)
                .orElseThrow(() -> new NotFoundException("Task not found."));

        User assignee = task.getAssignee();

        if (assignee == null) {
            return new TaskEmailReminderResponse(
                    task.getId(),
                    task.getTitle(),
                    null,
                    false,
                    "Task reminder email was not sent because the task has no assignee."
            );
        }

        String subject = "TaskForge reminder: " + task.getTitle();
        String body = buildReminderBody(task, assignee);

        emailApiClient.sendEmail(
                assignee.getEmail(),
                subject,
                body
        );

        return new TaskEmailReminderResponse(
                task.getId(),
                task.getTitle(),
                assignee.getEmail(),
                true,
                "Task reminder email sent successfully."
        );
    }

    /**
     * Builds the plain text body for a task reminder email.
     *
     * @param task task to remind about
     * @param assignee user assigned to the task
     * @return email body
     */
    private String buildReminderBody(Task task, User assignee) {
        return """
                Hello %s,
                
                This is a TaskForge reminder for the following task:
                
                Title: %s
                Status: %s
                Priority: %s
                Due date: %s
                
                Please check your workspace for more details.
                
                TaskForge
                """.formatted(
                assignee.getFirstName(),
                task.getTitle(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate() != null ? task.getDueDate() : "No due date"
        );
    }
}