package com.pcstore.ui.report;

import com.pcstore.config.AppSession;
import com.pcstore.service.RevenueReportService;
import com.pcstore.service.RevenueReportService.Grouping;
import com.pcstore.service.RevenueReportService.RevenueRow;
import com.pcstore.service.RevenueReportService.StoreOption;
import com.pcstore.ui.m5.M5View;
import com.pcstore.ui.theme.UITheme;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.JPanel;

/**
 * Báo cáo và thống kê - M5 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class ReportsPanel extends JPanel {
    private final RevenueReportService service = new RevenueReportService();
    private final LocalDate today = LocalDate.now();
    private final RevenueChart chart = new RevenueChart();
    private final JLabel averageOrder = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Kỳ báo cáo", "Số đơn", "Doanh thu (VND)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 1 -> Integer.class;
                case 2 -> BigDecimal.class;
                default -> String.class;
            };
        }
    };
    private List<RevenueRow> snapshot = List.of();
    private Grouping snapshotGrouping = Grouping.DAY;
    public ReportsPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("ReportsPanel");
        buildView();
    }

    private void buildView() {
        M5View.styleDesignerPage(pagePanel, pageTitle);
        M5View.stylePrimary(load);
        M5View.styleToolbar(filters);
        M5View.styleCard(chartSection);
        M5View.styleCard(revenueDetails);
        M5View.sectionTitle(chartTitle);
        M5View.sectionTitle(detailsTitle);
        from.setText(today.withDayOfMonth(1).toString());
        to.setText(today.toString());
        reportSummary.removeAll();
        reportSummary.setLayout(new GridLayout(1, 3, 12, 0));
        reportSummary.add(M5View.metric("Doanh thu", revenueTotal, M5View.ACCENT));
        reportSummary.add(M5View.metric("Số đơn đã thanh toán", orderTotal, M5View.NAVY));
        reportSummary.add(M5View.metric("Giá trị trung bình mỗi đơn", averageOrder, M5View.NAVY));
        table.setModel(model);
        M5View.styleTable(table);
        chartHost.add(chart, java.awt.BorderLayout.CENTER);
        display(List.of(), Grouping.DAY);
        load.addActionListener(event -> refresh());
        export.addActionListener(event -> export());
        print.addActionListener(event -> printReport());
        M5View.whenShown(this, this::loadStores);
    }

    private void loadStores() {
        if (!load.isEnabled()) return;
        long sessionStore = AppSession.getStoreId();
        stores.removeAllItems();
        display(List.of(), Grouping.DAY);
        M5View.run(status, "Đang tải cửa hàng…", service::stores, options -> {
            for (StoreOption option : options) {
                stores.addItem(option);
                if (option.id() == sessionStore) stores.setSelectedItem(option);
            }
            if (stores.getItemCount() == 0) status.setText("Không có cửa hàng để lập báo cáo.");
            else refresh();
        }, load);
    }

    private void refresh() {
        if (stores.getItemCount() == 0) {
            loadStores();
            return;
        }
        StoreOption store = (StoreOption) stores.getSelectedItem();
        if (store == null) return;
        LocalDate first;
        LocalDate last;
        try {
            first = LocalDate.parse(from.getText().strip());
            last = LocalDate.parse(to.getText().strip());
        } catch (DateTimeParseException ex) {
            display(List.of(), snapshotGrouping);
            status.setText("Nhập ngày theo định dạng yyyy-MM-dd.");
            return;
        }
        Grouping grouping = group.getSelectedIndex() == 0 ? Grouping.DAY : Grouping.MONTH;
        display(List.of(), grouping);
        M5View.run(status, "Đang lập báo cáo…", () -> RevenueReportService.ALL_STORES.equals(store)
                ? service.revenueForAllStores(first, last, grouping)
                : service.revenue(store.id(), first, last, grouping), rows -> {
            display(rows, grouping);
            status.setText(rows.isEmpty() ? "Không có đơn đã thanh toán trong khoảng đã chọn."
                    : store.name() + "  |  " + first + " – " + last);
        }, load);
    }

    private void display(List<RevenueRow> rows, Grouping grouping) {
        snapshot = List.copyOf(rows);
        snapshotGrouping = grouping;
        model.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        long orders = 0;
        for (RevenueRow row : rows) {
            String period = grouping == Grouping.DAY ? row.period().toString() : YearMonth.from(row.period()).toString();
            model.addRow(new Object[]{period, row.orderCount(), row.revenue()});
            total = total.add(row.revenue());
            orders += row.orderCount();
        }
        NumberFormat number = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
        orderTotal.setText(number.format(orders));
        revenueTotal.setText(number.format(total) + " ₫");
        BigDecimal average = orders == 0 ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(orders), 0, RoundingMode.HALF_UP);
        averageOrder.setText(number.format(average) + " ₫");
        chartTitle.setText(grouping == Grouping.DAY ? "Biểu đồ doanh thu theo ngày" : "Biểu đồ doanh thu theo tháng");
        chart.rows = snapshot;
        chart.repaint();
        export.setEnabled(!rows.isEmpty());
        print.setEnabled(!rows.isEmpty());
    }

    private void export() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn nơi lưu báo cáo CSV");
        chooser.setSelectedFile(new java.io.File("bao-cao-doanh-thu.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path selected = chooser.getSelectedFile().toPath();
        Path file = selected.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".csv")
                ? selected : selected.resolveSibling(selected.getFileName() + ".csv");
        if (java.nio.file.Files.exists(file)) {
            status.setText("Tệp đã tồn tại. Hãy chọn tên khác.");
            return;
        }
        List<RevenueRow> rows = snapshot;
        Grouping grouping = snapshotGrouping;
        M5View.run(status, "Đang xuất CSV…", () -> {
            service.exportCsv(file, grouping, rows);
            return file.getFileName();
        }, name -> status.setText("Đã xuất " + name), export, load);
    }

    private void printReport() {
        try {
            table.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat("Báo cáo doanh thu"), new MessageFormat("Trang {0}"));
        } catch (PrinterException ex) {
            status.setText("Không thể in báo cáo. Hãy kiểm tra máy in.");
        }
    }

    private static final class RevenueChart extends JPanel {
        private List<RevenueRow> rows = List.of();

        RevenueChart() {
            setOpaque(true);
            setBackground(UITheme.WHITE);
            setPreferredSize(new Dimension(520, 154));
            getAccessibleContext().setAccessibleName("Biểu đồ doanh thu; số liệu chi tiết nằm trong bảng bên dưới");
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getWidth() < 100) return;
            Graphics2D draw = (Graphics2D) graphics.create();
            try {
                draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                double maximum = rows.stream().mapToDouble(row -> row.revenue().doubleValue()).max().orElse(0d);
                if (maximum <= 0) {
                    String message = "Chưa có doanh thu trong kỳ đã chọn";
                    draw.setColor(UITheme.TEXT);
                    draw.drawString(message, Math.max(8, (getWidth() - draw.getFontMetrics().stringWidth(message)) / 2),
                            getHeight() / 2);
                    return;
                }
                NumberFormat number = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
                int left = draw.getFontMetrics().stringWidth(number.format(maximum)) + 16;
                int width = getWidth() - left - 16;
                if (width < 30) return;
                int top = 20;
                int bottom = getHeight() - 28;
                LocalDate first = rows.get(0).period();
                LocalDate last = rows.get(rows.size() - 1).period();
                long duration = Math.max(1, ChronoUnit.DAYS.between(first, last));
                for (int tick = 0; tick <= 4; tick++) {
                    int y = top + tick * (bottom - top) / 4;
                    draw.setColor(UITheme.BORDER);
                    draw.drawLine(left, y, left + width, y);
                    draw.setColor(UITheme.MUTED);
                    String level = number.format(maximum * (4 - tick) / 4);
                    draw.drawString(level, left - draw.getFontMetrics().stringWidth(level) - 6, y + 4);
                }
                draw.setColor(M5View.ACCENT);
                int plotInset = Math.min(23, width / 8);
                int plotWidth = width - 2 * plotInset;
                int barWidth = Math.max(1, Math.min(38, plotWidth / Math.max(rows.size(), 4) * 2 / 3));
                for (RevenueRow row : rows) {
                    int x = rows.size() == 1 ? left + width / 2
                            : left + plotInset + (int) (plotWidth * ChronoUnit.DAYS.between(first, row.period()) / duration);
                    int height = (int) ((bottom - top) * row.revenue().doubleValue() / maximum);
                    if (height > 0) draw.fillRoundRect(x - barWidth / 2, bottom - height, barWidth, height, 5, 5);
                }
                draw.setColor(UITheme.MUTED);
                draw.drawString(first.toString(), left, getHeight() - 8);
                if (!first.equals(last)) {
                    String label = last.toString();
                    draw.drawString(label, left + width - draw.getFontMetrics().stringWidth(label), getHeight() - 8);
                }
            } finally {
                draw.dispose();
            }
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        reportPage = new javax.swing.JPanel();
        reportControls = new javax.swing.JPanel();
        filters = new javax.swing.JPanel();
        storesField = new javax.swing.JPanel();
        storesLabel = new javax.swing.JLabel();
        stores = new javax.swing.JComboBox<>();
        groupField = new javax.swing.JPanel();
        groupLabel = new javax.swing.JLabel();
        group = new javax.swing.JComboBox<>();
        fromField = new javax.swing.JPanel();
        fromLabel = new javax.swing.JLabel();
        from = new javax.swing.JTextField();
        toField = new javax.swing.JPanel();
        toLabel = new javax.swing.JLabel();
        to = new javax.swing.JTextField();
        load = new javax.swing.JButton();
        export = new javax.swing.JButton();
        print = new javax.swing.JButton();
        reportSummary = new javax.swing.JPanel();
        orderTotal = new javax.swing.JLabel();
        revenueTotal = new javax.swing.JLabel();
        reportResults = new javax.swing.JPanel();
        chartSection = new javax.swing.JPanel();
        chartTitle = new javax.swing.JLabel();
        chartHost = new javax.swing.JPanel();
        revenueDetails = new javax.swing.JPanel();
        detailsTitle = new javax.swing.JLabel();
        revenueScroll = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        status = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Báo cáo và thống kê");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        reportPage.setLayout(new java.awt.BorderLayout(0, 8));
        reportControls.setLayout(new java.awt.BorderLayout(0, 8));
        filters.setLayout(new java.awt.FlowLayout(0, 8, 5));
        storesField.setLayout(new java.awt.BorderLayout(0, 3));
        storesLabel.setText("Cửa hàng");
        storesField.add(storesLabel, java.awt.BorderLayout.NORTH);
        storesField.add(stores, java.awt.BorderLayout.CENTER);
        filters.add(storesField);
        groupField.setLayout(new java.awt.BorderLayout(0, 3));
        groupLabel.setText("Nhóm doanh thu");
        groupField.add(groupLabel, java.awt.BorderLayout.NORTH);
        group.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Theo ngày", "Theo tháng"}));
        groupField.add(group, java.awt.BorderLayout.CENTER);
        filters.add(groupField);
        fromField.setLayout(new java.awt.BorderLayout(0, 3));
        fromLabel.setText("Từ ngày");
        fromField.add(fromLabel, java.awt.BorderLayout.NORTH);
        from.setColumns(10);
        fromField.add(from, java.awt.BorderLayout.CENTER);
        filters.add(fromField);
        toField.setLayout(new java.awt.BorderLayout(0, 3));
        toLabel.setText("Đến ngày");
        toField.add(toLabel, java.awt.BorderLayout.NORTH);
        to.setColumns(10);
        toField.add(to, java.awt.BorderLayout.CENTER);
        filters.add(toField);
        load.setText("Xem báo cáo");
        filters.add(load);
        export.setText("Xuất CSV");
        filters.add(export);
        print.setText("In báo cáo");
        filters.add(print);
        reportControls.add(filters, java.awt.BorderLayout.NORTH);
        reportSummary.setLayout(new java.awt.FlowLayout(0, 8, 5));
        orderTotal.setText("Số đơn: 0");
        reportSummary.add(orderTotal);
        revenueTotal.setText("Doanh thu: 0 VND");
        reportSummary.add(revenueTotal);
        reportControls.add(reportSummary, java.awt.BorderLayout.SOUTH);
        reportPage.add(reportControls, java.awt.BorderLayout.NORTH);
        reportResults.setLayout(new java.awt.BorderLayout(0, 8));
        chartSection.setLayout(new java.awt.BorderLayout(0, 8));
        chartTitle.setText("Biểu đồ doanh thu");
        chartSection.add(chartTitle, java.awt.BorderLayout.NORTH);
        chartHost.setPreferredSize(new java.awt.Dimension(520, 154));
        chartHost.setLayout(new java.awt.BorderLayout(0, 0));
        chartSection.add(chartHost, java.awt.BorderLayout.CENTER);
        reportResults.add(chartSection, java.awt.BorderLayout.NORTH);
        revenueDetails.setLayout(new java.awt.BorderLayout(0, 8));
        detailsTitle.setText("Chi tiết doanh thu");
        revenueDetails.add(detailsTitle, java.awt.BorderLayout.NORTH);
        table.setModel(new javax.swing.table.DefaultTableModel(new Object[0][3],
                new String[] {"Kỳ báo cáo", "Số đơn", "Doanh thu (VND)"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        table.setRowHeight(29);
        table.setFillsViewportHeight(true);
        revenueScroll.setViewportView(table);
        revenueDetails.add(revenueScroll, java.awt.BorderLayout.CENTER);
        reportResults.add(revenueDetails, java.awt.BorderLayout.CENTER);
        reportPage.add(reportResults, java.awt.BorderLayout.CENTER);
        pagePanel.add(reportPage, java.awt.BorderLayout.CENTER);
        status.setText(" ");
        pagePanel.add(status, java.awt.BorderLayout.SOUTH);
        add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton export;
    private javax.swing.JButton load;
    private javax.swing.JButton print;
    private javax.swing.JComboBox<RevenueReportService.StoreOption> stores;
    private javax.swing.JComboBox<String> group;
    private javax.swing.JLabel chartTitle;
    private javax.swing.JLabel detailsTitle;
    private javax.swing.JLabel fromLabel;
    private javax.swing.JLabel groupLabel;
    private javax.swing.JLabel orderTotal;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel revenueTotal;
    private javax.swing.JLabel status;
    private javax.swing.JLabel storesLabel;
    private javax.swing.JLabel toLabel;
    private javax.swing.JPanel chartHost;
    private javax.swing.JPanel chartSection;
    private javax.swing.JPanel filters;
    private javax.swing.JPanel fromField;
    private javax.swing.JPanel groupField;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel reportControls;
    private javax.swing.JPanel reportPage;
    private javax.swing.JPanel reportResults;
    private javax.swing.JPanel reportSummary;
    private javax.swing.JPanel revenueDetails;
    private javax.swing.JPanel storesField;
    private javax.swing.JPanel toField;
    private javax.swing.JScrollPane revenueScroll;
    private javax.swing.JTable table;
    private javax.swing.JTextField from;
    private javax.swing.JTextField to;
    // End of variables declaration//GEN-END:variables
}
