package com.taskforge.config;

import com.taskforge.user.entity.Role;
import com.taskforge.user.entity.RoleName;
import com.taskforge.user.entity.User;
import com.taskforge.user.repository.RoleRepository;
import com.taskforge.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Creates the first ADMIN user on startup if none exists.
 * Credentials are read from environment variables / application properties.
 * This is intentionally NOT exposed through an API endpoint.
 */
@Component
public class AdminSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin.enabled:false}")
    private boolean enabled;

    @Value("${app.seed.admin.email:}")
    private String adminEmail;

    @Value("${app.seed.admin.password:}")
    private String adminPassword;

    @Value("${app.seed.admin.first-name:Admin}")
    private String adminFirstName;

    @Value("${app.seed.admin.last-name:User}")
    private String adminLastName;

    public AdminSeeder(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }

        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            // Misconfiguration: seeding enabled but credentials missing
            return;
        }

        // If an admin already exists, do nothing (idempotent).
        long adminCount = userRepository.countByRoles_Name(RoleName.ROLE_ADMIN);
        if (adminCount > 0) {
            return;
        }

        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN not found. Did you run RoleSeeder?"));

        User admin = new User();
        admin.setFirstName(adminFirstName);
        admin.setLastName(adminLastName);
        admin.setEmail(adminEmail.trim().toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRoles(Set.of(adminRole));

        userRepository.save(admin);
    }
}