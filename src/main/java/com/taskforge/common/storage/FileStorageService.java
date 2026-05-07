package com.taskforge.common.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

/**
 * Service responsible for storing and deleting uploaded files on the local filesystem.
 *
 * It is used for both profile images and task attachments.
 * The database stores only the public URL and metadata, not the file content itself.
 */
@Service
public class FileStorageService {

    /**
     * Allowed MIME types for user profile images.
     */
    private static final Set<String> ALLOWED_PROFILE_IMAGE_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    /**
     * Allowed MIME types for task attachments.
     *
     * Attachments support common document and image formats used in project management workflows.
     */
    private static final Set<String> ALLOWED_ATTACHMENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "application/pdf",
            "text/plain",
            "application/json",
            "application/zip",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    /**
     * Root upload directory configured through application.properties.
     *
     * Example:
     * app.upload-dir=uploads
     */
    private final Path rootDir;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    /**
     * Stores a profile image on disk and returns its public relative URL.
     *
     * @param file uploaded profile image
     * @return public URL used to access the stored image
     */
    public String storeProfileImage(MultipartFile file) {
        validateFile(file, "Profile image is required");

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_PROFILE_IMAGE_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Only JPG, PNG or WEBP images are allowed");
        }

        String filename = generateSafeFilename(file);
        Path target = rootDir.resolve("profile-images").resolve(filename).normalize();

        copyFile(file, target, "Failed to store profile image");

        return "/uploads/profile-images/" + filename;
    }

    /**
     * Stores a task attachment on disk and returns its public relative URL.
     *
     * @param file uploaded task attachment
     * @return public URL used to access the stored attachment
     */
    public String storeAttachment(MultipartFile file) {
        validateFile(file, "Attachment file is required");

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_ATTACHMENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Unsupported attachment file type");
        }

        String filename = generateSafeFilename(file);
        Path target = rootDir.resolve("attachments").resolve(filename).normalize();

        copyFile(file, target, "Failed to store attachment");

        return "/uploads/attachments/" + filename;
    }

    /**
     * Extracts the stored filename from a public upload URL.
     *
     * Example:
     * /uploads/attachments/file.pdf -> file.pdf
     *
     * @param url public upload URL
     * @return stored filename, or an empty string if the URL is invalid
     */
    public String extractStoredFileName(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }

        int slash = url.lastIndexOf('/');
        if (slash < 0) {
            return url;
        }

        return url.substring(slash + 1);
    }

    /**
     * Deletes an uploaded attachment file from the local filesystem using its public URL.
     *
     * The method targets only the attachments folder inside the configured upload directory.
     * Missing files are ignored, so the database delete operation can still succeed.
     *
     * @param url public upload URL of the stored attachment
     */
    public void deleteAttachmentByUrl(String url) {
        String storedFileName = extractStoredFileName(url);

        if (storedFileName.isBlank()) {
            return;
        }

        Path target = rootDir.resolve("attachments").resolve(storedFileName).normalize();

        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to delete attachment file", e);
        }
    }

    /**
     * Validates that the uploaded file exists and is not empty.
     *
     * @param file uploaded file
     * @param errorMessage message used when validation fails
     */
    private void validateFile(MultipartFile file, String errorMessage) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    /**
     * Generates a safe unique filename while preserving the original extension.
     *
     * This prevents filename collisions and avoids trusting user-provided filenames.
     *
     * @param file uploaded file
     * @return generated safe filename
     */
    private String generateSafeFilename(MultipartFile file) {
        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "file" : file.getOriginalFilename()
        );

        String ext = getExtension(originalName);

        return UUID.randomUUID() + (ext.isBlank() ? "" : "." + ext);
    }

    /**
     * Copies the uploaded file to the target path.
     *
     * Parent directories are created automatically if they do not exist.
     *
     * @param file uploaded file
     * @param target final filesystem path
     * @param errorMessage message used if storing fails
     */
    private void copyFile(MultipartFile file, Path target, String errorMessage) {
        try {
            Files.createDirectories(target.getParent());
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException(errorMessage, e);
        }
    }

    /**
     * Extracts the extension from a filename.
     *
     * @param name original filename
     * @return lowercase extension without dot, or an empty string if missing
     */
    private String getExtension(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0) {
            return "";
        }

        return name.substring(dot + 1).toLowerCase();
    }
}