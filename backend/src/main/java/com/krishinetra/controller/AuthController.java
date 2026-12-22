package com.krishinetra.controller;

import com.krishinetra.exception.ValidationException;
import com.krishinetra.service.AuthService;
import com.krishinetra.util.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, Object>>> register(@RequestBody Map<String, Object> body) {
        String name = str(body.get("name"));
        String email = str(body.get("email"));
        String password = str(body.get("password"));
        String phone = str(body.get("phone"));
        String location = str(body.get("location"));
        Double farmSize = toDouble(body.get("farmSize"));
        String soilType = str(body.get("soilType"));
        String language = str(body.get("language"));

        Map<String, Object> user = authService.registerFarmer(name, email, password, phone, location, farmSize, soilType, language);
        return ResponseEntity.ok(ApiResponse.ok("Registration successful.", user));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@RequestBody Map<String, Object> body) {
        String email = str(body.get("email"));
        String password = str(body.get("password"));
        Map<String, Object> user = authService.login(email, password);
        return ResponseEntity.ok(ApiResponse.ok("Login successful.", user));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> me(@RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        if (userId == null) throw new ValidationException("Missing X-User-Id header.");
        return ResponseEntity.ok(ApiResponse.ok("Profile loaded.", authService.getProfile(userId)));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateProfile(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @RequestBody Map<String, Object> body) {
        if (userId == null) throw new ValidationException("Missing X-User-Id header.");
        Map<String, Object> updated = authService.updateProfile(
                userId,
                str(body.get("name")),
                str(body.get("phone")),
                str(body.get("location")),
                toDouble(body.get("farmSize")),
                str(body.get("soilType")),
                str(body.get("language"))
        );
        return ResponseEntity.ok(ApiResponse.ok("Profile updated.", updated));
    }

    private String str(Object o) { return o == null ? null : String.valueOf(o); }
    private Double toDouble(Object o) {
        if (o == null || String.valueOf(o).isBlank()) return null;
        try { return Double.parseDouble(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
    }
}
