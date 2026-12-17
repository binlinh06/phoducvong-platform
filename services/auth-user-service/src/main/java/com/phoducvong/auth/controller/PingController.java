package com.phoducvong.auth.controller;

import com.phoducvong.common.response.ApiResponse;
import com.phoducvong.common.security.SecurityHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class PingController {

    @Value("${spring.application.name}")
    private String serviceName;

    @GetMapping("/ping")
    public ApiResponse<Map<String, Object>> ping(
            @RequestHeader(value = SecurityHeaders.X_USER_ID, required = false) String userId,
            @RequestHeader(value = SecurityHeaders.X_USER_ROLES, required = false) String roles) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("service", serviceName);
        payload.put("database", "auth_db");
        payload.put("profile", "mvp");
        payload.put("status", "UP");
        if (userId != null) {
            payload.put("forwardedUserId", userId);
            payload.put("forwardedRoles", roles);
        }
        return ApiResponse.ok(payload);
    }
}
