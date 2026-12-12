package com.pcstore.model;

import java.util.List;
import java.util.Locale;

/**
 * Immutable checkout request shared by POS and customer storefront.
 * Prices, subtotal, discount and total are recalculated from database services by M3.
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
        String promotionCode,
        String paymentMethod,
        String paymentStatus,
        String orderStatus,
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
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Phương thức thanh toán không được để trống.");
        }
        if (paymentStatus == null || paymentStatus.isBlank()) {
            throw new IllegalArgumentException("Trạng thái thanh toán không được để trống.");
        }
        if (orderStatus == null || orderStatus.isBlank()) {
            throw new IllegalArgumentException("Trạng thái đơn hàng không được để trống.");
        }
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
     * Backward-compatible constructor for existing POS call sites.
     * Legacy money arguments are intentionally ignored; SalesService recomputes totals.
     */
    @Deprecated
    public OrderDraft(Long customerId, long employeeId, long storeId, String orderCode,
                      java.math.BigDecimal ignoredSubtotal,
                      java.math.BigDecimal ignoredDiscountAmount,
                      java.math.BigDecimal ignoredTotalAmount,
                      String paymentMethod, String paymentStatus, String orderStatus,
                      Long ignoredPromotionId, List<CartItem> items) {
        this("STORE", customerId, employeeId, storeId, orderCode,
                null, null, null, null, null,
                paymentMethod, paymentStatus, orderStatus, items);
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " không được để trống.");
        }
    }
}
