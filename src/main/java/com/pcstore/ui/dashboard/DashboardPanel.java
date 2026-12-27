package com.pcstore.ui.dashboard;

import com.pcstore.config.AppSession;
import com.pcstore.dao.DashboardDAO;
import com.pcstore.ui.theme.UITheme;
import com.pcstore.ui.theme.NavIcon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JSpinner;
import javax.swing.JFormattedTextField;
import javax.swing.SwingConstants;
import javax.swing.SpinnerDateModel;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import com.pcstore.config.AppSession;
import com.pcstore.service.EmployeeService;
import com.pcstore.ui.UiTask;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import javax.swing.*;

/**
 * Employee operations dashboard.
 *
 * Static layout is managed by NetBeans GUI Builder in DashboardPanel.form.
 * Source code is limited to data loading, event handling and the dynamic
 * chart/table contents inserted into the host panels defined by the Form.
 */
public class DashboardPanel extends JPanel {
    private static final Locale VIETNAMESE = Locale.forLanguageTag("vi-VN");
    private static final Color BLUE = new Color(45, 105, 190);
    private static final DateTimeFormatter CHART_DATE =
            DateTimeFormatter.ofPattern("dd/MM");

    private final Consumer<String> navigate;
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    private final DefaultTableModel recentOrdersModel = createTableModel(
            "Mã đơn", "Khách hàng", "Ngày tạo", "Tổng tiền", "Trạng thái");
    private final DefaultTableModel lowStockModel = createTableModel(
            "Mã SP", "Tên sản phẩm", "Tồn kho", "Ngưỡng cảnh báo");

    private JTable tblRecentOrders;
    private JTable tblLowStock;
    private RevenueChartPanel revenueChart;
    private JSpinner dateFromPicker;
    private JSpinner dateToPicker;
    private JButton btnApplyRevenueRange;
    private LocalDate selectedStartDate = LocalDate.now().minusDays(6);
    private LocalDate selectedEndDate = LocalDate.now();
    private boolean loading;
    private boolean refreshQueued;

    public DashboardPanel() {
        this(null);
    }

    public DashboardPanel(Consumer<String> navigate) {
        initComponents();
        this.navigate = navigate;
        setName("DashboardPanel");
        configureDashboard();
        installDynamicContents();
        showEmptyData();

        if (navigate == null) {
            btnQuickOrder.setEnabled(false);
            btnQuickProduct.setEnabled(false);
            btnQuickImport.setEnabled(false);
            btnViewOrders.setEnabled(false);
            btnViewLowStock.setEnabled(false);
        }
    }

    /**
     * Refresh the currently authenticated store's figures without blocking
     * Swing's event-dispatch thread.
     */
    public void refreshData() {
        if (loading) {
            refreshQueued = true;
            return;
        }

        long storeId = AppSession.getStoreId();
        if (!AppSession.isAuthenticated() || storeId <= 0) {
            showEmptyData();
            lblDataStatus.setText(
                    "Đăng nhập bằng tài khoản nhân viên để xem dữ liệu cửa hàng.");
            return;
        }

        loading = true;
        btnRefresh.setEnabled(false);
        setRevenueFilterEnabled(false);
        LocalDate rangeStart = selectedStartDate;
        LocalDate rangeEnd = selectedEndDate;
        lblDataStatus.setText("Đang cập nhật dữ liệu doanh thu từ "
                + rangeStart.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + " đến " + rangeEnd.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "...");

        SwingWorker<DashboardData, Void> worker = new SwingWorker<>() {
            @Override
            protected DashboardData doInBackground() throws Exception {
                return new DashboardData(
                        dashboardDAO.findSummary(storeId),
                        dashboardDAO.findRevenueByDateRange(storeId, rangeStart, rangeEnd),
                        dashboardDAO.findRecentOrders(storeId),
                        dashboardDAO.findLowStockProducts(storeId));
            }

            @Override
            protected void done() {
                loading = false;
                btnRefresh.setEnabled(true);
                setRevenueFilterEnabled(true);
                try {
                    renderData(get());
                    lblDataStatus.setText("Cập nhật lúc "
                            + new SimpleDateFormat("HH:mm:ss").format(new Date()));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    lblDataStatus.setText("Đã dừng cập nhật dữ liệu Dashboard.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    String detail = cause.getMessage();
                    lblDataStatus.setText("Không tải được dữ liệu. Kiểm tra kết nối SQL Server"
                            + (detail == null || detail.isBlank()
                                    ? "." : ": " + safeText(detail)));
                } finally {
                    if (refreshQueued) {
                        refreshQueued = false;
                        refreshData();
                    }
                }
            }
        };
        worker.execute();
    }

    /**
     * Adjusts presentation only. All static controls and panels are declared
     * in DashboardPanel.form and remain editable through the Design tab.
     */
    private void configureDashboard() {
        setBackground(UITheme.WORKSPACE);
        scrollDashboard.setBorder(null);
        pnlContent.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        pnlHeading.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlMetrics.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        pnlHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlMetrics.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRevenueSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlOrdersSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlLowStockSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlFooter.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlHeading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        pnlMetrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 116));
        pnlFooter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        styleSection(pnlRevenueSection, 238);
        styleSection(pnlOrdersSection, 238);
        styleSection(pnlLowStockSection, 238);

        styleMetricCard(pnlRevenueCard);
        styleMetricCard(pnlOrdersCard);
        styleMetricCard(pnlProductsCard);
        styleMetricCard(pnlLowStockCard);

        styleMetricValue(lblRevenueValue, BLUE);
        styleMetricValue(lblOrdersValue, new Color(28, 137, 87));
        styleMetricValue(lblProductsValue, BLUE);
        styleMetricValue(lblLowStockValue, new Color(190, 65, 65));

        styleSectionTitle(lblRevenueSectionTitle);
        styleSectionTitle(lblOrdersSectionTitle);
        styleSectionTitle(lblLowStockTitle);
        lblHeading.setForeground(UITheme.TEXT);
        lblSubtitle.setForeground(UITheme.MUTED);
        lblRevenueTitle.setForeground(UITheme.TEXT);
        lblOrdersTitle.setForeground(UITheme.TEXT);
        lblProductsTitle.setForeground(UITheme.TEXT);
        lblLowStockCardTitle.setForeground(UITheme.TEXT);
        lblRevenueHint.setForeground(UITheme.MUTED);
        lblOrdersHint.setForeground(UITheme.MUTED);
        lblProductsHint.setForeground(UITheme.MUTED);
        lblLowStockHint.setForeground(UITheme.MUTED);
        lblRevenueTitle.setIcon(new NavIcon("money"));
        lblOrdersTitle.setIcon(new NavIcon("orders"));
        lblProductsTitle.setIcon(new NavIcon("products"));
        lblLowStockCardTitle.setIcon(new NavIcon("inventory"));
        lblRevenueTitle.setIconTextGap(8);
        lblOrdersTitle.setIconTextGap(8);
        lblProductsTitle.setIconTextGap(8);
        lblLowStockCardTitle.setIconTextGap(8);

        btnQuickOrder.setText("Tạo đơn hàng");
        btnQuickProduct.setText("Thêm sản phẩm");
        btnQuickImport.setText("Nhập kho");
        btnRefresh.setText("");
        stylePrimaryButton(btnQuickOrder);
        btnQuickOrder.setForeground(Color.WHITE);
        btnQuickOrder.setBackground(BLUE);
        btnQuickOrder.setIcon(new NavIcon("sales"));
        btnQuickProduct.setIcon(new NavIcon("products"));
        btnQuickImport.setIcon(new NavIcon("supplierImport"));
        btnRefresh.setIcon(new NavIcon("refresh"));
        btnViewOrders.setIcon(new NavIcon("orders"));
        btnViewLowStock.setIcon(new NavIcon("inventory"));
        styleSecondaryButton(btnQuickProduct);
        styleSecondaryButton(btnQuickImport);
        styleSecondaryButton(btnRefresh);
        styleLinkButton(btnViewOrders);
        styleLinkButton(btnViewLowStock);

        lblDataStatus.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblDataStatus.setForeground(UITheme.MUTED);
        configureRevenueDateControls();

        pnlChartHost.setPreferredSize(new Dimension(900, 175));
        pnlRecentOrdersHost.setPreferredSize(new Dimension(900, 178));
        pnlLowStockHost.setPreferredSize(new Dimension(900, 178));
    }

    /**
     * Date filters are installed at runtime so the chart remains a compact
     * GUI Builder form while the date selection can be adjusted in Java.
     */
    private void configureRevenueDateControls() {
        dateFromPicker = createDatePicker(selectedStartDate);
        dateToPicker = createDatePicker(selectedEndDate);
        btnApplyRevenueRange = new JButton("Áp dụng");

        styleDatePicker(dateFromPicker);
        styleDatePicker(dateToPicker);
        styleSecondaryButton(btnApplyRevenueRange);
        btnApplyRevenueRange.addActionListener(e -> applyRevenueDateRange());

        lblRevenueLegend.setText("Doanh thu đã thanh toán");
        lblRevenueLegend.setIcon(new NavIcon("money"));
        lblRevenueLegend.setIconTextGap(5);
        lblRevenueLegend.setForeground(UITheme.MUTED);
        lblRevenueLegend.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        JPanel rangePanel = new JPanel(new java.awt.FlowLayout(
                java.awt.FlowLayout.RIGHT, 6, 0));
        rangePanel.setOpaque(false);
        JLabel lblFrom = new JLabel("Từ");
        JLabel lblTo = new JLabel("Đến");
        lblFrom.setForeground(UITheme.MUTED);
        lblTo.setForeground(UITheme.MUTED);
        lblFrom.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblTo.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        rangePanel.add(lblRevenueLegend);
        rangePanel.add(lblFrom);
        rangePanel.add(dateFromPicker);
        rangePanel.add(lblTo);
        rangePanel.add(dateToPicker);
        rangePanel.add(btnApplyRevenueRange);

        pnlRevenueHeader.remove(lblRevenueLegend);
        pnlRevenueHeader.add(rangePanel, BorderLayout.EAST);
        pnlRevenueHeader.revalidate();
        pnlRevenueHeader.repaint();
    }

    private static JSpinner createDatePicker(LocalDate initialDate) {
        Date initial = Date.from(initialDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(
                initial, null, new Date(), Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        spinner.setPreferredSize(new Dimension(100, 30));
        return spinner;
    }

    private static void styleDatePicker(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DateEditor dateEditor) {
            JFormattedTextField field = dateEditor.getTextField();
            field.setColumns(8);
            field.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            field.setForeground(UITheme.TEXT);
            field.setBackground(Color.WHITE);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BORDER),
                    BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        }
    }

    private void applyRevenueDateRange() {
        try {
            dateFromPicker.commitEdit();
            dateToPicker.commitEdit();

            LocalDate from = ((Date) dateFromPicker.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate to = ((Date) dateToPicker.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();

            if (from.isAfter(to)) {
                JOptionPane.showMessageDialog(this,
                        "Ngày bắt đầu không được sau ngày kết thúc.",
                        "Khoảng thời gian không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (to.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "Không thể xem doanh thu của ngày trong tương lai.",
                        "Ngày kết thúc không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
            long days = ChronoUnit.DAYS.between(from, to) + 1;
            if (days > 31) {
                JOptionPane.showMessageDialog(this,
                        "Biểu đồ chỉ hỗ trợ tối đa 31 ngày mỗi lần để bảo đảm dễ đọc.",
                        "Khoảng thời gian quá dài", JOptionPane.WARNING_MESSAGE);
                return;
            }

            selectedStartDate = from;
            selectedEndDate = to;
            refreshData();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ngày nhập không hợp lệ. Vui lòng dùng định dạng dd/MM/yyyy.",
                    "Ngày không hợp lệ", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void setRevenueFilterEnabled(boolean enabled) {
        if (dateFromPicker != null) dateFromPicker.setEnabled(enabled);
        if (dateToPicker != null) dateToPicker.setEnabled(enabled);
        if (btnApplyRevenueRange != null) btnApplyRevenueRange.setEnabled(enabled);
    }

    /**
     * These panels are visible/editable in Design. Their live chart and
     * database-backed tables are inserted here at runtime.
     */
    private void installDynamicContents() {
        revenueChart = new RevenueChartPanel();
        pnlChartHost.removeAll();
        pnlChartHost.setLayout(new BorderLayout());
        pnlChartHost.add(revenueChart, BorderLayout.CENTER);

        tblRecentOrders = createTable(recentOrdersModel);
        tblRecentOrders.getColumnModel().getColumn(0).setPreferredWidth(130);
        tblRecentOrders.getColumnModel().getColumn(1).setPreferredWidth(190);
        tblRecentOrders.getColumnModel().getColumn(2).setPreferredWidth(125);
        tblRecentOrders.getColumnModel().getColumn(3).setPreferredWidth(130);
        tblRecentOrders.getColumnModel().getColumn(4).setPreferredWidth(120);
        tblRecentOrders.getColumnModel().getColumn(4)
                .setCellRenderer(new OrderStatusRenderer());
        pnlRecentOrdersHost.removeAll();
        pnlRecentOrdersHost.setLayout(new BorderLayout());
        pnlRecentOrdersHost.add(new JScrollPane(tblRecentOrders), BorderLayout.CENTER);

        tblLowStock = createTable(lowStockModel);
        tblLowStock.getColumnModel().getColumn(0).setPreferredWidth(140);
        tblLowStock.getColumnModel().getColumn(1).setPreferredWidth(340);
        tblLowStock.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblLowStock.getColumnModel().getColumn(3).setPreferredWidth(150);
        pnlLowStockHost.removeAll();
        pnlLowStockHost.setLayout(new BorderLayout());
        pnlLowStockHost.add(new JScrollPane(tblLowStock), BorderLayout.CENTER);

        btnQuickOrder.addActionListener(e -> navigateTo("sales"));
        btnQuickProduct.addActionListener(e -> navigateTo("products"));
        btnQuickImport.addActionListener(e -> navigateTo("supplierImport"));
        btnViewOrders.addActionListener(e -> navigateTo("orders"));
        btnViewLowStock.addActionListener(e -> navigateTo("supplierImport"));
        btnRefresh.addActionListener(e -> refreshData());

        revalidate();
        repaint();
    }

    private void navigateTo(String pageKey) {
        if (navigate != null) {
            navigate.accept(pageKey);
        }
    }

    private void showEmptyData() {
        lblRevenueValue.setText("0 ₫");
        lblOrdersValue.setText("0");
        lblProductsValue.setText("0");
        lblLowStockValue.setText("0");
        recentOrdersModel.setRowCount(0);
        lowStockModel.setRowCount(0);
        revenueChart.setPoints(Collections.emptyList());
    }

    private void renderData(DashboardData data) {
        Map<String, Object> summary = data.summary();
        lblRevenueValue.setText(formatMoney(summary.get("revenue_today")));
        lblOrdersValue.setText(formatCount(summary.get("orders_today")));
        lblProductsValue.setText(formatCount(summary.get("selling_products")));
        lblLowStockValue.setText(formatCount(summary.get("low_stock_count")));

        recentOrdersModel.setRowCount(0);
        if (data.recentOrders().isEmpty()) {
            recentOrdersModel.addRow(new Object[]{
                "—", "Chưa có đơn hàng", "—", "—", "—"
            });
        } else {
            for (Map<String, Object> row : data.recentOrders()) {
                recentOrdersModel.addRow(new Object[]{
                    value(row, "order_code"),
                    value(row, "customer_name"),
                    formatDate(row.get("order_date")),
                    formatMoney(row.get("total_amount")),
                    orderStatus(value(row, "order_status"),
                            value(row, "payment_status"))
                });
            }
        }

        lowStockModel.setRowCount(0);
        if (data.lowStockProducts().isEmpty()) {
            lowStockModel.addRow(new Object[]{
                "—", "Không có sản phẩm dưới ngưỡng cảnh báo", "—", "—"
            });
        } else {
            for (Map<String, Object> row : data.lowStockProducts()) {
                lowStockModel.addRow(new Object[]{
                    value(row, "sku"),
                    value(row, "product_name"),
                    formatCount(row.get("quantity")),
                    formatCount(row.get("warning_threshold"))
                });
            }
        }

        Map<LocalDate, Double> revenueByDate = new HashMap<>();
        for (Map<String, Object> row : data.revenue()) {
            LocalDate date = asLocalDate(row.get("revenue_date"));
            if (date != null) {
                revenueByDate.put(date,
                        numberValue(row.get("revenue_amount")).doubleValue());
            }
        }

        List<RevenuePoint> points = new ArrayList<>();
        for (LocalDate date = selectedStartDate;
                !date.isAfter(selectedEndDate);
                date = date.plusDays(1)) {
            points.add(new RevenuePoint(
                    date.format(CHART_DATE),
                    revenueByDate.getOrDefault(date, 0.0)));
        }
        revenueChart.setPoints(points);
    }

    private static void styleSection(JPanel panel, int height) {
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(13, 15, 13, 15)));
        panel.setPreferredSize(new Dimension(900, height));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    private static void styleMetricCard(JPanel panel) {
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(11, 13, 10, 13)));
        panel.setPreferredSize(new Dimension(235, 102));
        panel.setMinimumSize(new Dimension(180, 96));
        panel.setMaximumSize(new Dimension(260, 108));
    }

    private static void styleMetricValue(JLabel label, Color color) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        label.setForeground(color);
        label.setBorder(BorderFactory.createEmptyBorder(7, 0, 4, 0));
    }

    private static void styleSectionTitle(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(UITheme.TEXT);
    }

    private static void stylePrimaryButton(JButton button) {
        // BasicButtonUI paints the configured background/foreground consistently
        // across Nimbus and other installed Look & Feels.
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
    }

    private static void styleSecondaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(UITheme.TEXT);
        button.setBackground(Color.WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
    }

    private static void styleLinkButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(BLUE);
        button.setBackground(Color.WHITE);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 4));
        button.setFocusPainted(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
    }

    private static LocalDate asLocalDate(Object value) {
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate();
        }
        if (value instanceof java.sql.Timestamp timestamp) {
            return timestamp.toLocalDateTime().toLocalDate();
        }
        if (value instanceof LocalDate date) {
            return date;
        }
        return null;
    }

    private static String formatDate(Object value) {
        if (value instanceof Date date) {
            return new SimpleDateFormat("dd/MM/yyyy").format(date);
        }
        if (value instanceof LocalDate date) {
            return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        return value == null ? "—" : value.toString();
    }

    private static String formatMoney(Object value) {
        return NumberFormat.getNumberInstance(VIETNAMESE)
                .format(numberValue(value)) + " ₫";
    }

    private static String formatCount(Object value) {
        return NumberFormat.getIntegerInstance(VIETNAMESE)
                .format(numberValue(value));
    }

    private static BigDecimal numberValue(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        if (value != null) {
            try {
                return new BigDecimal(value.toString());
            } catch (NumberFormatException ignored) {
                return BigDecimal.ZERO;
            }
        }
        return BigDecimal.ZERO;
    }

    private static String value(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value == null || value.toString().isBlank()
                ? "—" : value.toString();
    }

    private static String orderStatus(String status, String paymentStatus) {
        if ("REFUNDED".equalsIgnoreCase(paymentStatus)) {
            return "Đã hoàn tiền";
        }
        return switch (status == null ? "" : status.toUpperCase(Locale.ROOT)) {
            case "COMPLETED" -> "Hoàn thành";
            case "DELIVERING" -> "Đang giao";
            case "CANCELLED" -> "Đã hủy";
            case "PENDING" -> "Chờ xử lý";
            default -> "Chưa xác định";
        };
    }

    private static String safeText(String value) {
        String text = value.replaceAll("[\\r\\n\\t]+", " ").trim();
        return text.length() > 90 ? text.substring(0, 90) + "…" : text;
    }

    private static DefaultTableModel createTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        table.setForeground(UITheme.TEXT);
        table.setBackground(Color.WHITE);
        table.setRowHeight(32);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(237, 241, 246));
        table.setSelectionBackground(new Color(232, 241, 253));
        table.setSelectionForeground(UITheme.TEXT);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 10));
        table.getTableHeader().setForeground(new Color(83, 97, 116));
        table.getTableHeader().setBackground(new Color(242, 246, 251));
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.setBorder(BorderFactory.createEmptyBorder());
        return table;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {

        scrollDashboard = new javax.swing.JScrollPane();
        pnlContent = new javax.swing.JPanel();
        pnlHeading = new javax.swing.JPanel();
        pnlHeadingText = new javax.swing.JPanel();
        lblHeading = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        pnlActions = new javax.swing.JPanel();
        btnQuickOrder = new javax.swing.JButton();
        btnQuickProduct = new javax.swing.JButton();
        btnQuickImport = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        pnlMetrics = new javax.swing.JPanel();
        pnlRevenueCard = new javax.swing.JPanel();
        lblRevenueTitle = new javax.swing.JLabel();
        lblRevenueValue = new javax.swing.JLabel();
        lblRevenueHint = new javax.swing.JLabel();
        pnlOrdersCard = new javax.swing.JPanel();
        lblOrdersTitle = new javax.swing.JLabel();
        lblOrdersValue = new javax.swing.JLabel();
        lblOrdersHint = new javax.swing.JLabel();
        pnlProductsCard = new javax.swing.JPanel();
        lblProductsTitle = new javax.swing.JLabel();
        lblProductsValue = new javax.swing.JLabel();
        lblProductsHint = new javax.swing.JLabel();
        pnlLowStockCard = new javax.swing.JPanel();
        lblLowStockCardTitle = new javax.swing.JLabel();
        lblLowStockValue = new javax.swing.JLabel();
        lblLowStockHint = new javax.swing.JLabel();
        pnlRevenueSection = new javax.swing.JPanel();
        pnlRevenueHeader = new javax.swing.JPanel();
        lblRevenueSectionTitle = new javax.swing.JLabel();
        lblRevenueLegend = new javax.swing.JLabel();
        pnlChartHost = new javax.swing.JPanel();
        lblChartPlaceholder = new javax.swing.JLabel();
        pnlOrdersSection = new javax.swing.JPanel();
        pnlOrdersHeader = new javax.swing.JPanel();
        lblOrdersSectionTitle = new javax.swing.JLabel();
        btnViewOrders = new javax.swing.JButton();
        pnlRecentOrdersHost = new javax.swing.JPanel();
        lblRecentOrdersPlaceholder = new javax.swing.JLabel();
        pnlLowStockSection = new javax.swing.JPanel();
        pnlLowStockHeader = new javax.swing.JPanel();
        lblLowStockTitle = new javax.swing.JLabel();
        btnViewLowStock = new javax.swing.JButton();
        pnlLowStockHost = new javax.swing.JPanel();
        lblLowStockPlaceholder = new javax.swing.JLabel();
        pnlFooter = new javax.swing.JPanel();
        lblDataStatus = new javax.swing.JLabel();

        setBackground(new java.awt.Color(246, 248, 251));
        setLayout(new java.awt.BorderLayout());

        scrollDashboard.setBorder(null);
        scrollDashboard.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        pnlContent.setOpaque(false);
        pnlContent.setLayout(new javax.swing.BoxLayout(
                pnlContent, javax.swing.BoxLayout.Y_AXIS));

        pnlHeading.setOpaque(false);
        pnlHeading.setLayout(new java.awt.BorderLayout(16, 8));
        pnlHeadingText.setOpaque(false);
        pnlHeadingText.setLayout(new javax.swing.BoxLayout(
                pnlHeadingText, javax.swing.BoxLayout.Y_AXIS));
        lblHeading.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 22));
        lblHeading.setForeground(new java.awt.Color(35, 47, 62));
        lblHeading.setText("Bảng điều khiển vận hành");
        pnlHeadingText.add(lblHeading);
        lblSubtitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        lblSubtitle.setForeground(new java.awt.Color(111, 125, 144));
        lblSubtitle.setText(
                "Theo dõi doanh thu, đơn hàng và tình trạng tồn kho tại cửa hàng.");
        pnlHeadingText.add(lblSubtitle);
        pnlHeading.add(pnlHeadingText, java.awt.BorderLayout.CENTER);

        pnlActions.setOpaque(false);
        pnlActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        btnQuickOrder.setText("Tạo đơn hàng");
        pnlActions.add(btnQuickOrder);
        btnQuickProduct.setText("Thêm sản phẩm");
        pnlActions.add(btnQuickProduct);
        btnQuickImport.setText("Nhập kho");
        pnlActions.add(btnQuickImport);
        btnRefresh.setText("");
        btnRefresh.setToolTipText("Làm mới số liệu Dashboard");
        pnlActions.add(btnRefresh);
        pnlHeading.add(pnlActions, java.awt.BorderLayout.EAST);
        pnlContent.add(pnlHeading);

        pnlMetrics.setOpaque(false);
        pnlMetrics.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 0));
        pnlRevenueCard.setBackground(java.awt.Color.WHITE);
        pnlRevenueCard.setLayout(new javax.swing.BoxLayout(
                pnlRevenueCard, javax.swing.BoxLayout.Y_AXIS));
        lblRevenueTitle.setText("Doanh thu hôm nay");
        pnlRevenueCard.add(lblRevenueTitle);
        lblRevenueValue.setText("0 ₫");
        pnlRevenueCard.add(lblRevenueValue);
        lblRevenueHint.setText("Đơn đã thanh toán");
        pnlRevenueCard.add(lblRevenueHint);
        pnlMetrics.add(pnlRevenueCard);

        pnlOrdersCard.setBackground(java.awt.Color.WHITE);
        pnlOrdersCard.setLayout(new javax.swing.BoxLayout(
                pnlOrdersCard, javax.swing.BoxLayout.Y_AXIS));
        lblOrdersTitle.setText("Đơn hàng hôm nay");
        pnlOrdersCard.add(lblOrdersTitle);
        lblOrdersValue.setText("0");
        pnlOrdersCard.add(lblOrdersValue);
        lblOrdersHint.setText("Đơn không bị hủy");
        pnlOrdersCard.add(lblOrdersHint);
        pnlMetrics.add(pnlOrdersCard);

        pnlProductsCard.setBackground(java.awt.Color.WHITE);
        pnlProductsCard.setLayout(new javax.swing.BoxLayout(
                pnlProductsCard, javax.swing.BoxLayout.Y_AXIS));
        lblProductsTitle.setText("Sản phẩm đang bán");
        pnlProductsCard.add(lblProductsTitle);
        lblProductsValue.setText("0");
        pnlProductsCard.add(lblProductsValue);
        lblProductsHint.setText("Theo danh mục kinh doanh");
        pnlProductsCard.add(lblProductsHint);
        pnlMetrics.add(pnlProductsCard);

        pnlLowStockCard.setBackground(java.awt.Color.WHITE);
        pnlLowStockCard.setLayout(new javax.swing.BoxLayout(
                pnlLowStockCard, javax.swing.BoxLayout.Y_AXIS));
        lblLowStockCardTitle.setText("Sản phẩm sắp hết");
        pnlLowStockCard.add(lblLowStockCardTitle);
        lblLowStockValue.setText("0");
        pnlLowStockCard.add(lblLowStockValue);
        lblLowStockHint.setText("Cần kiểm tra tồn kho");
        pnlLowStockCard.add(lblLowStockHint);
        pnlMetrics.add(pnlLowStockCard);
        pnlContent.add(pnlMetrics);

        pnlRevenueSection.setBackground(java.awt.Color.WHITE);
        pnlRevenueSection.setLayout(new java.awt.BorderLayout(12, 10));
        pnlRevenueHeader.setOpaque(false);
        pnlRevenueHeader.setLayout(new java.awt.BorderLayout());
        lblRevenueSectionTitle.setText("Doanh thu theo ngày");
        pnlRevenueHeader.add(lblRevenueSectionTitle, java.awt.BorderLayout.WEST);
        lblRevenueLegend.setText("Đã thanh toán");
        pnlRevenueHeader.add(lblRevenueLegend, java.awt.BorderLayout.EAST);
        pnlRevenueSection.add(pnlRevenueHeader, java.awt.BorderLayout.NORTH);
        pnlChartHost.setOpaque(false);
        pnlChartHost.setLayout(new java.awt.BorderLayout());
        lblChartPlaceholder.setHorizontalAlignment(SwingConstants.CENTER);
        lblChartPlaceholder.setText("Biểu đồ doanh thu 7 ngày sẽ hiển thị tại đây");
        pnlChartHost.add(lblChartPlaceholder, java.awt.BorderLayout.CENTER);
        pnlRevenueSection.add(pnlChartHost, java.awt.BorderLayout.CENTER);
        pnlContent.add(pnlRevenueSection);

        pnlOrdersSection.setBackground(java.awt.Color.WHITE);
        pnlOrdersSection.setLayout(new java.awt.BorderLayout(12, 10));
        pnlOrdersHeader.setOpaque(false);
        pnlOrdersHeader.setLayout(new java.awt.BorderLayout());
        lblOrdersSectionTitle.setText("Đơn hàng gần đây");
        pnlOrdersHeader.add(lblOrdersSectionTitle, java.awt.BorderLayout.WEST);
        btnViewOrders.setText("Xem tất cả");
        pnlOrdersHeader.add(btnViewOrders, java.awt.BorderLayout.EAST);
        pnlOrdersSection.add(pnlOrdersHeader, java.awt.BorderLayout.NORTH);
        pnlRecentOrdersHost.setOpaque(false);
        pnlRecentOrdersHost.setLayout(new java.awt.BorderLayout());
        lblRecentOrdersPlaceholder.setHorizontalAlignment(SwingConstants.CENTER);
        lblRecentOrdersPlaceholder.setText("Bảng 5 đơn hàng mới nhất");
        pnlRecentOrdersHost.add(lblRecentOrdersPlaceholder, java.awt.BorderLayout.CENTER);
        pnlOrdersSection.add(pnlRecentOrdersHost, java.awt.BorderLayout.CENTER);
        pnlContent.add(pnlOrdersSection);

        pnlLowStockSection.setBackground(java.awt.Color.WHITE);
        pnlLowStockSection.setLayout(new java.awt.BorderLayout(12, 10));
        pnlLowStockHeader.setOpaque(false);
        pnlLowStockHeader.setLayout(new java.awt.BorderLayout());
        lblLowStockTitle.setText("Sản phẩm sắp hết");
        pnlLowStockHeader.add(lblLowStockTitle, java.awt.BorderLayout.WEST);
        btnViewLowStock.setText("Nhập kho");
        pnlLowStockHeader.add(btnViewLowStock, java.awt.BorderLayout.EAST);
        pnlLowStockSection.add(pnlLowStockHeader, java.awt.BorderLayout.NORTH);
        pnlLowStockHost.setOpaque(false);
        pnlLowStockHost.setLayout(new java.awt.BorderLayout());
        lblLowStockPlaceholder.setHorizontalAlignment(SwingConstants.CENTER);
        lblLowStockPlaceholder.setText("Bảng sản phẩm dưới ngưỡng cảnh báo");
        pnlLowStockHost.add(lblLowStockPlaceholder, java.awt.BorderLayout.CENTER);
        pnlLowStockSection.add(pnlLowStockHost, java.awt.BorderLayout.CENTER);
        pnlContent.add(pnlLowStockSection);

        pnlFooter.setOpaque(false);
        pnlFooter.setLayout(new java.awt.BorderLayout());
        lblDataStatus.setText("Chưa tải dữ liệu.");
        pnlFooter.add(lblDataStatus, java.awt.BorderLayout.WEST);
        pnlContent.add(pnlFooter);

        scrollDashboard.setViewportView(pnlContent);
        add(scrollDashboard, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane scrollDashboard;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlHeadingText;
    private javax.swing.JLabel lblHeading;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnQuickOrder;
    private javax.swing.JButton btnQuickProduct;
    private javax.swing.JButton btnQuickImport;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JPanel pnlMetrics;
    private javax.swing.JPanel pnlRevenueCard;
    private javax.swing.JLabel lblRevenueTitle;
    private javax.swing.JLabel lblRevenueValue;
    private javax.swing.JLabel lblRevenueHint;
    private javax.swing.JPanel pnlOrdersCard;
    private javax.swing.JLabel lblOrdersTitle;
    private javax.swing.JLabel lblOrdersValue;
    private javax.swing.JLabel lblOrdersHint;
    private javax.swing.JPanel pnlProductsCard;
    private javax.swing.JLabel lblProductsTitle;
    private javax.swing.JLabel lblProductsValue;
    private javax.swing.JLabel lblProductsHint;
    private javax.swing.JPanel pnlLowStockCard;
    private javax.swing.JLabel lblLowStockCardTitle;
    private javax.swing.JLabel lblLowStockValue;
    private javax.swing.JLabel lblLowStockHint;
    private javax.swing.JPanel pnlRevenueSection;
    private javax.swing.JPanel pnlRevenueHeader;
    private javax.swing.JLabel lblRevenueSectionTitle;
    private javax.swing.JLabel lblRevenueLegend;
    private javax.swing.JPanel pnlChartHost;
    private javax.swing.JLabel lblChartPlaceholder;
    private javax.swing.JPanel pnlOrdersSection;
    private javax.swing.JPanel pnlOrdersHeader;
    private javax.swing.JLabel lblOrdersSectionTitle;
    private javax.swing.JButton btnViewOrders;
    private javax.swing.JPanel pnlRecentOrdersHost;
    private javax.swing.JLabel lblRecentOrdersPlaceholder;
    private javax.swing.JPanel pnlLowStockSection;
    private javax.swing.JPanel pnlLowStockHeader;
    private javax.swing.JLabel lblLowStockTitle;
    private javax.swing.JButton btnViewLowStock;
    private javax.swing.JPanel pnlLowStockHost;
    private javax.swing.JLabel lblLowStockPlaceholder;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JLabel lblDataStatus;
    // End of variables declaration//GEN-END:variables

    private record DashboardData(
            Map<String, Object> summary,
            List<Map<String, Object>> revenue,
            List<Map<String, Object>> recentOrders,
            List<Map<String, Object>> lowStockProducts) { }

    private record RevenuePoint(String label, double amount) { }

    private static final class OrderStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, focused, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 10));
            label.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

            if (!selected) {
                String text = value == null ? "" : value.toString();
                if ("Hoàn thành".equals(text)) {
                    label.setForeground(new Color(24, 112, 70));
                    label.setBackground(new Color(226, 245, 235));
                } else if ("Đang giao".equals(text)) {
                    label.setForeground(new Color(30, 91, 165));
                    label.setBackground(new Color(229, 240, 255));
                } else if ("Đã hủy".equals(text) || "Đã hoàn tiền".equals(text)) {
                    label.setForeground(new Color(165, 50, 50));
                    label.setBackground(new Color(255, 235, 233));
                } else {
                    label.setForeground(new Color(154, 104, 18));
                    label.setBackground(new Color(255, 246, 219));
                }
            }
            label.setOpaque(true);
            return label;
        }
    }

    private static final class RevenueChartPanel extends JPanel {
        private List<RevenuePoint> points = Collections.emptyList();

        private RevenueChartPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 175));
        }

        private void setPoints(List<RevenuePoint> points) {
            this.points = points == null
                    ? Collections.emptyList() : new ArrayList<>(points);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();
                int left = 54;
                int right = 18;
                int top = 18;
                int bottom = 34;
                int chartWidth = Math.max(80, width - left - right);
                int chartHeight = Math.max(50, height - top - bottom);

                double max = points.stream()
                        .mapToDouble(RevenuePoint::amount)
                        .max().orElse(0);
                max = max <= 0 ? 1 : max * 1.18;

                g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                for (int i = 0; i <= 3; i++) {
                    int y = top + chartHeight * i / 3;
                    double value = max * (3 - i) / 3.0;
                    g.setColor(new Color(232, 237, 244));
                    g.drawLine(left, y, left + chartWidth, y);
                    g.setColor(UITheme.MUTED);
                    g.drawString(compactMoney(value), 2, y + 4);
                }

                if (points.isEmpty()) {
                    g.setColor(UITheme.MUTED);
                    g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    g.drawString("Chưa có dữ liệu doanh thu trong 7 ngày gần nhất.",
                            left + 18, top + chartHeight / 2);
                    return;
                }

                double slot = (double) chartWidth / points.size();
                int barWidth = Math.max(12, Math.min(42, (int) (slot * 0.48)));
                for (int i = 0; i < points.size(); i++) {
                    RevenuePoint point = points.get(i);
                    int barHeight = (int) Math.round(
                            (point.amount() / max) * chartHeight);
                    int x = (int) Math.round(
                            left + i * slot + (slot - barWidth) / 2);
                    int y = top + chartHeight - barHeight;

                    g.setColor(BLUE);
                    g.fillRoundRect(x, y, barWidth, Math.max(2, barHeight), 7, 7);

                    g.setColor(UITheme.TEXT);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 9));
                    String amount = compactMoney(point.amount());
                    int amountWidth = g.getFontMetrics().stringWidth(amount);
                    g.drawString(amount, x + (barWidth - amountWidth) / 2,
                            Math.max(11, y - 5));

                    g.setColor(UITheme.MUTED);
                    g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                    int labelWidth = g.getFontMetrics().stringWidth(point.label());
                    g.drawString(point.label(),
                            x + (barWidth - labelWidth) / 2,
                            top + chartHeight + 20);
                }
            } finally {
                g.dispose();
            }
        }

        private static String compactMoney(double amount) {
            if (amount >= 1_000_000_000d) {
                return String.format(VIETNAMESE, "%.1f tỷ",
                        amount / 1_000_000_000d);
            }
            if (amount >= 1_000_000d) {
                return String.format(VIETNAMESE, "%.1f tr",
                        amount / 1_000_000d);
            }
            if (amount >= 1_000d) {
                return String.format(VIETNAMESE, "%.0f k", amount / 1_000d);
            }
            return NumberFormat.getIntegerInstance(VIETNAMESE)
                    .format(Math.round(amount));
        }
    }
}
