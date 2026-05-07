package com.taskforge.security.auth.service;

import com.taskforge.common.util.EmailNormalizer;
import com.taskforge.security.auth.dto.AuthResponse;
import com.taskforge.security.auth.dto.LoginRequest;
import com.taskforge.security.auth.dto.RegisterRequest;
import com.taskforge.security.jwt.JwtService;
import com.taskforge.user.entity.User;
import com.taskforge.user.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserService userService,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Registers a new user and returns a JWT token.
     * The token subject is the normalized email for consistency.
     */
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String passwordHash = passwordEncoder.encode(req.password());

        // UserService will normalize the email internally when creating the user
        User created = userService.createUser(
                req.firstName(),
                req.lastName(),
                req.email(),
                passwordHash
        );

        // Ensure the JWT subject is normalized
        String token = jwtService.generateToken(EmailNormalizer.normalize(created.getEmail()));
        return new AuthResponse(token);
    }

    /**
     * Authenticates the user and returns a JWT token.
     * We normalize the email to match how it is stored and loaded.
     */
    public AuthResponse login(LoginRequest req) {
        String normalizedEmail = EmailNormalizer.normalize(req.email());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, req.password())
        );

        String token = jwtService.generateToken(normalizedEmail);
        return new AuthResponse(token);
    }
}