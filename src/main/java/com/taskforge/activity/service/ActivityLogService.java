package com.taskforge.activity.service;

import com.taskforge.activity.dto.ActivityLogResponse;
import com.taskforge.activity.entity.ActivityLog;
import com.taskforge.activity.entity.ProjectActivityLog;
import com.taskforge.activity.entity.TaskActivityLog;
import com.taskforge.activity.repository.ActivityLogRepository;
import com.taskforge.project.entity.Project;
import com.taskforge.task.entity.Task;
import com.taskforge.user.entity.User;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for creating and reading activity logs.
 *
 * Activity logs provide an audit trail for important project and task events.
 * Snapshot fields keep logs readable even if the original task or project is deleted.
 */
@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final EntityManager entityManager;

    public ActivityLogService(
            ActivityLogRepository activityLogRepository,
            EntityManager entityManager
    ) {
        this.activityLogRepository = activityLogRepository;
        this.entityManager = entityManager;
    }

    /**
     * Creates a log entry linked to a task.
     *
     * @param actor user who performed the action
     * @param task affected task
     * @param action action code
     * @param message human-readable event message
     */
    @Transactional
    public void logTaskActivity(User actor, Task task, String action, String message) {
        TaskActivityLog log = new TaskActivityLog();
        log.setActor(actor);
        log.setTask(task);
        log.setAction(action);
        log.setMessage(message);

        activityLogRepository.save(log);
    }

    /**
     * Creates a log entry linked to a project.
     *
     * @param actor user who performed the action
     * @param project affected project
     * @param action action code
     * @param message human-readable event message
     */
    @Transactional
    public void logProjectActivity(User actor, Project project, String action, String message) {
        ProjectActivityLog log = new ProjectActivityLog();
        log.setActor(actor);
        log.setProject(project);
        log.setAction(action);
        log.setMessage(message);

        activityLogRepository.save(log);
    }

    /**
     * Returns the latest activity logs in the system.
     *
     * @return latest activity logs
     */
    @Transactional(readOnly = true)
    public List<ActivityLogResponse> listLatest() {
        return activityLogRepository.findTop50ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns activity logs linked to a task snapshot.
     *
     * Snapshot id is used so logs remain readable even after task deletion.
     *
     * @param taskId task identifier
     * @return task activity logs
     */
    @Transactional(readOnly = true)
    public List<ActivityLogResponse> listByTask(Long taskId) {
        return activityLogRepository.findByTaskSnapshotIdOrderByCreatedAtDesc(taskId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns activity logs linked to a project snapshot.
     *
     * Snapshot id is used so logs remain readable even after project deletion.
     *
     * @param projectId project identifier
     * @return project activity logs
     */
    @Transactional(readOnly = true)
    public List<ActivityLogResponse> listByProject(Long projectId) {
        return activityLogRepository.findByProjectSnapshotIdOrderByCreatedAtDesc(projectId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Detaches task logs from the live task entity before deleting the task.
     *
     * Snapshot fields are preserved, so the audit trail remains readable.
     * The persistence context is cleared to avoid Hibernate keeping stale
     * in-memory references to the deleted task.
     *
     * @param taskId task identifier
     */
    @Transactional
    public void detachTaskLogs(Long taskId) {
        activityLogRepository.detachTaskLogs(taskId);
        entityManager.flush();
        entityManager.clear();
    }

    /**
     * Detaches project logs from the live project entity before deleting the project.
     *
     * Snapshot fields are preserved, so the audit trail remains readable.
     * The persistence context is cleared to avoid Hibernate keeping stale
     * in-memory references to the deleted project.
     *
     * @param projectId project identifier
     */
    @Transactional
    public void detachProjectLogs(Long projectId) {
        activityLogRepository.detachProjectLogs(projectId);
        entityManager.flush();
        entityManager.clear();
    }

    /**
     * Maps an activity log entity to the API response DTO.
     *
     * @param log activity log entity
     * @return activity log response
     */
    private ActivityLogResponse toResponse(ActivityLog log) {
        Long taskId = null;
        String taskTitle = null;
        Long projectId = null;
        String projectName = null;
        String type = "UNKNOWN";

        if (log instanceof TaskActivityLog taskLog) {
            taskId = taskLog.getTaskIdSnapshot();
            taskTitle = taskLog.getTaskTitleSnapshot();
            type = "TASK";
        }

        if (log instanceof ProjectActivityLog projectLog) {
            projectId = projectLog.getProjectIdSnapshot();
            projectName = projectLog.getProjectNameSnapshot();
            type = "PROJECT";
        }

        return new ActivityLogResponse(
                log.getId(),
                type,
                log.getAction(),
                log.getMessage(),
                log.getActor().getId(),
                log.getActor().getEmail(),
                taskId,
                taskTitle,
                projectId,
                projectName,
                log.getCreatedAt()
        );
    }
}