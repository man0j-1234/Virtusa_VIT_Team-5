package com.virtusa.society_finance.service;

import com.virtusa.society_finance.dto.LoginRequest;
import com.virtusa.society_finance.dto.SignUpRequest;
import com.virtusa.society_finance.dto.UserResponse;
import com.virtusa.society_finance.entity.User;
import com.virtusa.society_finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register a new user
     * 
     * @param signUpRequest contains username, password, and confirmPassword
     * @return UserResponse with user details
     * @throws RuntimeException if username already exists or passwords don't match
     */
    public UserResponse signUp(SignUpRequest signUpRequest) {
        log.info("Attempting to sign up user: {}", signUpRequest.getUsername());

        // Check if passwords match
        if (!signUpRequest.getPassword().equals(signUpRequest.getConfirmPassword())) {
            log.error("Passwords do not match for user: {}", signUpRequest.getUsername());
            throw new RuntimeException("Passwords do not match");
        }

        // Check if username already exists
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            log.error("Username already exists: {}", signUpRequest.getUsername());
            throw new RuntimeException("Username is already taken");
        }

        // Create new user
        User user = new User();
        user.setUsername(signUpRequest.getUsername());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setActive(true);

        // Save user to database
        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getUsername());

        // Return user response
        return convertToUserResponse(savedUser);
    }

    /**
     * Authenticate user login
     * 
     * @param loginRequest contains username and password
     * @return UserResponse with user details
     * @throws RuntimeException if credentials are invalid
     */
    public UserResponse login(LoginRequest loginRequest) {
        log.info("Attempting to login user: {}", loginRequest.getUsername());

        // Find user by username
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> {
                    log.error("User not found: {}", loginRequest.getUsername());
                    return new RuntimeException("Invalid username or password");
                });

        // Check if user is active
        if (!user.isActive()) {
            log.error("User account is inactive: {}", loginRequest.getUsername());
            throw new RuntimeException("User account is inactive");
        }

        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            log.error("Invalid password for user: {}", loginRequest.getUsername());
            throw new RuntimeException("Invalid username or password");
        }

        log.info("User logged in successfully: {}", user.getUsername());

        // Return user response
        return convertToUserResponse(user);
    }

    /**
     * Convert User entity to UserResponse DTO
     * 
     * @param user User entity
     * @return UserResponse DTO
     */
    private UserResponse convertToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setCreatedAt(user.getCreatedAt());
        response.setActive(user.isActive());
        return response;
    }
}