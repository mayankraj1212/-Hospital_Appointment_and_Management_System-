package com.cts.hams.auth.service;

import com.cts.hams.auth.dto.AuthResponse;
import com.cts.hams.auth.dto.LoginRequest;
import com.cts.hams.auth.dto.RegisterRequest;
import com.cts.hams.auth.model.User;
import com.cts.hams.auth.repository.UserRepository;
import com.cts.hams.auth.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User savedUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@hams.com");
        registerRequest.setPassword("password123");
        registerRequest.setRole("PATIENT");
        registerRequest.setPhoneNumber("9999999999");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@hams.com");
        loginRequest.setPassword("password123");

        savedUser = new User();
        savedUser.setUserId(1);
        savedUser.setEmail("test@hams.com");
        savedUser.setRole("PATIENT");
        savedUser.setPasswordHash("hashedPassword");
        savedUser.setIsActive(true);
    }

    @Test
    void register_shouldReturnToken_whenEmailIsUnique() {
        when(userRepo.existsByEmail("test@hams.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepo.save(any(User.class))).thenReturn(savedUser);
        when(jwtUtil.generateToken(anyInt(), anyString(), anyString())).thenReturn("jwt-token");

        AuthResponse response = authService.register(registerRequest);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getEmail()).isEqualTo("test@hams.com");
        assertThat(response.getRole()).isEqualTo("PATIENT");
        assertThat(response.getMessage()).isEqualTo("Registration successful");
    }

    @Test
    void register_shouldThrow_whenEmailAlreadyExists() {
        when(userRepo.existsByEmail("test@hams.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void login_shouldReturnToken_whenCredentialsValid() {
        when(userRepo.findByEmail("test@hams.com")).thenReturn(Optional.of(savedUser));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(jwtUtil.generateToken(anyInt(), anyString(), anyString())).thenReturn("jwt-token");

        AuthResponse response = authService.login(loginRequest);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getMessage()).isEqualTo("Login successful");
    }

    @Test
    void login_shouldThrow_whenEmailNotFound() {
        when(userRepo.findByEmail("test@hams.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    void login_shouldThrow_whenPasswordMismatch() {
        when(userRepo.findByEmail("test@hams.com")).thenReturn(Optional.of(savedUser));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    void login_shouldThrow_whenAccountDeactivated() {
        savedUser.setIsActive(false);
        when(userRepo.findByEmail("test@hams.com")).thenReturn(Optional.of(savedUser));

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("deactivated");
    }
}
