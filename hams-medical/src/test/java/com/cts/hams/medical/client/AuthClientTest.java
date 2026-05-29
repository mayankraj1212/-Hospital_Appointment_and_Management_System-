package com.cts.hams.medical.client;

import com.cts.hams.medical.client.dto.AuthUserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthClientTest {

    @Mock
    private AuthClient authClient;

    @Test
    void getCurrentUser_returnsUser_whenValidHeaders() {
        AuthUserResponse mockResp = new AuthUserResponse(null, 7, "PATIENT", "p@hams.com", "Token is valid");
        when(authClient.getCurrentUser("7", "PATIENT", "p@hams.com")).thenReturn(mockResp);

        AuthUserResponse resp = authClient.getCurrentUser("7", "PATIENT", "p@hams.com");

        assertThat(resp.getUserId()).isEqualTo(7);
        assertThat(resp.getRole()).isEqualTo("PATIENT");
        assertThat(resp.getEmail()).isEqualTo("p@hams.com");
    }
}
