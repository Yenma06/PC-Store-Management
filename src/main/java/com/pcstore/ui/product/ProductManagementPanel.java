package com.pcstore.ui.product;

import com.pcstore.ui.product.dialog.ProductDetailDialog;
import com.pcstore.ui.product.dialog.ProductFormDialog;
import java.awt.*;
import javax.swing.*;
import static com.pcstore.ui.product.ProductStyle.*;
import static com.pcstore.ui.m2.Stitch.*;

/** Product workspace. The table model is the static sample from the Stitch design. */
public class ProductManagementPanel extends JPanel {
    private final ProductTable productTable;

    public ProductManagementPanel() {
        initComponents();
        setName("ProductManagementPanel");
        pnlToolbar.setLayout(new ToolbarLayout());
        field(txtSearch, txtSearch.getToolTipText());
        field(txtMinPrice, txtMinPrice.getToolTipText());
        field(txtMaxPrice, txtMaxPrice.getToolTipText());
        for (JComboBox<String> combo : java.util.List.of(cboCategory, cboBrand, cboStock)) {
            combo(combo);
        }
        lblRange.setFont(BODY.deriveFont(16f));
        lblRange.setForeground(MUTED);
        lblRange.setHorizontalAlignment(SwingConstants.CENTER);
        lblRange.setPreferredSize(new Dimension(16, 36));
        pnlPrice.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlPrice.setPreferredSize(new Dimension(240, 36));
        pnlActions.setName("actions");
        pnlActions.setPreferredSize(new Dimension(310, 38));
        toolbarButton(btnExport, false, "download");
        toolbarButton(btnAdd, true, "add_box");
        for (JButton b : new JButton[]{btnPrevious, btnPage1, btnPage2, btnPage3, btnNext}) {
            button(b, b == btnPage1);
            b.setFont(LABEL);
        }
        lblTotal.setFont(BODY);
        lblTotal.setForeground(MUTED);
        pnlFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, OUTLINE),
                BorderFactory.createEmptyBorder(8, 16, 8, 12)));
        productTable = new ProductTable(tblProducts, scrollProducts);
        // Open the static examples only. No product is read or updated here.
        btnAdd.addActionListener(e -> openProductForm());
        tblProducts.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tblProducts.rowAtPoint(e.getPoint());
                int column = tblProducts.columnAtPoint(e.getPoint());
                if (row >= 0 && column >= 0 && column < tblProducts.getColumnCount()-1
                        && e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    openProductDetail();
                }
            }
        });
    }

    // Keep both action buttons together on a second line when the toolbar wraps.
    @Override public void doLayout() {
        if (productTable == null) { super.doLayout(); return; }
        Insets margin = getInsets();
        int width = Math.max(0, getWidth() - margin.left - margin.right);
        int available = width - 34;
        boolean singleLine = available >= 1164;
        int toolbarHeight = singleLine ? 72 : available >= 862 ? 116 : 160;
        if (pnlToolbar.getPreferredSize().height != toolbarHeight) {
            pnlToolbar.setPreferredSize(new Dimension(width, toolbarHeight));
        }
        super.doLayout();
        int height = productTable.fit(width - 2, Math.max(0, pnlProducts.getHeight() - 45));
        pnlProducts.setSize(width, Math.max(0, Math.min(pnlProducts.getHeight(), height + 45)));
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(SURFACE);
        g.fillRect(0, 0, getWidth(), getHeight());
        for (JPanel card : new JPanel[]{pnlToolbar, pnlProducts}) {
            g.setColor(new Color(0, 0, 0, 9));
            g.fillRoundRect(card.getX(), card.getY()+1, card.getWidth(), card.getHeight()+1, 24, 24);
        }
    }

    @Override protected void paintChildren(Graphics g) {
        Graphics2D a = graphics(g);
        super.paintChildren(a);
        for (JPanel card : new JPanel[]{pnlToolbar, pnlProducts}) {
            int x = card.getX(), y = card.getY(), w = card.getWidth(), h = card.getHeight();
            java.awt.geom.Area corners = new java.awt.geom.Area(card.getBounds());
            corners.subtract(new java.awt.geom.Area(new java.awt.geom.RoundRectangle2D.Float(x, y, w, h, 24, 24)));
            a.setColor(SURFACE);
            a.fill(corners);
            a.setColor(OUTLINE);
            a.drawRoundRect(x, y, w - 1, h - 1, 23, 23);
        }
        a.dispose();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pnlToolbar = new javax.swing.JPanel();
        txtSearch = new javax.swing.JTextField();
        cboCategory = new javax.swing.JComboBox<>();
        cboBrand = new javax.swing.JComboBox<>();
        cboStock = new javax.swing.JComboBox<>();
        pnlPrice = new javax.swing.JPanel();
        txtMinPrice = new javax.swing.JTextField();
        lblRange = new javax.swing.JLabel();
        txtMaxPrice = new javax.swing.JTextField();
        pnlActions = new javax.swing.JPanel();
        btnExport = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();
        pnlProducts = new javax.swing.JPanel();
        scrollProducts = new javax.swing.JScrollPane();
        tblProducts = new javax.swing.JTable();
        pnlFooter = new javax.swing.JPanel();
        lblTotal = new javax.swing.JLabel();
        pnlPages = new javax.swing.JPanel();
        btnPrevious = new javax.swing.JButton();
        btnPage1 = new javax.swing.JButton();
        btnPage2 = new javax.swing.JButton();
        btnPage3 = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();

        setBackground(new java.awt.Color(0xf8f9ff));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setPreferredSize(new java.awt.Dimension(1200, 810));
        setLayout(new java.awt.BorderLayout(0, 16));

        pnlToolbar.setBackground(new java.awt.Color(0xffffff));
        pnlToolbar.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 9, 9, 9));
        pnlToolbar.setPreferredSize(new java.awt.Dimension(1152, 116));
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 8));

        txtSearch.setToolTipText("Tìm SKU hoặc tên sản phẩm...");
        txtSearch.setPreferredSize(new java.awt.Dimension(256, 36));
        pnlToolbar.add(txtSearch);

        cboCategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả danh mục", "CPU", "Mainboard", "RAM", "VGA", "SSD", "Nguồn (PSU)", "Vỏ case", "Màn hình" }));
        cboCategory.setPreferredSize(new java.awt.Dimension(111, 36));
        pnlToolbar.add(cboCategory);

        cboBrand.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả thương hiệu", "Intel", "ASUS", "Corsair", "Samsung", "LG", "NZXT" }));
        cboBrand.setPreferredSize(new java.awt.Dimension(125, 36));
        pnlToolbar.add(cboBrand);

        cboStock.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả tồn kho", "Còn hàng", "Sắp hết", "Hết hàng" }));
        cboStock.setPreferredSize(new java.awt.Dimension(98, 36));
        pnlToolbar.add(cboStock);

        pnlPrice.setBackground(new java.awt.Color(0xffffff));
        pnlPrice.setPreferredSize(new java.awt.Dimension(248, 36));
        pnlPrice.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));

        txtMinPrice.setToolTipText("Giá từ (₫)");
        txtMinPrice.setPreferredSize(new java.awt.Dimension(112, 36));
        pnlPrice.add(txtMinPrice);

        lblRange.setText("-");
        pnlPrice.add(lblRange);

        txtMaxPrice.setToolTipText("Đến (₫)");
        txtMaxPrice.setPreferredSize(new java.awt.Dimension(112, 36));
        pnlPrice.add(txtMaxPrice);
        pnlToolbar.add(pnlPrice);

        pnlActions.setBackground(new java.awt.Color(0xffffff));
        pnlActions.setPreferredSize(new java.awt.Dimension(310, 38));
        pnlActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        btnExport.setText("Xuất CSV");
        btnExport.setPreferredSize(new java.awt.Dimension(117, 38));
        pnlActions.add(btnExport);

        btnAdd.setText("+ Thêm sản phẩm");
        btnAdd.setPreferredSize(new java.awt.Dimension(169, 36));
        pnlActions.add(btnAdd);
        pnlToolbar.add(pnlActions);
        add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlProducts.setBackground(new java.awt.Color(0xffffff));
        pnlProducts.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        pnlProducts.setLayout(new java.awt.BorderLayout(0, 0));


        tblProducts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                { "memory", "CPU-14600K", "CPU Intel Core i5-14600K (14 Nhân / 20 Luồng)", "CPU", "Intel", "7.150.000 ₫", "7.990.000 ₫", "3", "36 tháng", "Đang bán", "Sửa Ngừng bán" },
                { "developer_board", "MB-B760M-TUF", "Mainboard ASUS TUF GAMING B760M-PLUS WIFI D5", "Mainboard", "ASUS", "3.890.000 ₫", "4.490.000 ₫", "18", "36 tháng", "Đang bán", "Sửa Ngừng bán" },
                { "videogame_asset", "VGA-4060-AS", "Card màn hình ASUS Dual GeForce RTX 4060 OC 8GB", "VGA", "ASUS", "7.400.000 ₫", "8.290.000 ₫", "2", "36 tháng", "Đang bán", "Sửa Ngừng bán" },
                { "sd_card", "RAM-D5-32G", "RAM Corsair Vengeance 32GB (2x16GB) DDR5 6000MHz", "RAM", "Corsair", "2.650.000 ₫", "3.190.000 ₫", "1", "36 tháng", "Đang bán", "Sửa Ngừng bán" },
                { "storage", "SSD-990P-1T", "Ổ cứng SSD Samsung 990 Pro 1TB M.2 NVMe PCIe 4.0", "SSD", "Samsung", "2.350.000 ₫", "2.790.000 ₫", "4", "60 tháng", "Đang bán", "Sửa Ngừng bán" },
                { "bolt", "PSU-RM750E", "Nguồn Corsair RM750e 750W 80 Plus Gold Full Modular", "Nguồn (PSU)", "Corsair", "2.450.000 ₫", "2.890.000 ₫", "14", "84 tháng", "Đang bán", "Sửa Ngừng bán" },
                { "computer", "CASE-H5-FLOW", "Vỏ case NZXT H5 Flow Mid-Tower Đen", "Vỏ case", "NZXT", "1.890.000 ₫", "2.290.000 ₫", "9", "24 tháng", "Đang bán", "Sửa Ngừng bán" },
                { "monitor", "MON-LG27GS75", "Màn hình LG UltraGear 27GS75Q 27\" IPS QHD 180Hz", "Màn hình", "LG", "5.600.000 ₫", "6.490.000 ₫", "0", "24 tháng", "Ngừng bán", "Sửa Mở bán" },
            },
            new String [] { "Ảnh", "Mã SP", "Tên sản phẩm", "Danh mục", "Thương hiệu", "Giá nhập", "Giá bán", "Tồn kho", "Bảo hành", "Trạng thái", "Thao tác" }
        ) {
            public Class<?> getColumnClass(int column) { return String.class; }
            public boolean isCellEditable(int row, int column) { return false; }
        });
        tblProducts.setRowHeight(53);
        scrollProducts.setViewportView(tblProducts);
        pnlProducts.add(scrollProducts, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(0xffffff));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 16, 8, 12));
        pnlFooter.setLayout(new java.awt.BorderLayout(0, 0));

        lblTotal.setText("Hiển thị 1–8 trên tổng số 1.284 sản phẩm");
        pnlFooter.add(lblTotal, java.awt.BorderLayout.WEST);

        pnlPages.setBackground(new java.awt.Color(0xffffff));
        pnlPages.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));

        btnPrevious.setText("Trước");
        btnPrevious.setPreferredSize(new java.awt.Dimension(54, 26));
        pnlPages.add(btnPrevious);

        btnPage1.setText("1");
        btnPage1.setPreferredSize(new java.awt.Dimension(23, 24));
        pnlPages.add(btnPage1);

        btnPage2.setText("2");
        btnPage2.setPreferredSize(new java.awt.Dimension(26, 26));
        pnlPages.add(btnPage2);

        btnPage3.setText("3");
        btnPage3.setPreferredSize(new java.awt.Dimension(26, 26));
        pnlPages.add(btnPage3);

        btnNext.setText("Sau");
        btnNext.setPreferredSize(new java.awt.Dimension(40, 26));
        pnlPages.add(btnNext);
        pnlFooter.add(pnlPages, java.awt.BorderLayout.EAST);
        pnlProducts.add(pnlFooter, java.awt.BorderLayout.SOUTH);
        add(pnlProducts, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    public void openProductForm() {
        new ProductFormDialog(SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }

    public void openProductDetail() {
        new ProductDetailDialog(SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPage1;
    private javax.swing.JButton btnPage2;
    private javax.swing.JButton btnPage3;
    private javax.swing.JButton btnPrevious;
    private javax.swing.JComboBox<String> cboBrand;
    private javax.swing.JComboBox<String> cboCategory;
    private javax.swing.JComboBox<String> cboStock;
    private javax.swing.JLabel lblRange;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlPages;
    private javax.swing.JPanel pnlPrice;
    private javax.swing.JPanel pnlProducts;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JScrollPane scrollProducts;
    private javax.swing.JTable tblProducts;
    private javax.swing.JTextField txtMaxPrice;
    private javax.swing.JTextField txtMinPrice;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
