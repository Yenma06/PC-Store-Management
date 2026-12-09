package com.pcstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record InvoiceData(String orderCode, LocalDateTime orderDate, String storeName, String employeeName,
                          String customerName, String customerPhone, List<InvoiceLine> lines,
                          BigDecimal subtotal, BigDecimal discountAmount, BigDecimal totalAmount,
                          String paymentMethod, String paymentStatus) {
    public InvoiceData { lines = lines == null ? List.of() : List.copyOf(lines); }
}
