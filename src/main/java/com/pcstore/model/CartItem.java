package com.pcstore.model;

import java.math.BigDecimal;

public record CartItem(long productId, String sku, String productName, int quantity, BigDecimal unitPrice) {
    public CartItem {
        if (quantity <= 0) throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
        if (unitPrice == null || unitPrice.signum() < 0) throw new IllegalArgumentException("Đơn giá không hợp lệ.");
    }
    public BigDecimal lineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
