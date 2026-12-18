package com.pcstore.config;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Properties;

/**
 * Central SQL Server connection.
 * Supports Windows Authentication and SQL Server Authentication.
 */
public final class DatabaseConnection {
    private static final String CONFIG_OVERRIDE = "pcstore.config";
    private static final String CONFIG_FILE = "db.properties";
    private static final String EXAMPLE_FILE = "db.properties.example";
    private static final String JDBC_DRIVER_VERSION = "13.6.2";
    private static volatile Properties cachedProperties;
    private static volatile boolean windowsAuthLibraryLoaded;

    private DatabaseConnection() { }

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
        String url = config.getProperty("db.url", "").trim();
        String authentication = config.getProperty("db.authentication", "sql")
                .trim().toLowerCase(Locale.ROOT);

        if ("windows".equals(authentication)) {
            loadWindowsAuthenticationLibrary();
            if (!url.toLowerCase(Locale.ROOT).contains("integratedsecurity=true")) {
                url += ";integratedSecurity=true";
            }
            // Important: do not pass empty db.user/db.password in Windows mode.
            return DriverManager.getConnection(url);
        }

        String user = config.getProperty("db.user", "").trim();
        String password = config.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Loads the Microsoft native authentication DLL that matches this JVM.
     * Maven copies both supported architectures to target/native during
     * process-resources. An existing copy on java.library.path/PATH is also accepted.
     */
    private static synchronized void loadWindowsAuthenticationLibrary() throws SQLException {
        if (windowsAuthLibraryLoaded) {
            return;
        }

        String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (!osName.contains("win")) {
            throw new SQLException(
                    "Windows Authentication requires Windows. Configure SQL Server Authentication "
                            + "or a supported Kerberos setup on this operating system.");
        }

        String architecture = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        final String archSuffix;
        if (architecture.contains("64")) {
            archSuffix = "x64";
        } else if (architecture.matches("x86|i[3-6]86")) {
            archSuffix = "x86";
        } else {
            throw new SQLException(
                    "Không xác định được kiến trúc Java (" + architecture
                            + "). Hãy dùng SQL Server Authentication hoặc JDK x64/x86 tương ứng.");
        }

        String libraryName = "mssql-jdbc_auth-" + JDBC_DRIVER_VERSION + "." + archSuffix + ".dll";
        Path library = findWindowsAuthenticationLibrary(libraryName);
        if (library == null) {
            throw new SQLException(
                    "Thiếu thư viện Windows Authentication " + libraryName
                            + ". Chạy mvn process-resources tại thư mục gốc project để Maven tải "
                            + "và chép thư viện vào target/native, sau đó khởi động lại ứng dụng.");
        }

        try {
            System.load(library.toAbsolutePath().normalize().toString());
            windowsAuthLibraryLoaded = true;
        } catch (UnsatisfiedLinkError | SecurityException ex) {
            throw new SQLException(
                    "Không thể nạp " + libraryName
                            + ". Hãy kiểm tra kiến trúc DLL phải khớp với JDK đang chạy.", ex);
        }
    }

    private static Path findWindowsAuthenticationLibrary(String libraryName) {
        Path bundled = Path.of("target", "native", libraryName).toAbsolutePath().normalize();
        if (Files.isRegularFile(bundled)) {
            return bundled;
        }

        String separator = File.pathSeparator;
        String javaLibraryPath = System.getProperty("java.library.path", "");
        String windowsPath = System.getenv("PATH");
        String searchPath = javaLibraryPath + separator + (windowsPath == null ? "" : windowsPath);

        for (String directory : searchPath.split(java.util.regex.Pattern.quote(separator))) {
            if (directory == null || directory.isBlank()) {
                continue;
            }
            try {
                Path candidate = Path.of(directory).resolve(libraryName).toAbsolutePath().normalize();
                if (Files.isRegularFile(candidate)) {
                    return candidate;
                }
            } catch (java.nio.file.InvalidPathException ignored) {
                // Ignore invalid PATH entries and continue with the remaining directories.
            }
        }
        return null;
    }

    public static synchronized void reloadConfiguration() {
        cachedProperties = null;
    }

    public static Path getConfigurationPath() {
        String override = System.getProperty(CONFIG_OVERRIDE);
        return override == null || override.isBlank()
                ? Path.of("Properties", CONFIG_FILE)
                : Path.of(override);
    }

    private static Properties loadProperties() throws SQLException {
        if (cachedProperties != null) {
            return cachedProperties;
        }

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

        String authentication = properties.getProperty("db.authentication", "sql")
                .trim().toLowerCase(Locale.ROOT);

        if (!"windows".equals(authentication) && !"sql".equals(authentication)) {
            throw new ConfigurationException(
                    "db.authentication chỉ nhận windows hoặc sql.",
                    configPath);
        }

        if ("sql".equals(authentication)) {
            String password = properties.getProperty("db.password", "");
            if (password.isBlank() || "CHANGE_ME".equals(password.trim())) {
                throw new ConfigurationException(
                        "Bạn đang chọn SQL Server Authentication nhưng chưa thiết lập db.password. "
                                + "Nếu SSMS dùng Windows Authentication, đặt db.authentication=windows.",
                        configPath);
            }
        }

        cachedProperties = properties;
        return cachedProperties;
    }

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
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.copy(examplePath, absoluteConfig, StandardCopyOption.COPY_ATTRIBUTES);
        } catch (java.nio.file.FileAlreadyExistsException ignored) {
            // Another application instance created the file concurrently.
        } catch (IOException ex) {
            throw new ConfigurationException(
                    "Không thể tự tạo file cấu hình tại " + configPath.toAbsolutePath(),
                    configPath, ex);
        }

        throw new ConfigurationException(
                "Ứng dụng vừa tạo file cấu hình tại:\n" + configPath.toAbsolutePath()
                        + "\nHãy giữ db.authentication=windows nếu SSMS của bạn dùng Windows Authentication.",
                configPath);
    }
}
