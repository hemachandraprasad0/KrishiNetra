package com.krishinetra.dao;

import com.krishinetra.config.DBConnectionManager;
import com.krishinetra.exception.DatabaseException;
import com.krishinetra.model.Crop;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CropDao implements CrudDao<Crop, Integer> {
    private final DBConnectionManager db;

    public CropDao(DBConnectionManager db) {
        this.db = db;
    }

    @Override
    public Integer save(Crop crop) {
        String sql = "INSERT INTO crops (crop_code, name_en, name_kn, season, description_en, description_kn, image_url) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, crop.getCropCode());
            ps.setString(2, crop.getNameEn());
            ps.setString(3, crop.getNameKn());
            ps.setString(4, crop.getSeason());
            ps.setString(5, crop.getDescriptionEn());
            ps.setString(6, crop.getDescriptionKn());
            ps.setString(7, crop.getImageUrl());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new DatabaseException("No ID generated for crop");
        } catch (SQLException e) {
            throw new DatabaseException("Error saving crop", e);
        }
    }

    @Override
    public Optional<Crop> findById(Integer id) {
        String sql = "SELECT * FROM crops WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding crop", e);
        }
    }

    public Optional<Crop> findByCode(String code) {
        String sql = "SELECT * FROM crops WHERE crop_code = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding crop by code", e);
        }
    }

    @Override
    public List<Crop> findAll() {
        String sql = "SELECT * FROM crops ORDER BY name_en";
        List<Crop> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error listing crops", e);
        }
    }

    @Override
    public boolean update(Crop crop) {
        String sql = "UPDATE crops SET crop_code=?, name_en=?, name_kn=?, season=?, description_en=?, description_kn=?, image_url=? WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, crop.getCropCode());
            ps.setString(2, crop.getNameEn());
            ps.setString(3, crop.getNameKn());
            ps.setString(4, crop.getSeason());
            ps.setString(5, crop.getDescriptionEn());
            ps.setString(6, crop.getDescriptionKn());
            ps.setString(7, crop.getImageUrl());
            ps.setInt(8, crop.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating crop", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM crops WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting crop", e);
        }
    }

    private Crop map(ResultSet rs) throws SQLException {
        return new Crop(
                rs.getInt("id"),
                rs.getString("crop_code"),
                rs.getString("name_en"),
                rs.getString("name_kn"),
                rs.getString("season"),
                rs.getString("description_en"),
                rs.getString("description_kn"),
                rs.getString("image_url")
        );
    }
}
