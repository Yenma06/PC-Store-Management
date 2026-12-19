package com.pcstore.model;

import java.util.List;

/**
 * Point-of-sale request. A customer reference is optional; each order is
 * created by an authenticated employee at a selected store.
 */
public record OrderDraft(
        Long customerId,
        long employeeId,
        long storeId,
        String orderCode,
        String promotionCode,
        String paymentMethod,
        String paymentStatus,
        String orderStatus,
        List<CartItem> items) {

    public OrderDraft {
        if (customerId != null && customerId <= 0) {
            throw new IllegalArgumentException("customerId phải là mã khách hàng hợp lệ hoặc null.");
        }
        if (employeeId <= 0) throw new IllegalArgumentException("Đơn tại quầy phải có employeeId.");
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
    }

    /**
     * Compatibility constructor for existing POS call sites.
     * Legacy monetary values are ignored; SalesService recalculates totals from SQL.
     */
    @Deprecated
    public OrderDraft(Long customerId, long employeeId, long storeId, String orderCode,
                      java.math.BigDecimal ignoredSubtotal,
                      java.math.BigDecimal ignoredDiscountAmount,
                      java.math.BigDecimal ignoredTotalAmount,
                      String paymentMethod, String paymentStatus, String orderStatus,
                      Long ignoredPromotionId, List<CartItem> items) {
        this(customerId, employeeId, storeId, orderCode, null,
                paymentMethod, paymentStatus, orderStatus, items);
    }
}
