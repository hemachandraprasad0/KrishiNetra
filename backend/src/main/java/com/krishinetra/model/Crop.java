package com.krishinetra.model;

/**
 * Crop entity. Demonstrates encapsulation and constructors.
 */
public class Crop {
    private int id;
    private String cropCode;
    private String nameEn;
    private String nameKn;
    private String season;
    private String descriptionEn;
    private String descriptionKn;
    private String imageUrl;

    public Crop() {}

    public Crop(int id, String cropCode, String nameEn, String nameKn, String season,
                String descriptionEn, String descriptionKn, String imageUrl) {
        this.id = id;
        this.cropCode = cropCode;
        this.nameEn = nameEn;
        this.nameKn = nameKn;
        this.season = season;
        this.descriptionEn = descriptionEn;
        this.descriptionKn = descriptionKn;
        this.imageUrl = imageUrl;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCropCode() { return cropCode; }
    public void setCropCode(String cropCode) { this.cropCode = cropCode; }
    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }
    public String getNameKn() { return nameKn; }
    public void setNameKn(String nameKn) { this.nameKn = nameKn; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
    public String getDescriptionEn() { return descriptionEn; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }
    public String getDescriptionKn() { return descriptionKn; }
    public void setDescriptionKn(String descriptionKn) { this.descriptionKn = descriptionKn; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
