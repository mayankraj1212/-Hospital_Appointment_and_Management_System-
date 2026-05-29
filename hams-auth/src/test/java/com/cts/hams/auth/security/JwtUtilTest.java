package com.cts.hams.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "aGFtc1NlY3JldEtleUZvckpXVEF1dGhlbnRpY2F0aW9uSGFtczIwMjQ=");
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", 3600000L);
    }

    @Test
    void generateToken_shouldProduceValidToken() {
        String token = jwtUtil.generateToken(42, "doc@hams.com", "DOCTOR");

        assertThat(token).isNotBlank();
        assertThat(jwtUtil.validateToken(token)).isTrue();
    }

    @Test
    void getUserId_shouldReturnCorrectId() {
        String token = jwtUtil.generateToken(42, "doc@hams.com", "DOCTOR");
        assertThat(jwtUtil.getUserId(token)).isEqualTo(42);
    }

    @Test
    void getRole_shouldReturnCorrectRole() {
        String token = jwtUtil.generateToken(42, "doc@hams.com", "DOCTOR");
        assertThat(jwtUtil.getRole(token)).isEqualTo("DOCTOR");
    }

    @Test
    void getEmail_shouldReturnCorrectEmail() {
        String token = jwtUtil.generateToken(42, "doc@hams.com", "DOCTOR");
        assertThat(jwtUtil.getEmail(token)).isEqualTo("doc@hams.com");
    }

    @Test
    void validateToken_shouldRejectInvalidToken() {
        assertThat(jwtUtil.validateToken("not.a.valid.jwt")).isFalse();
    }

    @Test
    void validateToken_shouldRejectEmptyToken() {
        assertThat(jwtUtil.validateToken("")).isFalse();
    }
}
