package com.taskforge.comment.service;

import com.taskforge.comment.dto.CommentResponse;
import com.taskforge.comment.dto.CreateCommentRequest;
import com.taskforge.comment.entity.Comment;
import com.taskforge.comment.repository.CommentRepository;
import com.taskforge.common.exception.ForbiddenException;
import com.taskforge.common.exception.NotFoundException;
import com.taskforge.project.service.ProjectAccessService;
import com.taskforge.task.entity.Task;
import com.taskforge.task.repository.TaskRepository;
import com.taskforge.user.entity.RoleName;
import com.taskforge.user.entity.User;
import com.taskforge.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for managing comments attached to project tasks.
 *
 * Comments are project-scoped resources, so every operation verifies
 * that the authenticated user can access the related project.
 */
@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectAccessService projectAccessService;

    public CommentService(
            CommentRepository commentRepository,
            TaskRepository taskRepository,
            UserRepository userRepository,
            ProjectAccessService projectAccessService
    ) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectAccessService = projectAccessService;
    }

    /**
     * Returns all comments for a task that belongs to an accessible project.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param authentication current authenticated user
     * @return comments ordered by creation date, newest first
     */
    @Transactional(readOnly = true)
    public List<CommentResponse> listByProjectTask(
            Long projectId,
            Long taskId,
            Authentication authentication
    ) {
        projectAccessService.getAccessibleProjectOrThrow(authentication, projectId);
        Task task = getTaskInsideProject(projectId, taskId);

        return commentRepository.findByTaskIdOrderByCreatedAtDesc(task.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Creates a comment for a task that belongs to an accessible project.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param req comment creation payload
     * @param authentication current authenticated user
     * @return created comment response
     */
    @Transactional
    public CommentResponse create(
            Long projectId,
            Long taskId,
            CreateCommentRequest req,
            Authentication authentication
    ) {
        projectAccessService.getAccessibleProjectOrThrow(authentication, projectId);
        Task task = getTaskInsideProject(projectId, taskId);

        User author = getCurrentUser(authentication);

        Comment comment = new Comment();
        comment.setTask(task);
        comment.setAuthor(author);
        comment.setContent(req.content().trim());

        Comment saved = commentRepository.save(comment);
        return toResponse(saved);
    }

    /**
     * Deletes a comment from a task inside an accessible project.
     *
     * A comment can be deleted by its author, a manager, or an admin.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param commentId comment identifier
     * @param authentication current authenticated user
     */
    @Transactional
    public void delete(
            Long projectId,
            Long taskId,
            Long commentId,
            Authentication authentication
    ) {
        projectAccessService.getAccessibleProjectOrThrow(authentication, projectId);
        Task task = getTaskInsideProject(projectId, taskId);

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found"));

        if (!comment.getTask().getId().equals(task.getId())) {
            throw new NotFoundException("Comment not found in this task");
        }

        User currentUser = getCurrentUser(authentication);

        if (!canDeleteComment(comment, currentUser)) {
            throw new ForbiddenException("You are not allowed to delete this comment");
        }

        commentRepository.delete(comment);
    }

    /**
     * Loads a task and verifies that it belongs to the selected project.
     *
     * @param projectId expected project identifier
     * @param taskId task identifier
     * @return task belonging to the project
     */
    private Task getTaskInsideProject(Long projectId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found"));

        if (!task.getProject().getId().equals(projectId)) {
            throw new NotFoundException("Task not found in this project");
        }

        return task;
    }

    /**
     * Loads the current authenticated user from the database.
     *
     * @param authentication Spring Security authentication object
     * @return authenticated user
     */
    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    /**
     * Checks whether the current user can delete the selected comment.
     *
     * @param comment comment to delete
     * @param currentUser authenticated user
     * @return true if the user is the author, a manager, or an admin
     */
    private boolean canDeleteComment(Comment comment, User currentUser) {
        boolean isAuthor = comment.getAuthor().getId().equals(currentUser.getId());

        boolean hasElevatedRole = currentUser.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName() == RoleName.ROLE_MANAGER ||
                                role.getName() == RoleName.ROLE_ADMIN
                );

        return isAuthor || hasElevatedRole;
    }

    /**
     * Maps a comment entity to the API response DTO.
     *
     * @param comment comment entity
     * @return comment response DTO
     */
    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getTask().getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getEmail(),
                comment.getContent(),
                comment.getCreatedAt()
        );
    }
}