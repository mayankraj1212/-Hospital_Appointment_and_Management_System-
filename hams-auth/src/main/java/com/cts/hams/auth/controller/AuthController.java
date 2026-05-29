package com.cts.hams.auth.controller;

import com.cts.hams.auth.dto.AuthResponse;
import com.cts.hams.auth.dto.LoginRequest;
import com.cts.hams.auth.dto.RegisterRequest;
import com.cts.hams.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ── PUBLIC ENDPOINTS — no token needed ───────────────────────────

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest req) {
        // → AuthService: validates email uniqueness, saves user, returns JWT
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest req) {
        // → AuthService: validates credentials and returns JWT
        return ResponseEntity.ok(authService.login(req));
    }

    // ── PROTECTED ENDPOINTS — valid token required ────────────────────

    // @RequestAttribute is SECURE — it reads values set by JwtFilter only.
    // If the filter did not run (no token / invalid token), these attributes
    // won't exist and Spring throws MissingServletRequestParameterException.
    // This means a request can NEVER reach here without a valid JWT.
    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(
            @RequestAttribute("userId") Integer userId,
            @RequestAttribute("role")   String role,
            @RequestAttribute("email")  String email) {

        // Return the identity extracted from the JWT — no DB call needed
        AuthResponse response = new AuthResponse(
                null, userId, role, email, "Token is valid");
        return ResponseEntity.ok(response);
    }

    // ── ADMIN ONLY — enforced at two levels ──────────────────────────
    // Level 1: SecurityConfig checks hasRole("ADMIN") at URL level
    // Level 2: @PreAuthorize checks again at method level
    // Both must pass — double protection
    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> adminOnly() {
        return ResponseEntity.ok("Admin access granted");
    }

    /**
     * Look up an existing auth account by email — used by admin when a previous
     * doctor registration created the auth account but failed to create the profile.
     * Returns the userId so the admin flow can retry profile creation only.
     */
    @GetMapping("/admin/find-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthResponse> findUserByEmail(@RequestParam String email) {
        // → AuthService: looks up auth account by email and returns userId + role
        return ResponseEntity.ok(authService.findByEmail(email));
    }
}