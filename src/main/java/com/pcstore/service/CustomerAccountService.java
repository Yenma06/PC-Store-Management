package com.pcstore.service;

import com.pcstore.dao.JdbcExecutor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Authentication and self-registration for the customer storefront.
 * Employee accounts remain provisioned by an administrator.
 */
public class CustomerAccountService {
    public record LoginResult(boolean customer, long accountId, long storeId,
                              String fullName, String role) { }

    public static class AccountException extends SQLException {
        public AccountException(String message) {
            super(message);
        }

        public AccountException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public LoginResult loginCustomer(String username, char[] password) throws SQLException {
        String normalizedUsername = normalizeUsername(username);
        if (normalizedUsername.isEmpty() || password == null || password.length == 0) {
            return null;
        }

        List<Map<String, Object>> rows = JdbcExecutor.query(
                "SELECT ca.customer_account_id, ca.customer_id, ca.password_hash, ca.status, "
                        + "c.display_name "
                        + "FROM dbo.customer_accounts ca "
                        + "INNER JOIN dbo.customers c ON c.customer_id = ca.customer_id "
                        + "WHERE ca.username = ?",
                normalizedUsername);

        if (rows.isEmpty()) return null;
        Map<String, Object> account = rows.get(0);
        if (!"ACTIVE".equalsIgnoreCase(stringValue(account, "status"))) {
            throw new AccountException("Tài khoản khách hàng đang bị khóa. Vui lòng liên hệ cửa hàng.");
        }

        String storedHash = stringValue(account, "password_hash");
        if (storedHash == null || storedHash.isBlank()) {
            throw new AccountException("Tài khoản chưa có mật khẩu hợp lệ. Vui lòng liên hệ cửa hàng.");
        }
        if (!PasswordService.verify(password, storedHash)) return null;

        long accountId = numberValue(account, "customer_account_id");
        long customerId = numberValue(account, "customer_id");
        JdbcExecutor.update(
                "UPDATE dbo.customer_accounts SET last_login_at = SYSDATETIME() "
                        + "WHERE customer_account_id = ? AND status = N'ACTIVE'",
                accountId);

        return new LoginResult(true, customerId, -1L,
                stringValue(account, "display_name"), "CUSTOMER");
    }

    public LoginResult loginEmployee(String username, char[] password) throws SQLException {
        String normalizedUsername = normalizeUsername(username);
        if (normalizedUsername.isEmpty() || password == null || password.length == 0) {
            return null;
        }

        List<Map<String, Object>> rows = JdbcExecutor.query(
                "SELECT employee_id, store_id, full_name, [role], status, password_hash "
                        + "FROM dbo.employees WHERE username = ?",
                normalizedUsername);

        if (rows.isEmpty()) return null;
        Map<String, Object> account = rows.get(0);
        if (!"ACTIVE".equalsIgnoreCase(stringValue(account, "status"))) {
            throw new AccountException("Tài khoản nhân viên đang bị khóa. Vui lòng liên hệ quản trị viên.");
        }

        String storedHash = stringValue(account, "password_hash");
        if (storedHash == null || storedHash.isBlank()) {
            throw new AccountException(
                    "Tài khoản nhân viên chưa được thiết lập mật khẩu. Vui lòng liên hệ quản trị viên.");
        }
        if (!PasswordService.verify(password, storedHash)) return null;

        Object storeValue = account.get("store_id");
        if (!(storeValue instanceof Number storeNumber) || storeNumber.longValue() <= 0) {
            throw new AccountException(
                    "Tài khoản nhân viên chưa được gán chi nhánh. Vui lòng liên hệ quản trị viên.");
        }

        return new LoginResult(false, numberValue(account, "employee_id"),
                storeNumber.longValue(), stringValue(account, "full_name"),
                stringValue(account, "role"));
    }

    /**
     * Creates the customer profile and login credentials atomically.
     * Passwords are stored only as PBKDF2 hashes, never as plain text.
     */
    public void registerCustomer(String fullName, String phone, String email,
                                 String address, String username, char[] password) throws SQLException {
        String normalizedName = requiredText(fullName, "Họ và tên");
        String normalizedPhone = requiredText(phone, "Số điện thoại");
        String normalizedEmail = requiredText(email, "Email").toLowerCase(Locale.ROOT);
        String normalizedAddress = requiredText(address, "Địa chỉ nhận hàng");
        String normalizedUsername = normalizeUsername(username);

        validateCustomerInput(normalizedName, normalizedPhone, normalizedEmail,
                normalizedAddress, normalizedUsername, password);

        String passwordHash = PasswordService.hash(password);
        String customerCode = "KH" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);

        try {
            JdbcExecutor.inTransaction(connection -> {
                List<Map<String, Object>> usernameMatches = JdbcExecutor.query(connection,
                        "SELECT TOP (1) customer_account_id FROM dbo.customer_accounts WHERE username = ?",
                        normalizedUsername);
                if (!usernameMatches.isEmpty()) {
                    throw new AccountException("Tên đăng nhập đã được sử dụng. Hãy chọn tên khác.");
                }

                List<Map<String, Object>> contactMatches = JdbcExecutor.query(connection,
                        "SELECT TOP (1) customer_id FROM dbo.customers "
                                + "WHERE phone = ? OR LOWER(email) = LOWER(?)",
                        normalizedPhone, normalizedEmail);
                if (!contactMatches.isEmpty()) {
                    throw new AccountException(
                            "Số điện thoại hoặc email đã tồn tại trong hệ thống. Vui lòng kiểm tra lại.");
                }

                long customerId;
                String insertCustomer = "INSERT INTO dbo.customers "
                        + "(customer_code, customer_type, display_name, phone, email, address) "
                        + "VALUES (?, N'INDIVIDUAL', ?, ?, ?, ?)";

                try (PreparedStatement statement = connection.prepareStatement(
                        insertCustomer, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, customerCode);
                    statement.setString(2, normalizedName);
                    statement.setString(3, normalizedPhone);
                    statement.setString(4, normalizedEmail);
                    statement.setString(5, normalizedAddress);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Không thể tạo hồ sơ khách hàng.");
                    }
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không lấy được mã khách hàng vừa tạo.");
                        }
                        customerId = keys.getLong(1);
                    }
                }

                JdbcExecutor.update(connection,
                        "INSERT INTO dbo.customer_accounts (customer_id, username, password_hash, status) "
                                + "VALUES (?, ?, ?, N'ACTIVE')",
                        customerId, normalizedUsername, passwordHash);
                return null;
            });
        } catch (SQLException ex) {
            String sqlState = ex.getSQLState();
            if (sqlState != null && sqlState.startsWith("23")) {
                throw new AccountException(
                        "Tên đăng nhập, email hoặc số điện thoại đã được sử dụng. Vui lòng kiểm tra lại.", ex);
            }
            throw ex;
        }
    }

    private static void validateCustomerInput(String fullName, String phone, String email,
                                              String address, String username, char[] password) {
        if (fullName.length() > 180) {
            throw new IllegalArgumentException("Họ và tên không được vượt quá 180 ký tự.");
        }
        if (phone.length() > 30 || phone.replaceAll("\\D", "").length() < 9
                || phone.replaceAll("\\D", "").length() > 12) {
            throw new IllegalArgumentException("Số điện thoại phải có từ 9 đến 12 chữ số.");
        }
        if (email.length() > 150
                || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Địa chỉ email không hợp lệ.");
        }
        if (address.length() > 255) {
            throw new IllegalArgumentException("Địa chỉ nhận hàng không được vượt quá 255 ký tự.");
        }
        if (username.length() < 4 || username.length() > 60
                || !username.matches("[a-z0-9._-]+")) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập phải dài 4–60 ký tự, chỉ gồm chữ không dấu, số, dấu chấm, gạch dưới hoặc gạch ngang.");
        }
        if (password == null || password.length < 8 || password.length > 128) {
            throw new IllegalArgumentException("Mật khẩu phải có từ 8 đến 128 ký tự.");
        }
    }

    private static String requiredText(String value, String label) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập " + label.toLowerCase(Locale.ROOT) + ".");
        }
        return normalized;
    }

    private static String normalizeUsername(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private static String stringValue(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value == null ? null : value.toString();
    }

    private static long numberValue(Map<String, Object> row, String key) throws SQLException {
        Object value = row.get(key);
        if (value instanceof Number number) return number.longValue();
        if (value != null) {
            try {
                return Long.parseLong(value.toString());
            } catch (NumberFormatException ex) {
                throw new SQLException("Dữ liệu tài khoản không hợp lệ.", ex);
            }
        }
        throw new SQLException("Thiếu dữ liệu tài khoản: " + key);
    }
}
