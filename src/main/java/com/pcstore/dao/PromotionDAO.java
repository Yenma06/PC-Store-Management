package com.pcstore.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PromotionDAO {
    public List<Map<String, Object>> findAll() throws SQLException {
        return search("", false, null);
    }

    public List<Map<String, Object>> search(String keyword, boolean vouchersOnly, String status) throws SQLException {
        String escaped = keyword.replace("!", "!!").replace("%", "!%")
                .replace("_", "!_").replace("[", "![");
        String pattern = "%" + escaped + "%";
        String statusFilter = status == null ? "" : status;
        return JdbcExecutor.query("""
                SELECT promotion_id, promotion_code, promotion_name, discount_type, discount_value,
                       minimum_order_value, maximum_discount, start_at, end_at, note, status,
                       CASE WHEN status <> N'ACTIVE' THEN N'DISABLED'
                            WHEN start_at > GETDATE() THEN N'UPCOMING'
                            WHEN end_at < GETDATE() THEN N'ENDED'
                            ELSE N'RUNNING' END AS promotion_phase
                FROM dbo.promotions
                WHERE (? = N'' OR promotion_name LIKE ? ESCAPE N'!' OR promotion_code LIKE ? ESCAPE N'!')
                    AND (? = 0 OR promotion_code IS NOT NULL)
                    AND (? = N'' OR status = ?)
                ORDER BY start_at DESC, promotion_id DESC
                """, keyword, pattern, pattern, vouchersOnly ? 1 : 0, statusFilter, statusFilter);
    }
    public List<Map<String, Object>> findActiveVouchers() throws SQLException {
        return JdbcExecutor.query("SELECT promotion_id,promotion_code,promotion_name,discount_type,discount_value,minimum_order_value,maximum_discount,start_at,end_at,status FROM dbo.promotions WHERE promotion_code IS NOT NULL AND status=N'ACTIVE' AND GETDATE() BETWEEN start_at AND end_at ORDER BY promotion_name");
    }

    public List<Map<String, Object>> findActivePromotions() throws SQLException {
        return JdbcExecutor.query("""
                SELECT promotion_code, promotion_name, discount_type, discount_value,
                       minimum_order_value, maximum_discount, start_at, end_at, note
                FROM dbo.promotions
                WHERE status = N'ACTIVE' AND GETDATE() BETWEEN start_at AND end_at
                ORDER BY end_at, promotion_id
                """);
    }

    public List<Map<String, Object>> findCustomerOffers() throws SQLException {
        return JdbcExecutor.query("""
                SELECT promotion_code, promotion_name, discount_type, discount_value,
                       minimum_order_value, maximum_discount, start_at, end_at, note,
                       CASE WHEN start_at > GETDATE() THEN N'UPCOMING' ELSE N'RUNNING' END AS promotion_phase
                FROM dbo.promotions
                WHERE status = N'ACTIVE' AND end_at >= GETDATE()
                ORDER BY CASE WHEN start_at <= GETDATE() THEN 0 ELSE 1 END, start_at, promotion_id
                """);
    }

    public long insert(String code, String name, String type, BigDecimal value, BigDecimal minimum,
                       BigDecimal maximum, LocalDateTime start, LocalDateTime end, String note,
                       String status) throws SQLException {
        return ((Number) JdbcExecutor.query("""
                INSERT INTO dbo.promotions (promotion_code, promotion_name, discount_type, discount_value,
                    minimum_order_value, maximum_discount, start_at, end_at, note, status)
                OUTPUT INSERTED.promotion_id
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, code, name, type, value, minimum, maximum, start, end, note, status)
                .get(0).get("promotion_id")).longValue();
    }

    public int update(long id, String code, String name, String type, BigDecimal value, BigDecimal minimum,
                      BigDecimal maximum, LocalDateTime start, LocalDateTime end, String note,
                      String status) throws SQLException {
        return JdbcExecutor.update("""
                UPDATE dbo.promotions SET promotion_code = ?, promotion_name = ?, discount_type = ?,
                    discount_value = ?, minimum_order_value = ?, maximum_discount = ?, start_at = ?,
                    end_at = ?, note = ?, status = ?
                WHERE promotion_id = ?
                """, code, name, type, value, minimum, maximum, start, end, note, status, id);
    }

    public int updateStatus(long id, String status) throws SQLException {
        return JdbcExecutor.update("UPDATE dbo.promotions SET status = ? WHERE promotion_id = ?", status, id);
    }
    public List<Map<String, Object>> findVoucherByCode(String code) throws SQLException {
        return JdbcExecutor.query("SELECT TOP 1 promotion_id,promotion_code,promotion_name,discount_type,discount_value,minimum_order_value,maximum_discount,start_at,end_at,status FROM dbo.promotions WHERE promotion_code=? AND status=N'ACTIVE' AND GETDATE() BETWEEN start_at AND end_at", code);
    }

    public List<Map<String, Object>> findActiveVoucherByCode(java.sql.Connection connection, String code)
            throws SQLException {
        return JdbcExecutor.query(connection,
                "SELECT TOP 1 promotion_id,promotion_code,promotion_name,discount_type,discount_value,"
                + "minimum_order_value,maximum_discount,start_at,end_at,status "
                + "FROM dbo.promotions WHERE promotion_code=? AND status=N'ACTIVE' "
                + "AND GETDATE() BETWEEN start_at AND end_at",
                code);
    }
}
