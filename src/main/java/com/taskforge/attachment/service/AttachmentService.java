package com.taskforge.attachment.service;

import com.taskforge.activity.service.ActivityLogService;
import com.taskforge.attachment.dto.AttachmentResponse;
import com.taskforge.attachment.entity.Attachment;
import com.taskforge.attachment.repository.AttachmentRepository;
import com.taskforge.common.exception.ForbiddenException;
import com.taskforge.common.exception.NotFoundException;
import com.taskforge.common.storage.FileStorageService;
import com.taskforge.project.service.ProjectAccessService;
import com.taskforge.task.entity.Task;
import com.taskforge.task.repository.TaskRepository;
import com.taskforge.user.entity.RoleName;
import com.taskforge.user.entity.User;
import com.taskforge.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Business logic for managing files attached to tasks.
 *
 * Attachments are stored on disk, while their metadata is persisted
 * in the database and linked to a task and an uploading user.
 *
 * Attachments are project-scoped resources, so every operation verifies
 * that the authenticated user can access the related project.
 */
@Service
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ActivityLogService activityLogService;
    private final ProjectAccessService projectAccessService;

    public AttachmentService(
            AttachmentRepository attachmentRepository,
            TaskRepository taskRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService,
            ActivityLogService activityLogService,
            ProjectAccessService projectAccessService
    ) {
        this.attachmentRepository = attachmentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.activityLogService = activityLogService;
        this.projectAccessService = projectAccessService;
    }

    /**
     * Returns all attachments linked to a task inside an accessible project.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param authentication current authenticated user
     * @return list of attachment metadata
     */
    @Transactional(readOnly = true)
    public List<AttachmentResponse> listByProjectTask(
            Long projectId,
            Long taskId,
            Authentication authentication
    ) {
        projectAccessService.getAccessibleProjectOrThrow(authentication, projectId);
        Task task = getTaskInsideProject(projectId, taskId);

        return attachmentRepository.findByTask_Id(task.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Uploads a new attachment for a task inside an accessible project.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param file uploaded file
     * @param authentication current authenticated user
     * @return uploaded attachment metadata
     */
    @Transactional
    public AttachmentResponse upload(
            Long projectId,
            Long taskId,
            MultipartFile file,
            Authentication authentication
    ) {
        projectAccessService.getAccessibleProjectOrThrow(authentication, projectId);
        Task task = getTaskInsideProject(projectId, taskId);
        User currentUser = getCurrentUser(authentication);

        String url = fileStorageService.storeAttachment(file);
        String storedFileName = fileStorageService.extractStoredFileName(url);

        Attachment attachment = new Attachment();
        attachment.setTask(task);
        attachment.setUploadedBy(currentUser);
        attachment.setOriginalFileName(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        attachment.setStoredFileName(storedFileName);
        attachment.setContentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        attachment.setSize(file.getSize());
        attachment.setUrl(url);

        Attachment saved = attachmentRepository.save(attachment);

        activityLogService.logTaskActivity(
                currentUser,
                task,
                "ATTACHMENT_UPLOADED",
                "Uploaded attachment " + saved.getOriginalFileName() + " to task " + task.getTitle()
        );

        return toResponse(saved);
    }

    /**
     * Deletes an attachment from a task inside an accessible project.
     *
     * The attachment can be deleted by its uploader, a manager, or an admin.
     *
     * @param projectId project identifier
     * @param taskId task identifier
     * @param attachmentId attachment identifier
     * @param authentication current authenticated user
     */
    @Transactional
    public void delete(
            Long projectId,
            Long taskId,
            Long attachmentId,
            Authentication authentication
    ) {
        projectAccessService.getAccessibleProjectOrThrow(authentication, projectId);
        Task task = getTaskInsideProject(projectId, taskId);

        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new NotFoundException("Attachment not found"));

        if (!attachment.getTask().getId().equals(task.getId())) {
            throw new NotFoundException("Attachment not found in this task");
        }

        User currentUser = getCurrentUser(authentication);

        if (!canDeleteAttachment(attachment, currentUser)) {
            throw new ForbiddenException("You are not allowed to delete this attachment");
        }

        String originalFileName = attachment.getOriginalFileName();

        fileStorageService.deleteAttachmentByUrl(attachment.getUrl());
        attachmentRepository.delete(attachment);

        activityLogService.logTaskActivity(
                currentUser,
                task,
                "ATTACHMENT_DELETED",
                "Deleted attachment " + originalFileName + " from task " + task.getTitle()
        );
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
     * Checks whether the current user can delete the selected attachment.
     *
     * @param attachment attachment to delete
     * @param currentUser authenticated user
     * @return true if the user is the uploader, a manager, or an admin
     */
    private boolean canDeleteAttachment(Attachment attachment, User currentUser) {
        boolean isUploader = attachment.getUploadedBy().getId().equals(currentUser.getId());

        boolean hasElevatedRole = currentUser.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName() == RoleName.ROLE_MANAGER ||
                                role.getName() == RoleName.ROLE_ADMIN
                );

        return isUploader || hasElevatedRole;
    }

    /**
     * Maps an attachment entity to the API response DTO.
     *
     * @param attachment attachment entity
     * @return attachment response DTO
     */
    private AttachmentResponse toResponse(Attachment attachment) {
        return new AttachmentResponse(
                attachment.getId(),
                attachment.getOriginalFileName(),
                attachment.getContentType(),
                attachment.getSize(),
                attachment.getUrl(),
                attachment.getTask().getId(),
                attachment.getUploadedBy().getId(),
                attachment.getUploadedBy().getEmail(),
                attachment.getUploadedAt()
        );
    }
}