package com.krishinetra.dao;

import com.krishinetra.config.DBConnectionManager;
import com.krishinetra.exception.DatabaseException;
import com.krishinetra.model.Detection;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DetectionDao {
    private final DBConnectionManager db;

    public DetectionDao(DBConnectionManager db) {
        this.db = db;
    }

    public int save(Detection d) {
        String sql = "INSERT INTO detections (farmer_id, crop_id, image_path, crop_code, predicted_label, disease_name, confidence, model_name, model_version, status, notes) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getFarmerId());
            if (d.getCropId() != null) ps.setInt(2, d.getCropId()); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, d.getImagePath());
            ps.setString(4, d.getCropCode());
            ps.setString(5, d.getPredictedLabel());
            ps.setString(6, d.getDiseaseName());
            ps.setDouble(7, d.getConfidence());
            ps.setString(8, d.getModelName());
            ps.setString(9, d.getModelVersion());
            ps.setString(10, d.getStatus() == null ? "COMPLETED" : d.getStatus());
            ps.setString(11, d.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new DatabaseException("No ID generated for detection");
        } catch (SQLException e) {
            throw new DatabaseException("Error saving detection", e);
        }
    }

    public Optional<Detection> findById(int id) {
        String sql = "SELECT * FROM detections WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding detection", e);
        }
    }

    public List<Detection> findByFarmerId(int farmerId) {
        String sql = "SELECT * FROM detections WHERE farmer_id = ? ORDER BY created_at DESC";
        List<Detection> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, farmerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error listing detections", e);
        }
    }

    public List<Detection> findAll() {
        String sql = "SELECT * FROM detections ORDER BY created_at DESC";
        List<Detection> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error listing detections", e);
        }
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM detections WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting detection", e);
        }
    }

    public int countByFarmerId(int farmerId) {
        String sql = "SELECT COUNT(*) FROM detections WHERE farmer_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, farmerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
                return 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error counting detections", e);
        }
    }

    private Detection map(ResultSet rs) throws SQLException {
        Detection d = new Detection();
        d.setId(rs.getInt("id"));
        d.setFarmerId(rs.getInt("farmer_id"));
        int cropId = rs.getInt("crop_id");
        d.setCropId(rs.wasNull() ? null : cropId);
        d.setImagePath(rs.getString("image_path"));
        d.setCropCode(rs.getString("crop_code"));
        d.setPredictedLabel(rs.getString("predicted_label"));
        d.setDiseaseName(rs.getString("disease_name"));
        d.setConfidence(rs.getDouble("confidence"));
        d.setModelName(rs.getString("model_name"));
        d.setModelVersion(rs.getString("model_version"));
        d.setStatus(rs.getString("status"));
        d.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) d.setCreatedAt(ts.toLocalDateTime());
        return d;
    }
}
