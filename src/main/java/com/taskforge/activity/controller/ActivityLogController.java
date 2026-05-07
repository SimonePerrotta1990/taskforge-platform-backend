package com.taskforge.activity.controller;

import com.taskforge.activity.dto.ActivityLogResponse;
import com.taskforge.activity.service.ActivityLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for activity logs.
 *
 * Activity logs expose an audit trail of important actions performed
 * on projects and tasks. Access is restricted to managers and admins
 * because logs can contain sensitive operational information.
 */
@RestController
@RequestMapping("/api/activity-logs")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    /**
     * Creates the controller with the required activity log service.
     *
     * @param activityLogService service used to read activity logs
     */
    public ActivityLogController(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }

    /**
     * Returns the latest activity logs in the system.
     *
     * @return latest activity logs
     */
    @GetMapping
    public List<ActivityLogResponse> listLatest() {
        return activityLogService.listLatest();
    }

    /**
     * Returns activity logs linked to a specific project.
     *
     * @param projectId project identifier
     * @return project activity logs
     */
    @GetMapping("/projects/{projectId}")
    public List<ActivityLogResponse> listByProject(@PathVariable Long projectId) {
        return activityLogService.listByProject(projectId);
    }

    /**
     * Returns activity logs linked to a specific task.
     *
     * @param taskId task identifier
     * @return task activity logs
     */
    @GetMapping("/tasks/{taskId}")
    public List<ActivityLogResponse> listByTask(@PathVariable Long taskId) {
        return activityLogService.listByTask(taskId);
    }
}