package com.cts.hams.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Gateway-level Spring Security configuration.
 *
 * spring-cloud-starter-gateway transitively brings in spring-security-web/config.
 * Without a custom SecurityWebFilterChain, Spring Boot's reactive security
 * auto-configuration creates a default chain that requires HTTP Basic auth for
 * EVERY request — including requests that hit local @RestController beans (like
 * HealthController) which are NOT handled by the Gateway routing mechanism and
 * therefore never pass through the JwtAuthenticationFilter (GlobalFilter).
 *
 * This bean explicitly disables that default security and permits all paths.
 * Actual JWT-based authentication is enforced by JwtAuthenticationFilter for
 * all routed (non-public) requests.
 */
@Configuration
@EnableWebFluxSecurity
public class GatewaySecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                // CSRF is not needed for a stateless REST/API gateway
                .csrf(csrf -> csrf.disable())
                // Disable HTTP Basic and form-login — the gateway uses JWT via GlobalFilter
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(formLogin -> formLogin.disable())
                // Permit everything — JWT auth is handled by JwtAuthenticationFilter
                .authorizeExchange(exchanges -> exchanges.anyExchange().permitAll())
                .build();
    }
}
