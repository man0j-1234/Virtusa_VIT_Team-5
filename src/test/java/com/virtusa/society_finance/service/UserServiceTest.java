package com.virtusa.society_finance.service;

import com.virtusa.society_finance.dto.LoginRequest;
import com.virtusa.society_finance.dto.SignUpRequest;
import com.virtusa.society_finance.dto.UserResponse;
import com.virtusa.society_finance.entity.User;
import com.virtusa.society_finance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private SignUpRequest signUpRequest;
    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {
        signUpRequest = new SignUpRequest();
        signUpRequest.setUsername("testuser");
        signUpRequest.setPassword("password123");
        signUpRequest.setConfirmPassword("password123");

        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        user = new User();
        user.setId("1");
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setActive(true);
    }

    @Test
    void testSignUp_Success() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        UserResponse response = userService.signUp(signUpRequest);

        // Assert
        assertNotNull(response);
        assertEquals("testuser", response.getUsername());
        assertTrue(response.isActive());
    }

    @Test
    void testSignUp_PasswordsDoNotMatch() {
        // Arrange
        signUpRequest.setConfirmPassword("differentPassword");

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.signUp(signUpRequest));
        assertEquals("Passwords do not match", exception.getMessage());
    }

    @Test
    void testSignUp_UsernameAlreadyExists() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(true);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.signUp(signUpRequest));
        assertEquals("Username is already taken", exception.getMessage());
    }

    @Test
    void testLogin_Success() {
        // Arrange
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        // Act
        UserResponse response = userService.login(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals("testuser", response.getUsername());
        assertTrue(response.isActive());
    }

    @Test
    void testLogin_InvalidCredentials() {
        // Arrange
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.login(loginRequest));
        assertEquals("Invalid username or password", exception.getMessage());
    }
}