package com.krishinetra.model;

/**
 * Farmer extends User (inheritance) and overrides behavior (polymorphism).
 */
public class Farmer extends User {
    private String phone;
    private String location;
    private Double farmSize;
    private String soilType;

    public Farmer() {
        super();
        setRole(Role.FARMER);
    }

    // Constructor overloading
    public Farmer(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash, Role.FARMER);
    }

    public Farmer(int id, String name, String email, String passwordHash,
                  String phone, String location, Double farmSize, String soilType) {
        super(id, name, email, passwordHash, Role.FARMER);
        this.phone = phone;
        this.location = location;
        this.farmSize = farmSize;
        this.soilType = soilType;
    }

    @Override
    public String getDashboardTitle() {
        return "Farmer Dashboard";
    }

    // Method overriding (polymorphism)
    @Override
    public String getRole() {
        return "FARMER";
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Double getFarmSize() { return farmSize; }
    public void setFarmSize(Double farmSize) { this.farmSize = farmSize; }

    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }
}
