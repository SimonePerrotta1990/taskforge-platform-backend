package com.taskforge.team.controller;

import com.taskforge.team.dto.CreateTeamRequest;
import com.taskforge.team.dto.TeamMemberResponse;
import com.taskforge.team.dto.TeamResponse;
import com.taskforge.team.dto.UpdateTeamRequest;
import com.taskforge.team.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Team resources.
 *
 * Teams group users and can be assigned to projects.
 */
@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;

    /**
     * Creates the controller with the required team service.
     *
     * @param teamService service used to manage teams
     */
    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    /**
     * Creates a new team.
     * Only managers and admins can create teams.
     *
     * @param request validated team creation payload
     * @return created team response
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public TeamResponse create(@RequestBody @Valid CreateTeamRequest request) {
        return teamService.create(request);
    }

    /**
     * Returns all teams.
     *
     * @return list of teams
     */
    @GetMapping
    public List<TeamResponse> list() {
        return teamService.list();
    }

    /**
     * Returns a single team by id.
     *
     * @param id team identifier
     * @return team response
     */
    @GetMapping("/{id}")
    public TeamResponse getById(@PathVariable Long id) {
        return teamService.getById(id);
    }

    /**
     * Updates an existing team.
     * Only managers and admins can update teams.
     *
     * @param id team identifier
     * @param request validated team update payload
     * @return updated team response
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public TeamResponse update(
            @PathVariable Long id,
            @RequestBody @Valid UpdateTeamRequest request
    ) {
        return teamService.update(id, request);
    }

    /**
     * Deletes a team by id.
     * Only managers and admins can delete teams.
     *
     * @param id team identifier
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        teamService.delete(id);
    }

    /**
     * Adds a user to a team.
     * Only managers and admins can manage team membership.
     *
     * @param teamId team identifier
     * @param userId user identifier
     * @return updated team response
     */
    @PostMapping("/{teamId}/members/{userId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public TeamResponse addMember(
            @PathVariable Long teamId,
            @PathVariable Long userId
    ) {
        return teamService.addMember(teamId, userId);
    }

    /**
     * Removes a user from a team.
     * Only managers and admins can manage team membership.
     *
     * @param teamId team identifier
     * @param userId user identifier
     * @return updated team response
     */
    @DeleteMapping("/{teamId}/members/{userId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public TeamResponse removeMember(
            @PathVariable Long teamId,
            @PathVariable Long userId
    ) {
        return teamService.removeMember(teamId, userId);
    }

    /**
     * Lists all members assigned to a team.
     *
     * @param teamId team identifier
     * @return list of team members
     */
    @GetMapping("/{teamId}/members")
    public List<TeamMemberResponse> listMembers(@PathVariable Long teamId) {
        return teamService.listMembers(teamId);
    }
}