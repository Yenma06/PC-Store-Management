package com.pcstore.service;

import com.pcstore.dao.JdbcExecutor;
import com.pcstore.config.AppSession;
import com.pcstore.model.CartItem;
import com.pcstore.model.OrderDraft;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * M3 owns order creation and the transaction.
 * Product prices are re-read through M2; voucher validation through M5;
 * inventory locking/decrement through M4. All use the same JDBC connection.
 */
public class SalesService {
    private final InventoryService inventoryService = new InventoryService();
    private final ProductService productService = new ProductService();
    private final PromotionService promotionService = new PromotionService();

    private record PricedItem(CartItem source, BigDecimal unitPrice, BigDecimal lineTotal) { }

    public long createPaidOrder(OrderDraft draft) throws SQLException {
        if (draft == null) throw new IllegalArgumentException("Đơn hàng không được null.");
        if (draft.items().isEmpty()) throw new IllegalArgumentException("Đơn hàng chưa có sản phẩm.");
        validateSessionOwner(draft);
        return JdbcExecutor.inTransaction(connection -> createOrderInTransaction(connection, draft));
    }

    private void validateSessionOwner(OrderDraft draft) {
        if (!AppSession.isAuthenticated()) {
            throw new SecurityException("Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại.");
        }
        if ("CUSTOMER".equals(draft.orderChannel())) {
            if (!AppSession.isCustomer() || AppSession.getCustomerId() != draft.customerId()) {
                throw new SecurityException("Đơn online phải thuộc tài khoản khách hàng đang đăng nhập.");
            }
        } else {
            if (!AppSession.isEmployee() || AppSession.getEmployeeId() != draft.employeeId()) {
                throw new SecurityException("Đơn tại quầy phải thuộc nhân viên đang đăng nhập.");
            }
        }
    }

    private long createOrderInTransaction(Connection connection, OrderDraft draft) throws SQLException {
        // Re-read the current sale price from M2's ProductService. Never trust UI prices/totals.
        List<PricedItem> pricedItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : draft.items()) {
            BigDecimal unitPrice = productService.sellingPriceForOrder(connection, item.productId());
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
            pricedItems.add(new PricedItem(item, unitPrice, lineTotal));
            subtotal = subtotal.add(lineTotal);
        }

        // Validate the voucher through M5 inside the same transaction.
        PromotionService.VoucherResult voucher =
                promotionService.validateForCheckout(connection, draft.promotionCode(), subtotal);
        BigDecimal discount = voucher.discountAmount();
        BigDecimal total = subtotal.subtract(discount).max(BigDecimal.ZERO);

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
            statement.setBigDecimal(5, subtotal);
            statement.setBigDecimal(6, discount);
            statement.setBigDecimal(7, total);
            statement.setString(8, draft.paymentMethod());
            statement.setString(9, draft.paymentStatus());
            statement.setString(10, draft.orderStatus());

            if (voucher.promotionId() == null) statement.setNull(11, java.sql.Types.BIGINT);
            else statement.setLong(11, voucher.promotionId());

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
            for (PricedItem priced : pricedItems) {
                CartItem item = priced.source();
                itemStatement.setLong(1, orderId);
                itemStatement.setLong(2, item.productId());
                itemStatement.setInt(3, item.quantity());
                itemStatement.setBigDecimal(4, priced.unitPrice());
                itemStatement.setBigDecimal(5, priced.lineTotal());
                itemStatement.executeUpdate();

                // M4 performs the stock lock/check/decrement on this same transaction connection.
                inventoryService.decrementForSale(
                        connection, draft.storeId(), item.productId(), item.quantity());
            }
        }

        return orderId;
    }
}
