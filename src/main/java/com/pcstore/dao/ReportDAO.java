package com.pcstore.dao;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ReportDAO {
    public List<Map<String, Object>> stores(long storeId, boolean allStores) throws SQLException {
        return JdbcExecutor.query("""
                SELECT store_id, store_name
                FROM dbo.stores
                WHERE ? = 1 OR store_id = ?
                ORDER BY store_name, store_id
                """, allStores ? 1 : 0, storeId);
    }

    public List<Map<String, Object>> dailyRevenue(Date fromDate, Date toDate, long storeId) throws SQLException {
        return revenue(fromDate, toDate, storeId, "CAST(order_date AS DATE)");
    }

    public List<Map<String, Object>> monthlyRevenue(Date fromDate, Date toDate, long storeId) throws SQLException {
        return revenue(fromDate, toDate, storeId, "DATEFROMPARTS(YEAR(order_date), MONTH(order_date), 1)");
    }

    public List<Map<String, Object>> dailyRevenueForAllStores(Date fromDate, Date toDate) throws SQLException {
        return revenue(fromDate, toDate, null, "CAST(order_date AS DATE)");
    }

    public List<Map<String, Object>> monthlyRevenueForAllStores(Date fromDate, Date toDate) throws SQLException {
        return revenue(fromDate, toDate, null, "DATEFROMPARTS(YEAR(order_date), MONTH(order_date), 1)");
    }

    private List<Map<String, Object>> revenue(Date fromDate, Date toDate, Long storeId, String period)
            throws SQLException {
        return JdbcExecutor.query("""
                SELECT %s AS report_date, COUNT(*) AS order_count, SUM(total_amount) AS revenue
                FROM dbo.sales_orders
                WHERE (? = 1 OR store_id = ?) AND order_status <> N'CANCELLED' AND payment_status = N'PAID'
                    AND order_date >= ? AND order_date < DATEADD(day, 1, ?)
                GROUP BY %s ORDER BY report_date
                """.formatted(period, period), storeId == null ? 1 : 0,
                storeId == null ? 0L : storeId, fromDate, toDate);
    }
}
