package com.cts.hams.auth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain)
            throws ServletException, IOException {

        String header = req.getHeader("Authorization");

        // No Authorization header — pass through without setting context.
        // SecurityConfig will reject if the route requires authentication.
        // Public routes like /auth/register and /auth/login reach here
        // without a token and that is expected and correct.
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        // Header exists — extract token
        String token = header.substring(7);

        // Validate token signature and expiry
        // If invalid — stop immediately, return 401, do NOT continue chain
        // → JwtUtil: validates JWT signature and checks expiry
        if (!jwtUtil.validateToken(token)) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");
            res.getWriter().write("{\"error\": \"Invalid or expired token\"}");
            res.getWriter().flush();
            return;  // ← critical: stops the request dead here
        }

        // Token is valid — extract all claims
        // → JwtUtil: extracts userId claim from JWT payload
        Integer userId = jwtUtil.getUserId(token);
        // → JwtUtil: extracts role claim from JWT payload
        String role    = jwtUtil.getRole(token);
        // → JwtUtil: extracts email claim from JWT payload
        String email   = jwtUtil.getEmail(token);

        // Build Spring Security authentication object
        // "ROLE_" prefix is required — hasRole("DOCTOR") checks for "ROLE_DOCTOR"
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );

        // Register in Spring Security context for this request
        // This is what makes @PreAuthorize and hasRole() work
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Set as request attributes so controllers can read them
        // via @RequestAttribute without touching the token again
        req.setAttribute("userId", userId);
        req.setAttribute("role", role);
        req.setAttribute("email", email);

        // Continue to the controller
        chain.doFilter(req, res);
    }
}