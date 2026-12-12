package com.pcstore.service;

import com.pcstore.dao.JdbcExecutor;
import com.pcstore.model.OrderDraft;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * M3 owns order creation and the transaction.
 * Inventory SQL is encapsulated by M4's InventoryService and uses this same connection.
 */
public class SalesService {
    private final InventoryService inventoryService = new InventoryService();

    public long createPaidOrder(OrderDraft draft) throws SQLException {
        if (draft == null) throw new IllegalArgumentException("Đơn hàng không được null.");
        if (draft.items().isEmpty()) throw new IllegalArgumentException("Đơn hàng chưa có sản phẩm.");
        return JdbcExecutor.inTransaction(connection -> createOrderInTransaction(connection, draft));
    }

    private long createOrderInTransaction(Connection connection, OrderDraft draft) throws SQLException {
        String insertOrder = "INSERT INTO dbo.sales_orders("
                + "order_code,customer_id,employee_id,store_id,subtotal,discount_amount,total_amount,"
                + "payment_method,payment_status,order_status,promotion_id,order_channel,"
                + "recipient_name,recipient_phone,shipping_address,customer_note) "
                + "OUTPUT INSERTED.order_id VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        long orderId;
        try (PreparedStatement statement = connection.prepareStatement(insertOrder)) {
            statement.setString(1, draft.orderCode());
            if (draft.customerId() == null) statement.setNull(2, java.sql.Types.BIGINT);
            else statement.setLong(2, draft.customerId());

            if (draft.employeeId() == null) statement.setNull(3, java.sql.Types.BIGINT);
            else statement.setLong(3, draft.employeeId());

            statement.setLong(4, draft.storeId());
            statement.setBigDecimal(5, draft.subtotal());
            statement.setBigDecimal(6, draft.discountAmount());
            statement.setBigDecimal(7, draft.totalAmount());
            statement.setString(8, draft.paymentMethod());
            statement.setString(9, draft.paymentStatus());
            statement.setString(10, draft.orderStatus());

            if (draft.promotionId() == null) statement.setNull(11, java.sql.Types.BIGINT);
            else statement.setLong(11, draft.promotionId());

            statement.setString(12, draft.orderChannel());
            statement.setString(13, draft.recipientName());
            statement.setString(14, draft.recipientPhone());
            statement.setString(15, draft.shippingAddress());
            statement.setString(16, draft.customerNote());

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("Không lấy được order_id vừa tạo.");
                orderId = result.getLong(1);
            }
        }

        String insertItem = "INSERT INTO dbo.sales_order_items"
                + "(order_id,product_id,quantity,unit_price,line_total) VALUES(?,?,?,?,?)";
        try (PreparedStatement itemStatement = connection.prepareStatement(insertItem)) {
            for (var item : draft.items()) {
                itemStatement.setLong(1, orderId);
                itemStatement.setLong(2, item.productId());
                itemStatement.setInt(3, item.quantity());
                itemStatement.setBigDecimal(4, item.unitPrice());
                itemStatement.setBigDecimal(5, item.lineTotal());
                itemStatement.executeUpdate();

                // M4 performs the stock lock/check/decrement on the same transaction connection.
                inventoryService.decrementForSale(
                        connection, draft.storeId(), item.productId(), item.quantity());
            }
        }

        return orderId;
    }
}
