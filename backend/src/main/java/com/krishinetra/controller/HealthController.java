package com.krishinetra.controller;

import com.krishinetra.config.DBConnectionManager;
import com.krishinetra.util.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.sql.Connection;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    private final DBConnectionManager db;
    private final RestTemplate restTemplate;
    private final String aiBaseUrl;

    public HealthController(DBConnectionManager db, RestTemplate restTemplate,
                            @Value("${ai.server.base-url}") String aiBaseUrl) {
        this.db = db;
        this.restTemplate = restTemplate;
        this.aiBaseUrl = aiBaseUrl;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        boolean dbOk = false;
        String dbError = null;
        try (Connection conn = db.getConnection()) {
            dbOk = conn != null && !conn.isClosed();
        } catch (Exception e) {
            dbError = e.getMessage();
        }

        boolean aiOk = false;
        Object aiInfo = null;
        try {
            aiInfo = restTemplate.getForObject(aiBaseUrl + "/health", Object.class);
            aiOk = true;
        } catch (Exception e) {
            aiInfo = Map.of("status", "unreachable", "error", e.getMessage());
        }

        return ResponseEntity.ok(ApiResponse.ok("Health check", Map.of(
                "backend", "ok",
                "database", dbOk ? "ok" : "error",
                "databaseError", dbError,
                "aiService", aiOk ? "ok" : "unreachable",
                "ai", aiInfo
        )));
    }
}
