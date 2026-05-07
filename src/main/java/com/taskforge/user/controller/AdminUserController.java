package com.taskforge.user.controller;

import com.taskforge.user.dto.AdminUpdateUserRoleRequest;
import com.taskforge.user.dto.AdminUserResponse;
import com.taskforge.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for admin-only user management operations.
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Lists all registered users.
     * Only administrators can access this endpoint.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsersForAdmin());
    }

    /**
     * Updates a user's role.
     * Only administrators can assign or change roles.
     */
    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateRole(
            Authentication authentication,
            @PathVariable Long userId,
            @Valid @RequestBody AdminUpdateUserRoleRequest request
    ) {
        userService.updateUserRole(authentication.getName(), userId, request.getRole());
        return ResponseEntity.noContent().build();
    }
}