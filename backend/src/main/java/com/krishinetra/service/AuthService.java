package com.krishinetra.service;

import com.krishinetra.dao.UserDao;
import com.krishinetra.exception.ValidationException;
import com.krishinetra.model.Farmer;
import com.krishinetra.model.User;
import com.krishinetra.util.PasswordUtil;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public Map<String, Object> registerFarmer(String name, String email, String password, String phone,
                                              String location, Double farmSize, String soilType, String language) {
        validateEmail(email);
        if (password == null || password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name is required.");
        }
        if (userDao.findByEmail(email.toLowerCase().trim()).isPresent()) {
            throw new ValidationException("Email is already registered.");
        }

        Farmer farmer = new Farmer();
        farmer.setName(name.trim());
        farmer.setEmail(email.toLowerCase().trim());
        farmer.setPasswordHash(PasswordUtil.hash(password));
        farmer.setPhone(phone);
        farmer.setLocation(location);
        farmer.setFarmSize(farmSize);
        farmer.setSoilType(soilType);
        farmer.setLanguage(language == null || language.isBlank() ? "en" : language);

        int id = userDao.registerFarmer(farmer);
        farmer.setId(id);
        return sanitizeUser(userDao.findFarmerById(id).orElse(farmer));
    }

    public Map<String, Object> login(String email, String password) {
        validateEmail(email);
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password is required.");
        }
        Optional<User> userOpt = userDao.findByEmail(email.toLowerCase().trim());
        if (userOpt.isEmpty()) {
            throw new ValidationException("No account found for this email. Please register first.");
        }
        User user = userOpt.get();
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()
                || !PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new ValidationException("Incorrect password. Please try again.");
        }
        if ("FARMER".equals(user.getRole())) {
            return sanitizeUser(userDao.findFarmerById(user.getId()).orElse((Farmer) user));
        }
        return sanitizeUser(user);
    }

    public Map<String, Object> getProfile(int userId) {
        Optional<Farmer> farmer = userDao.findFarmerById(userId);
        if (farmer.isPresent()) return sanitizeUser(farmer.get());
        User user = userDao.findById(userId).orElseThrow(() -> new ValidationException("User not found."));
        return sanitizeUser(user);
    }

    public Map<String, Object> updateProfile(int userId, String name, String phone, String location, Double farmSize, String soilType, String language) {
        Farmer farmer = userDao.findFarmerById(userId).orElseThrow(() -> new ValidationException("Farmer not found."));
        if (name != null && !name.isBlank()) farmer.setName(name.trim());
        farmer.setPhone(phone);
        farmer.setLocation(location);
        farmer.setFarmSize(farmSize);
        farmer.setSoilType(soilType);
        if (language != null && !language.isBlank()) farmer.setLanguage(language);
        userDao.updateProfile(farmer);
        return sanitizeUser(userDao.findFarmerById(userId).orElse(farmer));
    }

    private void validateEmail(String email) {
        if (email == null || !email.contains("@") || email.trim().length() < 5) {
            throw new ValidationException("A valid email is required.");
        }
    }

    // Overloaded helper (method overloading) - returns sanitized map for Farmer/User
    public Map<String, Object> sanitizeUser(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("name", user.getName());
        map.put("email", user.getEmail());
        map.put("role", user.getRole());
        map.put("language", user.getLanguage());
        map.put("displayName", user.getDisplayName(true)); // uses overloaded/polymorphic method
        map.put("dashboardTitle", user.getDashboardTitle()); // polymorphic call
        if (user instanceof Farmer f) {
            map.put("phone", f.getPhone());
            map.put("location", f.getLocation());
            map.put("farmSize", f.getFarmSize());
            map.put("soilType", f.getSoilType());
        }
        return map;
    }
}
