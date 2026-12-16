package com.pcstore.dao;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class AfterSalesDAO {
    private static final String WARRANTY_LIST = """
            SELECT w.warranty_id, w.warranty_code, w.serial_number, w.start_date, w.end_date,
                   w.status, w.note, o.order_code, p.sku, p.product_name,
                   c.display_name AS customer_name, c.phone
            FROM dbo.warranty_cards w
            JOIN dbo.sales_order_items oi ON oi.order_item_id = w.order_item_id
            JOIN dbo.sales_orders o ON o.order_id = oi.order_id
            JOIN dbo.products p ON p.product_id = oi.product_id
            LEFT JOIN dbo.customers c ON c.customer_id = o.customer_id
            """;
    private static final String RETURN_LIST = """
            SELECT r.return_id, r.return_code, r.order_id, o.order_code, r.customer_id,
                   c.display_name AS customer_name, r.request_date, r.reason, r.status, r.note
            FROM dbo.return_requests r
            JOIN dbo.sales_orders o ON o.order_id = r.order_id
            LEFT JOIN dbo.customers c ON c.customer_id = r.customer_id
            """;

    public List<Map<String, Object>> findWarranties(String keyword) throws SQLException {
        String q = keyword == null || keyword.isBlank() ? "" : "%" + keyword.trim() + "%";
        return JdbcExecutor.query("SELECT w.warranty_id,w.warranty_code,w.serial_number,w.start_date,w.end_date,w.status,w.note,p.sku,p.product_name,c.display_name AS customer_name,c.phone FROM dbo.warranty_cards w JOIN dbo.sales_order_items oi ON oi.order_item_id=w.order_item_id JOIN dbo.products p ON p.product_id=oi.product_id JOIN dbo.sales_orders o ON o.order_id=oi.order_id LEFT JOIN dbo.customers c ON c.customer_id=o.customer_id WHERE (? = N'' OR w.warranty_code LIKE ? OR w.serial_number LIKE ? OR c.phone LIKE ?) ORDER BY w.end_date", q, q, q, q);
    }
    public List<Map<String, Object>> findReturns() throws SQLException {
        return JdbcExecutor.query("SELECT r.return_id,r.return_code,r.order_id,o.order_code,r.customer_id,c.display_name AS customer_name,r.request_date,r.reason,r.status,r.note FROM dbo.return_requests r JOIN dbo.sales_orders o ON o.order_id=r.order_id LEFT JOIN dbo.customers c ON c.customer_id=r.customer_id ORDER BY r.request_date DESC");
    }

    public List<Map<String, Object>> findStoreWarranties(long storeId, String keyword) throws SQLException {
        String escaped = keyword.replace("!", "!!").replace("%", "!%")
                .replace("_", "!_").replace("[", "![");
        String filter = "%" + escaped + "%";
        return JdbcExecutor.query(WARRANTY_LIST + """
                WHERE o.store_id = ? AND (? = N'' OR w.warranty_code LIKE ? ESCAPE N'!'
                    OR w.serial_number LIKE ? ESCAPE N'!' OR c.phone LIKE ? ESCAPE N'!')
                ORDER BY w.end_date, w.warranty_id
                """, storeId, keyword, filter, filter, filter);
    }

    public List<Map<String, Object>> findCustomerWarranties(long customerId) throws SQLException {
        return JdbcExecutor.query(WARRANTY_LIST + """
                WHERE o.customer_id = ? ORDER BY w.end_date, w.warranty_id
                """, customerId);
    }

    public List<Map<String, Object>> findSoldItems(long storeId, String orderCode) throws SQLException {
        return JdbcExecutor.query("""
                SELECT i.order_item_id, o.order_code, p.sku, p.product_name, i.quantity
                FROM dbo.sales_order_items i
                JOIN dbo.sales_orders o ON o.order_id = i.order_id
                JOIN dbo.products p ON p.product_id = i.product_id
                WHERE o.store_id = ? AND o.order_code = ? AND o.payment_status = N'PAID'
                    AND o.order_status <> N'CANCELLED'
                ORDER BY i.order_item_id
                """, storeId, orderCode);
    }

    public int insertWarranty(long storeId, long orderItemId, String code, String serial,
                              Date start, Date end, String note) throws SQLException {
        return JdbcExecutor.update("""
                INSERT INTO dbo.warranty_cards (warranty_code, order_item_id, serial_number,
                                                start_date, end_date, note)
                SELECT ?, i.order_item_id, ?, ?, ?, ?
                FROM dbo.sales_order_items i
                JOIN dbo.sales_orders o ON o.order_id = i.order_id
                WHERE i.order_item_id = ? AND o.store_id = ? AND o.payment_status = N'PAID'
                    AND o.order_status <> N'CANCELLED'
                """, code, serial, start, end, note, orderItemId, storeId);
    }

    public int updateWarranty(long storeId, long warrantyId, String status, String note) throws SQLException {
        return JdbcExecutor.update("""
                UPDATE w SET status = ?, note = ?
                FROM dbo.warranty_cards w
                JOIN dbo.sales_order_items i ON i.order_item_id = w.order_item_id
                JOIN dbo.sales_orders o ON o.order_id = i.order_id
                WHERE w.warranty_id = ? AND o.store_id = ?
                """, status, note, warrantyId, storeId);
    }

    public List<Map<String, Object>> findStoreReturns(long storeId) throws SQLException {
        return JdbcExecutor.query(RETURN_LIST + """
                WHERE o.store_id = ? ORDER BY r.request_date DESC, r.return_id DESC
                """, storeId);
    }

    private static final String RETURN_INSERT = """
            INSERT INTO dbo.return_requests (return_code, order_id, customer_id, reason)
            SELECT ?, o.order_id, o.customer_id, ?
            FROM dbo.sales_orders o
            WHERE o.order_code = ? AND o.payment_status = N'PAID' AND o.order_status <> N'CANCELLED'
            """;

    public List<Map<String, Object>> findStoreReturnOrder(long storeId, String orderCode) throws SQLException {
        return JdbcExecutor.query("""
                SELECT o.order_code, c.display_name AS customer_name
                FROM dbo.sales_orders o
                LEFT JOIN dbo.customers c ON c.customer_id = o.customer_id
                WHERE o.order_code = ? AND o.store_id = ? AND o.payment_status = N'PAID'
                    AND o.order_status <> N'CANCELLED'
                """, orderCode, storeId);
    }

    public int insertStoreReturn(long storeId, String orderCode, String code, String reason) throws SQLException {
        return JdbcExecutor.update(RETURN_INSERT + "AND o.store_id = ?", code, reason, orderCode, storeId);
    }

    public int insertCustomerReturn(long customerId, String orderCode, String code, String reason) throws SQLException {
        return JdbcExecutor.update(RETURN_INSERT + "AND o.customer_id = ?", code, reason, orderCode, customerId);
    }

    public int decideReturn(long storeId, long returnId, String status, String note) throws SQLException {
        return JdbcExecutor.update("""
                UPDATE r SET status = ?, note = ?
                FROM dbo.return_requests r
                JOIN dbo.sales_orders o ON o.order_id = r.order_id
                WHERE r.return_id = ? AND o.store_id = ? AND r.status IN (N'PENDING', N'RECEIVED')
                """, status, note, returnId, storeId);
    }

    public int transitionReturn(long storeId, long returnId, String from, String to, String note)
            throws SQLException {
        return JdbcExecutor.update("""
                UPDATE r SET status = ?, note = ?
                FROM dbo.return_requests r
                JOIN dbo.sales_orders o ON o.order_id = r.order_id
                WHERE r.return_id = ? AND o.store_id = ? AND r.status = ?
                """, to, note, returnId, storeId, from);
    }
}
