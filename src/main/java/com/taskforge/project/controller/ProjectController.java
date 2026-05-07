package com.taskforge.project.controller;

import com.taskforge.project.dto.CreateProjectRequest;
import com.taskforge.project.dto.ProjectListItemResponse;
import com.taskforge.project.dto.ProjectResponse;
import com.taskforge.project.dto.ProjectTeamResponse;
import com.taskforge.project.dto.UpdateProjectRequest;
import com.taskforge.project.dto.UpdateProjectStatusRequest;
import com.taskforge.project.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Project resources.
 * All endpoints are protected by JWT, so Authentication is always available.
 */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * Creates a new project.
     * Only managers and admins can create projects.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ProjectResponse create(
            Authentication authentication,
            @RequestBody @Valid CreateProjectRequest request
    ) {
        String requesterEmail = authentication.getName();
        return projectService.create(requesterEmail, request);
    }

    /**
     * Returns projects according to the caller's permissions.
     * Regular users see only their own projects.
     * Managers and admins can see all projects.
     */
    @GetMapping
    public List<ProjectListItemResponse> list(Authentication authentication) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return projectService.listProjects(requesterEmail, canAccessAllProjects);
    }

    /**
     * Returns a single project according to the caller's permissions.
     * Regular users can access only owned projects.
     * Managers and admins can access any project.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getById(
            Authentication authentication,
            @PathVariable Long id
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        ProjectResponse response = projectService.getById(
                requesterEmail,
                id,
                canAccessAllProjects
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing project according to the caller's permissions.
     * Regular users can update only their own projects.
     * Managers and admins can update any project.
     *
     * Note: this endpoint is intentionally left available to regular users
     * for projects they own. The service layer enforces ownership rules.
     */
    @PutMapping("/{id}")
    public ProjectResponse update(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody @Valid UpdateProjectRequest request
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return projectService.update(requesterEmail, id, request, canAccessAllProjects);
    }

    /**
     * Updates only the lifecycle status of an existing project.
     * Regular users can update only their own projects.
     * Managers and admins can update any project.
     */
    @PatchMapping("/{id}/status")
    public ProjectResponse updateStatus(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody @Valid UpdateProjectStatusRequest request
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return projectService.updateStatus(requesterEmail, id, request, canAccessAllProjects);
    }

    /**
     * Deletes an existing project.
     * Regular users can delete only their own projects.
     * Managers and admins can delete any project.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        projectService.delete(requesterEmail, id, canAccessAllProjects);
    }

    /**
     * Assigns a team to a project.
     * Only managers and admins can assign teams to projects.
     */
    @PostMapping("/{projectId}/teams/{teamId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ProjectResponse assignTeam(
            Authentication authentication,
            @PathVariable Long projectId,
            @PathVariable Long teamId
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return projectService.assignTeam(
                requesterEmail,
                projectId,
                teamId,
                canAccessAllProjects
        );
    }

    /**
     * Removes a team from a project.
     * Only managers and admins can remove teams from projects.
     */
    @DeleteMapping("/{projectId}/teams/{teamId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ProjectResponse removeTeam(
            Authentication authentication,
            @PathVariable Long projectId,
            @PathVariable Long teamId
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return projectService.removeTeam(
                requesterEmail,
                projectId,
                teamId,
                canAccessAllProjects
        );
    }

    /**
     * Lists teams assigned to a project.
     * Regular users can view teams only for owned projects.
     * Managers and admins can view teams for any project.
     */
    @GetMapping("/{projectId}/teams")
    public List<ProjectTeamResponse> listProjectTeams(
            Authentication authentication,
            @PathVariable Long projectId
    ) {
        String requesterEmail = authentication.getName();
        boolean canAccessAllProjects = canAccessAllProjects(authentication);

        return projectService.listProjectTeams(
                requesterEmail,
                projectId,
                canAccessAllProjects
        );
    }

    /**
     * Checks whether the authenticated user can access all projects.
     */
    private boolean canAccessAllProjects(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_MANAGER")
                                || authority.getAuthority().equals("ROLE_ADMIN")
                );
    }
}