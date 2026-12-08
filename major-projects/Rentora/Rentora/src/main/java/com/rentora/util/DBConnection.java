package com.rentora.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/rentora?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final Properties FILE_PROPS = loadProperties();

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver not found on classpath", e);
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Warning: could not load db.properties: " + e.getMessage());
        }
        return props;
    }

    private static String resolveSetting(String envKey, String propKey, String fallback) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String propVal = FILE_PROPS.getProperty(propKey);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        return fallback;
    }

    /**
     * Opens a new JDBC connection and propagates SQLException instead of returning
     * null.
     */
    public static Connection openConnection() throws SQLException {
        String url = resolveSetting("RENTORA_DB_URL", "db.url", DEFAULT_URL);
        String username = resolveSetting("RENTORA_DB_USER", "db.username", "");
        String password = resolveSetting("RENTORA_DB_PASSWORD", "db.password", "");
        if (username.isEmpty()) {
            throw new SQLException("Database username is not configured (set RENTORA_DB_USER or db.properties).");
        }
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Compatibility wrapper for standalone CLI Test* utilities.
     */
    public static Connection getConnection() {
        try {
            return openConnection();
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            return null;
        }
    }
}
