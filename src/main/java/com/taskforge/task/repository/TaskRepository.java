package com.taskforge.task.repository;

import com.taskforge.task.entity.Task;
import com.taskforge.task.entity.TaskPriority;
import com.taskforge.task.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

    /**
     * Projection used to return task counters grouped by status.
     */
    interface TaskStatusCount {
        TaskStatus getStatus();
        Long getTotal();
    }

    /**
     * Projection used to return task counters grouped by priority.
     */
    interface TaskPriorityCount {
        TaskPriority getPriority();
        Long getTotal();
    }

    /**
     * Returns all tasks for a given project.
     */
    List<Task> findByProjectId(Long projectId);

    /**
     * Loads a task only if it belongs to the given project.
     * This prevents accessing tasks across projects.
     */
    Optional<Task> findByIdAndProjectId(Long taskId, Long projectId);

    /**
     * Deletes a task only if it belongs to the given project.
     * Returns the number of deleted rows (0 or 1).
     */
    long deleteByIdAndProjectId(Long taskId, Long projectId);

    /**
     * Counts the total number of tasks belonging to a project.
     */
    long countByProjectId(Long projectId);

    /**
     * Counts the completed tasks belonging to a project.
     */
    long countByProjectIdAndStatus(Long projectId, TaskStatus status);

    /**
     * Counts all tasks of a project grouped by their current status.
     */
    @Query("""
            SELECT t.status AS status, COUNT(t.id) AS total
            FROM Task t
            WHERE t.project.id = :projectId
            GROUP BY t.status
            """)
    List<TaskStatusCount> countTasksByStatusForProject(@Param("projectId") Long projectId);

    /**
     * Counts all tasks of a project grouped by their priority.
     */
    @Query("""
            SELECT t.priority AS priority, COUNT(t.id) AS total
            FROM Task t
            WHERE t.project.id = :projectId
            GROUP BY t.priority
            """)
    List<TaskPriorityCount> countTasksByPriorityForProject(@Param("projectId") Long projectId);
}