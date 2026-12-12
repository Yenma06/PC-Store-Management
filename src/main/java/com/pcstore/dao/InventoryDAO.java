package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class InventoryDAO {
    public List<Map<String, Object>> findByStore(long storeId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT i.inventory_id,i.store_id,i.product_id,p.sku,p.product_name,c.category_name,"
                + "i.quantity,i.warning_threshold,i.updated_at "
                + "FROM dbo.inventory i "
                + "JOIN dbo.products p ON p.product_id=i.product_id "
                + "JOIN dbo.categories c ON c.category_id=p.category_id "
                + "WHERE i.store_id=? ORDER BY p.product_name",
                storeId);
    }

    public List<Map<String, Object>> findLowStock(long storeId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT i.inventory_id,p.sku,p.product_name,i.quantity,i.warning_threshold "
                + "FROM dbo.inventory i JOIN dbo.products p ON p.product_id=i.product_id "
                + "WHERE i.store_id=? AND i.quantity<=i.warning_threshold ORDER BY i.quantity",
                storeId);
    }

    /** Returns zero when the product has no inventory row at the selected store. */
    public int findQuantity(long storeId, long productId) throws SQLException {
        List<Map<String, Object>> rows = JdbcExecutor.query(
                "SELECT quantity FROM dbo.inventory WHERE store_id=? AND product_id=?",
                storeId, productId);
        if (rows.isEmpty()) return 0;
        Object value = rows.get(0).get("quantity");
        return value instanceof Number number ? number.intValue() : 0;
    }
}
