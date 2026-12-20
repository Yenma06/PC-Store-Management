package com.pcstore.ui.employee;

import com.pcstore.config.AppSession;
import com.pcstore.service.EmployeeService;
import com.pcstore.ui.employee.dialog.EmployeeFormDialog;
import com.pcstore.ui.theme.NavIcon;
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
import java.awt.Rectangle;
import java.awt.Window;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Màn hình quản lý tài khoản nhân viên của M1.
 * Danh sách và số liệu được tải từ SQL Server; bộ lọc thực hiện trên dữ liệu đã tải.
 */
public class EmployeeManagementPanel extends JPanel {
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color GREEN = new Color(22, 132, 78);
    private static final Color RED = new Color(185, 55, 55);

    private final EmployeeService employeeService = new EmployeeService();
    private final List<Map<String, Object>> employees = new ArrayList<>();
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
        refreshData();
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

        styleMetric(pnlTotalCard, lblTotalValue, BLUE);
        styleMetric(pnlActiveCard, lblActiveValue, GREEN);
        styleMetric(pnlLockedCard, lblLockedValue, RED);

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
        tblEmployees.setAutoCreateRowSorter(true);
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
        updateActionButtons();
    }

    private static void styleMetric(JPanel card, JLabel value, Color accent) {
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(12, 14, 10, 14)));
        card.setPreferredSize(new Dimension(220, 88));
        card.setMinimumSize(new Dimension(160, 84));
        value.setFont(new Font("Segoe UI", Font.BOLD, 23));
        value.setForeground(accent);
        value.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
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
        button.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        button.setIconTextGap(7);
    }

    private static void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(138, 36));
    }

    private void wireActions() {
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        cboRole.addActionListener(e -> applyFilters());
        cboStore.addActionListener(e -> applyFilters());
        cboStatus.addActionListener(e -> applyFilters());
        btnAdd.addActionListener(e -> openEmployeeForm(null));
        btnRefresh.addActionListener(e -> refreshData());
        btnView.addActionListener(e -> viewSelectedEmployee());
        btnEdit.addActionListener(e -> {
            Map<String, Object> selected = selectedEmployee();
            if (selected != null) openEmployeeForm(selected);
        });
        btnToggleStatus.addActionListener(e -> toggleSelectedStatus());
        tblEmployees.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateActionButtons();
        });
        tblEmployees.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tblEmployees.rowAtPoint(e.getPoint());
                int column = tblEmployees.columnAtPoint(e.getPoint());
                if (row < 0 || column < 0) return;

                int modelColumn = tblEmployees.convertColumnIndexToModel(column);
                if (modelColumn == 9) {
                    tblEmployees.setRowSelectionInterval(row, row);
                    Rectangle cell = tblEmployees.getCellRect(row, column, true);
                    int localX = e.getX() - cell.x;
                    if (localX < 52) {
                        viewSelectedEmployee();
                    } else if (localX < 108) {
                        openEmployeeForm(selectedEmployee());
                    } else {
                        toggleSelectedStatus();
                    }
                } else if (e.getClickCount() == 2) {
                    tblEmployees.setRowSelectionInterval(row, row);
                    viewSelectedEmployee();
                }
            }
        });
    }

    public void refreshData() {
        if (!AppSession.isAuthenticated()) {
            clearRows();
            lblDataStatus.setText("Đăng nhập bằng tài khoản nhân viên để tải danh sách.");
            setActionAvailability(false);
            return;
        }
        if (!"ADMIN".equalsIgnoreCase(AppSession.getRole())) {
            clearRows();
            lblDataStatus.setText("Chỉ quản trị viên mới được quản lý tài khoản nhân viên.");
            setActionAvailability(false);
            return;
        }

        btnRefresh.setEnabled(false);
        lblDataStatus.setText("Đang tải dữ liệu nhân viên...");
        SwingWorker<LoadedData, Void> worker = new SwingWorker<>() {
            @Override
            protected LoadedData doInBackground() throws Exception {
                return new LoadedData(employeeService.findAll(),
                        employeeService.findSummary(), employeeService.findStores());
            }

            @Override
            protected void done() {
                btnRefresh.setEnabled(true);
                try {
                    LoadedData data = get();
                    employees.clear();
                    employees.addAll(data.employees());
                    updateSummary(data.summary());
                    updateStoreFilter(data.stores());
                    applyFilters();
                    lblDataStatus.setText("Đã tải " + employees.size()
                            + " tài khoản nhân viên.");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    lblDataStatus.setText("Đã dừng tải danh sách nhân viên.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    lblDataStatus.setText("Không tải được dữ liệu: "
                            + safeMessage(cause.getMessage()));
                }
            }
        };
        worker.execute();
    }

    private void updateSummary(Map<String, Object> summary) {
        lblTotalValue.setText(count(summary.get("total_count")));
        lblActiveValue.setText(count(summary.get("active_count")));
        lblLockedValue.setText(count(summary.get("locked_count")));
    }

    private void updateStoreFilter(List<Map<String, Object>> stores) {
        String current = (String) cboStore.getSelectedItem();
        cboStore.removeAllItems();
        cboStore.addItem("Tất cả cửa hàng");
        for (Map<String, Object> store : stores) {
            String name = text(store.get("store_name"));
            cboStore.addItem(name);
        }
        if (current != null) cboStore.setSelectedItem(current);
        if (cboStore.getSelectedIndex() < 0) cboStore.setSelectedIndex(0);
    }

    private void applyFilters() {
        if (tblEmployees == null) return;
        String query = txtSearch.getText().trim().toLowerCase(Locale.ROOT);
        String role = roleCode((String) cboRole.getSelectedItem());
        String store = (String) cboStore.getSelectedItem();
        String status = statusCode((String) cboStatus.getSelectedItem());
        tableModel.setRowCount(0);

        for (Map<String, Object> employee : employees) {
            String employeeStatus = text(employee.get("status"));
            String employeeRole = text(employee.get("role"));
            String storeName = text(employee.get("store_name"));
            String searchable = String.join(" ",
                    text(employee.get("employee_code")),
                    text(employee.get("full_name")),
                    text(employee.get("username")),
                    text(employee.get("phone")),
                    text(employee.get("email"))).toLowerCase(Locale.ROOT);

            if (!query.isEmpty() && !searchable.contains(query)) continue;
            if (!role.isEmpty() && !role.equalsIgnoreCase(employeeRole)) continue;
            if (store != null && !"Tất cả cửa hàng".equals(store)
                    && !store.equalsIgnoreCase(storeName)) continue;
            if (!status.isEmpty() && !status.equalsIgnoreCase(employeeStatus)) continue;

            tableModel.addRow(new Object[]{
                employee.get("employee_id"),
                text(employee.get("employee_code")),
                text(employee.get("full_name")),
                text(employee.get("username")),
                roleLabel(employeeRole),
                storeName,
                text(employee.get("phone")),
                text(employee.get("email")),
                statusLabel(employeeStatus),
                actionLabel(employeeStatus)
            });
        }
        updateActionButtons();
    }

    private Map<String, Object> selectedEmployee() {
        int viewRow = tblEmployees.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = tblEmployees.convertRowIndexToModel(viewRow);
        Object idValue = tableModel.getValueAt(modelRow, 0);
        long selectedId = idValue instanceof Number n ? n.longValue() : -1L;
        return employees.stream()
                .filter(row -> row.get("employee_id") instanceof Number n
                        && n.longValue() == selectedId)
                .findFirst().orElse(null);
    }

    private void updateActionButtons() {
        boolean selected = tblEmployees != null && tblEmployees.getSelectedRow() >= 0;
        if (btnView != null) btnView.setEnabled(selected && canManage());
        if (btnEdit != null) btnEdit.setEnabled(selected && canManage());
        if (btnToggleStatus != null) {
            Map<String, Object> employee = selected ? selectedEmployee() : null;
            btnToggleStatus.setEnabled(employee != null && canManage()
                    && !isCurrentEmployee(employee));
            boolean locked = employee != null
                    && "LOCKED".equalsIgnoreCase(text(employee.get("status")));
            btnToggleStatus.setText(locked ? "Mở khóa tài khoản" : "Khóa tài khoản");
            btnToggleStatus.setIcon(new NavIcon(locked ? "unlock" : "lock"));
        }
    }

    private boolean canManage() {
        return AppSession.isAuthenticated()
                && "ADMIN".equalsIgnoreCase(AppSession.getRole());
    }

    private boolean isCurrentEmployee(Map<String, Object> employee) {
        Object id = employee.get("employee_id");
        return id instanceof Number number
                && number.longValue() == AppSession.getEmployeeId();
    }

    private void setActionAvailability(boolean enabled) {
        btnAdd.setEnabled(enabled);
        btnRefresh.setEnabled(true);
        btnView.setEnabled(false);
        btnEdit.setEnabled(false);
        btnToggleStatus.setEnabled(false);
    }

    private void clearRows() {
        employees.clear();
        tableModel.setRowCount(0);
        lblTotalValue.setText("0");
        lblActiveValue.setText("0");
        lblLockedValue.setText("0");
    }

    private void openEmployeeForm(Map<String, Object> employee) {
        if (!canManage()) {
            JOptionPane.showMessageDialog(this,
                    "Bạn không có quyền quản lý tài khoản nhân viên.",
                    "Không đủ quyền", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        EmployeeFormDialog dialog = new EmployeeFormDialog(
                owner, employeeService, employee, this::refreshData);
        dialog.setVisible(true);
    }

    private void viewSelectedEmployee() {
        Map<String, Object> employee = selectedEmployee();
        if (employee == null) return;
        String details = "Mã nhân viên: " + text(employee.get("employee_code"))
                + "\nHọ tên: " + text(employee.get("full_name"))
                + "\nTên đăng nhập: " + text(employee.get("username"))
                + "\nVai trò: " + roleLabel(text(employee.get("role")))
                + "\nCửa hàng: " + text(employee.get("store_name"))
                + "\nSố điện thoại: " + text(employee.get("phone"))
                + "\nEmail: " + text(employee.get("email"))
                + "\nTrạng thái: " + statusLabel(text(employee.get("status")));
        JOptionPane.showMessageDialog(this, details,
                "Thông tin nhân viên", JOptionPane.INFORMATION_MESSAGE);
    }

    private void toggleSelectedStatus() {
        Map<String, Object> employee = selectedEmployee();
        if (employee == null) return;
        String oldStatus = text(employee.get("status"));
        String newStatus = "LOCKED".equalsIgnoreCase(oldStatus) ? "ACTIVE" : "LOCKED";
        String action = "LOCKED".equals(newStatus) ? "khóa" : "mở khóa";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn " + action + " tài khoản "
                        + text(employee.get("full_name")) + "?",
                "Xác nhận thay đổi trạng thái",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            employeeService.setStatus(number(employee.get("employee_id")), newStatus);
            refreshData();
        } catch (SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không thể cập nhật trạng thái", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String roleCode(String label) {
        if (label == null || "Tất cả vai trò".equals(label)) return "";
        return switch (label) {
            case "Quản trị viên" -> "ADMIN";
            case "Bán hàng" -> "SALES";
            case "Kho" -> "WAREHOUSE";
            case "Hậu mãi" -> "AFTERSALES";
            default -> "";
        };
    }

    private static String roleLabel(String role) {
        return switch (role == null ? "" : role.toUpperCase(Locale.ROOT)) {
            case "ADMIN" -> "Quản trị viên";
            case "SALES" -> "Bán hàng";
            case "WAREHOUSE" -> "Kho";
            case "AFTERSALES" -> "Hậu mãi";
            default -> "Chưa phân quyền";
        };
    }

    private static String actionLabel(String status) {
        return "LOCKED".equalsIgnoreCase(status)
                ? "Xem     Sửa     Mở khóa" : "Xem     Sửa     Khóa";
    }

    private static String statusCode(String label) {
        if (label == null || "Tất cả trạng thái".equals(label)) return "";
        return "Đang hoạt động".equals(label) ? "ACTIVE" : "LOCKED";
    }

    private static String statusLabel(String status) {
        return "LOCKED".equalsIgnoreCase(status) ? "Đang khóa" : "Đang hoạt động";
    }

    private static String text(Object value) {
        return value == null || value.toString().isBlank() ? "—" : value.toString();
    }

    private static String count(Object value) {
        if (value instanceof Number number) {
            return java.text.NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
                    .format(number.longValue());
        }
        return value == null ? "0" : value.toString();
    }

    private static long number(Object value) {
        return value instanceof Number n ? n.longValue() : -1L;
    }

    private static String safeMessage(String message) {
        if (message == null || message.isBlank()) return "Lỗi kết nối cơ sở dữ liệu.";
        String flat = message.replaceAll("[\\r\\n\\t]+", " ").trim();
        return flat.length() > 110 ? flat.substring(0, 110) + "…" : flat;
    }


    private JLabel lblTotalValue;
    private JLabel lblActiveValue;
    private JLabel lblLockedValue;

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.WORKSPACE);

        pnlContent = new JPanel();
        pnlContent.setOpaque(false);
        pnlContent.setLayout(new BoxLayout(pnlContent, BoxLayout.Y_AXIS));

        pnlHeading = new JPanel(new BorderLayout(12, 4));
        pnlHeading.setOpaque(false);
        pnlHeadingText = new JPanel();
        pnlHeadingText.setOpaque(false);
        pnlHeadingText.setLayout(new BoxLayout(pnlHeadingText, BoxLayout.Y_AXIS));
        lblHeading = new JLabel("Quản lý nhân viên");
        lblSubtitle = new JLabel("Quản trị tài khoản, vai trò và quyền truy cập hệ thống");
        pnlHeadingText.add(lblHeading);
        pnlHeadingText.add(lblSubtitle);
        btnAdd = new JButton("Thêm nhân viên");
        btnAdd.setIcon(new NavIcon("add"));
        pnlHeading.add(pnlHeadingText, BorderLayout.CENTER);
        pnlHeading.add(btnAdd, BorderLayout.EAST);
        pnlContent.add(pnlHeading);
        pnlContent.add(Box.createVerticalStrut(14));

        pnlMetrics = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlMetrics.setOpaque(false);
        pnlTotalCard = createMetricCard("Tổng nhân viên", "0", "employees", BLUE);
        pnlActiveCard = createMetricCard("Đang hoạt động", "0", "active", GREEN);
        pnlLockedCard = createMetricCard("Đang khóa", "0", "locked", RED);
        pnlMetrics.add(pnlTotalCard);
        pnlMetrics.add(pnlActiveCard);
        pnlMetrics.add(pnlLockedCard);
        pnlContent.add(pnlMetrics);
        pnlContent.add(Box.createVerticalStrut(14));

        pnlFilters = new JPanel(new BorderLayout(10, 0));
        pnlFilters.setBackground(Color.WHITE);
        pnlFilterControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlFilterControls.setOpaque(false);
        txtSearch = new JTextField();
        txtSearch.setToolTipText("Tìm mã NV, tên, username, số điện thoại hoặc email");
        txtSearch.setPreferredSize(new Dimension(245, 36));
        cboRole = new JComboBox<>(new String[]{
            "Tất cả vai trò", "Quản trị viên", "Bán hàng", "Kho", "Hậu mãi"
        });
        cboStore = new JComboBox<>(new String[]{"Tất cả cửa hàng"});
        cboStatus = new JComboBox<>(new String[]{
            "Tất cả trạng thái", "Đang hoạt động", "Đang khóa"
        });
        pnlFilterControls.add(txtSearch);
        pnlFilterControls.add(cboRole);
        pnlFilterControls.add(cboStore);
        pnlFilterControls.add(cboStatus);

        pnlRowActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        pnlRowActions.setOpaque(false);
        btnRefresh = new JButton("Làm mới");
        btnRefresh.setIcon(new NavIcon("refresh"));
        btnView = new JButton("Xem");
        btnView.setIcon(new NavIcon("eye"));
        btnEdit = new JButton("Sửa");
        btnEdit.setIcon(new NavIcon("edit"));
        btnToggleStatus = new JButton("Khóa tài khoản");
        btnToggleStatus.setIcon(new NavIcon("lock"));
        pnlRowActions.add(btnRefresh);
        pnlRowActions.add(btnView);
        pnlRowActions.add(btnEdit);
        pnlRowActions.add(btnToggleStatus);
        pnlFilters.add(pnlFilterControls, BorderLayout.CENTER);
        pnlFilters.add(pnlRowActions, BorderLayout.EAST);
        pnlContent.add(pnlFilters);
        pnlContent.add(Box.createVerticalStrut(12));

        pnlTable = new JPanel(new BorderLayout());
        pnlTable.setBackground(Color.WHITE);
        tblEmployees = new JTable(tableModel);
        scrollTable = new JScrollPane(tblEmployees);
        scrollTable.setBorder(BorderFactory.createEmptyBorder());
        pnlTable.add(scrollTable, BorderLayout.CENTER);
        pnlContent.add(pnlTable);
        pnlContent.add(Box.createVerticalStrut(8));

        pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setOpaque(false);
        lblDataStatus = new JLabel("Chưa tải dữ liệu.");
        pnlFooter.add(lblDataStatus, BorderLayout.WEST);
        pnlContent.add(pnlFooter);

        scrollPanel = new JScrollPane(pnlContent);
        scrollPanel.setBorder(null);
        scrollPanel.getVerticalScrollBar().setUnitIncrement(16);
        scrollPanel.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        add(scrollPanel, BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private JPanel createMetricCard(String title, String initialValue, String iconKey,
            Color accent) {
        JPanel card = new JPanel(new BorderLayout(10, 4));
        card.setBackground(Color.WHITE);
        JLabel icon = new JLabel(new MetricIcon(iconKey, accent));
        icon.setPreferredSize(new Dimension(38, 38));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(UITheme.MUTED);
        JLabel valueLabel = new JLabel(initialValue);
        card.add(icon, BorderLayout.WEST);
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(titleLabel);
        textPanel.add(valueLabel);
        card.add(textPanel, BorderLayout.CENTER);
        if ("Tổng nhân viên".equals(title)) lblTotalValue = valueLabel;
        if ("Đang hoạt động".equals(title)) lblActiveValue = valueLabel;
        if ("Đang khóa".equals(title)) lblLockedValue = valueLabel;
        return card;
    }

    private record LoadedData(
            List<Map<String, Object>> employees,
            Map<String, Object> summary,
            List<Map<String, Object>> stores) { }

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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel pnlContent;
    private JPanel pnlHeading;
    private JPanel pnlHeadingText;
    private JLabel lblHeading;
    private JLabel lblSubtitle;
    private JButton btnAdd;
    private JPanel pnlMetrics;
    private JPanel pnlTotalCard;
    private JPanel pnlActiveCard;
    private JPanel pnlLockedCard;
    private JPanel pnlFilters;
    private JPanel pnlFilterControls;
    private JTextField txtSearch;
    private JComboBox<String> cboRole;
    private JComboBox<String> cboStore;
    private JComboBox<String> cboStatus;
    private JPanel pnlRowActions;
    private JButton btnRefresh;
    private JButton btnView;
    private JButton btnEdit;
    private JButton btnToggleStatus;
    private JPanel pnlTable;
    private JTable tblEmployees;
    private JPanel pnlFooter;
    private JLabel lblDataStatus;
    private JScrollPane scrollPanel;
    private JScrollPane scrollTable;
    // End of variables declaration//GEN-END:variables
}
