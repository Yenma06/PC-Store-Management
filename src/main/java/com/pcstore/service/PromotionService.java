package com.pcstore.service;

import com.pcstore.dao.PromotionDAO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** M3/M5 share promotion validation; schema stores both campaigns and codes in dbo.promotions. */
public class PromotionService {
    private final PromotionDAO promotionDAO = new PromotionDAO();

    public List<Map<String, Object>> activeVouchers() throws SQLException {
        return promotionDAO.findActiveVouchers();
    }

    public BigDecimal calculateDiscount(Map<String, Object> promotion, BigDecimal orderSubtotal) {
        if (promotion == null || orderSubtotal == null) return BigDecimal.ZERO;
        BigDecimal minimum = asDecimal(promotion.get("minimum_order_value"));
        if (orderSubtotal.compareTo(minimum) < 0) return BigDecimal.ZERO;
        BigDecimal value = asDecimal(promotion.get("discount_value"));
        BigDecimal discount;
        if ("PERCENT".equalsIgnoreCase(String.valueOf(promotion.get("discount_type")))) {
            discount = orderSubtotal.multiply(value).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        } else {
            discount = value;
        }
        Object max = promotion.get("maximum_discount");
        if (max != null) discount = discount.min(asDecimal(max));
        return discount.min(orderSubtotal).max(BigDecimal.ZERO);
    }

    private BigDecimal asDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        return value instanceof BigDecimal b ? b : new BigDecimal(value.toString());
    }
}
