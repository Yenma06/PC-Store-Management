package com.pcstore.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** M3 owns this DAO. Everything except the two status updates is read-only. */
public class SalesOrderDAO {
    public List<Map<String, Object>> findRecent(long storeId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT TOP 100 o.order_id,o.order_code,o.order_date,"
                + "c.display_name AS customer_name,e.full_name AS employee_name,"
                + "o.subtotal,o.discount_amount,o.total_amount,o.payment_method,"
                + "o.payment_status,o.order_status "
                + "FROM dbo.sales_orders o "
                + "LEFT JOIN dbo.customers c ON c.customer_id=o.customer_id "
                + "LEFT JOIN dbo.employees e ON e.employee_id=o.employee_id "
                + "WHERE o.store_id=? ORDER BY o.order_date DESC",
                storeId);
    }

    /**
     * Filtered order list of one store, newest first, at most {@code limit} rows.
     * Blank or null filters are ignored; both dates are inclusive.
     */
    public List<Map<String, Object>> search(
            long storeId, String orderCode, LocalDate from, LocalDate to,
            String paymentStatus, String orderStatus, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT TOP (?) o.order_id,o.order_code,o.order_date,"
                + "e.full_name AS employee_name,c.display_name AS customer_name,"
                + "o.total_amount,o.payment_method,o.payment_status,o.order_status "
                + "FROM dbo.sales_orders o "
                + "JOIN dbo.employees e ON e.employee_id=o.employee_id "
                + "LEFT JOIN dbo.customers c ON c.customer_id=o.customer_id "
                + "WHERE o.store_id=?");
        List<Object> params = new ArrayList<>(List.of(limit, storeId));
        if (orderCode != null && !orderCode.isBlank()) {
            sql.append(" AND CHARINDEX(?,o.order_code)>0");
            params.add(orderCode.trim());
        }
        if (from != null) {
            sql.append(" AND o.order_date>=?");
            params.add(java.sql.Date.valueOf(from));
        }
        if (to != null) {
            sql.append(" AND o.order_date<?");
            params.add(java.sql.Date.valueOf(to.plusDays(1)));
        }
        if (paymentStatus != null && !paymentStatus.isBlank()) {
            sql.append(" AND o.payment_status=?");
            params.add(paymentStatus);
        }
        if (orderStatus != null && !orderStatus.isBlank()) {
            sql.append(" AND o.order_status=?");
            params.add(orderStatus);
        }
        sql.append(" ORDER BY o.order_date DESC,o.order_id DESC");
        return JdbcExecutor.query(sql.toString(), params.toArray());
    }

    /** Header of one order, or null when it does not exist in the given store. */
    public Map<String, Object> findHeader(long orderId, long storeId) throws SQLException {
        List<Map<String, Object>> rows = JdbcExecutor.query(
                "SELECT o.order_id,o.order_code,o.order_date,o.subtotal,o.discount_amount,"
                + "o.total_amount,o.payment_method,o.payment_status,o.order_status,"
                + "s.store_name,e.full_name AS employee_name,"
                + "c.display_name AS customer_name,c.phone AS customer_phone,p.promotion_code "
                + "FROM dbo.sales_orders o "
                + "JOIN dbo.stores s ON s.store_id=o.store_id "
                + "JOIN dbo.employees e ON e.employee_id=o.employee_id "
                + "LEFT JOIN dbo.customers c ON c.customer_id=o.customer_id "
                + "LEFT JOIN dbo.promotions p ON p.promotion_id=o.promotion_id "
                + "WHERE o.order_id=? AND o.store_id=?",
                orderId, storeId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<Map<String, Object>> findOrderItems(long orderId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT oi.order_item_id,p.sku,p.product_name,oi.quantity,oi.unit_price,oi.line_total "
                + "FROM dbo.sales_order_items oi "
                + "JOIN dbo.products p ON p.product_id=oi.product_id "
                + "WHERE oi.order_id=? ORDER BY oi.order_item_id",
                orderId);
    }

    public String findStoreName(long storeId) throws SQLException {
        List<Map<String, Object>> rows = JdbcExecutor.query(
                "SELECT store_name FROM dbo.stores WHERE store_id=?", storeId);
        return rows.isEmpty() ? "" : String.valueOf(rows.get(0).get("store_name"));
    }

    /** Product ids and quantities of an order, by product, inside the caller's transaction. */
    public List<Map<String, Object>> findItemQuantities(Connection connection, long orderId) throws SQLException {
        return JdbcExecutor.query(connection,
                "SELECT product_id,quantity FROM dbo.sales_order_items WHERE order_id=? ORDER BY product_id",
                orderId);
    }

    /** Products the POS can offer: SELLING, with the stock of this store only. */
    public List<Map<String, Object>> findSellableProducts(long storeId) throws SQLException {
        return JdbcExecutor.query(
                "SELECT p.product_id,p.sku,p.product_name,c.category_name,p.sale_price,"
                + "ISNULL(i.quantity,0) AS quantity "
                + "FROM dbo.products p "
                + "JOIN dbo.categories c ON c.category_id=p.category_id "
                + "LEFT JOIN dbo.inventory i ON i.product_id=p.product_id AND i.store_id=? "
                + "WHERE p.status=N'SELLING' ORDER BY p.product_name",
                storeId);
    }

    /** Optional buyer reference for a POS order. There is no customer CRUD in this module. */
    public List<Map<String, Object>> findCustomersByPhone(String phone) throws SQLException {
        return JdbcExecutor.query(
                "SELECT TOP 20 customer_id,customer_code,display_name,phone FROM dbo.customers "
                + "WHERE CHARINDEX(?,phone)>0 ORDER BY display_name",
                phone);
    }

    /** Changes the status only if it is still {@code from}; returns false when it is not. */
    public boolean updateOrderStatus(Connection connection, long orderId, long storeId,
                                     String from, String to) throws SQLException {
        return JdbcExecutor.update(connection,
                "UPDATE dbo.sales_orders SET order_status=? "
                + "WHERE order_id=? AND store_id=? AND order_status=?",
                to, orderId, storeId, from) == 1;
    }

    /** Changes the payment status only if it is still {@code from}. */
    public boolean updatePaymentStatus(Connection connection, long orderId, long storeId,
                                       String from, String to) throws SQLException {
        return JdbcExecutor.update(connection,
                "UPDATE dbo.sales_orders SET payment_status=? "
                + "WHERE order_id=? AND store_id=? AND payment_status=? AND order_status<>N'CANCELLED'",
                to, orderId, storeId, from) == 1;
    }
}
