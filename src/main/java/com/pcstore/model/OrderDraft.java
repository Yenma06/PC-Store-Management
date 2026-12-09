package com.pcstore.model;

import java.math.BigDecimal;
import java.util.List;

public record OrderDraft(Long customerId, long employeeId, long storeId, String orderCode,
                         BigDecimal subtotal, BigDecimal discountAmount, BigDecimal totalAmount,
                         String paymentMethod, String paymentStatus, String orderStatus,
                         Long promotionId, List<CartItem> items) {
    public OrderDraft { items = items == null ? List.of() : List.copyOf(items); }
}
