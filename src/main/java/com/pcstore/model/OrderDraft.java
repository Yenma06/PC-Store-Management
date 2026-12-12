package com.pcstore.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Immutable input shared by POS and customer checkout.
 * For STORE orders employeeId is required. For CUSTOMER orders employeeId is null
 * and recipient details are required. Online orders require migration 02.
 */
public record OrderDraft(
        String orderChannel,
        Long customerId,
        Long employeeId,
        long storeId,
        String orderCode,
        String recipientName,
        String recipientPhone,
        String shippingAddress,
        String customerNote,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        String paymentMethod,
        String paymentStatus,
        String orderStatus,
        Long promotionId,
        List<CartItem> items) {

    public OrderDraft {
        orderChannel = orderChannel == null ? "STORE" : orderChannel.trim().toUpperCase(Locale.ROOT);
        if (!"STORE".equals(orderChannel) && !"CUSTOMER".equals(orderChannel)) {
            throw new IllegalArgumentException("orderChannel chỉ nhận STORE hoặc CUSTOMER.");
        }
        if (storeId <= 0) throw new IllegalArgumentException("Phải chọn cửa hàng xử lý đơn.");
        if (orderCode == null || orderCode.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống.");
        }
        Objects.requireNonNull(subtotal, "subtotal không được null.");
        Objects.requireNonNull(discountAmount, "discountAmount không được null.");
        Objects.requireNonNull(totalAmount, "totalAmount không được null.");
        Objects.requireNonNull(paymentMethod, "paymentMethod không được null.");
        Objects.requireNonNull(paymentStatus, "paymentStatus không được null.");
        Objects.requireNonNull(orderStatus, "orderStatus không được null.");
        items = items == null ? List.of() : List.copyOf(items);

        if ("STORE".equals(orderChannel)) {
            if (employeeId == null || employeeId <= 0) {
                throw new IllegalArgumentException("Đơn tại quầy phải có employeeId.");
            }
        } else {
            if (customerId == null || customerId <= 0) {
                throw new IllegalArgumentException("Đơn online phải lấy customerId từ AppSession.");
            }
            if (employeeId != null) {
                throw new IllegalArgumentException("Đơn online phải có employeeId = null.");
            }
            requireText(recipientName, "Tên người nhận");
            requireText(recipientPhone, "Số điện thoại người nhận");
            requireText(shippingAddress, "Địa chỉ giao hàng");
        }
    }

    /**
     * Backward-compatible constructor for existing POS code.
     * It creates a STORE order; customer checkout must use the full constructor.
     */
    public OrderDraft(Long customerId, long employeeId, long storeId, String orderCode,
                      BigDecimal subtotal, BigDecimal discountAmount, BigDecimal totalAmount,
                      String paymentMethod, String paymentStatus, String orderStatus,
                      Long promotionId, List<CartItem> items) {
        this("STORE", customerId, employeeId, storeId, orderCode,
                null, null, null, null,
                subtotal, discountAmount, totalAmount,
                paymentMethod, paymentStatus, orderStatus, promotionId, items);
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " không được để trống.");
        }
    }
}
