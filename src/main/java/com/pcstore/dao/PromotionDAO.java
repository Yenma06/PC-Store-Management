package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class PromotionDAO {
    public List<Map<String, Object>> findAll() throws SQLException {
        return JdbcExecutor.query("SELECT promotion_id,promotion_code,promotion_name,discount_type,discount_value,minimum_order_value,maximum_discount,start_at,end_at,note,status FROM dbo.promotions ORDER BY start_at DESC");
    }
    public List<Map<String, Object>> findActiveVouchers() throws SQLException {
        return JdbcExecutor.query("SELECT promotion_id,promotion_code,promotion_name,discount_type,discount_value,minimum_order_value,maximum_discount,start_at,end_at,status FROM dbo.promotions WHERE promotion_code IS NOT NULL AND status=N'ACTIVE' AND GETDATE() BETWEEN start_at AND end_at ORDER BY promotion_name");
    }
    public List<Map<String, Object>> findVoucherByCode(String code) throws SQLException {
        return JdbcExecutor.query("SELECT TOP 1 promotion_id,promotion_code,promotion_name,discount_type,discount_value,minimum_order_value,maximum_discount,start_at,end_at,status FROM dbo.promotions WHERE promotion_code=? AND status=N'ACTIVE' AND GETDATE() BETWEEN start_at AND end_at", code);
    }

    public List<Map<String, Object>> findActiveVoucherByCode(java.sql.Connection connection, String code)
            throws SQLException {
        return JdbcExecutor.query(connection,
                "SELECT TOP 1 promotion_id,promotion_code,promotion_name,discount_type,discount_value,"
                + "minimum_order_value,maximum_discount,start_at,end_at,status "
                + "FROM dbo.promotions WHERE promotion_code=? AND status=N'ACTIVE' "
                + "AND GETDATE() BETWEEN start_at AND end_at",
                code);
    }
}
