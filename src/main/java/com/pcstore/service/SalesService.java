package com.pcstore.service;

import com.pcstore.dao.JdbcExecutor;
import com.pcstore.dao.SalesOrderDAO;
import com.pcstore.config.AppSession;
import com.pcstore.model.CartItem;
import com.pcstore.model.InvoiceData;
import com.pcstore.model.InvoiceLine;
import com.pcstore.model.OrderDraft;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * M3 owns order creation and the transaction.
 * Product prices are re-read through M2; voucher validation through M5;
 * inventory locking/decrement through M4. All use the same JDBC connection.
 */
public class SalesService {
    private final InventoryService inventoryService = new InventoryService();
    private final ProductService productService = new ProductService();
    private final PromotionService promotionService = new PromotionService();

    private final SalesOrderDAO salesOrderDAO = new SalesOrderDAO();

    private record PricedItem(CartItem source, BigDecimal unitPrice, BigDecimal lineTotal) { }

    private record PricedOrder(List<PricedItem> items, BigDecimal subtotal,
                               PromotionService.VoucherResult voucher, BigDecimal total) { }

    /** Cart re-priced from the database. Items carry the current sale price. */
    public record OrderPreview(List<CartItem> items, BigDecimal subtotal,
                               BigDecimal discount, BigDecimal total) { }

    /** Everything OrderDetailDialog shows about one order. */
    public record OrderDetail(InvoiceData invoice, String orderStatus, String promotionCode) { }

    /** Thrown when the total confirmed by the cashier no longer matches the database. */
    public static class PriceChangedException extends SQLException {
        public PriceChangedException() {
            super("Giá hoặc khuyến mãi vừa thay đổi. Vui lòng kiểm tra lại tổng tiền trước khi thanh toán.");
        }
    }

    public long createPaidOrder(OrderDraft draft) throws SQLException {
        return createPaidOrder(draft, null);
    }

    /**
     * Creates the order only if its total still equals the amount shown to the buyer.
     * Pass null to skip that comparison.
     */
    public long createPaidOrder(OrderDraft draft, BigDecimal confirmedTotal) throws SQLException {
        if (draft == null) throw new IllegalArgumentException("Đơn hàng không được null.");
        if (draft.items().isEmpty()) throw new IllegalArgumentException("Đơn hàng chưa có sản phẩm.");
        validateSessionOwner(draft);
        return JdbcExecutor.inTransaction(connection -> createOrderInTransaction(connection, draft, confirmedTotal));
    }

    /** Current prices, voucher discount and total for a cart. Nothing is saved. */
    public OrderPreview previewOrder(List<CartItem> items, String promotionCode) throws SQLException {
        requireSession();
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Đơn hàng chưa có sản phẩm.");
        }
        return JdbcExecutor.inTransaction(connection -> {
            PricedOrder priced = price(connection, items, promotionCode);
            List<CartItem> current = priced.items().stream()
                    .map(p -> new CartItem(p.source().productId(), p.source().sku(),
                            p.source().productName(), p.source().quantity(), p.unitPrice()))
                    .toList();
            return new OrderPreview(current, priced.subtotal(),
                    priced.voucher().discountAmount(), priced.total());
        });
    }

    /** Unique, sortable order code; 24 characters, the column allows 30. */
    public static String newOrderCode() {
        String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder code = new StringBuilder("DH")
                .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")))
                .append('-');
        for (int i = 0; i < 6; i++) {
            code.append(alphabet.charAt(ThreadLocalRandom.current().nextInt(alphabet.length())));
        }
        return code.toString();
    }

    /** Name of the signed-in employee's store. */
    public String currentStoreName() throws SQLException {
        requireSession();
        return salesOrderDAO.findStoreName(AppSession.getStoreId());
    }

    public List<Map<String, Object>> sellableProducts() throws SQLException {
        requireSession();
        return salesOrderDAO.findSellableProducts(AppSession.getStoreId());
    }

    public List<Map<String, Object>> findCustomersByPhone(String phone) throws SQLException {
        requireSession();
        return salesOrderDAO.findCustomersByPhone(phone.trim());
    }

    /** Orders of the signed-in employee's store. */
    public List<Map<String, Object>> searchOrders(
            String orderCode, LocalDate from, LocalDate to,
            String paymentStatus, String orderStatus, int limit) throws SQLException {
        requireSession();
        return salesOrderDAO.search(AppSession.getStoreId(), orderCode, from, to,
                paymentStatus, orderStatus, limit);
    }

    /** Reads a saved order of the current store; the invoice never comes from the cart. */
    public OrderDetail loadOrder(long orderId) throws SQLException {
        requireSession();
        Map<String, Object> h = salesOrderDAO.findHeader(orderId, AppSession.getStoreId());
        if (h == null) throw new SQLException("Không tìm thấy đơn hàng tại cửa hàng hiện tại.");
        List<InvoiceLine> lines = salesOrderDAO.findOrderItems(orderId).stream()
                .map(row -> new InvoiceLine(text(row, "sku"), text(row, "product_name"),
                        ((Number) row.get("quantity")).intValue(),
                        (BigDecimal) row.get("unit_price"), (BigDecimal) row.get("line_total")))
                .toList();
        InvoiceData invoice = new InvoiceData(text(h, "order_code"),
                ((Timestamp) h.get("order_date")).toLocalDateTime(),
                text(h, "store_name"), text(h, "employee_name"),
                text(h, "customer_name"), text(h, "customer_phone"), lines,
                (BigDecimal) h.get("subtotal"), (BigDecimal) h.get("discount_amount"),
                (BigDecimal) h.get("total_amount"),
                text(h, "payment_method"), text(h, "payment_status"));
        return new OrderDetail(invoice, text(h, "order_status"), text(h, "promotion_code"));
    }

    /**
     * The next step of an open order, or null when it is finished.
     * An order must be paid before it can be completed.
     */
    public static String nextStatus(String orderStatus) {
        return switch (orderStatus == null ? "" : orderStatus) {
            case "PENDING" -> "DELIVERING";
            case "DELIVERING" -> "COMPLETED";
            default -> null;
        };
    }

    /** Moves an order one step forward from the status the employee was looking at. */
    public void advanceOrder(long orderId, String currentStatus) throws SQLException {
        requireSession();
        String next = nextStatus(currentStatus);
        if (next == null) throw new IllegalArgumentException("Đơn hàng đã kết thúc, không thể chuyển trạng thái.");
        if ("COMPLETED".equals(next)
                && !"PAID".equals(loadOrder(orderId).invoice().paymentStatus())) {
            throw new SQLException("Đơn hàng chưa thanh toán nên chưa thể hoàn thành.");
        }
        boolean changed = JdbcExecutor.inTransaction(connection -> salesOrderDAO.updateOrderStatus(
                connection, orderId, AppSession.getStoreId(), currentStatus, next));
        if (!changed) throw staleOrder();
    }

    /** Records payment of an order that was saved as UNPAID. */
    public void markPaid(long orderId) throws SQLException {
        requireSession();
        boolean changed = JdbcExecutor.inTransaction(connection -> salesOrderDAO.updatePaymentStatus(
                connection, orderId, AppSession.getStoreId(), "UNPAID", "PAID"));
        if (!changed) throw staleOrder();
    }

    /** Only an order that has not been completed can be cancelled; returns belong to M5. */
    public static boolean canCancel(String orderStatus) {
        return "PENDING".equals(orderStatus) || "DELIVERING".equals(orderStatus);
    }

    /** Cancels the order, refunds a paid one and returns its stock, all in one transaction. */
    public void cancelOrder(long orderId, String currentStatus) throws SQLException {
        requireSession();
        if (!canCancel(currentStatus)) throw new IllegalArgumentException("Không thể hủy đơn hàng đã kết thúc.");
        long storeId = AppSession.getStoreId();
        JdbcExecutor.inTransaction(connection -> {
            salesOrderDAO.updatePaymentStatus(connection, orderId, storeId, "PAID", "REFUNDED");
            // Fails for the second of two simultaneous cancellations, so stock is returned once.
            if (!salesOrderDAO.updateOrderStatus(connection, orderId, storeId, currentStatus, "CANCELLED")) {
                throw staleOrder();
            }
            for (Map<String, Object> item : salesOrderDAO.findItemQuantities(connection, orderId)) {
                inventoryService.restoreForCancel(connection, storeId,
                        ((Number) item.get("product_id")).longValue(), ((Number) item.get("quantity")).intValue());
            }
            return null;
        });
    }

    private static SQLException staleOrder() {
        return new SQLException("Đơn hàng vừa được thay đổi ở nơi khác. Vui lòng tải lại.");
    }

    private static String text(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value == null ? "" : value.toString();
    }

    private static void requireSession() {
        if (!AppSession.isAuthenticated() || !AppSession.isEmployee()) {
            throw new SecurityException("Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại.");
        }
    }

    private void validateSessionOwner(OrderDraft draft) {
        requireSession();
        if (AppSession.getEmployeeId() != draft.employeeId()) {
            throw new SecurityException("Đơn tại quầy phải thuộc nhân viên đang đăng nhập.");
        }
        if (AppSession.getStoreId() != draft.storeId()) {
            throw new SecurityException("Đơn tại quầy phải thuộc cửa hàng của nhân viên đang đăng nhập.");
        }
    }

    private PricedOrder price(Connection connection, List<CartItem> items, String promotionCode)
            throws SQLException {
        // Re-read the current sale price from M2's ProductService. Never trust UI prices/totals.
        List<PricedItem> pricedItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : items) {
            BigDecimal unitPrice = productService.sellingPriceForOrder(connection, item.productId());
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
            pricedItems.add(new PricedItem(item, unitPrice, lineTotal));
            subtotal = subtotal.add(lineTotal);
        }

        // Validate the voucher through M5 inside the same transaction.
        PromotionService.VoucherResult voucher =
                promotionService.validateForCheckout(connection, promotionCode, subtotal);
        BigDecimal total = subtotal.subtract(voucher.discountAmount()).max(BigDecimal.ZERO);
        return new PricedOrder(pricedItems, subtotal, voucher, total);
    }

    private long createOrderInTransaction(Connection connection, OrderDraft draft,
                                          BigDecimal confirmedTotal) throws SQLException {
        PricedOrder priced = price(connection, draft.items(), draft.promotionCode());
        PromotionService.VoucherResult voucher = priced.voucher();
        if (confirmedTotal != null && confirmedTotal.compareTo(priced.total()) != 0) {
            throw new PriceChangedException();
        }

        String insertOrder = "INSERT INTO dbo.sales_orders("
                + "order_code,customer_id,employee_id,store_id,subtotal,discount_amount,total_amount,"
                + "payment_method,payment_status,order_status,promotion_id) "
                + "OUTPUT INSERTED.order_id VALUES(?,?,?,?,?,?,?,?,?,?,?)";

        long orderId;
        try (PreparedStatement statement = connection.prepareStatement(insertOrder)) {
            statement.setString(1, draft.orderCode());
            if (draft.customerId() == null) statement.setNull(2, java.sql.Types.BIGINT);
            else statement.setLong(2, draft.customerId());

            statement.setLong(3, draft.employeeId());

            statement.setLong(4, draft.storeId());
            statement.setBigDecimal(5, priced.subtotal());
            statement.setBigDecimal(6, voucher.discountAmount());
            statement.setBigDecimal(7, priced.total());
            statement.setString(8, draft.paymentMethod());
            statement.setString(9, draft.paymentStatus());
            statement.setString(10, draft.orderStatus());

            if (voucher.promotionId() == null) statement.setNull(11, java.sql.Types.BIGINT);
            else statement.setLong(11, voucher.promotionId());


            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("Không lấy được order_id vừa tạo.");
                orderId = result.getLong(1);
            }
        }

        String insertItem = "INSERT INTO dbo.sales_order_items"
                + "(order_id,product_id,quantity,unit_price,line_total) VALUES(?,?,?,?,?)";
        try (PreparedStatement itemStatement = connection.prepareStatement(insertItem)) {
            for (PricedItem line : priced.items()) {
                CartItem item = line.source();
                itemStatement.setLong(1, orderId);
                itemStatement.setLong(2, item.productId());
                itemStatement.setInt(3, item.quantity());
                itemStatement.setBigDecimal(4, line.unitPrice());
                itemStatement.setBigDecimal(5, line.lineTotal());
                itemStatement.executeUpdate();
            }
        }

        // M4 performs the stock lock/check/decrement on this same transaction connection.
        // One fixed product order, so two tills selling the same products cannot deadlock.
        List<CartItem> byProduct = draft.items().stream()
                .sorted(Comparator.comparingLong(CartItem::productId)).toList();
        for (CartItem item : byProduct) {
            inventoryService.decrementForSale(
                    connection, draft.storeId(), item.productId(), item.quantity());
        }

        return orderId;
    }
}
