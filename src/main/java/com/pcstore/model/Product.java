package com.pcstore.model;

import java.math.BigDecimal;

public record Product(long productId, String sku, String productName, long categoryId, long brandId,
                      BigDecimal salePrice, int warrantyMonths, String imagePath, String status) { }
