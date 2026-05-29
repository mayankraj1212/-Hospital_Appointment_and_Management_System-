package com.cts.hams.medical.client;

import com.cts.hams.medical.client.dto.AuthUserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "hams-auth", path = "/auth")
public interface AuthClient {

    @GetMapping("/me")
    AuthUserResponse getCurrentUser(
            @RequestHeader("X-Auth-User-Id") String userId,
            @RequestHeader("X-Auth-Role") String role,
            @RequestHeader("X-Auth-Email") String email);
}
