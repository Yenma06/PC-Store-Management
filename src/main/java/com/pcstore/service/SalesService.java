package com.pcstore.service;

import com.pcstore.dao.JdbcExecutor;
import com.pcstore.model.OrderDraft;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** M3 owns checkout/order logic. Use a single transaction for order, items and inventory. */
public class SalesService {
    public long createPaidOrder(OrderDraft draft) throws SQLException {
        if (draft == null || draft.items().isEmpty()) throw new IllegalArgumentException("Đơn hàng chưa có sản phẩm.");
        return JdbcExecutor.inTransaction(connection -> createOrderInTransaction(connection, draft));
    }

    private long createOrderInTransaction(Connection connection, OrderDraft draft) throws SQLException {
        // 1) Kiểm tra và khóa tồn kho trước khi ghi đơn để tránh bán vượt tồn.
        for (var item : draft.items()) {
            String stockSql = "SELECT quantity FROM dbo.inventory WITH (UPDLOCK, ROWLOCK) WHERE store_id=? AND product_id=?";
            try (PreparedStatement ps = connection.prepareStatement(stockSql)) {
                ps.setLong(1, draft.storeId());
                ps.setLong(2, item.productId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Sản phẩm chưa có dòng tồn kho tại cửa hàng: " + item.sku());
                    if (rs.getInt(1) < item.quantity()) throw new SQLException("Không đủ tồn kho cho sản phẩm: " + item.sku());
                }
            }
        }

        // 2) Tạo đơn hàng, dùng OUTPUT INSERTED để lấy identity của SQL Server.
        String insertOrder = "INSERT INTO dbo.sales_orders(order_code,customer_id,employee_id,store_id,subtotal,discount_amount,total_amount,payment_method,payment_status,order_status,promotion_id) "
                + "OUTPUT INSERTED.order_id VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        long orderId;
        try (PreparedStatement ps = connection.prepareStatement(insertOrder)) {
            ps.setString(1, draft.orderCode());
            if (draft.customerId() == null) ps.setNull(2, java.sql.Types.BIGINT); else ps.setLong(2, draft.customerId());
            ps.setLong(3, draft.employeeId());
            ps.setLong(4, draft.storeId());
            ps.setBigDecimal(5, draft.subtotal());
            ps.setBigDecimal(6, draft.discountAmount());
            ps.setBigDecimal(7, draft.totalAmount());
            ps.setString(8, draft.paymentMethod());
            ps.setString(9, draft.paymentStatus());
            ps.setString(10, draft.orderStatus());
            if (draft.promotionId() == null) ps.setNull(11, java.sql.Types.BIGINT); else ps.setLong(11, draft.promotionId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Không lấy được order_id vừa tạo.");
                orderId = rs.getLong(1);
            }
        }

        // 3) Lưu dòng hàng và trừ kho trong cùng transaction.
        String insertItem = "INSERT INTO dbo.sales_order_items(order_id,product_id,quantity,unit_price,line_total) VALUES(?,?,?,?,?)";
        String deductStock = "UPDATE dbo.inventory SET quantity=quantity-?, updated_at=SYSDATETIME() WHERE store_id=? AND product_id=? AND quantity>=?";
        try (PreparedStatement itemPs = connection.prepareStatement(insertItem);
             PreparedStatement stockPs = connection.prepareStatement(deductStock)) {
            for (var item : draft.items()) {
                itemPs.setLong(1, orderId); itemPs.setLong(2, item.productId());
                itemPs.setInt(3, item.quantity()); itemPs.setBigDecimal(4, item.unitPrice());
                itemPs.setBigDecimal(5, item.lineTotal()); itemPs.executeUpdate();

                stockPs.setInt(1, item.quantity()); stockPs.setLong(2, draft.storeId());
                stockPs.setLong(3, item.productId()); stockPs.setInt(4, item.quantity());
                if (stockPs.executeUpdate() != 1) throw new SQLException("Tồn kho thay đổi trong khi thanh toán: " + item.sku());
            }
        }
        return orderId;
    }
}
