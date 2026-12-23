package com.pcstore.service;

import com.pcstore.config.AppSession;
import com.pcstore.dao.PromotionDAO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** M3/M5 share promotion validation; schema stores both campaigns and codes in dbo.promotions. */
public class PromotionService {
    private final PromotionDAO promotionDAO = new PromotionDAO();

    public record PromotionInput(String code, String name, String discountType, BigDecimal discountValue,
                                 BigDecimal minimumOrderValue, BigDecimal maximumDiscount,
                                 LocalDateTime startAt, LocalDateTime endAt, String note, boolean active) { }

    public List<Map<String, Object>> listPromotions() throws SQLException {
        requireEmployee();
        return promotionDAO.findAll();
    }

    public List<Map<String, Object>> searchPromotions(String keyword, boolean vouchersOnly, Boolean active)
            throws SQLException {
        requireEmployee();
        String status = active == null ? null : active ? "ACTIVE" : "INACTIVE";
        return promotionDAO.search(keyword == null ? "" : keyword.strip(), vouchersOnly, status);
    }

    public List<Map<String, Object>> activePromotions() throws SQLException {
        return promotionDAO.findActivePromotions();
    }

    public List<Map<String, Object>> customerOffers() throws SQLException {
        return promotionDAO.findCustomerOffers();
    }

    public long savePromotion(Long id, PromotionInput input) throws SQLException {
        requireEmployee();
        String name = input.name() == null ? "" : input.name().strip();
        String code = input.code() == null || input.code().isBlank() ? null : input.code().strip();
        if (name.isEmpty() || name.length() > 180 || (code != null && code.length() > 40)) {
            throw new IllegalArgumentException("Tên hoặc mã khuyến mãi không hợp lệ.");
        }
        if (input.startAt() == null || input.endAt() == null || input.endAt().isBefore(input.startAt())) {
            throw new IllegalArgumentException("Khoảng thời gian khuyến mãi không hợp lệ.");
        }
        String type = input.discountType();
        BigDecimal value = input.discountValue();
        if ((!"PERCENT".equals(type) && !"FIXED".equals(type)) || value == null || value.signum() <= 0
                || ("PERCENT".equals(type) && value.compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new IllegalArgumentException("Loại hoặc mức giảm khuyến mãi không hợp lệ.");
        }
        BigDecimal minimum = input.minimumOrderValue() == null ? BigDecimal.ZERO : input.minimumOrderValue();
        BigDecimal maximum = input.maximumDiscount();
        if (minimum.signum() < 0 || (maximum != null && maximum.signum() < 0)) {
            throw new IllegalArgumentException("Mức đơn tối thiểu và mức giảm tối đa phải từ 0 trở lên.");
        }
        validateDecimal(value, 2);
        validateDecimal(minimum, 0);
        if (maximum != null) validateDecimal(maximum, 0);

        String status = input.active() ? "ACTIVE" : "INACTIVE";
        try {
            if (id == null) {
                return promotionDAO.insert(code, name, type, value, minimum, maximum, input.startAt(),
                        input.endAt(), input.note(), status);
            }
            if (id <= 0 || promotionDAO.update(id, code, name, type, value, minimum, maximum,
                    input.startAt(), input.endAt(), input.note(), status) != 1) {
                throw new IllegalArgumentException("Không tìm thấy khuyến mãi cần sửa.");
            }
            return id;
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2601 || ex.getErrorCode() == 2627) {
                throw new IllegalArgumentException("Mã voucher đã được sử dụng.", ex);
            }
            throw ex;
        }
    }

    public void setPromotionActive(long id, boolean active) throws SQLException {
        requireEmployee();
        if (id <= 0 || promotionDAO.updateStatus(id, active ? "ACTIVE" : "INACTIVE") != 1) {
            throw new IllegalArgumentException("Không tìm thấy khuyến mãi cần cập nhật.");
        }
    }

    private static void validateDecimal(BigDecimal amount, int scale) {
        BigDecimal normalized = amount.stripTrailingZeros();
        if (normalized.scale() > scale || amount.compareTo(BigDecimal.TEN.pow(15 - scale)) >= 0) {
            throw new IllegalArgumentException("Số tiền vượt quá giới hạn hoặc có quá nhiều chữ số thập phân.");
        }
    }

    private static void requireEmployee() {
        if (!AppSession.isAuthenticated() || !AppSession.isEmployee()) {
            throw new SecurityException("Cần đăng nhập bằng tài khoản nhân viên.");
        }
    }

    public List<Map<String, Object>> activeVouchers() throws SQLException {
        return promotionDAO.findActiveVouchers();
    }

    public record VoucherResult(Long promotionId, BigDecimal discountAmount) { }

    /**
     * Validates a voucher and calculates its discount using the caller's JDBC connection.
     * The same transaction that creates the order can therefore validate voucher terms
     * without trusting a discount amount supplied by the UI.
     */
    public VoucherResult validateForCheckout(java.sql.Connection connection, String code,
                                             BigDecimal orderSubtotal) throws SQLException {
        if (orderSubtotal == null || orderSubtotal.signum() < 0) {
            throw new IllegalArgumentException("Tổng tiền hàng không hợp lệ.");
        }
        if (code == null || code.isBlank()) return new VoucherResult(null, BigDecimal.ZERO);

        List<Map<String, Object>> matches =
                promotionDAO.findActiveVoucherByCode(connection, code.trim());
        if (matches.isEmpty()) throw new SQLException("Mã voucher không tồn tại, đã hết hạn hoặc đã bị khóa.");

        Map<String, Object> promotion = matches.get(0);
        BigDecimal minimum = asDecimal(promotion.get("minimum_order_value"));
        if (orderSubtotal.compareTo(minimum) < 0) {
            throw new SQLException("Đơn hàng chưa đạt giá trị tối thiểu để sử dụng voucher.");
        }

        BigDecimal discount = calculateDiscount(promotion, orderSubtotal);
        Object id = promotion.get("promotion_id");
        if (!(id instanceof Number number)) throw new SQLException("Không đọc được mã chương trình khuyến mãi.");
        return new VoucherResult(number.longValue(), discount);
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
            // Order totals and discounts are stored as whole VND in SQL Server.
            discount = value.setScale(0, RoundingMode.HALF_UP);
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
