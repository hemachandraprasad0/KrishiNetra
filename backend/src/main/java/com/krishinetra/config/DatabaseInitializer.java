package com.krishinetra.config;

import com.krishinetra.exception.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Ensures the MySQL database and required tables exist at startup.
 * Uses Core JDBC (Statement) so the project works even if the user forgot to run schema.sql.
 */
@Component
public class DatabaseInitializer {
    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final DBConnectionManager dbConnectionManager;
    private final String url;
    private final String username;
    private final String password;

    public DatabaseInitializer(
            DBConnectionManager dbConnectionManager,
            @Value("${db.url}") String url,
            @Value("${db.username}") String username,
            @Value("${db.password}") String password) {
        this.dbConnectionManager = dbConnectionManager; // ensures driver is loaded
        this.url = url;
        this.username = username;
        this.password = password;
    }

    @PostConstruct
    public void init() {
        try {
            ensureDatabaseExists();
            ensureTablesExist();
            log.info("Database initialization check completed.");
        } catch (Exception e) {
            // Don't crash the whole app; log clearly. APIs will return meaningful DB errors.
            log.error("Database initialization failed: {}", e.getMessage(), e);
        }
    }

    private void ensureDatabaseExists() {
        // Connect to MySQL server (no schema) and create database if missing.
        String serverUrl = serverUrl(url);
        String dbName = databaseName(url);
        try (Connection conn = DriverManager.getConnection(serverUrl, username, password);
             Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException e) {
            log.warn("Could not auto-create database '{}': {}", dbName, e.getMessage());
        }
    }

    private void ensureTablesExist() {
        String[] statements = new String[] {
            // users
            "CREATE TABLE IF NOT EXISTS users (" +
            " id INT AUTO_INCREMENT PRIMARY KEY," +
            " name VARCHAR(100) NOT NULL," +
            " email VARCHAR(150) NOT NULL UNIQUE," +
            " password_hash VARCHAR(255) NOT NULL," +
            " role ENUM('FARMER','ADMIN') NOT NULL DEFAULT 'FARMER'," +
            " language VARCHAR(10) NOT NULL DEFAULT 'en'," +
            " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            // farmers
            "CREATE TABLE IF NOT EXISTS farmers (" +
            " id INT PRIMARY KEY," +
            " phone VARCHAR(20)," +
            " location VARCHAR(150)," +
            " farm_size DECIMAL(10,2)," +
            " soil_type VARCHAR(100)," +
            " CONSTRAINT fk_farmers_user FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            // crops
            "CREATE TABLE IF NOT EXISTS crops (" +
            " id INT AUTO_INCREMENT PRIMARY KEY," +
            " crop_code VARCHAR(50) NOT NULL UNIQUE," +
            " name_en VARCHAR(100) NOT NULL," +
            " name_kn VARCHAR(100) NOT NULL," +
            " season VARCHAR(50)," +
            " description_en TEXT," +
            " description_kn TEXT," +
            " image_url VARCHAR(500)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            // detections
            "CREATE TABLE IF NOT EXISTS detections (" +
            " id INT AUTO_INCREMENT PRIMARY KEY," +
            " farmer_id INT NOT NULL," +
            " crop_id INT NULL," +
            " image_path VARCHAR(500)," +
            " crop_code VARCHAR(50)," +
            " predicted_label VARCHAR(150)," +
            " disease_name VARCHAR(150)," +
            " confidence DECIMAL(6,4)," +
            " model_name VARCHAR(100)," +
            " model_version VARCHAR(50)," +
            " status VARCHAR(30) NOT NULL DEFAULT 'COMPLETED'," +
            " notes TEXT," +
            " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            " CONSTRAINT fk_detections_farmer FOREIGN KEY (farmer_id) REFERENCES farmers(id) ON DELETE CASCADE," +
            " CONSTRAINT fk_detections_crop FOREIGN KEY (crop_id) REFERENCES crops(id) ON DELETE SET NULL" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            // recommendations
            "CREATE TABLE IF NOT EXISTS recommendations (" +
            " id INT AUTO_INCREMENT PRIMARY KEY," +
            " detection_id INT NOT NULL," +
            " title_en VARCHAR(200) NOT NULL," +
            " title_kn VARCHAR(200) NOT NULL," +
            " description_en TEXT NOT NULL," +
            " description_kn TEXT NOT NULL," +
            " severity ENUM('LOW','MEDIUM','HIGH','INFO') NOT NULL DEFAULT 'INFO'," +
            " CONSTRAINT fk_recommendations_detection FOREIGN KEY (detection_id) REFERENCES detections(id) ON DELETE CASCADE" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
        };

        try (Connection conn = dbConnectionManager.getConnection();
             Statement st = conn.createStatement()) {
            for (String sql : statements) {
                st.executeUpdate(sql);
            }
            // Ensure unicode for Kannada on existing installs (safe no-op when already utf8mb4)
            try {
                st.executeUpdate("ALTER DATABASE `" + databaseName(url) + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                st.executeUpdate("ALTER TABLE users CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                st.executeUpdate("ALTER TABLE farmers CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                st.executeUpdate("ALTER TABLE crops CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                st.executeUpdate("ALTER TABLE detections CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                st.executeUpdate("ALTER TABLE recommendations CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            } catch (SQLException e) {
                log.warn("Could not enforce utf8mb4 charset (may need privileges): {}", e.getMessage());
            }
            seedCrops(st);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to initialize tables: " + e.getMessage(), e);
        }
    }

    private void seedCrops(Statement st) {
        // Upsert sample crops so Kannada names/descriptions are corrected even if old rows were garbled.
        String seed =
            "INSERT INTO crops (crop_code, name_en, name_kn, season, description_en, description_kn, image_url) VALUES " +
            "('apple','Apple','\u0CB8\u0CC7\u0CAC\u0CC1','Temperate','Apple trees prefer cool climates and well-drained soil. Monitor for scab, rust, and rot.','\u0CB8\u0CC7\u0CAC\u0CC1 \u0CAE\u0CB0\u0C97\u0CB3\u0CC1 \u0CA4\u0C82\u0CAA\u0CBE\u0CA6 \u0CB9\u0CB5\u0CBE\u0CAE\u0CBE\u0CA8 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0C9A\u0CC6\u0CA8\u0CCD\u0CA8\u0CBE\u0C97\u0CBF \u0CA8\u0CC0\u0CB0\u0CC1 \u0CB9\u0CB0\u0CBF\u0CAF\u0CC1\u0CB5 \u0CAE\u0CA3\u0CCD\u0CA3\u0CA8\u0CCD\u0CA8\u0CC1 \u0C87\u0CB7\u0CCD\u0C9F\u0CAA\u0CA1\u0CC1\u0CA4\u0CCD\u0CA4\u0CB5\u0CC6. \u0CB8\u0CCD\u0C95\u0CCD\u0CAF\u0CBE\u0CAC\u0CCD, \u0CB0\u0CB8\u0CCD\u0C9F\u0CCD \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0C95\u0CCA\u0CB3\u0CC6\u0CA4\u0CB5\u0CA8\u0CCD\u0CA8\u0CC1 \u0C97\u0CAE\u0CA8\u0CBF\u0CB8\u0CBF.','https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=800')," +
            "('tomato','Tomato','\u0C9F\u0CCA\u0CAE\u0CC7\u0C9F\u0CCA','Warm season','Tomatoes need full sun and regular watering. Common issues include blight, leaf mold, and viral diseases.','\u0C9F\u0CCA\u0CAE\u0CC7\u0C9F\u0CCA\u0C97\u0CC6 \u0CAA\u0CC2\u0CB0\u0CCD\u0CA3 \u0CB8\u0CC2\u0CB0\u0CCD\u0CAF\u0CA8 \u0CAC\u0CC6\u0CB3\u0C95\u0CC1 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0CA8\u0CBF\u0CAF\u0CAE\u0CBF\u0CA4 \u0CA8\u0CC0\u0CB0\u0CC1 \u0CAC\u0CC7\u0C95\u0CC1. \u0CB8\u0CBE\u0CAE\u0CBE\u0CA8\u0CCD\u0CAF \u0CB8\u0CAE\u0CB8\u0CCD\u0CAF\u0CC6\u0C97\u0CB3\u0CC1 \u0CAC\u0CCD\u0CB2\u0CC8\u0C9F\u0CCD, \u0C8E\u0CB2\u0CC6 \u0C85\u0C9A\u0CCD\u0C9A\u0CC1 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0CB5\u0CC8\u0CB0\u0CB8\u0CCD \u0CB0\u0CCB\u0C97\u0C97\u0CB3\u0CC1.','https://images.unsplash.com/photo-1546094096-0df4bcaaa337?w=800')," +
            "('potato','Potato','\u0C86\u0CB2\u0CC2\u0C97\u0CA1\u0CCD\u0CA1\u0CC6','Cool season','Potatoes grow best in loose, fertile soil. Watch for early and late blight.','\u0C86\u0CB2\u0CC2\u0C97\u0CA1\u0CCD\u0CA1\u0CC6 \u0CB8\u0CA1\u0CBF\u0CB2\u0CB5\u0CBE\u0CA6 \u0CAB\u0CB2\u0CB5\u0CA4\u0CCD\u0CA4\u0CBE\u0CA6 \u0CAE\u0CA3\u0CCD\u0CA3\u0CBF\u0CA8\u0CB2\u0CCD\u0CB2\u0CBF \u0C9A\u0CC6\u0CA8\u0CCD\u0CA8\u0CBE\u0C97\u0CBF \u0CAC\u0CC6\u0CB3\u0CC6\u0CAF\u0CC1\u0CA4\u0CCD\u0CA4\u0CA6\u0CC6. \u0CAE\u0CC1\u0C82\u0C9A\u0CBF\u0CA8 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0CA4\u0CA1\u0CB5\u0CBE\u0CA6 \u0CAC\u0CCD\u0CB2\u0CC8\u0C9F\u0CCD \u0C85\u0CA8\u0CCD\u0CA8\u0CC1 \u0C97\u0CAE\u0CA8\u0CBF\u0CB8\u0CBF.','https://images.unsplash.com/photo-1518977676601-b53f82aba655?w=800')," +
            "('grape','Grape','\u0CA6\u0CCD\u0CB0\u0CBE\u0C95\u0CCD\u0CB7\u0CBF','Warm season','Grapes require pruning and good air circulation. Monitor for black rot and leaf blight.','\u0CA6\u0CCD\u0CB0\u0CBE\u0C95\u0CCD\u0CB7\u0CBF\u0C97\u0CC6 \u0C95\u0CA4\u0CCD\u0CA4\u0CB0\u0CBF\u0CB8\u0CC1\u0CB5\u0CBF\u0C95\u0CC6 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0C89\u0CA4\u0CCD\u0CA4\u0CAE \u0C97\u0CBE\u0CB3\u0CBF \u0CB8\u0C82\u0C9A\u0CBE\u0CB0 \u0CAC\u0CC7\u0C95\u0CC1. \u0C95\u0CAA\u0CCD\u0CAA\u0CC1 \u0C95\u0CCA\u0CB3\u0CC6\u0CA4 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0C8E\u0CB2\u0CC6 \u0CAC\u0CCD\u0CB2\u0CC8\u0C9F\u0CCD \u0C85\u0CA8\u0CCD\u0CA8\u0CC1 \u0C97\u0CAE\u0CA8\u0CBF\u0CB8\u0CBF.','https://images.unsplash.com/photo-1537640538966-79f369143f8f?w=800')," +
            "('maize','Maize','\u0C9C\u0CCB\u0CB3','Kharif','Maize needs warm weather and nitrogen-rich soil. Watch for rust and leaf blight.','\u0C9C\u0CCB\u0CB3\u0C95\u0CCD\u0C95\u0CC6 \u0CAC\u0CC6\u0C9A\u0CCD\u0C9A\u0C97\u0CBF\u0CA8 \u0CB9\u0CB5\u0CBE\u0CAE\u0CBE\u0CA8 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0CB8\u0CBE\u0CB0\u0C9C\u0CA8\u0C95 \u0CB8\u0CAE\u0CC3\u0CA6\u0CCD\u0CA7 \u0CAE\u0CA3\u0CCD\u0CA3\u0CC1 \u0CAC\u0CC7\u0C95\u0CC1. \u0CB0\u0CB8\u0CCD\u0C9F\u0CCD \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0C8E\u0CB2\u0CC6 \u0CAC\u0CCD\u0CB2\u0CC8\u0C9F\u0CCD \u0C85\u0CA8\u0CCD\u0CA8\u0CC1 \u0C97\u0CAE\u0CA8\u0CBF\u0CB8\u0CBF.','https://images.unsplash.com/photo-1551754655-cd27e38d2076?w=800')," +
            "('cherry','Cherry','\u0C9A\u0CC6\u0CB0\u0CCD\u0CB0\u0CBF','Temperate','Cherry trees need chill hours and good drainage. Powdery mildew can affect leaves.','\u0C9A\u0CC6\u0CB0\u0CCD\u0CB0\u0CBF \u0CAE\u0CB0\u0C97\u0CB3\u0CBF\u0C97\u0CC6 \u0CA4\u0C82\u0CAA\u0CC1 \u0C97\u0C82\u0C9F\u0CC6\u0C97\u0CB3\u0CC1 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0C89\u0CA4\u0CCD\u0CA4\u0CAE \u0CA8\u0CC0\u0CB0\u0CC1 \u0CB9\u0CB0\u0CBF\u0CB5\u0CC1 \u0CAC\u0CC7\u0C95\u0CC1. \u0CAA\u0CC1\u0CA1\u0CBF \u0CB6\u0CBF\u0CB2\u0CC0\u0C82\u0CA7\u0CCD\u0CB0 \u0C8E\u0CB2\u0CC6\u0C97\u0CB3 \u0CAE\u0CC7\u0CB2\u0CC6 \u0CAA\u0CB0\u0CBF\u0CA3\u0CBE\u0CAE \u0CAC\u0CC0\u0CB0\u0CAC\u0CB9\u0CC1\u0CA6\u0CC1.','https://images.unsplash.com/photo-1528821128474-27f963b062bf?w=800')," +
            "('peach','Peach','\u0CAA\u0CC0\u0C9A\u0CCD','Temperate','Peaches prefer sunny locations. Bacterial spot can damage leaves and fruit.','\u0CAA\u0CC0\u0C9A\u0CCD \u0CB9\u0CA3\u0CCD\u0CA3\u0CC1 \u0CB8\u0CC2\u0CB0\u0CCD\u0CAF\u0CA8 \u0CB8\u0CCD\u0CA5\u0CB3\u0C97\u0CB3\u0CA8\u0CCD\u0CA8\u0CC1 \u0C87\u0CB7\u0CCD\u0C9F\u0CAA\u0CA1\u0CC1\u0CA4\u0CCD\u0CA4\u0CA6\u0CC6. \u0CAC\u0CCD\u0CAF\u0CBE\u0C95\u0CCD\u0C9F\u0CC0\u0CB0\u0CBF\u0CAF\u0CBE \u0C95\u0CB2\u0CC6 \u0C8E\u0CB2\u0CC6\u0C97\u0CB3\u0CC1 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0CB9\u0CA3\u0CCD\u0CA3\u0CC1\u0C97\u0CB3\u0CBF\u0C97\u0CC6 \u0CB9\u0CBE\u0CA8\u0CBF \u0CAE\u0CBE\u0CA1\u0CAC\u0CB9\u0CC1\u0CA6\u0CC1.','https://images.unsplash.com/photo-1595743825637-cdafc8ad4173?w=800')," +
            "('bell_pepper','Bell Pepper','\u0CA6\u0CCA\u0CA3\u0CCD\u0CA3\u0CC6 \u0CAE\u0CC6\u0CA3\u0CB8\u0CBF\u0CA8\u0C95\u0CBE\u0CAF\u0CBF','Warm season','Bell peppers need warmth and consistent moisture. Bacterial spot is a common issue.','\u0CA6\u0CCA\u0CA3\u0CCD\u0CA3\u0CC6 \u0CAE\u0CC6\u0CA3\u0CB8\u0CBF\u0CA8\u0C95\u0CBE\u0CAF\u0CBF\u0C97\u0CC6 \u0C89\u0CB7\u0CCD\u0CA3\u0CA4\u0CC6 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0CB8\u0CCD\u0CA5\u0CBF\u0CB0 \u0CA4\u0CC7\u0CB5\u0CBE\u0C82\u0CB6 \u0CAC\u0CC7\u0C95\u0CC1. \u0CAC\u0CCD\u0CAF\u0CBE\u0C95\u0CCD\u0C9F\u0CC0\u0CB0\u0CBF\u0CAF\u0CBE \u0C95\u0CB2\u0CC6 \u0CB8\u0CBE\u0CAE\u0CBE\u0CA8\u0CCD\u0CAF \u0CB8\u0CAE\u0CB8\u0CCD\u0CAF\u0CC6.','https://images.unsplash.com/photo-1563565375-f3fdfdbefa83?w=800')," +
            "('strawberry','Strawberry','\u0CB8\u0CCD\u0C9F\u0CCD\u0CB0\u0CBE\u0CAC\u0CC6\u0CB0\u0CBF','Cool season','Strawberries need well-drained soil and sunlight. Leaf scorch can reduce yield.','\u0CB8\u0CCD\u0C9F\u0CCD\u0CB0\u0CBE\u0CAC\u0CC6\u0CB0\u0CBF\u0C97\u0CC6 \u0C9A\u0CC6\u0CA8\u0CCD\u0CA8\u0CBE\u0C97\u0CBF \u0CA8\u0CC0\u0CB0\u0CC1 \u0CB9\u0CB0\u0CBF\u0CAF\u0CC1\u0CB5 \u0CAE\u0CA3\u0CCD\u0CA3\u0CC1 \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0CB8\u0CC2\u0CB0\u0CCD\u0CAF\u0CA8 \u0CAC\u0CC6\u0CB3\u0C95\u0CC1 \u0CAC\u0CC7\u0C95\u0CC1. \u0C8E\u0CB2\u0CC6 \u0CB8\u0CC1\u0C9F\u0CCD\u0C9F\u0CC1 \u0C87\u0CB3\u0CC1\u0CB5\u0CB0\u0CBF\u0CAF\u0CA8\u0CCD\u0CA8\u0CC1 \u0C95\u0CA1\u0CBF\u0CAE\u0CC6 \u0CAE\u0CBE\u0CA1\u0CAC\u0CB9\u0CC1\u0CA6\u0CC1.','https://images.unsplash.com/photo-1464965911861-746a04b4bca6?w=800')," +
            "('rice','Rice','\u0C85\u0C95\u0CCD\u0C95\u0CBF','Kharif','Rice is a staple crop grown in flooded fields. Monitor water levels and nutrient balance.','\u0C85\u0C95\u0CCD\u0C95\u0CBF \u0CA8\u0CC0\u0CB0\u0CC1 \u0CA8\u0CBF\u0C82\u0CA4 \u0CB9\u0CCA\u0CB2\u0C97\u0CB3\u0CB2\u0CCD\u0CB2\u0CBF \u0CAC\u0CC6\u0CB3\u0CC6\u0CAF\u0CC1\u0CB5 \u0CAA\u0CCD\u0CB0\u0CAE\u0CC1\u0C96 \u0CAC\u0CC6\u0CB3\u0CC6. \u0CA8\u0CC0\u0CB0\u0CBF\u0CA8 \u0CAE\u0C9F\u0CCD\u0C9F \u0CAE\u0CA4\u0CCD\u0CA4\u0CC1 \u0CAA\u0CCB\u0CB7\u0C95\u0CBE\u0C82\u0CB6 \u0CB8\u0CAE\u0CA4\u0CCB\u0CB2\u0CA8\u0CB5\u0CA8\u0CCD\u0CA8\u0CC1 \u0C97\u0CAE\u0CA8\u0CBF\u0CB8\u0CBF.','https://images.unsplash.com/photo-1536304993881-ff6e9eefa2a6?w=800') " +
            "ON DUPLICATE KEY UPDATE name_en=VALUES(name_en), name_kn=VALUES(name_kn), season=VALUES(season), description_en=VALUES(description_en), description_kn=VALUES(description_kn), image_url=VALUES(image_url)";
        try {
            st.executeUpdate(seed);
        } catch (SQLException e) {
            log.warn("Could not seed crops: {}", e.getMessage());
        }
    }

    private String serverUrl(String jdbcUrl) {
        // jdbc:mysql://localhost:3306/krishinetra?params -> jdbc:mysql://localhost:3306/?params
        int scheme = jdbcUrl.indexOf("://");
        if (scheme < 0) return jdbcUrl;
        int slash = jdbcUrl.indexOf('/', scheme + 3);
        if (slash < 0) return jdbcUrl;
        int q = jdbcUrl.indexOf('?', slash);
        String params = q >= 0 ? jdbcUrl.substring(q) : "";
        return jdbcUrl.substring(0, slash + 1) + params;
    }

    private String databaseName(String jdbcUrl) {
        int scheme = jdbcUrl.indexOf("://");
        if (scheme < 0) return "krishinetra";
        int slash = jdbcUrl.indexOf('/', scheme + 3);
        if (slash < 0) return "krishinetra";
        int q = jdbcUrl.indexOf('?', slash);
        String name = q >= 0 ? jdbcUrl.substring(slash + 1, q) : jdbcUrl.substring(slash + 1);
        return name.isBlank() ? "krishinetra" : name;
    }
}

