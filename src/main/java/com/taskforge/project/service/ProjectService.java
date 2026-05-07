package com.taskforge.project.service;

import com.taskforge.activity.service.ActivityLogService;
import com.taskforge.common.exception.NotFoundException;
import com.taskforge.project.dto.CreateProjectRequest;
import com.taskforge.project.dto.ProjectListItemResponse;
import com.taskforge.project.dto.ProjectResponse;
import com.taskforge.project.dto.ProjectTeamResponse;
import com.taskforge.project.dto.UpdateProjectRequest;
import com.taskforge.project.dto.UpdateProjectStatusRequest;
import com.taskforge.project.entity.Project;
import com.taskforge.project.entity.ProjectStatus;
import com.taskforge.project.repository.ProjectRepository;
import com.taskforge.team.entity.Team;
import com.taskforge.team.repository.TeamRepository;
import com.taskforge.user.entity.User;
import com.taskforge.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for Project operations.
 *
 * Projects are owned by users and can be connected to teams.
 * This service also writes business activity logs for important project events.
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final ActivityLogService activityLogService;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            TeamRepository teamRepository,
            ActivityLogService activityLogService
    ) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.activityLogService = activityLogService;
    }

    /**
     * Creates a new project owned by the authenticated user.
     *
     * Every authenticated user can create projects in their own workspace.
     *
     * @param ownerEmail authenticated owner's email
     * @param request validated project creation payload
     * @return created project response
     */
    @Transactional
    public ProjectResponse create(String ownerEmail, CreateProjectRequest request) {
        User owner = findUserByEmail(ownerEmail);

        Project project = new Project();
        project.setName(request.name().trim());
        project.setDescription(request.description());
        project.setOwner(owner);

        Project savedProject = projectRepository.save(project);

        activityLogService.logProjectActivity(
                owner,
                savedProject,
                "PROJECT_CREATED",
                "Created project " + savedProject.getName()
        );

        return toResponse(savedProject);
    }

    /**
     * Lists projects according to the caller's permissions.
     *
     * Regular users can see only owned projects.
     * Managers and admins can see all projects.
     *
     * @param requesterEmail authenticated user's email
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return list of accessible projects
     */
    @Transactional(readOnly = true)
    public List<ProjectListItemResponse> listProjects(String requesterEmail, boolean canAccessAllProjects) {
        List<Project> projects = canAccessAllProjects
                ? projectRepository.findAllByOrderByCreatedAtDesc()
                : projectRepository.findByOwnerEmailIgnoreCaseOrderByCreatedAtDesc(requesterEmail);

        return projects.stream()
                .map(this::toListItemResponse)
                .toList();
    }

    /**
     * Returns a single project according to the caller's permissions.
     *
     * Regular users can access only owned projects.
     * Managers and admins can access any project.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return selected project response
     */
    @Transactional(readOnly = true)
    public ProjectResponse getById(String requesterEmail, Long projectId, boolean canAccessAllProjects) {
        Project project = canAccessAllProjects
                ? findProject(projectId)
                : findOwnedProject(requesterEmail, projectId);

        return toResponse(project);
    }

    /**
     * Updates a project according to the caller's permissions.
     *
     * Regular users can update only owned projects.
     * Managers and admins can update any project.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param request validated project update payload
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return updated project response
     */
    @Transactional
    public ProjectResponse update(
            String requesterEmail,
            Long projectId,
            UpdateProjectRequest request,
            boolean canAccessAllProjects
    ) {
        Project project = canAccessAllProjects
                ? findProject(projectId)
                : findOwnedProject(requesterEmail, projectId);

        User actor = findUserByEmail(requesterEmail);

        project.setName(request.getName().trim());
        project.setDescription(request.getDescription().trim());

        activityLogService.logProjectActivity(
                actor,
                project,
                "PROJECT_UPDATED",
                "Updated project " + project.getName()
        );

        return toResponse(project);
    }

    /**
     * Updates only the lifecycle status of a project.
     *
     * Regular users can update only owned projects.
     * Managers and admins can update any project.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param request validated project status update payload
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return updated project response
     */
    @Transactional
    public ProjectResponse updateStatus(
            String requesterEmail,
            Long projectId,
            UpdateProjectStatusRequest request,
            boolean canAccessAllProjects
    ) {
        Project project = canAccessAllProjects
                ? findProject(projectId)
                : findOwnedProject(requesterEmail, projectId);

        User actor = findUserByEmail(requesterEmail);
        ProjectStatus previousStatus = project.getStatus();

        project.setStatus(request.status());

        activityLogService.logProjectActivity(
                actor,
                project,
                "PROJECT_STATUS_CHANGED",
                "Changed project " + project.getName()
                        + " status from " + previousStatus
                        + " to " + project.getStatus()
        );

        return toResponse(project);
    }

    /**
     * Assigns a team to a project.
     *
     * Regular users can assign teams only to owned projects.
     * Managers and admins can assign teams to any project.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param teamId team identifier
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return updated project response
     */
    @Transactional
    public ProjectResponse assignTeam(
            String requesterEmail,
            Long projectId,
            Long teamId,
            boolean canAccessAllProjects
    ) {
        Project project = canAccessAllProjects
                ? findProject(projectId)
                : findOwnedProject(requesterEmail, projectId);

        User actor = findUserByEmail(requesterEmail);
        Team team = findTeam(teamId);

        project.addTeam(team);

        activityLogService.logProjectActivity(
                actor,
                project,
                "TEAM_ASSIGNED_TO_PROJECT",
                "Assigned team " + team.getName() + " to project " + project.getName()
        );

        return toResponse(project);
    }

    /**
     * Removes a team from a project.
     *
     * Regular users can remove teams from owned projects.
     * Managers and admins can remove teams from any project.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param teamId team identifier
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return updated project response
     */
    @Transactional
    public ProjectResponse removeTeam(
            String requesterEmail,
            Long projectId,
            Long teamId,
            boolean canAccessAllProjects
    ) {
        Project project = canAccessAllProjects
                ? findProject(projectId)
                : findOwnedProject(requesterEmail, projectId);

        User actor = findUserByEmail(requesterEmail);
        Team team = findTeam(teamId);

        project.removeTeam(team);

        activityLogService.logProjectActivity(
                actor,
                project,
                "TEAM_REMOVED_FROM_PROJECT",
                "Removed team " + team.getName() + " from project " + project.getName()
        );

        return toResponse(project);
    }

    /**
     * Lists all teams assigned to a project.
     *
     * Regular users can view teams only for owned projects.
     * Managers and admins can view teams for any project.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param canAccessAllProjects true for managers/admins, false for regular users
     * @return teams assigned to the project
     */
    @Transactional(readOnly = true)
    public List<ProjectTeamResponse> listProjectTeams(
            String requesterEmail,
            Long projectId,
            boolean canAccessAllProjects
    ) {
        Project project = canAccessAllProjects
                ? findProject(projectId)
                : findOwnedProject(requesterEmail, projectId);

        return project.getTeams()
                .stream()
                .map(this::toProjectTeamResponse)
                .toList();
    }

    /**
     * Deletes a project according to the caller's permissions.
     *
     * Activity logs are detached before deletion so the audit trail remains readable
     * through snapshot fields without blocking the database delete operation.
     *
     * Regular users can delete only owned projects.
     * Managers and admins can delete any project for now.
     *
     * @param requesterEmail authenticated user's email
     * @param projectId project identifier
     * @param canAccessAllProjects true for managers/admins, false for regular users
     */
    @Transactional
    public void delete(String requesterEmail, Long projectId, boolean canAccessAllProjects) {
        Project project = canAccessAllProjects
                ? findProject(projectId)
                : findOwnedProject(requesterEmail, projectId);

        User actor = findUserByEmail(requesterEmail);
        String projectName = project.getName();

        activityLogService.logProjectActivity(
                actor,
                project,
                "PROJECT_DELETED",
                "Deleted project " + projectName
        );

        activityLogService.detachProjectLogs(project.getId());
        projectRepository.delete(project);
    }

    /**
     * Loads a project by ID without ownership filtering.
     *
     * This method must be used only after role permissions have been checked.
     *
     * @param projectId project identifier
     * @return selected project
     */
    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));
    }

    /**
     * Loads a project owned by the authenticated user.
     *
     * Returns 404 when the project does not exist or belongs to another user.
     *
     * @param ownerEmail authenticated owner's email
     * @param projectId project identifier
     * @return owned project
     */
    private Project findOwnedProject(String ownerEmail, Long projectId) {
        return projectRepository.findByIdAndOwnerEmailIgnoreCase(projectId, ownerEmail)
                .orElseThrow(() -> new NotFoundException("Project not found"));
    }

    /**
     * Loads a team by ID or throws a standardized 404 error.
     *
     * @param teamId team identifier
     * @return selected team
     */
    private Team findTeam(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));
    }

    /**
     * Loads a user by email.
     *
     * Used to identify the actor responsible for activity log entries.
     *
     * @param email user email
     * @return user with the selected email
     */
    private User findUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    /**
     * Maps a project entity to the API response DTO.
     *
     * @param project project entity
     * @return project response DTO
     */
    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getCreatedAt()
        );
    }

    /**
     * Converts a Project entity into a lightweight list item DTO.
     *
     * @param project project entity
     * @return project list item response DTO
     */
    private ProjectListItemResponse toListItemResponse(Project project) {
        return new ProjectListItemResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getCreatedAt()
        );
    }

    /**
     * Maps a Team entity to a project-specific response DTO.
     *
     * @param team team entity
     * @return project team response DTO
     */
    private ProjectTeamResponse toProjectTeamResponse(Team team) {
        return new ProjectTeamResponse(
                team.getId(),
                team.getName(),
                team.getDescription(),
                team.getMembers().size(),
                team.getCreatedAt()
        );
    }
}