package com.pcstore.service;

import com.pcstore.config.AppSession;
import com.pcstore.dao.AfterSalesDAO;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class AfterSalesService {
    private static final Set<String> WARRANTY_STATES = Set.of("ACTIVE", "REPAIRING", "EXPIRED", "CLOSED");
    private final AfterSalesDAO dao = new AfterSalesDAO();

    public List<Map<String, Object>> warranties(String keyword) throws SQLException {
        return dao.findStoreWarranties(employeeStore(), keyword == null ? "" : keyword.strip());
    }

    public List<Map<String, Object>> customerWarranties() throws SQLException {
        return dao.findCustomerWarranties(customerId());
    }

    public List<Map<String, Object>> soldItems(String orderCode) throws SQLException {
        return dao.findSoldItems(employeeStore(), orderCode(orderCode));
    }

    public String registerWarranty(long itemId, String serial, LocalDate start, LocalDate end, String note)
            throws SQLException {
        long storeId = employeeStore();
        if (itemId <= 0 || start == null || end == null || end.isBefore(start)) {
            throw new IllegalArgumentException("Dòng hàng hoặc thời hạn bảo hành không hợp lệ.");
        }
        String normalizedSerial = serial == null || serial.isBlank() ? null : serial.strip();
        if (normalizedSerial != null && normalizedSerial.length() > 100) {
            throw new IllegalArgumentException("Số serial dài tối đa 100 ký tự.");
        }
        String code = newCode("BH-");
        requireChanged(dao.insertWarranty(storeId, itemId, code, normalizedSerial,
                Date.valueOf(start), Date.valueOf(end), note), "Không tìm thấy dòng hàng đã thanh toán tại cửa hàng.");
        return code;
    }

    public void updateWarranty(long warrantyId, String status, String note) throws SQLException {
        long storeId = employeeStore();
        if (warrantyId <= 0 || status == null || !WARRANTY_STATES.contains(status)) {
            throw new IllegalArgumentException("Phiếu hoặc trạng thái bảo hành không hợp lệ.");
        }
        requireChanged(dao.updateWarranty(storeId, warrantyId, status, note), "Không tìm thấy phiếu bảo hành.");
    }

    public List<Map<String, Object>> returns() throws SQLException {
        return dao.findStoreReturns(employeeStore());
    }

    public List<Map<String, Object>> returnOrder(String code) throws SQLException {
        return dao.findStoreReturnOrder(employeeStore(), orderCode(code));
    }

    public String createStoreReturn(String orderCode, String reason) throws SQLException {
        long storeId = employeeStore();
        String code = newCode("DT-");
        requireChanged(dao.insertStoreReturn(storeId, orderCode(orderCode), code, requiredReason(reason)),
                "Không tìm thấy đơn đã thanh toán tại cửa hàng.");
        return code;
    }

    public String createCustomerReturn(String orderCode, String reason) throws SQLException {
        long id = customerId();
        String code = newCode("DT-");
        requireChanged(dao.insertCustomerReturn(id, orderCode(orderCode), code, requiredReason(reason)),
                "Không tìm thấy đơn đã thanh toán của bạn.");
        return code;
    }

    public void decideReturn(long returnId, boolean approved, String note) throws SQLException {
        long storeId = employeeStore();
        if (returnId <= 0) throw new IllegalArgumentException("Mã yêu cầu đổi trả không hợp lệ.");
        requireChanged(dao.decideReturn(storeId, returnId, approved ? "APPROVED" : "REJECTED", note),
                "Yêu cầu đổi trả không tồn tại hoặc đã được xử lý. Hãy tải lại danh sách.");
    }

    public void receiveReturn(long returnId, String note) throws SQLException {
        long storeId = employeeStore();
        requireChanged(dao.transitionReturn(storeId, returnId, "PENDING", "RECEIVED", note),
                "Chỉ có thể tiếp nhận yêu cầu đang chờ duyệt tại cửa hàng.");
    }

    public void completeReturn(long returnId, String note) throws SQLException {
        long storeId = employeeStore();
        requireChanged(dao.transitionReturn(storeId, returnId, "APPROVED", "COMPLETED", note),
                "Chỉ có thể hoàn tất yêu cầu đã duyệt tại cửa hàng.");
    }

    private static long employeeStore() {
        if (!AppSession.isAuthenticated() || !AppSession.isEmployee() || AppSession.getStoreId() <= 0) {
            throw new SecurityException("Cần đăng nhập bằng tài khoản nhân viên của cửa hàng.");
        }
        return AppSession.getStoreId();
    }

    private static long customerId() {
        if (!AppSession.isAuthenticated() || !AppSession.isCustomer() || AppSession.getCustomerId() <= 0) {
            throw new SecurityException("Cần đăng nhập bằng tài khoản khách hàng.");
        }
        return AppSession.getCustomerId();
    }

    private static String orderCode(String code) {
        if (code == null || code.isBlank() || code.strip().length() > 30) {
            throw new IllegalArgumentException("Mã đơn hàng không hợp lệ.");
        }
        return code.strip();
    }

    private static String requiredReason(String reason) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Hãy nhập lý do đổi trả.");
        return reason.strip();
    }

    private static String newCode(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 26);
    }

    private static void requireChanged(int count, String message) {
        if (count != 1) throw new IllegalStateException(message);
    }
}
