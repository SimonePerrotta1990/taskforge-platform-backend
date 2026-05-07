package com.taskforge.config;

import com.taskforge.user.entity.Role;
import com.taskforge.user.entity.RoleName;
import com.taskforge.user.repository.RoleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds system roles on application startup.
 * Safe to run multiple times (idempotent).
 */
@Component
public class RoleSeeder implements ApplicationRunner {

    private final RoleRepository roleRepository;

    public RoleSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seed(RoleName.ROLE_USER);
        seed(RoleName.ROLE_MANAGER);
        seed(RoleName.ROLE_ADMIN);
    }

    private void seed(RoleName roleName) {
        if (!roleRepository.existsByName(roleName)) {
            roleRepository.save(new Role(roleName));
        }
    }
}