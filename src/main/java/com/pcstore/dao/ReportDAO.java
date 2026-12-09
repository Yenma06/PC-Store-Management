package com.pcstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ReportDAO {
    public List<Map<String, Object>> dailyRevenue(java.sql.Date fromDate, java.sql.Date toDate, long storeId) throws SQLException {
        return JdbcExecutor.query("SELECT CAST(order_date AS DATE) AS report_date,COUNT(*) AS order_count,SUM(total_amount) AS revenue FROM dbo.sales_orders WHERE store_id=? AND order_status<>N'CANCELLED' AND payment_status=N'PAID' AND CAST(order_date AS DATE) BETWEEN ? AND ? GROUP BY CAST(order_date AS DATE) ORDER BY report_date", storeId, fromDate, toDate);
    }
}
