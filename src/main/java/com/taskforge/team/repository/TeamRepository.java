package com.taskforge.team.repository;

import com.taskforge.team.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for accessing and managing Team entities.
 */
public interface TeamRepository extends JpaRepository<Team, Long> {

    /**
     * Checks whether a team already exists with the given name.
     *
     * @param name team name
     * @return true if the team name already exists
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Finds a team by name ignoring case.
     *
     * @param name team name
     * @return optional team
     */
    Optional<Team> findByNameIgnoreCase(String name);

    /**
     * Returns all teams ordered by creation date, newest first.
     *
     * @return ordered list of teams
     */
    List<Team> findAllByOrderByCreatedAtDesc();
}