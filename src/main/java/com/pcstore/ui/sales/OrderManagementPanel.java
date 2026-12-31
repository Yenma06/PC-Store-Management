package com.pcstore.ui.sales;

import com.pcstore.config.AppSession;
import com.pcstore.service.SalesService;
import com.pcstore.ui.sales.dialog.OrderDetailDialog;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Quản lý đơn hàng - M3 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class OrderManagementPanel extends javax.swing.JPanel {
    private static final int LIMIT = 500;
    /** Same order as the items of cboPayment and cboStatus in the form. */
    private static final String[] PAYMENT_CODES = {null, "UNPAID", "PAID", "REFUNDED"};
    private static final String[] STATUS_CODES = {null, "PENDING", "DELIVERING", "COMPLETED", "CANCELLED"};

    private final SalesService salesService = new SalesService();
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Mã đơn", "Ngày tạo",
        "Nhân viên", "Người mua", "Tổng tiền", "Hình thức", "Thanh toán", "Trạng thái"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 0 -> Long.class;
                case 2 -> LocalDateTime.class;
                case 5 -> BigDecimal.class;
                default -> String.class;
            };
        }
    };
    /** Identifies the newest search, so that a slower older one cannot overwrite it. */
    private int request;

    public OrderManagementPanel() {
        initComponents();
        setName("OrderManagementPanel");
        for (JButton button : new JButton[]{btnSearch, btnReset, btnDetail}) SalesUi.button(button);
        SalesUi.field(txtOrderCode);
        for (JSpinner spinner : new JSpinner[]{spnFrom, spnTo}) {
            spinner.setModel(new SpinnerDateModel());
            spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        }
        tblOrders.setModel(model);
        SalesUi.table(tblOrders);
        tblOrders.setAutoCreateRowSorter(true);
        tblOrders.removeColumn(tblOrders.getColumnModel().getColumn(0));
        SalesUi.widths(tblOrders, 190, 120, 130, 150, 110, 95, 110, 90);

        btnSearch.addActionListener(e -> refreshData());
        txtOrderCode.addActionListener(e -> refreshData());
        btnReset.addActionListener(e -> {
            resetFilters();
            refreshData();
        });
        btnDetail.addActionListener(e -> openOrderDetailDialog());
        btnDetail.setEnabled(false);
        tblOrders.getSelectionModel().addListSelectionListener(
                e -> btnDetail.setEnabled(tblOrders.getSelectedRow() >= 0));
        tblOrders.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)
                        && tblOrders.rowAtPoint(e.getPoint()) >= 0) {
                    openOrderDetailDialog();
                }
            }
        });
        resetFilters();
        // MainForm switches cards without telling the page, so reload whenever it becomes visible.
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) refreshData();
        });
    }

    private void resetFilters() {
        txtOrderCode.setText("");
        cboPayment.setSelectedIndex(0);
        cboStatus.setSelectedIndex(0);
        spnFrom.setValue(toDate(LocalDate.now().minusMonths(3)));
        spnTo.setValue(toDate(LocalDate.now()));
    }

    /** Runs the current filters for the signed-in employee's store. */
    public void refreshData() {
        if (!AppSession.isAuthenticated()) {
            lblStatus.setText("Đăng nhập bằng tài khoản nhân viên để xem đơn hàng.");
            return;
        }
        try {
            spnFrom.commitEdit();
            spnTo.commitEdit();
        } catch (java.text.ParseException ex) {
            warn("Ngày phải có dạng dd/MM/yyyy.");
            return;
        }
        LocalDate from = toLocalDate(spnFrom);
        LocalDate to = toLocalDate(spnTo);
        if (from.isAfter(to)) {
            warn("Từ ngày phải trước hoặc bằng Đến ngày.");
            return;
        }
        String code = txtOrderCode.getText();
        String payment = PAYMENT_CODES[cboPayment.getSelectedIndex()];
        String status = STATUS_CODES[cboStatus.getSelectedIndex()];
        int current = ++request;
        lblStatus.setText("Đang tải đơn hàng...");
        SalesUi.run(() -> salesService.searchOrders(code, from, to, payment, status, LIMIT), rows -> {
            if (current == request) showOrders(rows);
        }, error -> {
            if (current == request) lblStatus.setText("Không tải được đơn hàng: " + SalesUi.message(error));
        });
    }

    private void showOrders(List<Map<String, Object>> rows) {
        model.setRowCount(0);
        for (Map<String, Object> row : rows) {
            model.addRow(new Object[]{((Number) row.get("order_id")).longValue(), row.get("order_code"),
                ((Timestamp) row.get("order_date")).toLocalDateTime(), row.get("employee_name"),
                row.get("customer_name") == null ? "Khách lẻ" : row.get("customer_name"),
                row.get("total_amount"), SalesUi.paymentMethod((String) row.get("payment_method")),
                SalesUi.paymentStatus((String) row.get("payment_status")),
                SalesUi.orderStatus((String) row.get("order_status"))});
        }
        lblStatus.setText(rows.isEmpty() ? "Không có đơn hàng phù hợp với bộ lọc."
                : rows.size() == LIMIT ? "Hiển thị " + LIMIT + " đơn mới nhất. Thu hẹp bộ lọc để xem đơn cũ hơn."
                : rows.size() + " đơn hàng");
    }

    private static Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocalDate(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Đơn hàng", JOptionPane.WARNING_MESSAGE);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pnlFilters = new javax.swing.JPanel();
        txtOrderCode = new javax.swing.JTextField();
        lblFrom = new javax.swing.JLabel();
        spnFrom = new javax.swing.JSpinner();
        lblTo = new javax.swing.JLabel();
        spnTo = new javax.swing.JSpinner();
        cboPayment = new javax.swing.JComboBox<>();
        cboStatus = new javax.swing.JComboBox<>();
        btnSearch = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        pnlTable = new javax.swing.JPanel();
        scrollOrders = new javax.swing.JScrollPane();
        tblOrders = new javax.swing.JTable();
        pnlTableFooter = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        btnDetail = new javax.swing.JButton();

        setBackground(new java.awt.Color(246, 248, 251));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 22, 20, 22));
        setPreferredSize(new java.awt.Dimension(1200, 810));
        setLayout(new java.awt.BorderLayout(0, 14));

        pnlFilters.setBackground(new java.awt.Color(255, 255, 255));
        pnlFilters.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(12, 6, 12, 6)));
        pnlFilters.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        txtOrderCode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtOrderCode.setToolTipText("Mã đơn hàng");
        txtOrderCode.setPreferredSize(new java.awt.Dimension(190, 36));
        pnlFilters.add(txtOrderCode);

        lblFrom.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblFrom.setForeground(new java.awt.Color(35, 47, 62));
        lblFrom.setText("Từ ngày");
        pnlFilters.add(lblFrom);

        spnFrom.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        spnFrom.setPreferredSize(new java.awt.Dimension(112, 36));
        pnlFilters.add(spnFrom);

        lblTo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTo.setForeground(new java.awt.Color(35, 47, 62));
        lblTo.setText("Đến ngày");
        pnlFilters.add(lblTo);

        spnTo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        spnTo.setPreferredSize(new java.awt.Dimension(112, 36));
        pnlFilters.add(spnTo);

        cboPayment.setBackground(new java.awt.Color(255, 255, 255));
        cboPayment.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        cboPayment.setPreferredSize(new java.awt.Dimension(150, 36));
        cboPayment.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mọi thanh toán", "Chưa thanh toán", "Đã thanh toán", "Đã hoàn tiền" }));
        pnlFilters.add(cboPayment);

        cboStatus.setBackground(new java.awt.Color(255, 255, 255));
        cboStatus.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        cboStatus.setPreferredSize(new java.awt.Dimension(150, 36));
        cboStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mọi trạng thái", "Chờ xử lý", "Đang giao", "Hoàn thành", "Đã hủy" }));
        pnlFilters.add(cboStatus);

        btnSearch.setBackground(new java.awt.Color(37, 99, 235));
        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnSearch.setText("Lọc");
        btnSearch.setPreferredSize(new java.awt.Dimension(70, 36));
        pnlFilters.add(btnSearch);

        btnReset.setBackground(new java.awt.Color(255, 255, 255));
        btnReset.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnReset.setForeground(new java.awt.Color(35, 47, 62));
        btnReset.setText("Đặt lại");
        btnReset.setPreferredSize(new java.awt.Dimension(84, 36));
        pnlFilters.add(btnReset);

        add(pnlFilters, java.awt.BorderLayout.NORTH);

        pnlTable.setBackground(new java.awt.Color(255, 255, 255));
        pnlTable.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        pnlTable.setLayout(new java.awt.BorderLayout(0, 12));

        scrollOrders.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblOrders.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        tblOrders.setRowHeight(36);
        scrollOrders.setViewportView(tblOrders);

        pnlTable.add(scrollOrders, java.awt.BorderLayout.CENTER);

        pnlTableFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableFooter.setLayout(new java.awt.BorderLayout(8, 0));

        lblStatus.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(111, 125, 144));
        lblStatus.setText("Chưa tải dữ liệu.");
        pnlTableFooter.add(lblStatus, java.awt.BorderLayout.CENTER);

        btnDetail.setBackground(new java.awt.Color(37, 99, 235));
        btnDetail.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnDetail.setForeground(new java.awt.Color(255, 255, 255));
        btnDetail.setText("Xem chi tiết");
        btnDetail.setPreferredSize(new java.awt.Dimension(120, 36));
        pnlTableFooter.add(btnDetail, java.awt.BorderLayout.EAST);

        pnlTable.add(pnlTableFooter, java.awt.BorderLayout.SOUTH);

        add(pnlTable, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    public void openOrderDetailDialog() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) return;
        long orderId = (Long) model.getValueAt(tblOrders.convertRowIndexToModel(row), 0);
        OrderDetailDialog dialog = new OrderDetailDialog(SwingUtilities.getWindowAncestor(this), orderId);
        dialog.setVisible(true);
        if (dialog.isChanged()) refreshData();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDetail;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cboPayment;
    private javax.swing.JComboBox<String> cboStatus;
    private javax.swing.JLabel lblFrom;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTo;
    private javax.swing.JPanel pnlFilters;
    private javax.swing.JPanel pnlTable;
    private javax.swing.JPanel pnlTableFooter;
    private javax.swing.JScrollPane scrollOrders;
    private javax.swing.JSpinner spnFrom;
    private javax.swing.JSpinner spnTo;
    private javax.swing.JTable tblOrders;
    private javax.swing.JTextField txtOrderCode;
    // End of variables declaration//GEN-END:variables
}
