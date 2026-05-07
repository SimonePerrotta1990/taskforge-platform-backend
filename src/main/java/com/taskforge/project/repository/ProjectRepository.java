package com.taskforge.project.repository;

import com.taskforge.project.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Data access layer for Project entities.
 */
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Lists all projects ordered by creation date.
     * Used by managers and admins.
     */
    List<Project> findAllByOrderByCreatedAtDesc();

    /**
     * Lists projects owned by a user, ordered by creation date.
     */
    List<Project> findByOwnerEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    /**
     * Loads a project only if it belongs to the given owner.
     */
    Optional<Project> findByIdAndOwnerEmailIgnoreCase(Long id, String ownerEmail);

    /**
     * Checks whether a project exists and is owned by the given user.
     */
    boolean existsByIdAndOwnerEmailIgnoreCase(Long id, String email);
}