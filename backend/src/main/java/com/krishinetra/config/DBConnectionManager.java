package com.krishinetra.config;

import com.krishinetra.exception.DatabaseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central JDBC connection manager.
 * Demonstrates Core JDBC: DriverManager, Connection, SQLException handling.
 * Uses static driver initialization and final configuration values (set via constructor).
 */
@Component
public class DBConnectionManager {
    // static: shared driver-loaded flag for the whole application
    private static boolean driverLoaded = false;

    // final: configuration is immutable after construction (encapsulation)
    private final String url;
    private final String username;
    private final String password;
    private final String driverClass;

    public DBConnectionManager(
            @Value("${db.url}") String url,
            @Value("${db.username}") String username,
            @Value("${db.password}") String password,
            @Value("${db.driver}") String driverClass) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.driverClass = driverClass;
        loadDriver();
    }

    private static synchronized void loadDriverOnce(String driverClass) {
        if (!driverLoaded) {
            try {
                Class.forName(driverClass); // explicit JDBC driver loading
                driverLoaded = true;
            } catch (ClassNotFoundException e) {
                throw new DatabaseException("MySQL JDBC Driver not found: " + driverClass, e);
            }
        }
    }

    private void loadDriver() {
        loadDriverOnce(this.driverClass);
    }

    /**
     * Returns a new JDBC Connection. Caller must close it (try-with-resources).
     */
    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to MySQL database. Check db.url/username/password.", e);
        }
    }

    public String getUrl() { return url; }
}
