package com.cts.hams.auth.service;

import com.cts.hams.auth.dto.AuthResponse;
import com.cts.hams.auth.dto.LoginRequest;
import com.cts.hams.auth.dto.RegisterRequest;
import com.cts.hams.auth.model.User;
import com.cts.hams.auth.repository.UserRepository;
import com.cts.hams.auth.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepo,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepo        = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil         = jwtUtil;
    }

    public AuthResponse register(RegisterRequest req) {

        // → UserRepository: SELECT 1 FROM Users WHERE Email = ?
        if (userRepo.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }

        User user = new User();
        user.setEmail(req.getEmail());
        user.setRole(req.getRole());
        user.setPhoneNumber(req.getPhoneNumber());
        user.setIsActive(true);
        // → PasswordEncoder: bcrypt-hashes the plain-text password
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));

        // → UserRepository: INSERT INTO Users (Email, PasswordHash, Role, ...) VALUES (...)
        User saved = userRepo.save(user);

        // → JwtUtil: generates signed JWT token with userId, email, role
        String token = jwtUtil.generateToken(
                saved.getUserId(), saved.getEmail(), saved.getRole());

        return new AuthResponse(
                token, saved.getUserId(), saved.getRole(),
                saved.getEmail(), "Registration successful");
    }

    public AuthResponse findByEmail(String email) {
        // → UserRepository: SELECT * FROM Users WHERE Email = ?
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found for email: " + email));
        // Return identity only — no new token generated
        return new AuthResponse(null, user.getUserId(), user.getRole(), user.getEmail(), "User found");
    }

    public AuthResponse login(LoginRequest req) {

        // → UserRepository: SELECT * FROM Users WHERE Email = ?
        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (user.getDeletedAt() != null) {
            throw new RuntimeException("Account no longer exists");
        }

        if (!user.getIsActive()) {
            throw new RuntimeException("Account is deactivated. Contact admin.");
        }

        // → PasswordEncoder: verifies plain-text password against stored bcrypt hash
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid email or password");
        }

        // → JwtUtil: generates signed JWT token with userId, email, role
        String token = jwtUtil.generateToken(
                user.getUserId(), user.getEmail(), user.getRole());

        return new AuthResponse(
                token, user.getUserId(), user.getRole(),
                user.getEmail(), "Login successful");
    }
}