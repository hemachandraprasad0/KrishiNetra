package com.krishinetra.service;

import com.krishinetra.dao.CropDao;
import com.krishinetra.dao.DetectionDao;
import com.krishinetra.dao.RecommendationDao;
import com.krishinetra.exception.AiServiceException;
import com.krishinetra.exception.ResourceNotFoundException;
import com.krishinetra.exception.ValidationException;
import com.krishinetra.model.Crop;
import com.krishinetra.model.Detection;
import com.krishinetra.model.Recommendation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * DetectionService coordinates file handling, AI inference call, and JDBC persistence.
 * Demonstrates: file handling, collections/generics, exception handling, and service composition.
 */
@Service
public class DetectionService {
    private final DetectionDao detectionDao;
    private final RecommendationDao recommendationDao;
    private final CropDao cropDao;
    private final RecommendationService recommendationService; // interface (polymorphism)
    private final RestTemplate restTemplate;

    private final String aiBaseUrl;
    private final String aiPredictPath;
    private final String uploadDir;

    public DetectionService(DetectionDao detectionDao,
                            RecommendationDao recommendationDao,
                            CropDao cropDao,
                            RecommendationService recommendationService,
                            RestTemplate restTemplate,
                            @Value("${ai.server.base-url}") String aiBaseUrl,
                            @Value("${ai.server.predict-path}") String aiPredictPath,
                            @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.detectionDao = detectionDao;
        this.recommendationDao = recommendationDao;
        this.cropDao = cropDao;
        this.recommendationService = recommendationService;
        this.restTemplate = restTemplate;
        this.aiBaseUrl = aiBaseUrl;
        this.aiPredictPath = aiPredictPath;
        this.uploadDir = uploadDir;
    }

    public Map<String, Object> detect(int farmerId, String cropCode, MultipartFile file, String notes) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("Please upload a leaf image.");
        }
        if (cropCode == null || cropCode.isBlank()) {
            throw new ValidationException("Crop type is required.");
        }
        String safeCrop = cropCode.trim().toLowerCase();

        // File handling: save uploaded image to disk
        Path savedPath = saveFile(file, farmerId);

        // Call existing Python AI server (no fabricated predictions)
        Map<String, Object> aiResult = callAiServer(savedPath, safeCrop);

        // Build Detection entity
        Detection detection = new Detection();
        detection.setFarmerId(farmerId);
        detection.setImagePath(savedPath.toString().replace("\\", "/"));
        detection.setCropCode(safeCrop);
        detection.setPredictedLabel(String.valueOf(aiResult.getOrDefault("class_label", "")));
        detection.setDiseaseName(String.valueOf(aiResult.getOrDefault("disease_name", "")));
        Object conf = aiResult.get("confidence");
        detection.setConfidence(conf instanceof Number ? ((Number) conf).doubleValue() : 0.0);
        detection.setModelName(String.valueOf(aiResult.getOrDefault("model_name", "unknown")));
        detection.setModelVersion(String.valueOf(aiResult.getOrDefault("model_version", "unknown")));
        detection.setStatus("COMPLETED");
        detection.setNotes(notes);

        // Link crop if present
        Optional<Crop> cropOpt = cropDao.findByCode(safeCrop);
        cropOpt.ifPresent(c -> detection.setCropId(c.getId()));

        // Persist detection (JDBC)
        int detectionId = detectionDao.save(detection);
        detection.setId(detectionId);

        // Generate and persist recommendations
        List<Recommendation> recs = recommendationService.generateRecommendations(detection);
        for (Recommendation r : recs) {
            r.setDetectionId(detectionId);
        }
        if (!recs.isEmpty()) {
            recommendationDao.saveAll(recs);
        }
        detection.setRecommendations(recs);

        return buildResponse(detection, cropOpt.orElse(null), aiResult);
    }

    public List<Map<String, Object>> getHistory(int farmerId) {
        List<Detection> detections = detectionDao.findByFarmerId(farmerId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Detection d : detections) {
            List<Recommendation> recs = recommendationDao.findByDetectionId(d.getId());
            d.setRecommendations(recs);
            result.add(buildResponse(d, cropDao.findByCode(d.getCropCode()).orElse(null), null));
        }
        return result;
    }

    public Map<String, Object> getDetection(int farmerId, int detectionId) {
        Detection d = detectionDao.findById(detectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Detection not found."));
        if (d.getFarmerId() != farmerId) {
            throw new ValidationException("You do not have access to this detection.");
        }
        d.setRecommendations(recommendationDao.findByDetectionId(d.getId()));
        return buildResponse(d, cropDao.findByCode(d.getCropCode()).orElse(null), null);
    }

    public boolean deleteDetection(int farmerId, int detectionId) {
        Detection d = detectionDao.findById(detectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Detection not found."));
        if (d.getFarmerId() != farmerId) {
            throw new ValidationException("You do not have access to this detection.");
        }
        // recommendations deleted by FK cascade; also delete file best-effort
        try {
            if (d.getImagePath() != null) {
                Files.deleteIfExists(Paths.get(d.getImagePath()));
            }
        } catch (IOException ignored) {
            // best effort file cleanup
        }
        return detectionDao.deleteById(detectionId);
    }

    public Map<String, Object> getDashboardStats(int farmerId) {
        List<Detection> detections = detectionDao.findByFarmerId(farmerId);
        int total = detections.size();
        long healthy = detections.stream().filter(d -> safeLower(d.getDiseaseName()).contains("healthy")).count();
        long diseased = total - healthy;
        double avgConfidence = detections.stream().mapToDouble(Detection::getConfidence).average().orElse(0.0);

        // Recent 5
        List<Map<String, Object>> recent = new ArrayList<>();
        for (int i = 0; i < Math.min(5, detections.size()); i++) {
            Detection d = detections.get(i);
            d.setRecommendations(recommendationDao.findByDetectionId(d.getId()));
            recent.add(buildResponse(d, cropDao.findByCode(d.getCropCode()).orElse(null), null));
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDetections", total);
        stats.put("healthyCount", healthy);
        stats.put("diseasedCount", diseased);
        stats.put("averageConfidence", Math.round(avgConfidence * 10000.0) / 10000.0);
        stats.put("recentDetections", recent);
        return stats;
    }

    private Path saveFile(MultipartFile file, int farmerId) {
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir); // file handling
            String original = file.getOriginalFilename() == null ? "leaf.jpg" : file.getOriginalFilename();
            String ext = "";
            int dot = original.lastIndexOf('.');
            if (dot >= 0) ext = original.substring(dot).toLowerCase();
            if (!ext.matches("\\.(jpg|jpeg|png|webp|bmp)")) ext = ".jpg";
            String name = "farmer" + farmerId + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")) + ext;
            Path target = dir.resolve(name);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        } catch (IOException e) {
            throw new AiServiceException("Failed to save uploaded image: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> callAiServer(Path imagePath, String cropCode) {
        String url = aiBaseUrl + aiPredictPath;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("crop_code", cropCode);
            body.add("file", new FileSystemResource(imagePath.toFile()));

            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getBody() == null) {
                throw new AiServiceException("AI server returned an empty response.");
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) response.getBody();
            return result;
        } catch (HttpStatusCodeException e) {
            // Surface the AI server's error message (e.g. model not loaded) without fabricating results
            String msg = "AI server error (" + e.getStatusCode() + "): " + e.getResponseBodyAsString();
            throw new AiServiceException(msg, e);
        } catch (ResourceAccessException e) {
            throw new AiServiceException("Cannot reach the AI server at " + url + ". Make sure the Python FastAPI server is running.", e);
        }
    }

    private Map<String, Object> buildResponse(Detection d, Crop crop, Map<String, Object> aiRaw) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", d.getId());
        map.put("farmerId", d.getFarmerId());
        map.put("cropId", d.getCropId());
        map.put("cropCode", d.getCropCode());
        map.put("cropNameEn", crop != null ? crop.getNameEn() : d.getCropCode());
        map.put("cropNameKn", crop != null ? crop.getNameKn() : d.getCropCode());
        map.put("imageUrl", toPublicImageUrl(d.getImagePath()));
        map.put("predictedLabel", d.getPredictedLabel());
        map.put("diseaseName", d.getDiseaseName());
        map.put("diseaseDisplay", humanize(d.getDiseaseName()));
        map.put("confidence", d.getConfidence());
        map.put("confidencePercent", Math.round(d.getConfidence() * 10000.0) / 100.0);
        map.put("isHealthy", safeLower(d.getDiseaseName()).contains("healthy"));
        map.put("modelName", d.getModelName());
        map.put("modelVersion", d.getModelVersion());
        map.put("status", d.getStatus());
        map.put("notes", d.getNotes());
        map.put("createdAt", d.getCreatedAt() == null ? null : d.getCreatedAt().toString());

        List<Map<String, Object>> recs = new ArrayList<>();
        for (Recommendation r : d.getRecommendations()) {
            Map<String, Object> rm = new LinkedHashMap<>();
            rm.put("id", r.getId());
            rm.put("titleEn", r.getTitleEn());
            rm.put("titleKn", r.getTitleKn());
            rm.put("descriptionEn", r.getDescriptionEn());
            rm.put("descriptionKn", r.getDescriptionKn());
            rm.put("severity", r.getSeverity());
            recs.add(rm);
        }
        map.put("recommendations", recs);
        if (aiRaw != null) {
            map.put("aiRaw", aiRaw);
        }
        return map;
    }

    private String toPublicImageUrl(String storedPath) {
        if (storedPath == null) return null;
        String normalized = storedPath.replace("\\", "/");
        int idx = normalized.lastIndexOf("/uploads/");
        String name;
        if (idx >= 0) {
            name = normalized.substring(idx + "/uploads/".length());
        } else {
            // maybe just a filename
            name = Paths.get(normalized).getFileName().toString();
        }
        return "/uploads/" + name;
    }

    private String humanize(String s) {
        if (s == null || s.isBlank()) return "Unknown";
        String[] parts = s.replace("__", " ").replace("_", " ").trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1).toLowerCase());
            sb.append(" ");
        }
        return sb.toString().trim();
    }

    private String safeLower(String s) { return s == null ? "" : s.toLowerCase(); }
}
