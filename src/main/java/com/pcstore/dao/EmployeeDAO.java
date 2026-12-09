package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class EmployeeDAO {
    public List<Map<String, Object>> findAll() throws SQLException {
        return JdbcExecutor.query("SELECT e.employee_id,e.employee_code,e.full_name,e.username,e.email,e.phone,e.role,e.status,e.store_id,s.store_name,e.created_at FROM dbo.employees e LEFT JOIN dbo.stores s ON s.store_id=e.store_id ORDER BY e.full_name");
    }
}
