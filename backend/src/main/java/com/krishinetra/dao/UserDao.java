package com.krishinetra.dao;

import com.krishinetra.config.DBConnectionManager;
import com.krishinetra.exception.DatabaseException;
import com.krishinetra.model.Admin;
import com.krishinetra.model.Farmer;
import com.krishinetra.model.Role;
import com.krishinetra.model.User;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.Optional;

@Repository
public class UserDao {

    private final DBConnectionManager db;

    public UserDao(DBConnectionManager db) {
        this.db = db;
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT id, name, email, password_hash, role, language, created_at FROM users WHERE email = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding user by email", e);
        }
    }

    public Optional<User> findById(int id) {
        String sql = "SELECT id, name, email, password_hash, role, language, created_at FROM users WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapUser(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding user by id", e);
        }
    }

    /**
     * Registers a farmer: inserts into users then farmers in a single transaction.
     * Demonstrates JDBC transaction (commit/rollback).
     */
    public int registerFarmer(Farmer farmer) {
        String userSql = "INSERT INTO users (name, email, password_hash, role, language) VALUES (?, ?, ?, ?, ?)";
        String farmerSql = "INSERT INTO farmers (id, phone, location, farm_size, soil_type) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement userPs = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                userPs.setString(1, farmer.getName());
                userPs.setString(2, farmer.getEmail());
                userPs.setString(3, farmer.getPasswordHash());
                userPs.setString(4, Role.FARMER.name());
                userPs.setString(5, farmer.getLanguage() == null ? "en" : farmer.getLanguage());
                userPs.executeUpdate();

                int userId;
                try (ResultSet keys = userPs.getGeneratedKeys()) {
                    if (keys.next()) {
                        userId = keys.getInt(1);
                    } else {
                        conn.rollback();
                        throw new DatabaseException("Failed to get generated user ID");
                    }
                }

                try (PreparedStatement farmerPs = conn.prepareStatement(farmerSql)) {
                    farmerPs.setInt(1, userId);
                    farmerPs.setString(2, farmer.getPhone());
                    farmerPs.setString(3, farmer.getLocation());
                    if (farmer.getFarmSize() != null) farmerPs.setDouble(4, farmer.getFarmSize());
                    else farmerPs.setNull(4, Types.DECIMAL);
                    farmerPs.setString(5, farmer.getSoilType());
                    farmerPs.executeUpdate();
                }

                conn.commit();
                farmer.setId(userId);
                return userId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error registering farmer: " + e.getMessage(), e);
        }
    }

    public boolean updateProfile(Farmer farmer) {
        String userSql = "UPDATE users SET name = ?, language = ? WHERE id = ?";
        String farmerSql = "UPDATE farmers SET phone = ?, location = ?, farm_size = ?, soil_type = ? WHERE id = ?";
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement up = conn.prepareStatement(userSql);
                 PreparedStatement fp = conn.prepareStatement(farmerSql)) {
                up.setString(1, farmer.getName());
                up.setString(2, farmer.getLanguage());
                up.setInt(3, farmer.getId());
                up.executeUpdate();

                fp.setString(1, farmer.getPhone());
                fp.setString(2, farmer.getLocation());
                if (farmer.getFarmSize() != null) fp.setDouble(3, farmer.getFarmSize());
                else fp.setNull(3, Types.DECIMAL);
                fp.setString(4, farmer.getSoilType());
                fp.setInt(5, farmer.getId());
                int rows = fp.executeUpdate();
                conn.commit();
                return rows > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error updating profile", e);
        }
    }

    public Optional<Farmer> findFarmerById(int id) {
        String sql = "SELECT u.id, u.name, u.email, u.password_hash, u.role, u.language, u.created_at, " +
                "f.phone, f.location, f.farm_size, f.soil_type " +
                "FROM users u JOIN farmers f ON u.id = f.id WHERE u.id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Farmer farmer = new Farmer();
                    farmer.setId(rs.getInt("id"));
                    farmer.setName(rs.getString("name"));
                    farmer.setEmail(rs.getString("email"));
                    farmer.setPasswordHash(rs.getString("password_hash"));
                    farmer.setRole(Role.valueOf(rs.getString("role")));
                    farmer.setLanguage(rs.getString("language"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) farmer.setCreatedAt(ts.toLocalDateTime());
                    farmer.setPhone(rs.getString("phone"));
                    farmer.setLocation(rs.getString("location"));
                    double fs = rs.getDouble("farm_size");
                    farmer.setFarmSize(rs.wasNull() ? null : fs);
                    farmer.setSoilType(rs.getString("soil_type"));
                    return Optional.of(farmer);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding farmer", e);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        User user = (role == Role.ADMIN) ? new Admin() : new Farmer();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(role);
        user.setLanguage(rs.getString("language"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) user.setCreatedAt(ts.toLocalDateTime());
        return user;
    }
}
