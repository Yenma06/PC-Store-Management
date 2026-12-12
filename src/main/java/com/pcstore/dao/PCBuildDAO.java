package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class PCBuildDAO {
    public List<Map<String, Object>> findByEmployee(long employeeId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT build_id,build_name,customer_id,employee_id,use_case,budget,total_amount,compatibility_note,created_at "
                + "FROM dbo.pc_builds WHERE employee_id=? ORDER BY created_at DESC",
                employeeId);
    }

    public List<Map<String, Object>> findByCustomer(long customerId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT build_id,build_name,customer_id,employee_id,use_case,budget,total_amount,compatibility_note,created_at "
                + "FROM dbo.pc_builds WHERE customer_id=? ORDER BY created_at DESC",
                customerId);
    }

    public List<Map<String, Object>> findItems(long buildId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT bi.build_item_id,bi.component_type,bi.quantity,p.product_id,p.sku,p.product_name,p.sale_price "
                + "FROM dbo.pc_build_items bi JOIN dbo.products p ON p.product_id=bi.product_id "
                + "WHERE bi.build_id=? ORDER BY bi.component_type",
                buildId);
    }
}
