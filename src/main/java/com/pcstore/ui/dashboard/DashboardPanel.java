package com.pcstore.ui.dashboard;

import com.pcstore.config.AppSession;
import com.pcstore.dao.DashboardDAO;
import com.pcstore.ui.theme.UITheme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Employee operations dashboard.
 *
 * The dashboard is data-driven and assembled in Java because it contains a
 * custom-painted chart and tables. DashboardPanel.form keeps the JPanel root
 * available to NetBeans GUI Builder.
 */
public class DashboardPanel extends JPanel {
    private static final Locale VIETNAMESE = Locale.forLanguageTag("vi-VN");
    private static final Color BLUE = new Color(45, 105, 190);
    private static final Color GREEN = new Color(28, 137, 87);
    private static final Color RED = new Color(190, 65, 65);
    private static final DateTimeFormatter CHART_DATE = DateTimeFormatter.ofPattern("dd/MM");

    private final Consumer<String> navigate;
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    private MetricCard revenueCard;
    private MetricCard ordersCard;
    private MetricCard productsCard;
    private MetricCard lowStockCard;
    private RevenueChartPanel revenueChart;
    private DefaultTableModel recentOrdersModel;
    private DefaultTableModel lowStockModel;
    private JLabel lblDataStatus;
    private JButton btnRefresh;
    private JButton btnQuickOrder;
    private JButton btnQuickProduct;
    private JButton btnQuickImport;
    private JButton btnViewOrders;
    private JButton btnViewLowStock;

    private boolean loading;
    private boolean refreshQueued;

    public DashboardPanel() {
        this(null);
    }

    public DashboardPanel(Consumer<String> navigate) {
        initComponents();
        this.navigate = navigate;
        setBackground(UITheme.WORKSPACE);
        setName("DashboardPanel");
        buildDashboardContent();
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
     * Reloads figures for the active store. JDBC work runs off the Swing EDT.
     */
    public void refreshData() {
        if (loading) {
            refreshQueued = true;
            return;
        }

        long storeId = AppSession.getStoreId();
        if (!AppSession.isAuthenticated() || storeId <= 0) {
            showEmptyData();
            lblDataStatus.setText("Đăng nhập bằng tài khoản nhân viên để xem dữ liệu cửa hàng.");
            return;
        }

        loading = true;
        btnRefresh.setEnabled(false);
        lblDataStatus.setText("Đang cập nhật dữ liệu...");

        SwingWorker<DashboardData, Void> worker = new SwingWorker<>() {
            @Override
            protected DashboardData doInBackground() throws Exception {
                return new DashboardData(
                        dashboardDAO.findSummary(storeId),
                        dashboardDAO.findRevenueLastSevenDays(storeId),
                        dashboardDAO.findRecentOrders(storeId),
                        dashboardDAO.findLowStockProducts(storeId));
            }

            @Override
            protected void done() {
                loading = false;
                btnRefresh.setEnabled(true);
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
                            + (detail == null || detail.isBlank() ? "." : ": " + safeText(detail)));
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

    private void buildDashboardContent() {
        setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 26, 24));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel heading = new JPanel(new BorderLayout(16, 8));
        heading.setOpaque(false);

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Bảng điều khiển vận hành");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(UITheme.TEXT);

        JLabel lblSubtitle = new JLabel(
                "Theo dõi doanh thu, đơn hàng và tình trạng tồn kho tại cửa hàng.");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(UITheme.MUTED);
        lblSubtitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        titleGroup.add(lblTitle);
        titleGroup.add(lblSubtitle);
        heading.add(titleGroup, BorderLayout.CENTER);

        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickActions.setOpaque(false);
        btnQuickOrder = createActionButton("＋ Tạo đơn hàng", true, e -> navigateTo("sales"));
        btnQuickProduct = createActionButton("＋ Thêm sản phẩm", false, e -> navigateTo("products"));
        btnQuickImport = createActionButton("↓ Nhập kho", false, e -> navigateTo("supplierImport"));
        btnRefresh = createActionButton("↻", false, e -> refreshData());
        btnRefresh.setToolTipText("Làm mới số liệu Dashboard");
        quickActions.add(btnQuickOrder);
        quickActions.add(btnQuickProduct);
        quickActions.add(btnQuickImport);
        quickActions.add(btnRefresh);
        heading.add(quickActions, BorderLayout.EAST);
        addSection(content, heading, 66);

        JPanel metrics = new JPanel(new java.awt.GridLayout(1, 4, 12, 0));
        metrics.setOpaque(false);
        revenueCard = new MetricCard("Doanh thu hôm nay", "0 ₫",
                "Đơn đã thanh toán", BLUE);
        ordersCard = new MetricCard("Đơn hàng hôm nay", "0",
                "Đơn không bị hủy", GREEN);
        productsCard = new MetricCard("Sản phẩm đang bán", "0",
                "Theo danh mục kinh doanh", BLUE);
        lowStockCard = new MetricCard("Sản phẩm sắp hết", "0",
                "Cần kiểm tra tồn kho", RED);
        metrics.add(revenueCard);
        metrics.add(ordersCard);
        metrics.add(productsCard);
        metrics.add(lowStockCard);
        addSection(content, metrics, 112);

        JPanel revenuePanel = createSurfacePanel(new BorderLayout(12, 10));
        JPanel revenueHeader = new JPanel(new BorderLayout());
        revenueHeader.setOpaque(false);
        revenueHeader.add(sectionTitle("Doanh thu theo ngày"), BorderLayout.WEST);

        JLabel lblRevenueLegend = new JLabel("●  Doanh thu đã thanh toán  •  7 ngày gần nhất");
        lblRevenueLegend.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRevenueLegend.setForeground(UITheme.MUTED);
        revenueHeader.add(lblRevenueLegend, BorderLayout.EAST);
        revenuePanel.add(revenueHeader, BorderLayout.NORTH);

        revenueChart = new RevenueChartPanel();
        revenuePanel.add(revenueChart, BorderLayout.CENTER);
        addSection(content, revenuePanel, 250);

        recentOrdersModel = createTableModel(
                "Mã đơn", "Khách hàng", "Ngày tạo", "Tổng tiền", "Trạng thái");
        JTable recentOrdersTable = createTable(recentOrdersModel);
        recentOrdersTable.getColumnModel().getColumn(0).setPreferredWidth(130);
        recentOrdersTable.getColumnModel().getColumn(1).setPreferredWidth(190);
        recentOrdersTable.getColumnModel().getColumn(2).setPreferredWidth(125);
        recentOrdersTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        recentOrdersTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        recentOrdersTable.getColumnModel().getColumn(4)
                .setCellRenderer(new OrderStatusRenderer());

        JPanel ordersPanel = createSurfacePanel(new BorderLayout(12, 10));
        JPanel ordersHeader = new JPanel(new BorderLayout());
        ordersHeader.setOpaque(false);
        ordersHeader.add(sectionTitle("Đơn hàng gần đây"), BorderLayout.WEST);
        btnViewOrders = createLinkButton("Xem tất cả", e -> navigateTo("orders"));
        ordersHeader.add(btnViewOrders, BorderLayout.EAST);
        ordersPanel.add(ordersHeader, BorderLayout.NORTH);
        ordersPanel.add(new JScrollPane(recentOrdersTable), BorderLayout.CENTER);
        addSection(content, ordersPanel, 252);

        lowStockModel = createTableModel(
                "Mã SP", "Tên sản phẩm", "Tồn kho", "Ngưỡng cảnh báo");
        JTable lowStockTable = createTable(lowStockModel);
        lowStockTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        lowStockTable.getColumnModel().getColumn(1).setPreferredWidth(340);
        lowStockTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        lowStockTable.getColumnModel().getColumn(3).setPreferredWidth(150);

        JPanel lowStockPanel = createSurfacePanel(new BorderLayout(12, 10));
        JPanel lowStockHeader = new JPanel(new BorderLayout());
        lowStockHeader.setOpaque(false);
        lowStockHeader.add(sectionTitle("Sản phẩm sắp hết"), BorderLayout.WEST);
        btnViewLowStock = createLinkButton("Nhập kho", e -> navigateTo("supplierImport"));
        lowStockHeader.add(btnViewLowStock, BorderLayout.EAST);
        lowStockPanel.add(lowStockHeader, BorderLayout.NORTH);
        lowStockPanel.add(new JScrollPane(lowStockTable), BorderLayout.CENTER);
        addSection(content, lowStockPanel, 252);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        lblDataStatus = new JLabel("Chưa tải dữ liệu.");
        lblDataStatus.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblDataStatus.setForeground(UITheme.MUTED);
        footer.add(lblDataStatus, BorderLayout.WEST);
        addSection(content, footer, 24);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);
    }

    private void navigateTo(String pageKey) {
        if (navigate != null) {
            navigate.accept(pageKey);
        }
    }

    private void showEmptyData() {
        revenueCard.setValue("0 ₫");
        ordersCard.setValue("0");
        productsCard.setValue("0");
        lowStockCard.setValue("0");
        recentOrdersModel.setRowCount(0);
        lowStockModel.setRowCount(0);
        revenueChart.setPoints(Collections.emptyList());
    }

    private void renderData(DashboardData data) {
        Map<String, Object> summary = data.summary();
        revenueCard.setValue(formatMoney(summary.get("revenue_today")));
        ordersCard.setValue(formatCount(summary.get("orders_today")));
        productsCard.setValue(formatCount(summary.get("selling_products")));
        lowStockCard.setValue(formatCount(summary.get("low_stock_count")));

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
        for (int dayOffset = 6; dayOffset >= 0; dayOffset--) {
            LocalDate date = LocalDate.now().minusDays(dayOffset);
            points.add(new RevenuePoint(
                    date.format(CHART_DATE),
                    revenueByDate.getOrDefault(date, 0.0)));
        }
        revenueChart.setPoints(points);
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

    private static JPanel createSurfacePanel(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        return panel;
    }

    private static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(UITheme.TEXT);
        return label;
    }

    private static JButton createActionButton(
            String text, boolean primary, ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(primary ? Color.WHITE : UITheme.TEXT);
        button.setBackground(primary ? BLUE : Color.WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? BLUE : UITheme.BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        button.addActionListener(listener);
        return button;
    }

    private static JButton createLinkButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(BLUE);
        button.setBackground(Color.WHITE);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 4));
        button.setFocusPainted(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        button.addActionListener(listener);
        return button;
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

    private static void addSection(JPanel parent, Component component, int height) {
        if (component instanceof javax.swing.JComponent swingComponent) {
            swingComponent.setAlignmentX(Component.LEFT_ALIGNMENT);
            swingComponent.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
            swingComponent.setPreferredSize(new Dimension(900, height));
        }
        parent.add(component);
        parent.add(Box.createVerticalStrut(14));
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables

    private record DashboardData(
            Map<String, Object> summary,
            List<Map<String, Object>> revenue,
            List<Map<String, Object>> recentOrders,
            List<Map<String, Object>> lowStockProducts) { }

    private record RevenuePoint(String label, double amount) { }

    private static final class MetricCard extends JPanel {
        private final JLabel lblValue;

        private MetricCard(String title, String value, String hint, Color accent) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BORDER),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));

            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblTitle.setForeground(UITheme.MUTED);

            lblValue = new JLabel(value);
            lblValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblValue.setForeground(accent);
            lblValue.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));

            JLabel lblHint = new JLabel(hint);
            lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            lblHint.setForeground(UITheme.MUTED);

            add(lblTitle);
            add(lblValue);
            add(lblHint);
        }

        private void setValue(String value) {
            lblValue.setText(value);
        }
    }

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
            setPreferredSize(new Dimension(900, 178));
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
