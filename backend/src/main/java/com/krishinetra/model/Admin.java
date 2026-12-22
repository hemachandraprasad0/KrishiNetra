package com.krishinetra.model;

/**
 * Admin extends User - demonstrates inheritance and method overriding.
 */
public class Admin extends User {

    public Admin() {
        super();
        setRole(Role.ADMIN);
    }

    public Admin(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash, Role.ADMIN);
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Dashboard";
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
