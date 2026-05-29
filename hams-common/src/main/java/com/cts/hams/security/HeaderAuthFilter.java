package com.cts.hams.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class HeaderAuthFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(HeaderAuthFilter.class);

    private static final String USER_ID_HEADER = "X-Auth-User-Id";
    private static final String ROLE_HEADER    = "X-Auth-Role";
    private static final String GATEWAY_HEADER = "X-Internal-Gateway";
    private static final String GATEWAY_VALUE  = "hams-gateway";

    /**
     * ✅ Skip filter entirely for Swagger endpoints
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI();

        boolean isSwagger =
                path.startsWith("/swagger-ui")
                        || path.startsWith("/v3/api-docs")
                        || path.startsWith("/api-docs")
                        || path.equals("/swagger-ui.html")
                        || path.startsWith("/actuator");


        if (isSwagger) {
            log.debug("Skipping HeaderAuthFilter for Swagger path: {}", path);
        }

        return isSwagger;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        log.debug("HeaderAuthFilter invoked for {} {}", method, path);

        // 🔒 Enforce internal gateway access
        String gatewayHeader = request.getHeader(GATEWAY_HEADER);
        if (!GATEWAY_VALUE.equals(gatewayHeader)) {
            log.warn(
                    "Blocked request without valid gateway header. path={}, receivedGatewayHeader={}",
                    path, gatewayHeader
            );
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Direct access forbidden"
            );
            return;
        }

        String userId = request.getHeader(USER_ID_HEADER);
        String role   = request.getHeader(ROLE_HEADER);

        SecurityContextHolder.clearContext();

        if (userId != null && role != null && !role.isBlank()) {
            log.debug("Authenticated request: userId={}, role={}", userId, role);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        } else {
            log.debug("No authentication headers found for path={}", path);
        }

        filterChain.doFilter(request, response);
    }
}