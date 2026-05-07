package com.taskforge.user.repository;

import com.taskforge.user.entity.User;
import com.taskforge.user.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Case-insensitive lookup, because emails should be treated as case-insensitive.
    Optional<User> findByEmailIgnoreCase(String email);

    // Used to prevent duplicate accounts regardless of email casing.
    boolean existsByEmailIgnoreCase(String email);

    // Counts how many users currently have a given role.
    long countByRoles_Name(RoleName name);
}