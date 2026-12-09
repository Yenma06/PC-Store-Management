package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class InventoryDAO {
    public List<Map<String, Object>> findByStore(long storeId) throws SQLException {
        return JdbcExecutor.query("SELECT i.inventory_id,i.store_id,i.product_id,p.sku,p.product_name,c.category_name,i.quantity,i.warning_threshold,i.updated_at FROM dbo.inventory i JOIN dbo.products p ON p.product_id=i.product_id JOIN dbo.categories c ON c.category_id=p.category_id WHERE i.store_id=? ORDER BY p.product_name", storeId);
    }
    public List<Map<String, Object>> findLowStock(long storeId) throws SQLException {
        return JdbcExecutor.query("SELECT i.inventory_id,p.sku,p.product_name,i.quantity,i.warning_threshold FROM dbo.inventory i JOIN dbo.products p ON p.product_id=i.product_id WHERE i.store_id=? AND i.quantity<=i.warning_threshold ORDER BY i.quantity", storeId);
    }
}
