package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class SupplierDAO {
    public List<Map<String, Object>> findAll() throws SQLException {
        return JdbcExecutor.query("SELECT supplier_id,supplier_code,supplier_name,phone,email,address,status FROM dbo.suppliers ORDER BY supplier_name");
    }
}
