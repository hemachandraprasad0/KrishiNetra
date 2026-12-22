package com.krishinetra.model;

import java.time.LocalDateTime;

/**
 * Abstract base class representing a system user.
 * Demonstrates: abstraction, encapsulation (private fields + getters/setters),
 * constructors, static field, and a method to be overridden (polymorphism).
 */
public abstract class User {
    // static field: tracks how many User objects created (OOP I - static)
    private static int userCount = 0;

    private int id;
    private String name;
    private String email;
    private String passwordHash;
    private Role role;
    private String language;
    private LocalDateTime createdAt;

    // No-arg constructor
    public User() {
        userCount++;
        this.language = "en";
        this.role = Role.FARMER;
    }

    // Parameterized constructor (constructor overloading)
    public User(int id, String name, String email, String passwordHash, Role role) {
        this();
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    // Method overloading (OOP I): two getDisplayName variants
    public String getDisplayName() {
        return name == null ? "User" : name;
    }

    public String getDisplayName(boolean includeRole) {
        if (includeRole) {
            return getDisplayName() + " (" + getRole() + ")";
        }
        return getDisplayName();
    }

    // Abstract method - forces subclasses to define role-specific behavior (OOP II)
    public abstract String getDashboardTitle();

    // Polymorphic method - overridden in subclasses
    public String getRole() {
        return role == null ? "UNKNOWN" : role.name();
    }

    public static int getUserCount() {
        return userCount;
    }

    // Encapsulated getters/setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRoleEnum() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
