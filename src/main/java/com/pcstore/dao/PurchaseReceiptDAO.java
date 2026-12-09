package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class PurchaseReceiptDAO {
    public List<Map<String, Object>> findRecent(long storeId) throws SQLException {
        return JdbcExecutor.query("SELECT TOP 100 r.receipt_id,r.receipt_code,r.receipt_date,r.status,s.supplier_name,e.full_name AS employee_name,COUNT(ri.receipt_item_id) AS item_lines,SUM(ri.quantity*ri.unit_cost) AS total_cost FROM dbo.purchase_receipts r JOIN dbo.suppliers s ON s.supplier_id=r.supplier_id JOIN dbo.employees e ON e.employee_id=r.employee_id LEFT JOIN dbo.purchase_receipt_items ri ON ri.receipt_id=r.receipt_id WHERE r.store_id=? GROUP BY r.receipt_id,r.receipt_code,r.receipt_date,r.status,s.supplier_name,e.full_name ORDER BY r.receipt_date DESC", storeId);
    }
}
