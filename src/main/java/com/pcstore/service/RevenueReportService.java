package com.pcstore.service;

import com.pcstore.config.AppSession;
import com.pcstore.dao.ReportDAO;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RevenueReportService {
    public static final StoreOption ALL_STORES = new StoreOption(0, "Tất cả cửa hàng");
    public enum Grouping { DAY, MONTH }

    public record RevenueRow(LocalDate period, int orderCount, BigDecimal revenue) { }

    public record StoreOption(long id, String name) {
        @Override public String toString() { return name; }
    }

    private final ReportDAO dao = new ReportDAO();

    public List<StoreOption> stores() throws SQLException {
        if (!AppSession.isAuthenticated() || !AppSession.isEmployee()) {
            throw new SecurityException("Cần đăng nhập bằng tài khoản nhân viên.");
        }
        boolean admin = "ADMIN".equals(AppSession.getRole());
        List<StoreOption> stores = new ArrayList<>();
        if (admin) stores.add(ALL_STORES);
        for (Map<String, Object> row : dao.stores(AppSession.getStoreId(), admin)) {
            stores.add(new StoreOption(((Number) row.get("store_id")).longValue(), (String) row.get("store_name")));
        }
        return List.copyOf(stores);
    }

    public List<RevenueRow> revenue(long storeId, LocalDate from, LocalDate to, Grouping grouping)
            throws SQLException {
        if (!AppSession.isAuthenticated() || !AppSession.isEmployee()
                || (storeId != AppSession.getStoreId() && !"ADMIN".equals(AppSession.getRole()))) {
            throw new SecurityException("Bạn không có quyền xem báo cáo của cửa hàng này.");
        }
        if (storeId <= 0) throw new IllegalArgumentException("Cửa hàng không hợp lệ.");
        validatePeriod(from, to, grouping);
        Date fromDate = Date.valueOf(from);
        Date toDate = Date.valueOf(to);
        List<Map<String, Object>> result = switch (grouping) {
            case DAY -> dao.dailyRevenue(fromDate, toDate, storeId);
            case MONTH -> dao.monthlyRevenue(fromDate, toDate, storeId);
        };
        return mapRows(result);
    }

    public List<RevenueRow> revenueForAllStores(LocalDate from, LocalDate to, Grouping grouping) throws SQLException {
        if (!AppSession.isAuthenticated() || !AppSession.isEmployee() || !"ADMIN".equals(AppSession.getRole())) {
            throw new SecurityException("Cần tài khoản quản trị để xem doanh thu tất cả cửa hàng.");
        }
        validatePeriod(from, to, grouping);
        Date fromDate = Date.valueOf(from);
        Date toDate = Date.valueOf(to);
        return mapRows(switch (grouping) {
            case DAY -> dao.dailyRevenueForAllStores(fromDate, toDate);
            case MONTH -> dao.monthlyRevenueForAllStores(fromDate, toDate);
        });
    }

    private static void validatePeriod(LocalDate from, LocalDate to, Grouping grouping) {
        if (from == null || to == null || to.isBefore(from) || grouping == null
                || from.isBefore(LocalDate.of(1753, 1, 1)) || to.isAfter(LocalDate.of(9999, 12, 30))) {
            throw new IllegalArgumentException("Khoảng ngày hoặc cách nhóm báo cáo không hợp lệ.");
        }
    }

    private static List<RevenueRow> mapRows(List<Map<String, Object>> result) {
        List<RevenueRow> rows = new ArrayList<>(result.size());
        for (Map<String, Object> row : result) {
            rows.add(new RevenueRow(((Date) row.get("report_date")).toLocalDate(),
                    ((Number) row.get("order_count")).intValue(), (BigDecimal) row.get("revenue")));
        }
        return List.copyOf(rows);
    }

    public void exportCsv(Path destination, Grouping grouping, List<RevenueRow> rows) throws IOException {
        String periodHeader = switch (grouping) {
            case DAY -> "Ngày";
            case MONTH -> "Tháng";
        };
        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            writer.write('\uFEFF');
            writer.write(periodHeader + ",Số đơn,Doanh thu\r\n");
            for (RevenueRow row : rows) {
                String period = grouping == Grouping.DAY ? row.period().toString()
                        : java.time.YearMonth.from(row.period()).toString();
                writer.write(period + "," + row.orderCount() + "," + row.revenue().toPlainString() + "\r\n");
            }
        }
    }
}
