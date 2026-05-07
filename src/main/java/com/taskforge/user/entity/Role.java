package com.taskforge.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a system role used for authorization.
 * Example: ROLE_USER, ROLE_MANAGER, ROLE_ADMIN.
 */
@Getter
@Setter
@Entity
@Table(name = "roles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_roles_name", columnNames = "name")
})
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Role name stored as string in database.
     * Example: ROLE_USER
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RoleName name;

    /**
     * Protected no-args constructor required by JPA.
     * Must not be public to prevent uncontrolled creation.
     */
    protected Role() {
        // Required by JPA
    }

    /**
     * Business constructor used when creating roles manually.
     */
    public Role(RoleName name) {
        this.name = name;
    }
}