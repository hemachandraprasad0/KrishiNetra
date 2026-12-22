package com.krishinetra.controller;

import com.krishinetra.exception.ValidationException;
import com.krishinetra.service.DetectionService;
import com.krishinetra.util.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/detections")
public class DetectionController {
    private final DetectionService detectionService;

    public DetectionController(DetectionService detectionService) {
        this.detectionService = detectionService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Map<String, Object>>> detect(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @RequestParam("cropCode") String cropCode,
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "notes", required = false) String notes) {
        if (userId == null) throw new ValidationException("Missing X-User-Id header. Please log in.");
        Map<String, Object> result = detectionService.detect(userId, cropCode, image, notes);
        return ResponseEntity.ok(ApiResponse.ok("Detection completed.", result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> history(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        if (userId == null) throw new ValidationException("Missing X-User-Id header. Please log in.");
        return ResponseEntity.ok(ApiResponse.ok("History loaded.", detectionService.getHistory(userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOne(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @PathVariable int id) {
        if (userId == null) throw new ValidationException("Missing X-User-Id header. Please log in.");
        return ResponseEntity.ok(ApiResponse.ok("Detection loaded.", detectionService.getDetection(userId, id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> delete(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId,
            @PathVariable int id) {
        if (userId == null) throw new ValidationException("Missing X-User-Id header. Please log in.");
        detectionService.deleteDetection(userId, id);
        return ResponseEntity.ok(ApiResponse.ok("Detection deleted.", null));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats(
            @RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        if (userId == null) throw new ValidationException("Missing X-User-Id header. Please log in.");
        return ResponseEntity.ok(ApiResponse.ok("Stats loaded.", detectionService.getDashboardStats(userId)));
    }
}
