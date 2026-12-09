package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class AfterSalesDAO {
    public List<Map<String, Object>> findWarranties(String keyword) throws SQLException {
        String q = keyword == null || keyword.isBlank() ? "" : "%" + keyword.trim() + "%";
        return JdbcExecutor.query("SELECT w.warranty_id,w.warranty_code,w.serial_number,w.start_date,w.end_date,w.status,w.note,p.sku,p.product_name,c.display_name AS customer_name,c.phone FROM dbo.warranty_cards w JOIN dbo.sales_order_items oi ON oi.order_item_id=w.order_item_id JOIN dbo.products p ON p.product_id=oi.product_id JOIN dbo.sales_orders o ON o.order_id=oi.order_id LEFT JOIN dbo.customers c ON c.customer_id=o.customer_id WHERE (? = N'' OR w.warranty_code LIKE ? OR w.serial_number LIKE ? OR c.phone LIKE ?) ORDER BY w.end_date", q, q, q, q);
    }
    public List<Map<String, Object>> findReturns() throws SQLException {
        return JdbcExecutor.query("SELECT r.return_id,r.return_code,r.order_id,o.order_code,r.customer_id,c.display_name AS customer_name,r.request_date,r.reason,r.status,r.note FROM dbo.return_requests r JOIN dbo.sales_orders o ON o.order_id=r.order_id LEFT JOIN dbo.customers c ON c.customer_id=r.customer_id ORDER BY r.request_date DESC");
    }
}
