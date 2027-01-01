package com.pcstore.dao;

import java.sql.SQLException;
import java.util.Map;

public final class ProfileDAO {
    public Map<String,Object> account(long id) throws SQLException {
        var rows = JdbcExecutor.query("""
            SELECT e.employee_code, e.full_name, e.username, e.phone, e.email,
                   e.[role], e.status, s.store_name
            FROM dbo.employees e LEFT JOIN dbo.stores s ON e.store_id = s.store_id
            WHERE e.employee_id = ?
            """, id);
        if (rows.isEmpty()) throw new IllegalArgumentException("Không tìm thấy tài khoản.");
        return rows.get(0);
    }

    public Map<String,Object> store(long id) throws SQLException {
        var rows = JdbcExecutor.query("""
            SELECT store_code, store_name, phone, address, is_active
            FROM dbo.stores WHERE store_id = ?
            """, id);
        if (rows.isEmpty()) throw new IllegalArgumentException("Không tìm thấy cửa hàng.");
        return rows.get(0);
    }

    public int saveStore(long id, String name, String phone, String address,
                         boolean active) throws SQLException {
        return JdbcExecutor.update("""
            UPDATE dbo.stores SET store_name=?, phone=?, address=?, is_active=?
            WHERE store_id=?
            """, name, phone, address, active, id);
    }

    public String currentHash(long id) throws SQLException {
        var rows = JdbcExecutor.query("""
            SELECT password_hash FROM dbo.employees WHERE employee_id=? AND status=N'ACTIVE'
            """, id);
        if (rows.isEmpty()) throw new SecurityException("Tài khoản không hoạt động.");
        return (String) rows.get(0).get("password_hash");
    }

    public int replaceHash(long id, String oldHash, String newHash) throws SQLException {
        return JdbcExecutor.update("""
            UPDATE dbo.employees SET password_hash=?
            WHERE employee_id=? AND status=N'ACTIVE' AND password_hash=?
            """, newHash, id, oldHash);
    }
}
