package com.pcstore.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Central SQL Server connection. Credentials are read from Properties/db.properties. */
public final class DatabaseConnection {
    private static final String CONFIG_OVERRIDE = "pcstore.config";
    private static volatile Properties cachedProperties;

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        Properties config = loadProperties();
        String url = config.getProperty("db.url", "").trim();
        String user = config.getProperty("db.user", "").trim();
        String password = config.getProperty("db.password", "");

        if (url.isEmpty()) {
            throw new SQLException("Thiếu db.url. Hãy sao chép Properties/db.properties.example thành Properties/db.properties và cấu hình SQL Server.");
        }
        if ("CHANGE_ME".equals(password) || password.isBlank()) {
            throw new SQLException("Chưa cấu hình db.password trong Properties/db.properties.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static synchronized void reloadConfiguration() {
        cachedProperties = null;
    }

    private static Properties loadProperties() throws SQLException {
        if (cachedProperties != null) return cachedProperties;
        Properties p = new Properties();
        String override = System.getProperty(CONFIG_OVERRIDE);
        Path configPath = override == null || override.isBlank()
                ? Path.of("Properties", "db.properties")
                : Path.of(override);
        if (!Files.exists(configPath)) {
            throw new SQLException("Không tìm thấy cấu hình " + configPath.toAbsolutePath()
                    + ". Hãy tạo Properties/db.properties từ file .example.");
        }
        try (InputStream in = Files.newInputStream(configPath)) {
            p.load(in);
        } catch (IOException ex) {
            throw new SQLException("Không đọc được file cấu hình: " + configPath.toAbsolutePath(), ex);
        }
        cachedProperties = p;
        return cachedProperties;
    }
}
