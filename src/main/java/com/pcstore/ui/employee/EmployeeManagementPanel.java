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

        styleMetric(pnlTotalCard, "Tổng nhân viên", "employees", BLUE);
        styleMetric(pnlActiveCard, "Đang hoạt động", "active", GREEN);
        styleMetric(pnlLockedCard, "Đang khóa", "locked", RED);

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
        lblDataStatus.setText("Chỉ hiển thị giao diện quản lý nhân viên.");
        btnAdd.setEnabled(false);
        btnRefresh.setEnabled(false);
        btnView.setEnabled(false);
        btnEdit.setEnabled(false);
        btnToggleStatus.setEnabled(false);
        txtSearch.setEnabled(false);
        cboRole.setEnabled(false);
        cboStore.setEnabled(false);
        cboStatus.setEnabled(false);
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
        pnlTotalCard = new JPanel(new BorderLayout());
        pnlActiveCard = new JPanel(new BorderLayout());
        pnlLockedCard = new JPanel(new BorderLayout());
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
        tblEmployees = new JTable();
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

    private static void styleMetric(JPanel card, String title, String iconKey, Color accent) {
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
    }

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
