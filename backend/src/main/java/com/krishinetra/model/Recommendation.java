package com.krishinetra.model;

public class Recommendation {
    private int id;
    private int detectionId;
    private String titleEn;
    private String titleKn;
    private String descriptionEn;
    private String descriptionKn;
    private String severity; // LOW, MEDIUM, HIGH, INFO

    public Recommendation() {}

    public Recommendation(String titleEn, String titleKn, String descriptionEn, String descriptionKn, String severity) {
        this.titleEn = titleEn;
        this.titleKn = titleKn;
        this.descriptionEn = descriptionEn;
        this.descriptionKn = descriptionKn;
        this.severity = severity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getDetectionId() { return detectionId; }
    public void setDetectionId(int detectionId) { this.detectionId = detectionId; }
    public String getTitleEn() { return titleEn; }
    public void setTitleEn(String titleEn) { this.titleEn = titleEn; }
    public String getTitleKn() { return titleKn; }
    public void setTitleKn(String titleKn) { this.titleKn = titleKn; }
    public String getDescriptionEn() { return descriptionEn; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }
    public String getDescriptionKn() { return descriptionKn; }
    public void setDescriptionKn(String descriptionKn) { this.descriptionKn = descriptionKn; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
}
