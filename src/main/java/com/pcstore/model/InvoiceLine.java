package com.pcstore.model;

import java.math.BigDecimal;

public record InvoiceLine(String sku, String productName, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) { }
