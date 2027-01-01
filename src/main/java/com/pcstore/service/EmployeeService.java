package com.pcstore.service;

import com.pcstore.config.AppSession;
import com.pcstore.dao.EmployeeDAO;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Set;

/** Validates and coordinates employee account management for M1. */
public final class EmployeeService {
    private static final Set<String> ROLES =
            Set.of("ADMIN", "SALES", "WAREHOUSE", "AFTERSALES");
    private static final Set<String> STATUSES = Set.of("ACTIVE", "LOCKED");
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    public List<Map<String, Object>> findAll() throws SQLException {
        requireAdmin();
        return employeeDAO.findAll();
    }

    public Map<String, Object> findSummary() throws SQLException {
        requireAdmin();
        return employeeDAO.findSummary();
    }

    public List<Map<String, Object>> findStores() throws SQLException {
        requireAdmin();
        return employeeDAO.findStores();
    }

    public void create(
            String employeeCode, String fullName, String username, String email,
            String phone, String role, long storeId, char[] password) throws SQLException {
        requireAdmin();
        String code = normalizeCode(employeeCode);
        String name = required(fullName, "Họ và tên");
        String login = normalizeUsername(username);
        String normalizedEmail = optional(email);
        String normalizedPhone = optional(phone);
        validateCommon(code, name, login, normalizedEmail, normalizedPhone, role, storeId);

        if (password == null || password.length < 8) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 8 ký tự.");
        }
        if (employeeDAO.isEmployeeCodeTaken(code, -1L)) {
            throw new IllegalArgumentException("Mã nhân viên đã tồn tại.");
        }
        if (employeeDAO.isUsernameTaken(login, -1L)) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }

        employeeDAO.insertEmployee(code, name, login, PasswordService.hash(password),
                normalizedEmail, normalizedPhone, role, storeId);
    }

    public void update(
            long employeeId, String employeeCode, String fullName, String username,
            String email, String phone, String role, long storeId, String status,
            char[] newPassword) throws SQLException {
        requireAdmin();
        if (employeeId <= 0) {
            throw new IllegalArgumentException("Không xác định được nhân viên cần cập nhật.");
        }
        String code = normalizeCode(employeeCode);
        String name = required(fullName, "Họ và tên");
        String login = normalizeUsername(username);
        String normalizedEmail = optional(email);
        String normalizedPhone = optional(phone);
        validateCommon(code, name, login, normalizedEmail, normalizedPhone, role, storeId);
        if (status == null || !STATUSES.contains(status)) {
            throw new IllegalArgumentException("Trạng thái tài khoản không hợp lệ.");
        }
        if (employeeId == AppSession.getEmployeeId()
                && (!"ADMIN".equals(role) || storeId != AppSession.getStoreId()
                || !"ACTIVE".equals(status))) {
            throw new IllegalArgumentException(
                    "Không thể tự khóa, đổi vai trò hoặc chuyển cửa hàng của tài khoản đang đăng nhập.");
        }
        if (newPassword != null && newPassword.length > 0 && newPassword.length < 8) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 8 ký tự.");
        }
        if (employeeDAO.isEmployeeCodeTaken(code, employeeId)) {
            throw new IllegalArgumentException("Mã nhân viên đã được sử dụng.");
        }
        if (employeeDAO.isUsernameTaken(login, employeeId)) {
            throw new IllegalArgumentException("Tên đăng nhập đã được sử dụng.");
        }

        String passwordHash = newPassword == null || newPassword.length == 0
                ? null : PasswordService.hash(newPassword);
        employeeDAO.updateEmployee(employeeId, code, name, login, normalizedEmail,
                normalizedPhone, role, storeId, status, passwordHash);
    }

    public void setStatus(long employeeId, String status) throws SQLException {
        requireAdmin();
        if (employeeId <= 0 || !STATUSES.contains(status)) {
            throw new IllegalArgumentException("Thông tin trạng thái nhân viên không hợp lệ.");
        }
        if (employeeId == AppSession.getEmployeeId() && "LOCKED".equals(status)) {
            throw new IllegalArgumentException("Bạn không thể tự khóa tài khoản đang đăng nhập.");
        }
        employeeDAO.updateStatus(employeeId, status);
    }

    private static void requireAdmin() {
        if (!AppSession.isAuthenticated()
                || !"ADMIN".equalsIgnoreCase(AppSession.getRole())) {
            throw new SecurityException("Chỉ quản trị viên mới được quản lý tài khoản nhân viên.");
        }
    }

    private static void validateCommon(
            String code, String name, String username, String email,
            String phone, String role, long storeId) {
        if (code.isBlank() || code.length() > 20) {
            throw new IllegalArgumentException("Mã nhân viên không được để trống và tối đa 20 ký tự.");
        }
        if (name.isBlank() || name.length() > 150) {
            throw new IllegalArgumentException("Họ tên không được để trống và tối đa 150 ký tự.");
        }
        if (username.isBlank() || username.length() > 60
                || !username.matches("[a-z0-9._-]+")) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập tối đa 60 ký tự, chỉ gồm chữ thường, số, dấu chấm, gạch dưới hoặc gạch ngang.");
        }
        if (email != null && (email.length() > 150
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))) {
            throw new IllegalArgumentException("Địa chỉ email không hợp lệ.");
        }
        if (phone != null && (phone.length() > 30
                || !phone.matches("[0-9+() .-]{7,30}"))) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }
        if (role == null || !ROLES.contains(role)) {
            throw new IllegalArgumentException("Vai trò nhân viên không hợp lệ.");
        }
        if (storeId <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn cửa hàng.");
        }
    }

    private static String normalizeCode(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private static String normalizeUsername(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static String required(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " không được để trống.");
        }
        return value.trim();
    }

    private static String optional(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
