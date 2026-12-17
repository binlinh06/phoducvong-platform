package com.phoducvong.analytics.controller;

import com.phoducvong.common.response.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
public class PingController {

    @Value("${spring.application.name}")
    private String serviceName;

    @GetMapping("/ping")
    public ApiResponse<Map<String, Object>> ping() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("service", serviceName);
        payload.put("database", "analytics_db");
        payload.put("profile", "full");
        payload.put("status", "UP");
        return ApiResponse.ok(payload);
    }
}
