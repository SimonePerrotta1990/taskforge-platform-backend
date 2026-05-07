package com.taskforge.team.entity;

import com.taskforge.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a team of users.
 * A team can be associated with projects and tasks.
 */
@Entity
@Table(name = "teams")
public class Team {

    /**
     * Primary key of the team.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Name of the team.
     */
    @Column(nullable = false, length = 120, unique = true)
    private String name;

    /**
     * Optional description of the team.
     */
    @Column(length = 1000)
    private String description;

    /**
     * Users that belong to this team.
     * Many-to-Many relationship.
     */
    @ManyToMany
    @JoinTable(
            name = "team_members",
            joinColumns = @JoinColumn(name = "team_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> members = new HashSet<>();

    /**
     * Timestamp of team creation.
     */
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    private void onCreate() {
        this.createdAt = Instant.now();
    }

    // -------- relationship helpers --------

    public void addMember(User user) {
        members.add(user);
    }

    public void removeMember(User user) {
        members.remove(user);
    }

    // -------- getters / setters --------

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<User> getMembers() {
        return members;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}