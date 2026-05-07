package com.taskforge.user.service;

import com.taskforge.common.exception.EmailAlreadyInUseException;
import com.taskforge.common.exception.ForbiddenException;
import com.taskforge.common.exception.NotFoundException;
import com.taskforge.common.storage.FileStorageService;
import com.taskforge.common.util.EmailNormalizer;
import com.taskforge.user.dto.AdminUserResponse;
import com.taskforge.user.dto.UserMeResponse;
import com.taskforge.user.entity.Role;
import com.taskforge.user.entity.RoleName;
import com.taskforge.user.entity.User;
import com.taskforge.user.repository.RoleRepository;
import com.taskforge.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service layer responsible for user-related business logic.
 * This class does NOT handle HTTP concerns or token issuance.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    /**
     * Constructor injection (best practice).
     * Keeps dependencies explicit and makes testing easier.
     */
    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            FileStorageService fileStorageService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
    }

    /**
     * Returns profile information for the authenticated user.
     *
     * @param email the email extracted from JWT subject
     * @return UserMeResponse DTO (never expose entities directly)
     */
    @Transactional(readOnly = true)
    public UserMeResponse getMe(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return mapToMeResponse(user);
    }

    /**
     * Returns all users for admin management screens and Postman testing.
     *
     * @return safe list of users without password hashes
     */
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsersForAdmin() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToAdminUserResponse)
                .toList();
    }

    /**
     * Creates a new user with the default ROLE_USER.
     * Email is normalized through EmailNormalizer to keep registration,
     * login, and JWT subject handling consistent across the application.
     */
    @Transactional
    public User createUser(String firstName, String lastName, String rawEmail, String passwordHash) {
        String email = EmailNormalizer.normalize(rawEmail);

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyInUseException("Email is already in use");
        }

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new NotFoundException("Default role ROLE_USER not found"));

        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setRoles(Set.of(userRole));

        return userRepository.save(user);
    }

    /**
     * Updates the authenticated user's profile image and stores a public URL path.
     */
    @Transactional
    public String updateProfileImage(String email, MultipartFile file) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        String publicPath = fileStorageService.storeProfileImage(file);
        user.setProfileImageUrl(publicPath);

        userRepository.save(user);
        return publicPath;
    }

    /**
     * Changes the authenticated user's password.
     */
    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Admin-only business operation: updates a user's single role.
     * Guardrails:
     * - an admin cannot remove ROLE_ADMIN from themselves
     * - cannot remove ROLE_ADMIN from the last admin in the system
     *
     * IMPORTANT: Do not replace roles with Set.of(...) on a managed entity,
     * because Hibernate may need to mutate the collection.
     */
    @Transactional
    public void updateUserRole(String adminEmail, Long userId, RoleName newRoleName) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        User admin = userRepository.findByEmailIgnoreCase(adminEmail)
                .orElseThrow(() -> new NotFoundException("Admin user not found"));

        Role newRole = roleRepository.findByName(newRoleName)
                .orElseThrow(() -> new NotFoundException("Role not found: " + newRoleName));

        boolean targetIsAdminNow = target.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);

        boolean removingAdminRole = targetIsAdminNow && newRoleName != RoleName.ROLE_ADMIN;

        // Guardrail #1: admin cannot remove ROLE_ADMIN from themselves.
        if (admin.getId().equals(target.getId()) && removingAdminRole) {
            throw new ForbiddenException("You cannot remove ROLE_ADMIN from yourself");
        }

        // Guardrail #2: cannot remove ROLE_ADMIN from the last admin in the system.
        if (removingAdminRole) {
            long adminCount = userRepository.countByRoles_Name(RoleName.ROLE_ADMIN);

            if (adminCount <= 1) {
                throw new ForbiddenException("Cannot remove ROLE_ADMIN from the last admin user");
            }
        }

        // Single-role model: update the managed collection instead of replacing it.
        target.getRoles().clear();
        target.getRoles().add(newRole);

        userRepository.save(target);
    }

    /**
     * Maps User entity to UserMeResponse DTO.
     * Keeps separation between persistence layer and API layer.
     */
    private UserMeResponse mapToMeResponse(User user) {
        Set<String> roleNames = user.getRoles()
                .stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new UserMeResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getProfileImageUrl(),
                roleNames
        );
    }

    /**
     * Maps User entity to AdminUserResponse DTO.
     * Used by admin-only endpoints and never exposes password hashes.
     */
    private AdminUserResponse mapToAdminUserResponse(User user) {
        Set<String> roleNames = user.getRoles()
                .stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new AdminUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getProfileImageUrl(),
                roleNames
        );
    }
}