package com.pcstore.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Central SQL Server connection.
 * Local credentials are read from Properties/db.properties and never committed.
 */
public final class DatabaseConnection {
    private static final String CONFIG_OVERRIDE = "pcstore.config";
    private static final String CONFIG_FILE = "db.properties";
    private static final String EXAMPLE_FILE = "db.properties.example";
    private static volatile Properties cachedProperties;

    private DatabaseConnection() { }

    /** Raised for missing or incomplete local SQL Server configuration. */
    public static final class ConfigurationException extends SQLException {
        private final Path configPath;

        public ConfigurationException(String message, Path configPath) {
            super(message);
            this.configPath = configPath;
        }

        public ConfigurationException(String message, Path configPath, Throwable cause) {
            super(message, cause);
            this.configPath = configPath;
        }

        public Path getConfigPath() {
            return configPath;
        }
    }

    public static Connection getConnection() throws SQLException {
        Properties config = loadProperties();
        String url = config.getProperty("db.url").trim();
        String user = config.getProperty("db.user", "").trim();
        String password = config.getProperty("db.password");
        return DriverManager.getConnection(url, user, password);
    }

    /** Clears cached settings so edits made in the local properties file take effect. */
    public static synchronized void reloadConfiguration() {
        cachedProperties = null;
    }

    /** Returns the active local configuration path without exposing any credential. */
    public static Path getConfigurationPath() {
        String override = System.getProperty(CONFIG_OVERRIDE);
        return override == null || override.isBlank()
                ? Path.of("Properties", CONFIG_FILE)
                : Path.of(override);
    }

    private static Properties loadProperties() throws SQLException {
        if (cachedProperties != null) return cachedProperties;

        Path configPath = getConfigurationPath();
        if (!Files.exists(configPath)) {
            createLocalConfigurationFromExample(configPath);
        }
        if (!Files.isRegularFile(configPath)) {
            throw new ConfigurationException(
                    "Đường dẫn cấu hình không phải là tệp: " + configPath.toAbsolutePath(),
                    configPath);
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
        } catch (IOException ex) {
            throw new ConfigurationException(
                    "Không đọc được file cấu hình: " + configPath.toAbsolutePath(),
                    configPath, ex);
        }

        String url = properties.getProperty("db.url", "").trim();
        if (url.isEmpty()) {
            throw new ConfigurationException(
                    "File db.properties chưa có db.url. Hãy nhập JDBC URL của SQL Server.",
                    configPath);
        }

        String password = properties.getProperty("db.password", "");
        if (password.isBlank() || "CHANGE_ME".equals(password.trim())) {
            throw new ConfigurationException(
                    "File db.properties vẫn đang dùng mật khẩu mẫu CHANGE_ME. "
                            + "Hãy nhập db.user và db.password của SQL Server rồi lưu file.",
                    configPath);
        }

        cachedProperties = properties;
        return cachedProperties;
    }

    /**
     * Creates an ignored local configuration from the checked-in example.
     * Credentials are deliberately not guessed or filled automatically.
     */
    private static void createLocalConfigurationFromExample(Path configPath) throws SQLException {
        Path examplePath = configPath.resolveSibling(EXAMPLE_FILE);
        if (!Files.isRegularFile(examplePath)) {
            examplePath = Path.of("Properties", EXAMPLE_FILE);
        }

        if (!Files.isRegularFile(examplePath)) {
            throw new ConfigurationException(
                    "Không tìm thấy file cấu hình " + configPath.toAbsolutePath()
                            + " và cũng không tìm thấy file mẫu Properties/" + EXAMPLE_FILE
                            + ". Hãy tải đầy đủ thư mục Properties từ repository.",
                    configPath);
        }

        try {
            Path absoluteConfig = configPath.toAbsolutePath().normalize();
            Path parent = absoluteConfig.getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.copy(examplePath, absoluteConfig, StandardCopyOption.COPY_ATTRIBUTES);
        } catch (java.nio.file.FileAlreadyExistsException ignored) {
            // Another application instance created the local file at the same time.
        } catch (IOException ex) {
            throw new ConfigurationException(
                    "Không thể tự tạo file cấu hình tại " + configPath.toAbsolutePath()
                            + ". Hãy sao chép Properties/" + EXAMPLE_FILE
                            + " thành Properties/" + CONFIG_FILE + " thủ công.",
                    configPath, ex);
        }

        throw new ConfigurationException(
                "Ứng dụng vừa tạo file cấu hình SQL Server tại:\n"
                        + configPath.toAbsolutePath()
                        + "\n\nHãy mở file này, nhập db.user và db.password của SQL Server "
                        + "(thay CHANGE_ME), lưu lại rồi quay về ứng dụng và thử lại. "
                        + "File db.properties chỉ nằm trên máy bạn và đã được Git ignore.",
                configPath);
    }
}
