package com.taskforge.task.controller;

import com.taskforge.task.dto.CreateTaskRequest;
import com.taskforge.task.dto.TaskResponse;
import com.taskforge.task.dto.UpdateTaskRequest;
import com.taskforge.task.entity.TaskPriority;
import com.taskforge.task.entity.TaskStatus;
import com.taskforge.task.service.TaskQueryService;
import com.taskforge.task.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

/**
 * REST controller for Task resources.
 * Tasks are always scoped to a project:
 * /api/projects/{projectId}/tasks
 */
@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskQueryService taskQueryService;

    public TaskController(TaskService taskService, TaskQueryService taskQueryService) {
        this.taskService = taskService;
        this.taskQueryService = taskQueryService;
    }

    /**
     * Creates a new task inside a project.
     * Regular users can create tasks only inside owned projects.
     * Managers and admins can create tasks inside any project.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(
            Authentication authentication,
            @PathVariable Long projectId,
            @RequestBody @Valid CreateTaskRequest request
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return taskService.create(
                requesterEmail,
                projectId,
                request,
                canAccessAllProjects
        );
    }

    /**
     * Lists tasks inside a project.
     * Regular users can list tasks only inside owned projects.
     * Managers and admins can list tasks inside any project.
     */
    @GetMapping
    public List<TaskResponse> list(
            Authentication authentication,
            @PathVariable Long projectId
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return taskService.listByProject(
                requesterEmail,
                projectId,
                canAccessAllProjects
        );
    }

    /**
     * Advanced task search inside a project.
     * Supports filtering, keyword search, sorting and pagination.
     *
     * Example:
     * GET /api/projects/1/tasks/search?status=TODO&priority=HIGH&q=auth&page=0&size=10&sort=createdAt,desc
     */
    @GetMapping("/search")
    public Page<TaskResponse> search(
            Authentication authentication,
            @PathVariable Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant dueFrom,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant dueTo,
            @RequestParam(required = false) String q,
            Pageable pageable
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return taskQueryService.search(
                requesterEmail,
                projectId,
                status,
                priority,
                assigneeId,
                dueFrom,
                dueTo,
                q,
                pageable,
                canAccessAllProjects
        );
    }

    /**
     * Returns a single task by ID.
     * Regular users can access tasks only inside owned projects.
     * Managers and admins can access tasks inside any project.
     */
    @GetMapping("/{taskId}")
    public TaskResponse getById(
            Authentication authentication,
            @PathVariable Long projectId,
            @PathVariable Long taskId
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return taskService.getById(
                requesterEmail,
                projectId,
                taskId,
                canAccessAllProjects
        );
    }

    /**
     * Partially updates a task.
     * PATCH is recommended when updating only some task fields.
     */
    @PatchMapping("/{taskId}")
    public TaskResponse patch(
            Authentication authentication,
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @RequestBody @Valid UpdateTaskRequest request
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return taskService.update(
                requesterEmail,
                projectId,
                taskId,
                request,
                canAccessAllProjects
        );
    }

    /**
     * Fully updates a task.
     * Kept for compatibility; internally it uses the same update logic as PATCH.
     */
    @PutMapping("/{taskId}")
    public TaskResponse put(
            Authentication authentication,
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @RequestBody @Valid UpdateTaskRequest request
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return taskService.update(
                requesterEmail,
                projectId,
                taskId,
                request,
                canAccessAllProjects
        );
    }

    /**
     * Deletes a task from a project.
     */
    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            Authentication authentication,
            @PathVariable Long projectId,
            @PathVariable Long taskId
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        taskService.delete(
                requesterEmail,
                projectId,
                taskId,
                canAccessAllProjects
        );
    }

    /**
     * Checks whether the authenticated user can access all projects and related tasks.
     */
    private boolean canAccessAllProjects(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_MANAGER")
                                || authority.getAuthority().equals("ROLE_ADMIN")
                );
    }
}