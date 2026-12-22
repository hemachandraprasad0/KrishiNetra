package com.krishinetra.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Detection entity representing one AI screening result.
 */
public class Detection {
    private int id;
    private int farmerId;
    private Integer cropId;
    private String imagePath;
    private String cropCode;
    private String predictedLabel;
    private String diseaseName;
    private double confidence;
    private String modelName;
    private String modelVersion;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
    // Composition: a detection has recommendations
    private List<Recommendation> recommendations = new ArrayList<>();

    public Detection() {}

    public Detection(int farmerId, String imagePath, String cropCode) {
        this.farmerId = farmerId;
        this.imagePath = imagePath;
        this.cropCode = cropCode;
        this.status = "PENDING";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFarmerId() { return farmerId; }
    public void setFarmerId(int farmerId) { this.farmerId = farmerId; }
    public Integer getCropId() { return cropId; }
    public void setCropId(Integer cropId) { this.cropId = cropId; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getCropCode() { return cropCode; }
    public void setCropCode(String cropCode) { this.cropCode = cropCode; }
    public String getPredictedLabel() { return predictedLabel; }
    public void setPredictedLabel(String predictedLabel) { this.predictedLabel = predictedLabel; }
    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<Recommendation> getRecommendations() { return recommendations; }
    public void setRecommendations(List<Recommendation> recommendations) { this.recommendations = recommendations; }
}
