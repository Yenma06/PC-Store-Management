package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Summarizes confirmed receipts and non-cancelled sales; it is not a full stock ledger. */
public class StockHistoryDAO {
    public List<Map<String, Object>> findSummary(long storeId) throws SQLException {
        String sql = "SELECT movement_date,movement_type,reference_code,sku,product_name,quantity_change FROM ("
                + "SELECT CAST(r.receipt_date AS DATETIME) AS movement_date,N'NHAP' AS movement_type,r.receipt_code AS reference_code,p.sku,p.product_name,ri.quantity AS quantity_change "
                + "FROM dbo.purchase_receipts r JOIN dbo.purchase_receipt_items ri ON ri.receipt_id=r.receipt_id JOIN dbo.products p ON p.product_id=ri.product_id WHERE r.store_id=? AND r.status=N'CONFIRMED' "
                + "UNION ALL "
                + "SELECT o.order_date AS movement_date,N'BAN' AS movement_type,o.order_code AS reference_code,p.sku,p.product_name,-oi.quantity AS quantity_change "
                + "FROM dbo.sales_orders o JOIN dbo.sales_order_items oi ON oi.order_id=o.order_id JOIN dbo.products p ON p.product_id=oi.product_id WHERE o.store_id=? AND o.order_status<>N'CANCELLED'"
                + " ) movements ORDER BY movement_date DESC";
        return JdbcExecutor.query(sql, storeId, storeId);
    }
}
