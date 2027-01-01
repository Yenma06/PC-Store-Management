package com.pcstore.ui.employee;

import com.pcstore.ui.theme.NavIcon;
import com.pcstore.ui.theme.UITheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import com.pcstore.config.AppSession;
import com.pcstore.service.EmployeeService;
import com.pcstore.ui.UiTask;
import com.pcstore.ui.employee.dialog.EmployeeFormDialog;
import com.pcstore.ui.employee.dialog.EmployeeEditDialog;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import javax.swing.*;

/** Giao diện quản lý nhân viên của M1. */
public class EmployeeManagementPanel extends JPanel {
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color GREEN = new Color(22, 132, 78);
    private static final Color RED = new Color(185, 55, 55);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Mã NV", "Họ tên", "Tên đăng nhập", "Vai trò",
                "Cửa hàng", "Số điện thoại", "Email", "Trạng thái", "Thao tác"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public EmployeeManagementPanel() {
        initComponents();
        setName("EmployeeManagementPanel");
        stylePanel();
        wireActions();
    }

    private void stylePanel() {
        setBackground(UITheme.WORKSPACE);
        pnlContent.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));
        pnlHeading.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlMetrics.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlFilters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        pnlTable.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        lblHeading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeading.setForeground(UITheme.TEXT);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(UITheme.MUTED);

        totalValue = styleMetric(pnlTotalCard, "Tổng nhân viên", "employees", BLUE);
        activeValue = styleMetric(pnlActiveCard, "Đang hoạt động", "active", GREEN);
        lockedValue = styleMetric(pnlLockedCard, "Đang khóa", "locked", RED);

        styleButton(btnAdd, BLUE, Color.WHITE, true);
        styleButton(btnRefresh, Color.WHITE, UITheme.TEXT, false);
        styleButton(btnView, Color.WHITE, UITheme.TEXT, false);
        styleButton(btnEdit, Color.WHITE, UITheme.TEXT, false);
        styleButton(btnToggleStatus, Color.WHITE, RED, false);

        txtSearch.setFont(UITheme.FONT);
        txtSearch.setForeground(UITheme.TEXT);
        txtSearch.setBackground(Color.WHITE);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        txtSearch.setPreferredSize(new Dimension(190, 36));

        styleCombo(cboRole);
        styleCombo(cboStore);
        styleCombo(cboStatus);
        cboRole.setPreferredSize(new Dimension(112, 36));
        cboStore.setPreferredSize(new Dimension(132, 36));
        cboStatus.setPreferredSize(new Dimension(122, 36));

        tblEmployees.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tblEmployees.setForeground(UITheme.TEXT);
        tblEmployees.setBackground(Color.WHITE);
        tblEmployees.setSelectionForeground(UITheme.TEXT);
        tblEmployees.setSelectionBackground(new Color(226, 238, 255));
        tblEmployees.setRowHeight(36);
        tblEmployees.setFillsViewportHeight(true);
        tblEmployees.setShowVerticalLines(false);
        tblEmployees.setGridColor(new Color(232, 237, 244));
        tblEmployees.setModel(tableModel);
        tblEmployees.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tblEmployees.getTableHeader().setForeground(new Color(72, 86, 105));
        tblEmployees.getTableHeader().setBackground(new Color(241, 245, 251));
        tblEmployees.getTableHeader().setPreferredSize(new Dimension(0, 38));
        tblEmployees.getColumnModel().getColumn(0).setMinWidth(0);
        tblEmployees.getColumnModel().getColumn(0).setMaxWidth(0);
        tblEmployees.getColumnModel().getColumn(0).setPreferredWidth(0);
        tblEmployees.getColumnModel().getColumn(8)
                .setCellRenderer(new StatusRenderer());
        tblEmployees.getColumnModel().getColumn(9)
                .setPreferredWidth(176);
        tblEmployees.getColumnModel().getColumn(9)
                .setMinWidth(166);
        tblEmployees.getColumnModel().getColumn(9)
                .setCellRenderer(new ActionRenderer());

        lblDataStatus.setForeground(UITheme.MUTED);
        lblDataStatus.setFont(new Font("Segoe UI", Font.PLAIN, 10));
//        lblDataStatus.setText("Chỉ hiển thị giao diện quản lý nhân viên.");
//        btnAdd.setEnabled(false);
//        btnRefresh.setEnabled(false);
//        btnView.setEnabled(false);
//        btnEdit.setEnabled(false);
//        btnToggleStatus.setEnabled(false);
//        txtSearch.setEnabled(false);
//        cboRole.setEnabled(false);
//        cboStore.setEnabled(false);
//        cboStatus.setEnabled(false);
    }

    private static void styleButton(
            JButton button, Color background, Color foreground, boolean primary) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorderPainted(!primary);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? background : UITheme.BORDER),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        button.setIconTextGap(7);
    }

    private static void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(138, 36));
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollPanel = new javax.swing.JScrollPane();
        pnlContent = new javax.swing.JPanel();
        pnlHeading = new javax.swing.JPanel();
        pnlHeadingText = new javax.swing.JPanel();
        lblHeading = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        pnlMetrics = new javax.swing.JPanel();
        pnlTotalCard = new javax.swing.JPanel();
        pnlActiveCard = new javax.swing.JPanel();
        pnlLockedCard = new javax.swing.JPanel();
        pnlFilters = new javax.swing.JPanel();
        pnlFilterControls = new javax.swing.JPanel();
        txtSearch = new javax.swing.JTextField();
        cboRole = new javax.swing.JComboBox<>();
        cboStore = new javax.swing.JComboBox<>();
        cboStatus = new javax.swing.JComboBox<>();
        pnlRowActions = new javax.swing.JPanel();
        btnRefresh = new javax.swing.JButton();
        btnView = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnToggleStatus = new javax.swing.JButton();
        pnlTable = new javax.swing.JPanel();
        scrollTable = new javax.swing.JScrollPane();
        tblEmployees = new javax.swing.JTable();
        pnlFooter = new javax.swing.JPanel();
        lblDataStatus = new javax.swing.JLabel();

        setBackground(new java.awt.Color(246, 248, 251));
        setLayout(new java.awt.BorderLayout());

        pnlContent.setOpaque(false);
        pnlContent.setLayout(new javax.swing.BoxLayout(pnlContent, javax.swing.BoxLayout.Y_AXIS));

        pnlHeading.setOpaque(false);
        pnlHeading.setLayout(new java.awt.BorderLayout());

        pnlHeadingText.setOpaque(false);
        pnlHeadingText.setLayout(new javax.swing.BoxLayout(pnlHeadingText, javax.swing.BoxLayout.Y_AXIS));

        lblHeading.setText("Quản lý nhân viên");
        lblHeading.setForeground(new java.awt.Color(35, 47, 62));
        lblHeading.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        pnlHeadingText.add(lblHeading);

        lblSubtitle.setText("Quản trị tài khoản, vai trò và quyền truy cập hệ thống");
        lblSubtitle.setForeground(new java.awt.Color(111, 125, 144));
        pnlHeadingText.add(lblSubtitle);

        pnlHeading.add(pnlHeadingText, java.awt.BorderLayout.CENTER);

        btnAdd.setText("Thêm nhân viên");
        pnlHeading.add(btnAdd, java.awt.BorderLayout.EAST);

        pnlContent.add(pnlHeading);

        pnlMetrics.setOpaque(false);
        pnlMetrics.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        pnlTotalCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTotalCard.setLayout(new java.awt.BorderLayout());
        pnlMetrics.add(pnlTotalCard);

        pnlActiveCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlActiveCard.setLayout(new java.awt.BorderLayout());
        pnlMetrics.add(pnlActiveCard);

        pnlLockedCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlLockedCard.setLayout(new java.awt.BorderLayout());
        pnlMetrics.add(pnlLockedCard);

        pnlContent.add(pnlMetrics);

        pnlFilters.setBackground(new java.awt.Color(255, 255, 255));
        pnlFilters.setLayout(new java.awt.BorderLayout());

        pnlFilterControls.setOpaque(false);
        pnlFilterControls.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        txtSearch.setToolTipText("Tìm mã NV, tên, username, số điện thoại hoặc email");
        pnlFilterControls.add(txtSearch);
        pnlFilterControls.add(cboRole);
        pnlFilterControls.add(cboStore);
        pnlFilterControls.add(cboStatus);

        pnlFilters.add(pnlFilterControls, java.awt.BorderLayout.CENTER);

        pnlRowActions.setOpaque(false);
        pnlRowActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnRefresh.setText("Làm mới");
        pnlRowActions.add(btnRefresh);

        btnView.setText("Xem");
        pnlRowActions.add(btnView);

        btnEdit.setText("Sửa");
        pnlRowActions.add(btnEdit);

        btnToggleStatus.setText("Khóa tài khoản");
        pnlRowActions.add(btnToggleStatus);

        pnlFilters.add(pnlRowActions, java.awt.BorderLayout.EAST);

        pnlContent.add(pnlFilters);

        pnlTable.setBackground(new java.awt.Color(255, 255, 255));
        pnlTable.setLayout(new java.awt.BorderLayout());

        scrollTable.setViewportView(tblEmployees);

        pnlTable.add(scrollTable, java.awt.BorderLayout.CENTER);

        pnlContent.add(pnlTable);

        pnlFooter.setOpaque(false);
        pnlFooter.setLayout(new java.awt.BorderLayout());

        lblDataStatus.setText("Chưa tải dữ liệu.");
        pnlFooter.add(lblDataStatus, java.awt.BorderLayout.WEST);

        pnlContent.add(pnlFooter);

        scrollPanel.setViewportView(pnlContent);

        add(scrollPanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private static JLabel styleMetric(JPanel card, String title, String iconKey, Color accent) {
        card.setLayout(new BorderLayout(10, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(12, 14, 10, 14)));
        card.setPreferredSize(new Dimension(220, 88));
        card.setMinimumSize(new Dimension(160, 84));
        card.setBackground(Color.WHITE);
        JLabel icon = new JLabel(new MetricIcon(iconKey, accent));
        icon.setPreferredSize(new Dimension(38, 38));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(UITheme.MUTED);
        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 23));
        valueLabel.setForeground(accent);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        card.add(icon, BorderLayout.WEST);
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(titleLabel);
        textPanel.add(valueLabel);
        card.add(textPanel, BorderLayout.CENTER);
        return valueLabel;
    }
    private JLabel totalValue, activeValue, lockedValue;
    private final EmployeeService service = new EmployeeService();
    private List<Map<String,Object>> employees = List.of();
    private final List<Map<String,Object>> shown = new ArrayList<>();
    private boolean loading;

    private static final String[] ROLE_CODES = {"", "ADMIN", "SALES", "WAREHOUSE", "AFTERSALES"};

    private static final class ActionRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, focused, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 10));
            label.setForeground(selected ? table.getSelectionForeground()
                    : new Color(37, 99, 235));
            label.setBackground(selected ? table.getSelectionBackground() : Color.WHITE);
            label.setBorder(BorderFactory.createEmptyBorder(2, 3, 2, 3));
            label.setOpaque(true);
            return label;
        }
    }

    private static final class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, focused, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 10));
            label.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            if (!selected) {
                if ("Đang khóa".equals(value)) {
                    label.setForeground(new Color(160, 42, 42));
                    label.setBackground(new Color(255, 232, 232));
                } else {
                    label.setForeground(new Color(24, 112, 70));
                    label.setBackground(new Color(226, 245, 235));
                }
            }
            label.setOpaque(true);
            return label;
        }
    }

    private static final class MetricIcon implements javax.swing.Icon {
        private final String key;
        private final Color color;
        private MetricIcon(String key, Color color) {
            this.key = key;
            this.color = color;
        }
        @Override public int getIconWidth() { return 36; }
        @Override public int getIconHeight() { return 36; }
        @Override public void paintIcon(Component c, java.awt.Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.translate(x, y);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 24));
                g2.fillRoundRect(0, 0, 36, 36, 9, 9);
                g2.setColor(color);
                g2.setStroke(new java.awt.BasicStroke(1.8f,
                        java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                if ("employees".equals(key)) {
                    g2.drawOval(13, 7, 9, 9);
                    g2.drawArc(8, 17, 19, 13, 0, 180);
                    g2.drawArc(4, 12, 10, 12, 210, 120);
                } else if ("active".equals(key)) {
                    g2.drawOval(8, 8, 20, 20);
                    g2.drawLine(13, 18, 17, 22);
                    g2.drawLine(17, 22, 24, 14);
                } else {
                    g2.drawRoundRect(9, 16, 18, 14, 3, 3);
                    g2.drawArc(12, 6, 12, 18, 0, 180);
                    g2.drawLine(18, 21, 18, 25);
                }
            } finally {
                g2.dispose();
            }
        }
    }
    private boolean admin() {
    return AppSession.isAuthenticated() && "ADMIN".equals(AppSession.getRole());
}

    private void ready(boolean enabled) {
        boolean use = enabled && admin();
        btnAdd.setEnabled(use);
        txtSearch.setEnabled(use);
        cboRole.setEnabled(use);
        cboStatus.setEnabled(use);
        cboStore.setEnabled(use);
        tblEmployees.setEnabled(use);
        boolean selected = use && tblEmployees.getSelectedRow() >= 0;
        btnView.setEnabled(selected);
        btnEdit.setEnabled(selected);
        btnToggleStatus.setEnabled(selected);
        btnToggleStatus.setText(selected && "LOCKED".equals(selectedRow().get("status"))
                ? "Mở khóa" : "Khóa tài khoản");
    }

    public void refreshData() {
        if (!admin() || !btnRefresh.isEnabled() || loading) return;
        ready(false);
        lblDataStatus.setText("Nếu tải lỗi, bấm Làm mới để thử lại.");
        UiTask.run(this, btnRefresh, service::findAll, rows -> {
            if (!admin()) return;
            employees = rows;
            long active = rows.stream().filter(r -> "ACTIVE".equals(r.get("status"))).count();
            totalValue.setText(String.valueOf(rows.size()));
            activeValue.setText(String.valueOf(active));
            lockedValue.setText(String.valueOf(rows.size() - active));
            var oldStore = cboStore.getSelectedItem();
            loading = true;
            cboStore.removeAllItems();
            cboStore.addItem("Tất cả cửa hàng");
            rows.stream().map(r -> text(r, "store_name")).distinct().sorted()
                    .forEach(cboStore::addItem);
            if (oldStore != null) cboStore.setSelectedItem(oldStore);
            if (cboStore.getSelectedIndex() < 0) cboStore.setSelectedIndex(0);
            loading = false;
            filterRows();
            ready(true);
        });
    }

    private static String text(Map<String,Object> row, String key) {
        return Objects.toString(row.get(key), "");
    }

    private void filterRows() {
        if (loading || !admin()) return;
        String q = txtSearch.getText().strip().toLowerCase(Locale.ROOT);
        int role = cboRole.getSelectedIndex(), status = cboStatus.getSelectedIndex();
        tblEmployees.clearSelection();
        tableModel.setRowCount(0);
        shown.clear();
        for (var r : employees) {
            String code = text(r,"employee_code"), name = text(r,"full_name");
            String login = text(r,"username"), email = text(r,"email"), phone = text(r,"phone");
            String store = text(r,"store_name"), job = text(r,"role");
            boolean locked = "LOCKED".equals(r.get("status"));
            if (!String.join(" ",code,name,login,email,phone).toLowerCase(Locale.ROOT).contains(q))
                continue;
            if (role > 0 && !ROLE_CODES[role].equals(job)) continue;
            if (status > 0 && status != (locked ? 2 : 1)) continue;
            if (cboStore.getSelectedIndex() > 0 && !store.equals(cboStore.getSelectedItem())) continue;
            shown.add(r);
            int i = Arrays.asList(ROLE_CODES).indexOf(job);
            tableModel.addRow(new Object[]{r.get("employee_id"),code,name,login,
                i > 0 ? cboRole.getItemAt(i) : job,store,phone,email,
                locked ? "Đang khóa" : "Đang hoạt động", "Nhấp đúp để xem"});
        }
        lblDataStatus.setText("Hiển thị " + shown.size() + " / " + employees.size() + " nhân viên");
    }

    private Map<String,Object> selectedRow() {
        int view = tblEmployees.getSelectedRow();
        return view < 0 ? null : shown.get(tblEmployees.convertRowIndexToModel(view));
}
    private void wireActions() {
        cboRole.setModel(new DefaultComboBoxModel<>(new String[]{
            "Tất cả vai trò","Quản trị viên","Bán hàng","Kho","Hậu mãi"}));
        cboStatus.setModel(new DefaultComboBoxModel<>(new String[]{
            "Tất cả trạng thái","Đang hoạt động","Đang khóa"}));
        tblEmployees.setAutoCreateRowSorter(true);
        tblEmployees.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ready(false);
        btnRefresh.setEnabled(admin());
        btnRefresh.addActionListener(e -> refreshData());
        cboRole.addActionListener(e -> filterRows());
        cboStore.addActionListener(e -> filterRows());
        cboStatus.addActionListener(e -> filterRows());
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterRows(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterRows(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterRows(); }
        });
        tblEmployees.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) ready(tblEmployees.isEnabled());
        });
        btnAdd.addActionListener(e -> {
            var dialog = new EmployeeFormDialog(SwingUtilities.getWindowAncestor(this));
            dialog.setVisible(true);
            if (dialog.isSaved()) refreshData();
        });
        btnEdit.addActionListener(e -> {
            var row = selectedRow();
            if (row == null) return;
            var dialog = new EmployeeEditDialog(SwingUtilities.getWindowAncestor(this), row);
            dialog.setVisible(true);
            if (dialog.isSaved()) refreshData();
        });
        btnView.addActionListener(e -> viewEmployee());
        btnToggleStatus.addActionListener(e -> toggleStatus());
        tblEmployees.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (tblEmployees.isEnabled() && e.getClickCount() == 2
                        && tblEmployees.rowAtPoint(e.getPoint()) >= 0) viewEmployee();
            }
        });
    }

    private void viewEmployee() {
        var r = selectedRow();
        if (r == null) return;
        JOptionPane.showMessageDialog(this, "Mã NV: " + text(r,"employee_code")
            + "\nHọ tên: " + text(r,"full_name") + "\nĐăng nhập: " + text(r,"username")
            + "\nVai trò: " + text(r,"role") + "\nCửa hàng: " + text(r,"store_name")
            + "\nSĐT: " + text(r,"phone") + "\nEmail: " + text(r,"email")
            + "\nTrạng thái: " + text(r,"status"));
    }

    private void toggleStatus() {
        var r = selectedRow();
        if (r == null) return;
        long id = ((Number)r.get("employee_id")).longValue();
        boolean unlock = "LOCKED".equals(r.get("status"));
        String action = unlock ? "Mở khóa " : "Khóa ";
        if (JOptionPane.showConfirmDialog(this, action + text(r,"full_name") + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (!btnRefresh.isEnabled()) return;
        UiTask.run(this, btnRefresh, () -> {
            service.setStatus(id, unlock ? "ACTIVE" : "LOCKED");
            return true;
        }, ok -> refreshData());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnToggleStatus;
    private javax.swing.JButton btnView;
    private javax.swing.JComboBox<String> cboRole;
    private javax.swing.JComboBox<String> cboStatus;
    private javax.swing.JComboBox<String> cboStore;
    private javax.swing.JLabel lblDataStatus;
    private javax.swing.JLabel lblHeading;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JPanel pnlActiveCard;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlFilterControls;
    private javax.swing.JPanel pnlFilters;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlHeadingText;
    private javax.swing.JPanel pnlLockedCard;
    private javax.swing.JPanel pnlMetrics;
    private javax.swing.JPanel pnlRowActions;
    private javax.swing.JPanel pnlTable;
    private javax.swing.JPanel pnlTotalCard;
    private javax.swing.JScrollPane scrollPanel;
    private javax.swing.JScrollPane scrollTable;
    private javax.swing.JTable tblEmployees;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
