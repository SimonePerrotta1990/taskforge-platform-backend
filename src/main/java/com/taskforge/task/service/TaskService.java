package com.taskforge.task.service;

import com.taskforge.activity.service.ActivityLogService;
import com.taskforge.common.exception.ForbiddenException;
import com.taskforge.common.exception.NotFoundException;
import com.taskforge.project.entity.Project;
import com.taskforge.project.repository.ProjectRepository;
import com.taskforge.task.dto.CreateTaskRequest;
import com.taskforge.task.dto.TaskResponse;
import com.taskforge.task.dto.UpdateTaskRequest;
import com.taskforge.task.entity.Task;
import com.taskforge.task.entity.TaskStatus;
import com.taskforge.task.repository.TaskRepository;
import com.taskforge.user.entity.User;
import com.taskforge.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for Task operations.
 *
 * Tasks are scoped to projects and access is role-aware:
 * regular users can access only owned projects, while managers and admins can access all projects.
 *
 * This service also writes business activity logs for important task events.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            ActivityLogService activityLogService
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
    }

    /**
     * Creates a new task under a project.
     *
     * Regular users can create tasks only inside owned projects.
     * Managers and admins can create tasks inside any project.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param request validated task creation payload
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return created task response
     */
    @Transactional
    public TaskResponse create(
            String requesterEmail,
            Long projectId,
            CreateTaskRequest request,
            boolean canAccessAllProjects
    ) {
        Project project = getAccessibleProjectOrThrow(requesterEmail, projectId, canAccessAllProjects);
        User actor = getUserByEmail(requesterEmail);

        Task task = new Task();
        task.setProject(project);
        task.setTitle(request.title().trim());
        task.setDescription(request.description() != null ? request.description().trim() : null);

        // Apply entity defaults when optional fields are not provided.
        if (request.status() != null) {
            task.setStatus(request.status());
        }

        if (request.priority() != null) {
            task.setPriority(request.priority());
        }

        task.setDueDate(request.dueDate());

        if (request.assigneeId() != null) {
            User assignee = findAssignee(request.assigneeId());
            task.setAssignee(assignee);
        }

        Task savedTask = taskRepository.saveAndFlush(task);

        activityLogService.logTaskActivity(
                actor,
                savedTask,
                "TASK_CREATED",
                "Created task " + savedTask.getTitle() + " in project " + project.getName()
        );

        return toResponse(savedTask);
    }

    /**
     * Lists all tasks for an accessible project.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return tasks belonging to the project
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> listByProject(
            String requesterEmail,
            Long projectId,
            boolean canAccessAllProjects
    ) {
        getAccessibleProjectOrThrow(requesterEmail, projectId, canAccessAllProjects);

        return taskRepository.findByProjectId(projectId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns a single task by ID, scoped to an accessible project.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param taskId task identifier
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return selected task response
     */
    @Transactional(readOnly = true)
    public TaskResponse getById(
            String requesterEmail,
            Long projectId,
            Long taskId,
            boolean canAccessAllProjects
    ) {
        getAccessibleProjectOrThrow(requesterEmail, projectId, canAccessAllProjects);

        Task task = findTaskInProject(taskId, projectId);
        return toResponse(task);
    }

    /**
     * Updates an existing task.
     *
     * Only non-null fields are applied.
     * Important changes are tracked through activity logs.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param taskId task identifier
     * @param request validated task update payload
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return updated task response
     */
    @Transactional
    public TaskResponse update(
            String requesterEmail,
            Long projectId,
            Long taskId,
            UpdateTaskRequest request,
            boolean canAccessAllProjects
    ) {
        getAccessibleProjectOrThrow(requesterEmail, projectId, canAccessAllProjects);

        User actor = getUserByEmail(requesterEmail);
        Task task = findTaskInProject(taskId, projectId);
        TaskStatus previousStatus = task.getStatus();

        if (request.title() != null) {
            String trimmedTitle = request.title().trim();

            if (trimmedTitle.isBlank()) {
                throw new IllegalArgumentException("Title must not be blank.");
            }

            task.setTitle(trimmedTitle);
        }

        if (request.description() != null) {
            task.setDescription(request.description().trim());
        }

        if (request.status() != null) {
            task.setStatus(request.status());
        }

        if (request.priority() != null) {
            task.setPriority(request.priority());
        }

        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }

        // Assignee rules:
        // - assigneeId = -1 -> unassign
        // - assigneeId > 0  -> assign to that user
        if (request.assigneeId() != null) {
            if (request.assigneeId() == -1L) {
                task.setAssignee(null);
            } else {
                User assignee = findAssignee(request.assigneeId());
                task.setAssignee(assignee);
            }
        }

        Task savedTask = taskRepository.save(task);

        if (request.status() != null && previousStatus != savedTask.getStatus()) {
            activityLogService.logTaskActivity(
                    actor,
                    savedTask,
                    "TASK_STATUS_CHANGED",
                    "Changed task " + savedTask.getTitle()
                            + " status from " + previousStatus
                            + " to " + savedTask.getStatus()
            );
        } else {
            activityLogService.logTaskActivity(
                    actor,
                    savedTask,
                    "TASK_UPDATED",
                    "Updated task " + savedTask.getTitle()
            );
        }

        return toResponse(savedTask);
    }

    /**
     * Deletes a task from an accessible project.
     *
     * Activity logs are detached before deletion so the audit trail remains readable
     * through snapshot fields without blocking the database delete operation.
     *
     * After detaching logs, the persistence context is cleared by ActivityLogService,
     * so the task is loaded again before being deleted.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param taskId task identifier
     * @param canAccessAllProjects true for managers/admins, false for regular users
     */
    @Transactional
    public void delete(
            String requesterEmail,
            Long projectId,
            Long taskId,
            boolean canAccessAllProjects
    ) {
        getAccessibleProjectOrThrow(requesterEmail, projectId, canAccessAllProjects);

        User actor = getUserByEmail(requesterEmail);
        Task task = findTaskInProject(taskId, projectId);
        Long taskIdToDelete = task.getId();

        activityLogService.logTaskActivity(
                actor,
                task,
                "TASK_DELETED",
                "Deleted task " + task.getTitle()
        );

        activityLogService.detachTaskLogs(taskIdToDelete);

        Task taskToDelete = findTaskInProject(taskIdToDelete, projectId);
        taskRepository.delete(taskToDelete);
    }

    /**
     * Loads a project according to the caller's permissions.
     *
     * Managers and admins can access any existing project.
     * Regular users can access only owned projects.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return accessible project
     */
    private Project getAccessibleProjectOrThrow(
            String requesterEmail,
            Long projectId,
            boolean canAccessAllProjects
    ) {
        if (canAccessAllProjects) {
            return projectRepository.findById(projectId)
                    .orElseThrow(() -> new NotFoundException("Project not found."));
        }

        return projectRepository.findByIdAndOwnerEmailIgnoreCase(projectId, requesterEmail)
                .orElseThrow(() -> new ForbiddenException("You do not have access to this project."));
    }

    /**
     * Loads a task only if it belongs to the selected project.
     *
     * @param taskId task identifier
     * @param projectId project identifier
     * @return task belonging to the project
     */
    private Task findTaskInProject(Long taskId, Long projectId) {
        return taskRepository.findByIdAndProjectId(taskId, projectId)
                .orElseThrow(() -> new NotFoundException("Task not found."));
    }

    /**
     * Loads an assignee user by ID.
     *
     * @param assigneeId user identifier
     * @return assignee user
     */
    private User findAssignee(Long assigneeId) {
        return userRepository.findById(assigneeId)
                .orElseThrow(() -> new NotFoundException("Assignee not found."));
    }

    /**
     * Loads a user by email.
     *
     * Used to identify the actor responsible for activity log entries.
     *
     * @param email user email
     * @return user with the selected email
     */
    private User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("User not found."));
    }

    /**
     * Maps a Task entity to a TaskResponse DTO.
     *
     * @param task task entity
     * @return task response DTO
     */
    private TaskResponse toResponse(Task task) {
        Long assigneeId = task.getAssignee() != null ? task.getAssignee().getId() : null;

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getProject().getId(),
                task.getDueDate(),
                assigneeId,
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}