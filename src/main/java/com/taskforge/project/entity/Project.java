package com.taskforge.project.entity;

import com.taskforge.task.entity.Task;
import com.taskforge.team.entity.Team;
import com.taskforge.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a project created by a user.
 *
 * A project groups tasks, can be linked to multiple teams,
 * and has a lifecycle status such as ACTIVE, COMPLETED, or ARCHIVED.
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Human-readable project name.
     */
    @Column(nullable = false, length = 120)
    private String name;

    /**
     * Optional project description with more details about its purpose.
     */
    @Column(length = 2000)
    private String description;

    /**
     * Current lifecycle status of the project.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProjectStatus status = ProjectStatus.ACTIVE;

    /**
     * Project owner, usually the user who created the project.
     */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    /**
     * Teams assigned to this project.
     *
     * A project can involve multiple teams, and each team can work on multiple projects.
     */
    @ManyToMany
    @JoinTable(
            name = "project_teams",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "team_id")
    )
    private Set<Team> teams = new HashSet<>();

    /**
     * Tasks that belong to this project.
     *
     * Cascade and orphan removal ensure that tasks are removed when the project is deleted.
     */
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks = new ArrayList<>();

    /**
     * Timestamp automatically assigned when the project is created.
     */
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Assigns creation timestamp before the entity is first persisted.
     */
    @PrePersist
    private void onCreate() {
        this.createdAt = Instant.now();

        if (this.status == null) {
            this.status = ProjectStatus.ACTIVE;
        }
    }

    // -------- relationship helpers --------

    /**
     * Adds a task to this project and keeps both sides of the relationship in sync.
     *
     * @param task task to add
     */
    public void addTask(Task task) {
        tasks.add(task);
        task.setProject(this);
    }

    /**
     * Removes a task from this project and clears its project reference.
     *
     * @param task task to remove
     */
    public void removeTask(Task task) {
        tasks.remove(task);
        task.setProject(null);
    }

    /**
     * Assigns a team to this project.
     *
     * @param team team to assign
     */
    public void addTeam(Team team) {
        teams.add(team);
    }

    /**
     * Removes a team from this project.
     *
     * @param team team to remove
     */
    public void removeTeam(Team team) {
        teams.remove(team);
    }

    // -------- getters / setters --------

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Updates the project name.
     *
     * @param name new project name
     */
    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Updates the project description.
     *
     * @param description new project description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    /**
     * Updates the project lifecycle status.
     *
     * @param status new project status
     */
    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public User getOwner() {
        return owner;
    }

    /**
     * Assigns the project owner.
     *
     * @param owner user who owns the project
     */
    public void setOwner(User owner) {
        this.owner = owner;
    }

    public Set<Team> getTeams() {
        return teams;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}