package com.krishinetra;

import com.krishinetra.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OopConceptsTest {

    @Test
    void inheritanceAndPolymorphismWork() {
        User farmer = new Farmer(1, "Asha", "asha@example.com", "hash");
        User admin = new Admin(2, "Admin", "admin@example.com", "hash");

        assertEquals("FARMER", farmer.getRole());
        assertEquals("ADMIN", admin.getRole()); // overriding + polymorphism
        assertEquals("Farmer Dashboard", farmer.getDashboardTitle());
        assertEquals("Admin Dashboard", admin.getDashboardTitle());
        assertTrue(User.getUserCount() >= 2); // static field
    }

    @Test
    void methodOverloadingWorks() {
        Farmer farmer = new Farmer();
        farmer.setName("Ravi");
        assertEquals("Ravi", farmer.getDisplayName());
        assertEquals("Ravi (FARMER)", farmer.getDisplayName(true));
    }

    @Test
    void enumsAndGenericsWork() {
        assertEquals(Role.FARMER, Role.valueOf("FARMER"));
        assertEquals(Severity.HIGH, Severity.valueOf("HIGH"));
        java.util.List<Crop> crops = new java.util.ArrayList<>();
        crops.add(new Crop(1, "tomato", "Tomato", "??????", "Warm", "", "", ""));
        assertEquals("tomato", crops.get(0).getCropCode());
    }
}
