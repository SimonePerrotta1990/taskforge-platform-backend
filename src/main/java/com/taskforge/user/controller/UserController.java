package com.taskforge.user.controller;

import com.taskforge.user.dto.ProfileImageResponse;
import com.taskforge.user.dto.UserMeResponse;
import com.taskforge.user.service.UserService;
import com.taskforge.user.dto.ChangePasswordRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Returns the currently authenticated user's profile.
     * This endpoint returns a DTO to avoid exposing sensitive entity fields.
     */
    @GetMapping("/me")
    public ResponseEntity<UserMeResponse> me(Authentication authentication) {
        String email = authentication.getName(); // subject/username from SecurityContext
        UserMeResponse response = userService.getMe(email);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates the authenticated user's profile image.
     * Accepts multipart/form-data with a "file" field.
     */
    @PatchMapping(value = "/me/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileImageResponse> updateProfileImage(
            Authentication authentication,
            @RequestPart("file") MultipartFile file
    ) {
        String email = authentication.getName();
        String url = userService.updateProfileImage(email, file);
        return ResponseEntity.ok(new ProfileImageResponse(url));
    }

    /**
     * Changes the authenticated user's password.
     * Requires the current password to prevent unauthorized password changes
     * from an already authenticated session.
     */
    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        String email = authentication.getName();

        userService.changePassword(
                email,
                request.currentPassword(),
                request.newPassword()
        );

        return ResponseEntity.noContent().build();
    }
}