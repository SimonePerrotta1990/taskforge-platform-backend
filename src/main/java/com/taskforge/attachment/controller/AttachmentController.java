package com.taskforge.attachment.controller;

import com.taskforge.attachment.dto.AttachmentResponse;
import com.taskforge.attachment.service.AttachmentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST controller for task attachments.
 *
 * Attachments are files uploaded by users and linked to a specific task.
 */
@RestController
@RequestMapping("/api/projects/{projectId}/tasks/{taskId}/attachments")
public class AttachmentController {

    private final AttachmentService attachmentService;

    /**
     * Creates the controller with the required attachment service.
     *
     * @param attachmentService service used to manage task attachments
     */
    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    /**
     * Returns all attachments linked to a task inside an accessible project.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param authentication current authenticated user
     * @return list of task attachments
     */
    @GetMapping
    public List<AttachmentResponse> listByProjectTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            Authentication authentication
    ) {
        return attachmentService.listByProjectTask(projectId, taskId, authentication);
    }

    /**
     * Uploads a new attachment to a task inside an accessible project.
     *
     * The request must use multipart/form-data with a file field named "file".
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param file uploaded file
     * @param authentication current authenticated user
     * @return uploaded attachment metadata
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttachmentResponse upload(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) {
        return attachmentService.upload(projectId, taskId, file, authentication);
    }

    /**
     * Deletes an attachment from a task inside an accessible project.
     *
     * Only the uploader, managers, and admins can delete an attachment.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param attachmentId attachment identifier
     * @param authentication current authenticated user
     */
    @DeleteMapping("/{attachmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @PathVariable Long attachmentId,
            Authentication authentication
    ) {
        attachmentService.delete(projectId, taskId, attachmentId, authentication);
    }
}