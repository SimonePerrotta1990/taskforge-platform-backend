package com.taskforge.activity.entity;

import com.taskforge.task.entity.Task;
import jakarta.persistence.*;

/**
 * Activity log linked to a specific task.
 *
 * The task relationship is optional because the task may be deleted later.
 * Snapshot fields preserve audit information even after deletion.
 */
@Entity
@DiscriminatorValue("TASK")
public class TaskActivityLog extends ActivityLog {

    /**
     * Task affected by the logged action.
     *
     * Nullable on purpose: when a task is deleted, logs can be detached
     * while still preserving task information through snapshot fields.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private Task task;

    /**
     * Snapshot of the task id at the time the log was created.
     */
    @Column(name = "task_id_snapshot")
    private Long taskIdSnapshot;

    /**
     * Snapshot of the task title at the time the log was created.
     */
    @Column(name = "task_title_snapshot", length = 160)
    private String taskTitleSnapshot;

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;

        if (task != null) {
            this.taskIdSnapshot = task.getId();
            this.taskTitleSnapshot = task.getTitle();
        }
    }

    public Long getTaskIdSnapshot() {
        return taskIdSnapshot;
    }

    public void setTaskIdSnapshot(Long taskIdSnapshot) {
        this.taskIdSnapshot = taskIdSnapshot;
    }

    public String getTaskTitleSnapshot() {
        return taskTitleSnapshot;
    }

    public void setTaskTitleSnapshot(String taskTitleSnapshot) {
        this.taskTitleSnapshot = taskTitleSnapshot;
    }
}