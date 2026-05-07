package com.taskforge.activity.repository;

import com.taskforge.activity.entity.ActivityLog;
import com.taskforge.activity.entity.ProjectActivityLog;
import com.taskforge.activity.entity.TaskActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository used to access activity log records from the database.
 *
 * Since ActivityLog uses JPA inheritance, subclass-specific fields
 * are queried through explicit JPQL queries.
 */
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    /**
     * Finds all activity logs linked to a specific task snapshot.
     *
     * Snapshot id is used so logs remain readable even after the task entity is deleted.
     *
     * @param taskId task identifier snapshot
     * @return task activity logs ordered from newest to oldest
     */
    @Query("""
            SELECT log
            FROM TaskActivityLog log
            WHERE log.taskIdSnapshot = :taskId
            ORDER BY log.createdAt DESC
            """)
    List<TaskActivityLog> findByTaskSnapshotIdOrderByCreatedAtDesc(@Param("taskId") Long taskId);

    /**
     * Finds all activity logs linked to a specific project snapshot.
     *
     * Snapshot id is used so logs remain readable even after the project entity is deleted.
     *
     * @param projectId project identifier snapshot
     * @return project activity logs ordered from newest to oldest
     */
    @Query("""
            SELECT log
            FROM ProjectActivityLog log
            WHERE log.projectIdSnapshot = :projectId
            ORDER BY log.createdAt DESC
            """)
    List<ProjectActivityLog> findByProjectSnapshotIdOrderByCreatedAtDesc(@Param("projectId") Long projectId);

    /**
     * Finds the latest activity logs in the system.
     *
     * @return activity logs ordered from newest to oldest
     */
    List<ActivityLog> findTop50ByOrderByCreatedAtDesc();

    /**
     * Detaches task logs from the live task entity before deleting the task.
     *
     * Snapshot fields are preserved, so the audit trail remains readable.
     *
     * @param taskId task identifier
     */
    @Modifying
    @Query("""
            UPDATE TaskActivityLog log
            SET log.task = null
            WHERE log.task.id = :taskId
            """)
    void detachTaskLogs(@Param("taskId") Long taskId);

    /**
     * Detaches project logs from the live project entity before deleting the project.
     *
     * Snapshot fields are preserved, so the audit trail remains readable.
     *
     * @param projectId project identifier
     */
    @Modifying
    @Query("""
            UPDATE ProjectActivityLog log
            SET log.project = null
            WHERE log.project.id = :projectId
            """)
    void detachProjectLogs(@Param("projectId") Long projectId);
}