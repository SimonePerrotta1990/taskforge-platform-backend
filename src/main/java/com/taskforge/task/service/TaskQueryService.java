package com.taskforge.task.service;

import com.taskforge.common.exception.ForbiddenException;
import com.taskforge.project.repository.ProjectRepository;
import com.taskforge.task.dto.TaskResponse;
import com.taskforge.task.entity.Task;
import com.taskforge.task.entity.TaskPriority;
import com.taskforge.task.entity.TaskStatus;
import com.taskforge.task.repository.TaskRepository;
import com.taskforge.task.repository.TaskSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class TaskQueryService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskQueryService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    /**
     * Advanced search for tasks within a project.
     * Regular users can search only inside owned projects.
     * Managers and admins can search inside any project.
     */
    @Transactional(readOnly = true)
    public Page<TaskResponse> search(
            String requesterEmail,
            Long projectId,
            TaskStatus status,
            TaskPriority priority,
            Long assigneeId,
            Instant dueFrom,
            Instant dueTo,
            String q,
            Pageable pageable,
            boolean canAccessAllProjects
    ) {
        enforceProjectAccess(requesterEmail, projectId, canAccessAllProjects);

        Specification<Task> spec = Specification.where(TaskSpecifications.projectIdEquals(projectId));

        if (status != null) {
            spec = spec.and(TaskSpecifications.statusEquals(status));
        }

        if (priority != null) {
            spec = spec.and(TaskSpecifications.priorityEquals(priority));
        }

        if (assigneeId != null) {
            spec = spec.and(TaskSpecifications.assigneeIdEquals(assigneeId));
        }

        if (dueFrom != null) {
            spec = spec.and(TaskSpecifications.dueDateAfterOrEqual(dueFrom));
        }

        if (dueTo != null) {
            spec = spec.and(TaskSpecifications.dueDateBeforeOrEqual(dueTo));
        }

        if (q != null && !q.trim().isBlank()) {
            spec = spec.and(TaskSpecifications.keywordContains(q.trim()));
        }

        return taskRepository.findAll(spec, pageable)
                .map(this::toResponse);
    }

    /**
     * Ensures the requester can access the selected project.
     * Managers and admins can access all projects.
     * Regular users must own the project.
     */
    private void enforceProjectAccess(String requesterEmail, Long projectId, boolean canAccessAllProjects) {
        if (canAccessAllProjects) {
            boolean projectExists = projectRepository.existsById(projectId);

            if (!projectExists) {
                throw new ForbiddenException("You do not have access to this project.");
            }

            return;
        }

        boolean ownsProject = projectRepository.existsByIdAndOwnerEmailIgnoreCase(projectId, requesterEmail);

        if (!ownsProject) {
            throw new ForbiddenException("You do not have access to this project.");
        }
    }

    /**
     * Maps the Task entity into the public API response DTO.
     */
    private TaskResponse toResponse(Task task) {
        Long assigneeId = (task.getAssignee() != null) ? task.getAssignee().getId() : null;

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