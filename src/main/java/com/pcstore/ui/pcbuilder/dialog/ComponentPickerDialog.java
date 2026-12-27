package com.pcstore.ui.pcbuilder.dialog;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import static com.pcstore.ui.m2.Stitch.*;

/** Static component selection mockup. The sample items are editable in the form model. */
public class ComponentPickerDialog extends JDialog {
    public ComponentPickerDialog() {
        this((Window) null);
    }

    public ComponentPickerDialog(Window owner) {
        super(owner, "Chọn linh kiện", ModalityType.APPLICATION_MODAL);
        initComponents();
        BuildDialogStyle.decorate(this, pnlWindow, lblTitle, btnClose, scrollBody, pnlFooter, btnDismiss);
        field(txtSearch, txtSearch.getToolTipText());
        combo(cboBrand);
        chkInStock.setFont(BODY);
        chkInStock.setBorder(null);
        chkInStock.setIconTextGap(6);
        chkInStock.setIcon(new StockIcon());
        chkInStock.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pnlNotice.setOpaque(false);
        pnlNotice.setBorder(BorderFactory.createCompoundBorder(
                new BuildDialogStyle.RoundedBorder(0, 8, pnlNotice.getBackground(), null),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        lblInfo.setText("");
        lblInfo.setIcon(icon("info", 15, lblInfo.getForeground()));
        lblCompatibility.setFont(BODY.deriveFont(java.util.Map.of(java.awt.font.TextAttribute.TRACKING, 0.008f)));
        lblSocket.setFont(LABEL);
        lblCompatibility.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        lblCount.setFont(BODY);
        styleTable();
        dialog(this, owner, 896, 352);
    }

    private void styleTable() {
        scrollParts.setBorder(new BuildDialogStyle.RoundedBorder(1, 8, null, OUTLINE));
        scrollParts.setViewportBorder(null);
        scrollParts.setBackground(Color.WHITE);
        scrollParts.getViewport().setBackground(Color.WHITE);
        tblParts.setBackground(Color.WHITE);
        tblParts.setShowGrid(false);
        tblParts.setIntercellSpacing(new Dimension(0, 0));
        tblParts.setRowSelectionAllowed(false);
        tblParts.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {121, 211, 102, 113, 70, 166, 77};
        for (int i=0; i<widths.length; i++) {
            var column = tblParts.getColumnModel().getColumn(i);
            column.setPreferredWidth(widths[i]);
            column.setWidth(widths[i]);
        }
        var header = tblParts.getTableHeader();
        header.setPreferredSize(new Dimension(860, 33));
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setDefaultRenderer(new PartCell());
        tblParts.setDefaultRenderer(String.class, new PartCell());
        tblParts.setRowHeight(2, 38);
        scrollParts.setColumnHeaderView(header);
    }

    private static final class StockIcon implements Icon {
        @Override public int getIconWidth() { return 16; }
        @Override public int getIconHeight() { return 16; }

        @Override public void paintIcon(Component c, Graphics source, int x, int y) {
            Graphics2D g = graphics(source);
            g.translate(x,y);
            if (((JCheckBox)c).isSelected()) {
                g.setColor(PRIMARY);
                g.fillOval(0,0,16,16);
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(Color.WHITE);
                g.drawPolyline(new int[]{4,7,12}, new int[]{8,11,6}, 3);
            } else {
                g.setColor(OUTLINE);
                g.drawOval(0,0,15,15);
            }
            g.dispose();
        }
    }

    private static final class PartCell extends JComponent implements TableCellRenderer {
        private int column, row;
        private boolean last;
        private String text;

        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            this.row = row;
            this.column = column;
            last = row == table.getRowCount()-1;
            text = java.util.Objects.toString(value, "");
            return this;
        }

        @Override protected void paintComponent(Graphics source) {
            Graphics2D g = graphics(source);
            int w = getWidth(), h = getHeight();
            boolean heading = row < 0;
            if (heading) {
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, w, h);
                g.setColor(LOW);
                int left = column == 0 ? 0 : -8;
                int right = column == 6 ? w : w+8;
                g.fillRoundRect(left, 0, right-left, h+8, 14, 14);
            }
            if (!last) {
                g.setColor(OUTLINE);
                g.fillRect(0, h-1, w, 1);
            }
            if (column == 6 && !heading) {
                box(g, w-61, 8, 53, 22, PRIMARY, null);
                g.setFont(LABEL.deriveFont(11f));
                g.setColor(Color.WHITE);
                float width = (float) g.getFontMetrics().getStringBounds(text,g).getWidth();
                g.drawString(text, w-34.5f-width/2, 23);
            } else {
                boolean numeric = column == 3 || column == 4;
                g.setFont(heading ? LABEL : numeric || column == 0 ? MONO : BODY);
                g.setColor(heading || column == 5 ? MUTED : INK);
                float width = (float)g.getFontMetrics().getStringBounds(text,g).getWidth();
                g.drawString(text, numeric || column == 6 ? w-8-width : 8, h/2+4);
            }
            g.dispose();
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pnlWindow = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnClose = new javax.swing.JButton();
        scrollBody = new javax.swing.JScrollPane();
        pnlBody = new javax.swing.JPanel();
        pnlFilters = new javax.swing.JPanel();
        pnlToolbar = new javax.swing.JPanel();
        txtSearch = new javax.swing.JTextField();
        pnlAvailability = new javax.swing.JPanel();
        cboBrand = new javax.swing.JComboBox<>();
        chkInStock = new javax.swing.JCheckBox();
        pnlNotice = new javax.swing.JPanel();
        lblInfo = new javax.swing.JLabel();
        pnlHint = new javax.swing.JPanel();
        lblCompatibility = new javax.swing.JLabel();
        lblSocket = new javax.swing.JLabel();
        scrollParts = new javax.swing.JScrollPane();
        tblParts = new javax.swing.JTable();
        pnlFooter = new javax.swing.JPanel();
        lblCount = new javax.swing.JLabel();
        btnDismiss = new javax.swing.JButton();

        setUndecorated(true);
        setResizable(false);

        pnlWindow.setBackground(new java.awt.Color(0xffffff));
        pnlWindow.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        pnlWindow.setLayout(new java.awt.BorderLayout(0, 0));

        pnlHeader.setBackground(new java.awt.Color(0x00236f));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        pnlHeader.setPreferredSize(new java.awt.Dimension(894, 40));
        pnlHeader.setLayout(new java.awt.BorderLayout(0, 0));

        lblTitle.setForeground(new java.awt.Color(0xffffff));
        lblTitle.setText("Chọn linh kiện — CPU (Bộ vi xử lý)");
        pnlHeader.add(lblTitle, java.awt.BorderLayout.CENTER);

        btnClose.setForeground(new java.awt.Color(0xffffff));
        btnClose.setText("×");
        btnClose.setToolTipText("Đóng");
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setPreferredSize(new java.awt.Dimension(15, 24));
        pnlHeader.add(btnClose, java.awt.BorderLayout.EAST);
        pnlWindow.add(pnlHeader, java.awt.BorderLayout.NORTH);

        scrollBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        pnlBody.setBackground(new java.awt.Color(0xffffff));
        pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pnlBody.setPreferredSize(new java.awt.Dimension(894, 310));
        pnlBody.setLayout(new java.awt.BorderLayout(0, 8));

        pnlFilters.setBackground(new java.awt.Color(0xffffff));
        pnlFilters.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setBackground(new java.awt.Color(0xffffff));
        pnlToolbar.setPreferredSize(new java.awt.Dimension(862, 36));
        pnlToolbar.setLayout(new java.awt.BorderLayout(8, 0));

        txtSearch.setBackground(new java.awt.Color(0xf8f9ff));
        txtSearch.setToolTipText("Tìm theo mã SP hoặc tên linh kiện...");
        pnlToolbar.add(txtSearch, java.awt.BorderLayout.CENTER);

        pnlAvailability.setBackground(new java.awt.Color(0xffffff));
        pnlAvailability.setLayout(new java.awt.BorderLayout(8, 0));

        cboBrand.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả thương hiệu", "Intel", "AMD" }));
        cboBrand.setPreferredSize(new java.awt.Dimension(125, 36));
        pnlAvailability.add(cboBrand, java.awt.BorderLayout.WEST);

        chkInStock.setBackground(new java.awt.Color(0xffffff));
        chkInStock.setForeground(new java.awt.Color(0x0b1c30));
        chkInStock.setText("Chỉ hiện còn hàng");
        chkInStock.setSelected(true);
        chkInStock.setPreferredSize(new java.awt.Dimension(122, 36));
        pnlAvailability.add(chkInStock, java.awt.BorderLayout.CENTER);
        pnlToolbar.add(pnlAvailability, java.awt.BorderLayout.EAST);
        pnlFilters.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlNotice.setBackground(new java.awt.Color(0xe0f2fe));
        pnlNotice.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
        pnlNotice.setPreferredSize(new java.awt.Dimension(862, 28));
        pnlNotice.setLayout(new java.awt.BorderLayout(8, 0));

        lblInfo.setForeground(new java.awt.Color(0x0c4a6e));
        lblInfo.setText("ⓘ");
        lblInfo.setPreferredSize(new java.awt.Dimension(15, 15));
        pnlNotice.add(lblInfo, java.awt.BorderLayout.WEST);

        pnlHint.setBackground(new java.awt.Color(0xe0f2fe));
        pnlHint.setLayout(new java.awt.BorderLayout(0, 0));

        lblCompatibility.setForeground(new java.awt.Color(0x0c4a6e));
        lblCompatibility.setText("Đang lọc linh kiện tương thích với Bo mạch chủ đã chọn: ");
        pnlHint.add(lblCompatibility, java.awt.BorderLayout.WEST);

        lblSocket.setForeground(new java.awt.Color(0x0c4a6e));
        lblSocket.setText("Socket LGA1700.");
        pnlHint.add(lblSocket, java.awt.BorderLayout.CENTER);
        pnlNotice.add(pnlHint, java.awt.BorderLayout.CENTER);
        pnlFilters.add(pnlNotice, java.awt.BorderLayout.CENTER);
        pnlBody.add(pnlFilters, java.awt.BorderLayout.NORTH);

        scrollParts.setPreferredSize(new java.awt.Dimension(862, 151));

        tblParts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                { "CPU-I5-14400F", "Intel Core i5-14400F (10C/16T)", "Intel", "4.890.000 ₫", "18", "LGA1700 · 4.7GHz · 65W", "Chọn" },
                { "CPU-I5-14600K", "Intel Core i5-14600K (14C/20T)", "Intel", "7.490.000 ₫", "9", "LGA1700 · 5.3GHz · 125W", "Chọn" },
                { "CPU-I7-14700K", "Intel Core i7-14700K (20C/28T)", "Intel", "10.490.000 ₫", "6", "LGA1700 · 5.6GHz · 125W", "Chọn" },
            },
            new String [] { "Mã SP", "Tên linh kiện", "Thương hiệu", "Giá bán", "Tồn kho", "Thông số tóm tắt", "Thao tác" }
        ) {
            public Class<?> getColumnClass(int column) { return String.class; }
            public boolean isCellEditable(int row, int column) { return false; }
        });
        tblParts.setRowHeight(39);
        scrollParts.setViewportView(tblParts);
        pnlBody.add(scrollParts, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(0xffffff));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 0, 0, 0));
        pnlFooter.setPreferredSize(new java.awt.Dimension(862, 39));
        pnlFooter.setLayout(new java.awt.BorderLayout(0, 0));

        lblCount.setForeground(new java.awt.Color(0x444651));
        lblCount.setText("Hiển thị 3 linh kiện tương thích còn hàng");
        pnlFooter.add(lblCount, java.awt.BorderLayout.CENTER);

        btnDismiss.setForeground(new java.awt.Color(0x00236f));
        btnDismiss.setText("Đóng");
        btnDismiss.setPreferredSize(new java.awt.Dimension(71, 30));
        pnlFooter.add(btnDismiss, java.awt.BorderLayout.EAST);
        pnlBody.add(pnlFooter, java.awt.BorderLayout.SOUTH);
        scrollBody.setViewportView(pnlBody);
        pnlWindow.add(scrollBody, java.awt.BorderLayout.CENTER);
        getContentPane().add(pnlWindow, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnDismiss;
    private javax.swing.JCheckBox chkInStock;
    private javax.swing.JComboBox<String> cboBrand;
    private javax.swing.JLabel lblCompatibility;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblSocket;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlAvailability;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlFilters;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHint;
    private javax.swing.JPanel pnlNotice;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JPanel pnlWindow;
    private javax.swing.JScrollPane scrollBody;
    private javax.swing.JScrollPane scrollParts;
    private javax.swing.JTable tblParts;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
