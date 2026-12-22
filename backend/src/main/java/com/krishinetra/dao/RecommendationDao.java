package com.krishinetra.dao;

import com.krishinetra.config.DBConnectionManager;
import com.krishinetra.exception.DatabaseException;
import com.krishinetra.model.Recommendation;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RecommendationDao {
    private final DBConnectionManager db;

    public RecommendationDao(DBConnectionManager db) {
        this.db = db;
    }

    public int save(Recommendation r) {
        String sql = "INSERT INTO recommendations (detection_id, title_en, title_kn, description_en, description_kn, severity) VALUES (?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getDetectionId());
            ps.setString(2, r.getTitleEn());
            ps.setString(3, r.getTitleKn());
            ps.setString(4, r.getDescriptionEn());
            ps.setString(5, r.getDescriptionKn());
            ps.setString(6, r.getSeverity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new DatabaseException("No ID generated for recommendation");
        } catch (SQLException e) {
            throw new DatabaseException("Error saving recommendation", e);
        }
    }

    public void saveAll(List<Recommendation> list) {
        // Demonstrates transaction + batch-like sequential inserts with same connection
        String sql = "INSERT INTO recommendations (detection_id, title_en, title_kn, description_en, description_kn, severity) VALUES (?,?,?,?,?,?)";
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Recommendation r : list) {
                    ps.setInt(1, r.getDetectionId());
                    ps.setString(2, r.getTitleEn());
                    ps.setString(3, r.getTitleKn());
                    ps.setString(4, r.getDescriptionEn());
                    ps.setString(5, r.getDescriptionKn());
                    ps.setString(6, r.getSeverity());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error saving recommendations", e);
        }
    }

    public List<Recommendation> findByDetectionId(int detectionId) {
        String sql = "SELECT * FROM recommendations WHERE detection_id = ? ORDER BY id";
        List<Recommendation> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detectionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error listing recommendations", e);
        }
    }

    public boolean deleteByDetectionId(int detectionId) {
        String sql = "DELETE FROM recommendations WHERE detection_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detectionId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting recommendations", e);
        }
    }

    private Recommendation map(ResultSet rs) throws SQLException {
        Recommendation r = new Recommendation();
        r.setId(rs.getInt("id"));
        r.setDetectionId(rs.getInt("detection_id"));
        r.setTitleEn(rs.getString("title_en"));
        r.setTitleKn(rs.getString("title_kn"));
        r.setDescriptionEn(rs.getString("description_en"));
        r.setDescriptionKn(rs.getString("description_kn"));
        r.setSeverity(rs.getString("severity"));
        return r;
    }
}
