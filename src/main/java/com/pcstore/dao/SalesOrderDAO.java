package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class SalesOrderDAO {
    public List<Map<String, Object>> findRecent(long storeId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT TOP 100 o.order_id,o.order_code,o.order_date,o.order_channel,"
                + "c.display_name AS customer_name,e.full_name AS employee_name,"
                + "o.subtotal,o.discount_amount,o.total_amount,o.payment_method,"
                + "o.payment_status,o.order_status "
                + "FROM dbo.sales_orders o "
                + "LEFT JOIN dbo.customers c ON c.customer_id=o.customer_id "
                + "LEFT JOIN dbo.employees e ON e.employee_id=o.employee_id "
                + "WHERE o.store_id=? ORDER BY o.order_date DESC",
                storeId);
    }

    public List<Map<String, Object>> findOrderItems(long orderId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT oi.order_item_id,p.sku,p.product_name,oi.quantity,oi.unit_price,oi.line_total "
                + "FROM dbo.sales_order_items oi "
                + "JOIN dbo.products p ON p.product_id=oi.product_id "
                + "WHERE oi.order_id=? ORDER BY oi.order_item_id",
                orderId);
    }
}
