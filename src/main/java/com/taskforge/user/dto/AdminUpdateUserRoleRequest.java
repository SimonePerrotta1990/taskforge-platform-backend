package com.taskforge.user.dto;

import com.taskforge.user.entity.RoleName;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload used by admins to change a user's role.
 */
public class AdminUpdateUserRoleRequest {

    @NotNull(message = "role is required")
    private RoleName role;

    public RoleName getRole() {
        return role;
    }

    public void setRole(RoleName role) {
        this.role = role;
    }
}