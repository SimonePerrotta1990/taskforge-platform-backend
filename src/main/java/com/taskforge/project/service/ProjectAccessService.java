package com.taskforge.project.service;

import com.taskforge.common.exception.ForbiddenException;
import com.taskforge.common.exception.NotFoundException;
import com.taskforge.project.entity.Project;
import com.taskforge.project.repository.ProjectRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Centralized access-control service for project-scoped resources.
 *
 * It ensures that users can access only the projects they are allowed to see:
 * regular users can access owned projects only, while managers and admins can access all projects.
 */
@Service
public class ProjectAccessService {

    private final ProjectRepository projectRepository;

    public ProjectAccessService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    /**
     * Loads a project after checking whether the authenticated user can access it.
     *
     * @param authentication current authenticated user
     * @param projectId project identifier
     * @return accessible project
     */
    @Transactional(readOnly = true)
    public Project getAccessibleProjectOrThrow(Authentication authentication, Long projectId) {
        if (canAccessAllProjects(authentication)) {
            return projectRepository.findById(projectId)
                    .orElseThrow(() -> new NotFoundException("Project not found."));
        }

        String requesterEmail = authentication.getName();

        return projectRepository.findByIdAndOwnerEmailIgnoreCase(projectId, requesterEmail)
                .orElseThrow(() -> new ForbiddenException("You do not have access to this project."));
    }

    /**
     * Checks whether the authenticated user has global project access.
     *
     * @param authentication current authenticated user
     * @return true for managers and admins
     */
    public boolean canAccessAllProjects(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_MANAGER") ||
                                authority.getAuthority().equals("ROLE_ADMIN")
                );
    }
}