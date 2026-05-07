package com.taskforge.activity.entity;

import com.taskforge.project.entity.Project;
import jakarta.persistence.*;

/**
 * Activity log linked to a specific project.
 *
 * The project relationship is optional because the project may be deleted later.
 * Snapshot fields preserve audit information even after deletion.
 */
@Entity
@DiscriminatorValue("PROJECT")
public class ProjectActivityLog extends ActivityLog {

    /**
     * Project affected by the logged action.
     *
     * Nullable on purpose: when a project is deleted, logs can be detached
     * while still preserving project information through snapshot fields.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    /**
     * Snapshot of the project id at the time the log was created.
     */
    @Column(name = "project_id_snapshot")
    private Long projectIdSnapshot;

    /**
     * Snapshot of the project name at the time the log was created.
     */
    @Column(name = "project_name_snapshot", length = 160)
    private String projectNameSnapshot;

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;

        if (project != null) {
            this.projectIdSnapshot = project.getId();
            this.projectNameSnapshot = project.getName();
        }
    }

    public Long getProjectIdSnapshot() {
        return projectIdSnapshot;
    }

    public void setProjectIdSnapshot(Long projectIdSnapshot) {
        this.projectIdSnapshot = projectIdSnapshot;
    }

    public String getProjectNameSnapshot() {
        return projectNameSnapshot;
    }

    public void setProjectNameSnapshot(String projectNameSnapshot) {
        this.projectNameSnapshot = projectNameSnapshot;
    }
}