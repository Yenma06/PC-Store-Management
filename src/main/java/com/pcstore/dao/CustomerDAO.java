package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class CustomerDAO {
    public List<Map<String, Object>> search(String keyword) throws SQLException {
        String q = keyword == null || keyword.isBlank() ? "" : "%" + keyword.trim() + "%";
        return JdbcExecutor.query("SELECT customer_id, customer_code, customer_type, display_name, phone, email, address, tax_code, created_at FROM dbo.customers WHERE (? = N'' OR customer_code LIKE ? OR display_name LIKE ? OR phone LIKE ?) ORDER BY display_name", q, q, q, q);
    }

    public List<Map<String, Object>> purchaseHistory(long customerId) throws SQLException {
        return JdbcExecutor.query("SELECT order_id, order_code, order_date, subtotal, discount_amount, total_amount, payment_method, payment_status, order_status FROM dbo.sales_orders WHERE customer_id=? ORDER BY order_date DESC", customerId);
    }
}
