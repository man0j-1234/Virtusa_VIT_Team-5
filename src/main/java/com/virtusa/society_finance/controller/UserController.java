package com.virtusa.society_finance.controller;

import com.virtusa.society_finance.dto.ApiResponse;
import com.virtusa.society_finance.dto.LoginRequest;
import com.virtusa.society_finance.dto.SignUpRequest;
import com.virtusa.society_finance.dto.UserResponse;
import com.virtusa.society_finance.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    /**
     * Sign up endpoint - Register a new user
     * 
     * @param signUpRequest Contains username, password, and confirmPassword
     * @param bindingResult Validation results
     * @return ResponseEntity with ApiResponse
     */
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse> signUp(
            @Valid @RequestBody SignUpRequest signUpRequest,
            BindingResult bindingResult) {

        log.info("Received signup request for username: {}", signUpRequest.getUsername());

        // Check for validation errors
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
            log.error("Validation errors in signup request: {}", errors);
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse(false, "Validation failed", errors));
        }

        try {
            UserResponse userResponse = userService.signUp(signUpRequest);
            log.info("User signed up successfully: {}", userResponse.getUsername());
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "User registered successfully", userResponse));
        } catch (RuntimeException e) {
            log.error("Error during signup: {}", e.getMessage());
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    /**
     * Login endpoint - Authenticate user
     * 
     * @param loginRequest  Contains username and password
     * @param bindingResult Validation results
     * @return ResponseEntity with ApiResponse
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(
            @Valid @RequestBody LoginRequest loginRequest,
            BindingResult bindingResult) {

        log.info("Received login request for username: {}", loginRequest.getUsername());

        // Check for validation errors
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
            log.error("Validation errors in login request: {}", errors);
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse(false, "Validation failed", errors));
        }

        try {
            UserResponse userResponse = userService.login(loginRequest);
            log.info("User logged in successfully: {}", userResponse.getUsername());
            return ResponseEntity
                    .ok()
                    .body(new ApiResponse(true, "Login successful", userResponse));
        } catch (RuntimeException e) {
            log.error("Error during login: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    /**
     * Health check endpoint
     * 
     * @return ResponseEntity with status message
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {
        return ResponseEntity
                .ok()
                .body(new ApiResponse(true, "Service is running"));
    }
}