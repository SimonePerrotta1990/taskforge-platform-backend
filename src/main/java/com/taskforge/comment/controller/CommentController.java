package com.taskforge.comment.controller;

import com.taskforge.comment.dto.CommentResponse;
import com.taskforge.comment.dto.CreateCommentRequest;
import com.taskforge.comment.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing comments inside project tasks.
 *
 * The URL structure mirrors the domain hierarchy:
 * Project -> Task -> Comment.
 */
@RestController
@RequestMapping("/api/projects/{projectId}/tasks/{taskId}/comments")
public class CommentController {

    private final CommentService commentService;

    /**
     * Creates the controller with the required comment service.
     *
     * @param commentService service used to manage task comments
     */
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * Returns all comments belonging to a task inside an accessible project.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param authentication current authenticated user
     * @return comments ordered by creation date
     */
    @GetMapping
    public List<CommentResponse> getTaskComments(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            Authentication authentication
    ) {
        return commentService.listByProjectTask(projectId, taskId, authentication);
    }

    /**
     * Creates a new comment for a task inside an accessible project.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param request validated comment creation payload
     * @param authentication current authenticated user
     * @return created comment response
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse createComment(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody CreateCommentRequest request,
            Authentication authentication
    ) {
        return commentService.create(projectId, taskId, request, authentication);
    }

    /**
     * Deletes a comment from a task inside an accessible project.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param commentId comment identifier
     * @param authentication current authenticated user
     */
    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @PathVariable Long commentId,
            Authentication authentication
    ) {
        commentService.delete(projectId, taskId, commentId, authentication);
    }
}