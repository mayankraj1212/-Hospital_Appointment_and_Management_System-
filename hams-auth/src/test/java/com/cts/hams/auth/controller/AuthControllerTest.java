package com.cts.hams.auth.controller;

import com.cts.hams.auth.dto.AuthResponse;
import com.cts.hams.auth.dto.LoginRequest;
import com.cts.hams.auth.dto.RegisterRequest;
import com.cts.hams.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void register_returnsOkResponse() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("u@hams.com");
        req.setPassword("password123");
        req.setRole("PATIENT");

        AuthResponse mockResp = new AuthResponse("token", 1, "PATIENT", "u@hams.com", "Registration successful");
        when(authService.register(any(RegisterRequest.class))).thenReturn(mockResp);

        ResponseEntity<AuthResponse> response = authController.register(req);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().getToken()).isEqualTo("token");
    }

    @Test
    void login_returnsOkResponse() {
        LoginRequest req = new LoginRequest();
        req.setEmail("u@hams.com");
        req.setPassword("password123");

        AuthResponse mockResp = new AuthResponse("token", 1, "PATIENT", "u@hams.com", "Login successful");
        when(authService.login(any(LoginRequest.class))).thenReturn(mockResp);

        ResponseEntity<AuthResponse> response = authController.login(req);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().getMessage()).isEqualTo("Login successful");
    }

    @Test
    void me_returnsIdentityFromAttributes() {
        ResponseEntity<AuthResponse> response = authController.me(5, "DOCTOR", "doc@hams.com");

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().getUserId()).isEqualTo(5);
        assertThat(response.getBody().getRole()).isEqualTo("DOCTOR");
        assertThat(response.getBody().getEmail()).isEqualTo("doc@hams.com");
    }

    @Test
    void adminOnly_returnsGrantedMessage() {
        ResponseEntity<String> response = authController.adminOnly();
        assertThat(response.getBody()).isEqualTo("Admin access granted");
    }
}
