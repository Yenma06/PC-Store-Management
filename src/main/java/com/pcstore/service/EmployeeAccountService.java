package com.pcstore.service;

import com.pcstore.dao.JdbcExecutor;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Authenticates employee accounts provisioned by a store administrator. */
public final class EmployeeAccountService {
    public record LoginResult(long employeeId, long storeId, String fullName, String role) { }

    public static class AccountException extends SQLException {
        public AccountException(String message) { super(message); }
    }

    public LoginResult loginEmployee(String username, char[] password) throws SQLException {
        String normalizedUsername = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        if (normalizedUsername.isEmpty() || password == null || password.length == 0) return null;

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
            throw new AccountException("Tài khoản nhân viên chưa được thiết lập mật khẩu. Vui lòng liên hệ quản trị viên.");
        }
        if (!PasswordService.verify(password, storedHash)) return null;

        long employeeId = numberValue(account, "employee_id");
        long storeId = numberValue(account, "store_id");
        if (employeeId <= 0) {
            throw new AccountException("Không xác định được mã nhân viên của tài khoản.");
        }
        if (storeId <= 0) {
            throw new AccountException("Tài khoản nhân viên chưa được gán cửa hàng. Vui lòng liên hệ quản trị viên.");
        }
        return new LoginResult(employeeId, storeId,
                stringValue(account, "full_name"), stringValue(account, "role"));
    }

    private static String stringValue(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value == null ? null : value.toString();
    }

    private static long numberValue(Map<String, Object> row, String key) throws SQLException {
        Object value = row.get(key);
        if (value instanceof Number number) return number.longValue();
        if (value != null) {
            try { return Long.parseLong(value.toString()); }
            catch (NumberFormatException ex) {
                throw new SQLException("Dữ liệu tài khoản nhân viên không hợp lệ.", ex);
            }
        }
        return -1L;
    }
}
