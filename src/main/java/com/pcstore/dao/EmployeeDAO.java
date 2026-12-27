package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Employee account persistence for M1.
 * No customer records or inventory mutations are handled here.
 */
public class EmployeeDAO {

    public List<Map<String, Object>> findAll() throws SQLException {
        return JdbcExecutor.query(
                """
                SELECT e.employee_id, e.employee_code, e.full_name, e.username,
                       e.email, e.phone, e.role, e.status, e.store_id,
                       COALESCE(s.store_name, N'Chưa phân cửa hàng') AS store_name,
                       e.created_at
                FROM dbo.employees e
                LEFT JOIN dbo.stores s ON s.store_id = e.store_id
                ORDER BY e.created_at DESC, e.employee_id DESC
                """);
    }

    public Map<String, Object> findSummary() throws SQLException {
        List<Map<String, Object>> rows = JdbcExecutor.query(
                """
                SELECT COUNT_BIG(1) AS total_count,
                       COALESCE(SUM(CASE WHEN status = N'ACTIVE' THEN 1 ELSE 0 END), 0) AS active_count,
                       COALESCE(SUM(CASE WHEN status = N'LOCKED' THEN 1 ELSE 0 END), 0) AS locked_count
                FROM dbo.employees
                """);
        return rows.isEmpty() ? Map.of() : rows.get(0);
    }

    public List<Map<String, Object>> findStores() throws SQLException {
        return JdbcExecutor.query(
                """
                SELECT store_id, store_code, store_name, is_active
                FROM dbo.stores
                WHERE is_active = 1
                ORDER BY store_name
                """);
    }

    public boolean isEmployeeCodeTaken(String employeeCode, long exceptEmployeeId)
            throws SQLException {
        List<Map<String, Object>> rows = JdbcExecutor.query(
                """
                SELECT COUNT_BIG(1) AS match_count
                FROM dbo.employees
                WHERE employee_code = ? AND employee_id <> ?
                """,
                employeeCode, exceptEmployeeId);
        return !rows.isEmpty() && ((Number) rows.get(0).get("match_count")).longValue() > 0;
    }

    public boolean isUsernameTaken(String username, long exceptEmployeeId)
            throws SQLException {
        List<Map<String, Object>> rows = JdbcExecutor.query(
                """
                SELECT COUNT_BIG(1) AS match_count
                FROM dbo.employees
                WHERE username = ? AND employee_id <> ?
                """,
                username, exceptEmployeeId);
        return !rows.isEmpty() && ((Number) rows.get(0).get("match_count")).longValue() > 0;
    }

    public void insertEmployee(
            String employeeCode, String fullName, String username, String passwordHash,
            String email, String phone, String role, long storeId) throws SQLException {
        JdbcExecutor.update(
                """
                INSERT INTO dbo.employees
                    (employee_code, full_name, username, password_hash, email, phone,
                     [role], store_id, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, N'ACTIVE')
                """,
                employeeCode, fullName, username, passwordHash, email, phone, role, storeId);
    }

    public void updateEmployee(
            long employeeId, String employeeCode, String fullName, String username,
            String email, String phone, String role, long storeId, String status,
            String passwordHash) throws SQLException {
        if (passwordHash == null || passwordHash.isBlank()) {
            updateOne(
                    """
                    UPDATE dbo.employees
                    SET employee_code = ?, full_name = ?, username = ?, email = ?,
                        phone = ?, [role] = ?, store_id = ?, status = ?
                    WHERE employee_id = ?
                    """,
                    employeeCode, fullName, username, email, phone, role, storeId,
                    status, employeeId);
        } else {
            updateOne(
                    """
                    UPDATE dbo.employees
                    SET employee_code = ?, full_name = ?, username = ?, email = ?,
                        phone = ?, [role] = ?, store_id = ?, status = ?, password_hash = ?
                    WHERE employee_id = ?
                    """,
                    employeeCode, fullName, username, email, phone, role, storeId,
                    status, passwordHash, employeeId);
        }
    }

    public void updateStatus(long employeeId, String status) throws SQLException {
        updateOne(
                "UPDATE dbo.employees SET status = ? WHERE employee_id = ?",
                status, employeeId);
    }
    private static void updateOne(String sql, Object... args) throws SQLException {
    if (JdbcExecutor.update(sql, args) != 1) {
        throw new SQLException("Không cập nhật được đúng một bản ghi.");
    }
}
}
