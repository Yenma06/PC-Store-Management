package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Read-only SQL queries for the employee operations dashboard.
 * Store-specific figures are always restricted to the authenticated store.
 */
public final class DashboardDAO {

    public Map<String, Object> findSummary(long storeId) throws SQLException {
        String sql = """
                SELECT
                    COALESCE((
                        SELECT SUM(o.total_amount)
                        FROM dbo.sales_orders o
                        WHERE o.store_id = ?
                          AND CONVERT(date, o.order_date) = CONVERT(date, GETDATE())
                          AND o.payment_status = N'PAID'
                          AND o.order_status <> N'CANCELLED'
                    ), 0) AS revenue_today,
                    (
                        SELECT COUNT_BIG(1)
                        FROM dbo.sales_orders o
                        WHERE o.store_id = ?
                          AND CONVERT(date, o.order_date) = CONVERT(date, GETDATE())
                          AND o.order_status <> N'CANCELLED'
                    ) AS orders_today,
                    (
                        SELECT COUNT_BIG(1)
                        FROM dbo.products p
                        WHERE p.status = N'SELLING'
                    ) AS selling_products,
                    (
                        SELECT COUNT_BIG(1)
                        FROM dbo.inventory i
                        WHERE i.store_id = ?
                          AND i.quantity <= i.warning_threshold
                    ) AS low_stock_count
                """;

        List<Map<String, Object>> rows = JdbcExecutor.query(sql, storeId, storeId, storeId);
        return rows.isEmpty() ? Map.of() : rows.get(0);
    }

    public List<Map<String, Object>> findRevenueLastSevenDays(long storeId) throws SQLException {
        return JdbcExecutor.query(
                """
                SELECT CONVERT(date, o.order_date) AS revenue_date,
                       SUM(o.total_amount) AS revenue_amount
                FROM dbo.sales_orders o
                WHERE o.store_id = ?
                  AND o.order_date >= DATEADD(day, -6, CONVERT(date, GETDATE()))
                  AND o.order_date < DATEADD(day, 1, CONVERT(date, GETDATE()))
                  AND o.payment_status = N'PAID'
                  AND o.order_status <> N'CANCELLED'
                GROUP BY CONVERT(date, o.order_date)
                ORDER BY revenue_date
                """,
                storeId);
    }

    /**
     * Revenue by calendar day for an inclusive date range.
     * Uses an exclusive upper bound so all times on endDate are included.
     */
    public List<Map<String, Object>> findRevenueByDateRange(
            long storeId, java.time.LocalDate startDate, java.time.LocalDate endDate)
            throws SQLException {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Khoảng ngày doanh thu không hợp lệ.");
        }
        return JdbcExecutor.query(
                """
                SELECT CONVERT(date, o.order_date) AS revenue_date,
                       SUM(o.total_amount) AS revenue_amount
                FROM dbo.sales_orders o
                WHERE o.store_id = ?
                  AND o.order_date >= ?
                  AND o.order_date < DATEADD(day, 1, ?)
                  AND o.payment_status = N'PAID'
                  AND o.order_status <> N'CANCELLED'
                GROUP BY CONVERT(date, o.order_date)
                ORDER BY revenue_date
                """,
                storeId,
                java.sql.Date.valueOf(startDate),
                java.sql.Date.valueOf(endDate));
    }

    public List<Map<String, Object>> findRecentOrders(long storeId) throws SQLException {
        return JdbcExecutor.query(
                """
                SELECT TOP (5)
                       o.order_code,
                       COALESCE(c.display_name, N'Khách lẻ') AS customer_name,
                       o.order_date,
                       o.total_amount,
                       o.order_status,
                       o.payment_status
                FROM dbo.sales_orders o
                LEFT JOIN dbo.customers c ON c.customer_id = o.customer_id
                WHERE o.store_id = ?
                ORDER BY o.order_date DESC, o.order_id DESC
                """,
                storeId);
    }

    public List<Map<String, Object>> findLowStockProducts(long storeId) throws SQLException {
        return JdbcExecutor.query(
                """
                SELECT TOP (5)
                       p.sku,
                       p.product_name,
                       i.quantity,
                       i.warning_threshold
                FROM dbo.inventory i
                INNER JOIN dbo.products p ON p.product_id = i.product_id
                WHERE i.store_id = ?
                  AND i.quantity <= i.warning_threshold
                  AND p.status = N'SELLING'
                ORDER BY i.quantity ASC, i.warning_threshold DESC, p.product_name
                """,
                storeId);
    }
}
