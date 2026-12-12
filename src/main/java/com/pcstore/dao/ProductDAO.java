package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ProductDAO {
    public List<Map<String, Object>> search(String keyword, Long categoryId, Long brandId) throws SQLException {
        String sql = "SELECT p.product_id, p.sku, p.product_name, c.category_name, b.brand_name, "
                + "p.sale_price, p.cost_price, p.warranty_months, p.image_path, p.status, "
                + "ISNULL(SUM(i.quantity),0) AS total_stock "
                + "FROM dbo.products p JOIN dbo.categories c ON c.category_id=p.category_id "
                + "JOIN dbo.brands b ON b.brand_id=p.brand_id "
                + "LEFT JOIN dbo.inventory i ON i.product_id=p.product_id "
                + "WHERE (? = N'' OR p.sku LIKE ? OR p.product_name LIKE ?) "
                + "AND (? = 0 OR p.category_id=?) AND (? = 0 OR p.brand_id=?) "
                + "GROUP BY p.product_id,p.sku,p.product_name,c.category_name,b.brand_name,p.sale_price,p.cost_price,p.warranty_months,p.image_path,p.status "
                + "ORDER BY p.product_name";
        String q = keyword == null || keyword.isBlank() ? "" : "%" + keyword.trim() + "%";
        long category = categoryId == null ? 0L : categoryId;
        long brand = brandId == null ? 0L : brandId;
        return JdbcExecutor.query(sql, q, q, q, category, category, brand, brand);
    }

    /** Reads the current selling price inside the caller's order transaction. */
    public java.math.BigDecimal findSellingPrice(java.sql.Connection connection, long productId)
            throws SQLException {
        List<Map<String, Object>> rows = JdbcExecutor.query(
                connection,
                "SELECT sale_price,status FROM dbo.products WHERE product_id=?",
                productId);
        if (rows.isEmpty()) throw new SQLException("Sản phẩm không còn tồn tại (product_id=" + productId + ").");
        Map<String, Object> row = rows.get(0);
        if (!"SELLING".equalsIgnoreCase(String.valueOf(row.get("status")))) {
            throw new SQLException("Sản phẩm hiện không được phép bán (product_id=" + productId + ").");
        }
        Object value = row.get("sale_price");
        if (value instanceof java.math.BigDecimal price) return price;
        if (value instanceof Number number) return java.math.BigDecimal.valueOf(number.doubleValue());
        throw new SQLException("Không đọc được giá bán hiện tại của sản phẩm " + productId + ".");
    }

    /**
     * Small, bounded read model for the public storefront homepage.
     * total_stock is explicitly the sum across stores; the customer has not selected
     * a fulfillment store at the homepage stage.
     */
    public List<Map<String, Object>> findFeatured(int limit) throws SQLException {
        int safeLimit = Math.max(1, Math.min(limit, 12));
        String sql = "SELECT TOP (?) p.product_id, p.sku, p.product_name, c.category_name, b.brand_name, "
                + "p.sale_price, p.warranty_months, p.image_path, p.status, "
                + "ISNULL(SUM(i.quantity),0) AS total_stock "
                + "FROM dbo.products p "
                + "JOIN dbo.categories c ON c.category_id=p.category_id "
                + "JOIN dbo.brands b ON b.brand_id=p.brand_id "
                + "LEFT JOIN dbo.inventory i ON i.product_id=p.product_id "
                + "WHERE p.status=N'SELLING' "
                + "GROUP BY p.product_id,p.sku,p.product_name,c.category_name,b.brand_name,"
                + "p.sale_price,p.warranty_months,p.image_path,p.status "
                + "ORDER BY p.product_name";
        return JdbcExecutor.query(sql, safeLimit);
    }
}
