package com.pcstore.ui.product.dialog;

import java.awt.Window;
import javax.swing.JDialog;

import static com.pcstore.ui.m2.Stitch.*;

/** Display-only Stitch sample. Edit the component hierarchy in NetBeans Design. */
public class ProductDetailDialog extends JDialog {
    public ProductDetailDialog() {
        this((Window) null);
    }

    public ProductDetailDialog(Window owner) {
        super(owner, "Chi tiết sản phẩm", ModalityType.APPLICATION_MODAL);
        initComponents();
        styleDialog();
        dialog(this, owner, 768, 359);
    }

    private void styleDialog() {
        lblTitle.setFont(TITLE.deriveFont(15f));
        ProductDialogStyle.frame(this, pnlDialog, btnDismiss, scrollBody, pnlFooter);
        lblPreview.setFont(MONO);
        ProductDialogStyle.preview(pnlPreview, lblPreview, true);
        lblSku.setFont(MONO);
        lblProductName.setFont(TITLE.deriveFont(15f));
        lblStatus.setFont(LABEL.deriveFont(11f));
        ProductDialogStyle.badge(lblStatus);
        lblCategoryCaption.setFont(LABEL.deriveFont(11f));
        lblCategory.setFont(BODY);
        lblBrandCaption.setFont(LABEL.deriveFont(11f));
        lblBrand.setFont(BODY);
        lblUnitCaption.setFont(LABEL.deriveFont(11f));
        lblUnit.setFont(BODY);
        lblWarrantyCaption.setFont(LABEL.deriveFont(11f));
        lblWarranty.setFont(MONO);
        lblCostCaption.setFont(LABEL.deriveFont(11f));
        lblCost.setFont(MONO);
        lblPriceCaption.setFont(LABEL.deriveFont(11f));
        lblPrice.setFont(MONO.deriveFont(java.awt.Font.BOLD));
        lblStockCaption.setFont(LABEL.deriveFont(11f));
        lblStock.setFont(MONO.deriveFont(java.awt.Font.BOLD));
        lblThresholdCaption.setFont(LABEL.deriveFont(11f));
        lblThreshold.setFont(MONO);
        ProductDialogStyle.card(pnlAttributes, false);
        lblDescription.setFont(LABEL);
        txtDescription.setFont(BODY);
        ProductDialogStyle.card(pnlDescription, false);
        ProductDialogStyle.note(txtDescription);
        lblSpecs.setFont(LABEL);
        txtSpecs.setFont(MONO);
        ProductDialogStyle.card(pnlSpecs, false);
        ProductDialogStyle.note(txtSpecs);
        button(btnClose, false);
        btnClose.setForeground(PRIMARY);
        button(btnAdjustStock, false);
        button(btnEdit, true);
        btnAdjustStock.setForeground(INK);
        btnClose.addActionListener(e -> dispose());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pnlDialog = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnDismiss = new javax.swing.JButton();
        scrollBody = new javax.swing.JScrollPane();
        pnlBody = new javax.swing.JPanel();
        pnlSummary = new javax.swing.JPanel();
        pnlPreview = new javax.swing.JPanel();
        lblPreview = new javax.swing.JLabel();
        pnlIdentity = new javax.swing.JPanel();
        pnlName = new javax.swing.JPanel();
        pnlHeading = new javax.swing.JPanel();
        lblSku = new javax.swing.JLabel();
        lblProductName = new javax.swing.JLabel();
        pnlStatus = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        pnlAttributes = new javax.swing.JPanel();
        pnlCategory = new javax.swing.JPanel();
        lblCategoryCaption = new javax.swing.JLabel();
        lblCategory = new javax.swing.JLabel();
        pnlBrand = new javax.swing.JPanel();
        lblBrandCaption = new javax.swing.JLabel();
        lblBrand = new javax.swing.JLabel();
        pnlUnit = new javax.swing.JPanel();
        lblUnitCaption = new javax.swing.JLabel();
        lblUnit = new javax.swing.JLabel();
        pnlWarranty = new javax.swing.JPanel();
        lblWarrantyCaption = new javax.swing.JLabel();
        lblWarranty = new javax.swing.JLabel();
        pnlCost = new javax.swing.JPanel();
        lblCostCaption = new javax.swing.JLabel();
        lblCost = new javax.swing.JLabel();
        pnlPrice = new javax.swing.JPanel();
        lblPriceCaption = new javax.swing.JLabel();
        lblPrice = new javax.swing.JLabel();
        pnlStock = new javax.swing.JPanel();
        lblStockCaption = new javax.swing.JLabel();
        lblStock = new javax.swing.JLabel();
        pnlThreshold = new javax.swing.JPanel();
        lblThresholdCaption = new javax.swing.JLabel();
        lblThreshold = new javax.swing.JLabel();
        pnlContent = new javax.swing.JPanel();
        pnlDescription = new javax.swing.JPanel();
        lblDescription = new javax.swing.JLabel();
        txtDescription = new javax.swing.JTextArea();
        pnlSpecs = new javax.swing.JPanel();
        lblSpecs = new javax.swing.JLabel();
        txtSpecs = new javax.swing.JTextArea();
        pnlFooter = new javax.swing.JPanel();
        btnClose = new javax.swing.JButton();
        btnAdjustStock = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        setUndecorated(true);
        setResizable(false);
        getContentPane().setLayout(new java.awt.BorderLayout());

        pnlDialog.setBackground(new java.awt.Color(0xffffff));
        pnlDialog.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        pnlDialog.setPreferredSize(new java.awt.Dimension(768, 359));
        pnlDialog.setLayout(new java.awt.BorderLayout(0, 0));

        pnlHeader.setBackground(new java.awt.Color(0x00236f));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        pnlHeader.setPreferredSize(new java.awt.Dimension(766, 40));
        pnlHeader.setLayout(new java.awt.BorderLayout(0, 0));

        lblTitle.setForeground(new java.awt.Color(0xffffff));
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        lblTitle.setText("Chi tiết sản phẩm (ProductDetailDialog)");
        pnlHeader.add(lblTitle, java.awt.BorderLayout.CENTER);

        btnDismiss.setBackground(new java.awt.Color(0x00236f));
        btnDismiss.setForeground(new java.awt.Color(0xffffff));
        btnDismiss.setToolTipText("Đóng");
        btnDismiss.setText("×");
        btnDismiss.setPreferredSize(new java.awt.Dimension(15, 24));
        pnlHeader.add(btnDismiss, java.awt.BorderLayout.EAST);
        pnlDialog.add(pnlHeader, java.awt.BorderLayout.NORTH);

        scrollBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollBody.setPreferredSize(new java.awt.Dimension(766, 262));

        pnlBody.setBackground(new java.awt.Color(0xffffff));
        pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pnlBody.setPreferredSize(new java.awt.Dimension(766, 262));
        pnlBody.setLayout(new java.awt.BorderLayout(0, 16));

        pnlSummary.setBackground(new java.awt.Color(0xffffff));
        pnlSummary.setPreferredSize(new java.awt.Dimension(734, 144));
        pnlSummary.setLayout(new java.awt.BorderLayout(16, 0));

        pnlPreview.setBackground(new java.awt.Color(0xeff4ff));
        pnlPreview.setPreferredSize(new java.awt.Dimension(144, 144));
        pnlPreview.setLayout(new java.awt.BorderLayout(0, 0));

        lblPreview.setForeground(new java.awt.Color(0x444651));
        lblPreview.setFont(new java.awt.Font("Consolas", 0, 12));
        lblPreview.setText("VGA-RTX4070S");
        lblPreview.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlPreview.add(lblPreview, java.awt.BorderLayout.CENTER);
        pnlSummary.add(pnlPreview, java.awt.BorderLayout.WEST);

        pnlIdentity.setBackground(new java.awt.Color(0xffffff));
        pnlIdentity.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        pnlIdentity.setLayout(new java.awt.BorderLayout(0, 8));

        pnlName.setBackground(new java.awt.Color(0xffffff));
        pnlName.setPreferredSize(new java.awt.Dimension(574, 46));
        pnlName.setLayout(new java.awt.BorderLayout(0, 0));

        pnlHeading.setBackground(new java.awt.Color(0xffffff));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 0));

        lblSku.setForeground(new java.awt.Color(0x444651));
        lblSku.setFont(new java.awt.Font("Consolas", 0, 12));
        lblSku.setText("SKU: VGA-ASUS-4070S");
        lblSku.setPreferredSize(new java.awt.Dimension(345, 24));
        pnlHeading.add(lblSku, java.awt.BorderLayout.NORTH);

        lblProductName.setForeground(new java.awt.Color(0x0b1c30));
        lblProductName.setFont(new java.awt.Font("Segoe UI", 1, 15));
        lblProductName.setText("Card màn hình ASUS Dual GeForce RTX 4070 SUPER OC 12GB");
        pnlHeading.add(lblProductName, java.awt.BorderLayout.CENTER);
        pnlName.add(pnlHeading, java.awt.BorderLayout.CENTER);

        pnlStatus.setBackground(new java.awt.Color(0xffffff));
        pnlStatus.setPreferredSize(new java.awt.Dimension(72, 46));
        pnlStatus.setLayout(new java.awt.BorderLayout(0, 0));

        lblStatus.setForeground(new java.awt.Color(0x14532d));
        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblStatus.setText("Đang bán");
        lblStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatus.setPreferredSize(new java.awt.Dimension(72, 18));
        pnlStatus.add(lblStatus, java.awt.BorderLayout.NORTH);
        pnlName.add(pnlStatus, java.awt.BorderLayout.EAST);
        pnlIdentity.add(pnlName, java.awt.BorderLayout.NORTH);

        pnlAttributes.setBackground(new java.awt.Color(0xeff4ff));
        pnlAttributes.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 9, 9, 9));
        pnlAttributes.setLayout(new java.awt.GridLayout(2, 4, 8, 8));

        pnlCategory.setBackground(new java.awt.Color(0xeff4ff));
        pnlCategory.setLayout(new java.awt.BorderLayout(0, 0));

        lblCategoryCaption.setForeground(new java.awt.Color(0x444651));
        lblCategoryCaption.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblCategoryCaption.setText("Danh mục");
        lblCategoryCaption.setPreferredSize(new java.awt.Dimension(120, 14));
        pnlCategory.add(lblCategoryCaption, java.awt.BorderLayout.NORTH);

        lblCategory.setForeground(new java.awt.Color(0x0b1c30));
        lblCategory.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCategory.setText("VGA - Card màn hình");
        pnlCategory.add(lblCategory, java.awt.BorderLayout.CENTER);
        pnlAttributes.add(pnlCategory);

        pnlBrand.setBackground(new java.awt.Color(0xeff4ff));
        pnlBrand.setLayout(new java.awt.BorderLayout(0, 0));

        lblBrandCaption.setForeground(new java.awt.Color(0x444651));
        lblBrandCaption.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblBrandCaption.setText("Thương hiệu");
        lblBrandCaption.setPreferredSize(new java.awt.Dimension(120, 14));
        pnlBrand.add(lblBrandCaption, java.awt.BorderLayout.NORTH);

        lblBrand.setForeground(new java.awt.Color(0x0b1c30));
        lblBrand.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblBrand.setText("ASUS");
        pnlBrand.add(lblBrand, java.awt.BorderLayout.CENTER);
        pnlAttributes.add(pnlBrand);

        pnlUnit.setBackground(new java.awt.Color(0xeff4ff));
        pnlUnit.setLayout(new java.awt.BorderLayout(0, 0));

        lblUnitCaption.setForeground(new java.awt.Color(0x444651));
        lblUnitCaption.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblUnitCaption.setText("Đơn vị tính");
        lblUnitCaption.setPreferredSize(new java.awt.Dimension(120, 14));
        pnlUnit.add(lblUnitCaption, java.awt.BorderLayout.NORTH);

        lblUnit.setForeground(new java.awt.Color(0x0b1c30));
        lblUnit.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblUnit.setText("Cái");
        pnlUnit.add(lblUnit, java.awt.BorderLayout.CENTER);
        pnlAttributes.add(pnlUnit);

        pnlWarranty.setBackground(new java.awt.Color(0xeff4ff));
        pnlWarranty.setLayout(new java.awt.BorderLayout(0, 0));

        lblWarrantyCaption.setForeground(new java.awt.Color(0x444651));
        lblWarrantyCaption.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblWarrantyCaption.setText("Bảo hành");
        lblWarrantyCaption.setPreferredSize(new java.awt.Dimension(120, 14));
        pnlWarranty.add(lblWarrantyCaption, java.awt.BorderLayout.NORTH);

        lblWarranty.setForeground(new java.awt.Color(0x0b1c30));
        lblWarranty.setFont(new java.awt.Font("Consolas", 0, 12));
        lblWarranty.setText("36 tháng");
        pnlWarranty.add(lblWarranty, java.awt.BorderLayout.CENTER);
        pnlAttributes.add(pnlWarranty);

        pnlCost.setBackground(new java.awt.Color(0xeff4ff));
        pnlCost.setLayout(new java.awt.BorderLayout(0, 0));

        lblCostCaption.setForeground(new java.awt.Color(0x444651));
        lblCostCaption.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblCostCaption.setText("Giá nhập");
        lblCostCaption.setPreferredSize(new java.awt.Dimension(120, 14));
        pnlCost.add(lblCostCaption, java.awt.BorderLayout.NORTH);

        lblCost.setForeground(new java.awt.Color(0x0b1c30));
        lblCost.setFont(new java.awt.Font("Consolas", 0, 12));
        lblCost.setText("15.800.000 ₫");
        pnlCost.add(lblCost, java.awt.BorderLayout.CENTER);
        pnlAttributes.add(pnlCost);

        pnlPrice.setBackground(new java.awt.Color(0xeff4ff));
        pnlPrice.setLayout(new java.awt.BorderLayout(0, 0));

        lblPriceCaption.setForeground(new java.awt.Color(0x444651));
        lblPriceCaption.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblPriceCaption.setText("Giá bán");
        lblPriceCaption.setPreferredSize(new java.awt.Dimension(120, 14));
        pnlPrice.add(lblPriceCaption, java.awt.BorderLayout.NORTH);

        lblPrice.setForeground(new java.awt.Color(0x00236f));
        lblPrice.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblPrice.setText("17.990.000 ₫");
        pnlPrice.add(lblPrice, java.awt.BorderLayout.CENTER);
        pnlAttributes.add(pnlPrice);

        pnlStock.setBackground(new java.awt.Color(0xeff4ff));
        pnlStock.setLayout(new java.awt.BorderLayout(0, 0));

        lblStockCaption.setForeground(new java.awt.Color(0x444651));
        lblStockCaption.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblStockCaption.setText("Tồn kho hiện tại");
        lblStockCaption.setPreferredSize(new java.awt.Dimension(120, 14));
        pnlStock.add(lblStockCaption, java.awt.BorderLayout.NORTH);

        lblStock.setForeground(new java.awt.Color(0x78350f));
        lblStock.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblStock.setText("4 cái");
        pnlStock.add(lblStock, java.awt.BorderLayout.CENTER);
        pnlAttributes.add(pnlStock);

        pnlThreshold.setBackground(new java.awt.Color(0xeff4ff));
        pnlThreshold.setLayout(new java.awt.BorderLayout(0, 0));

        lblThresholdCaption.setForeground(new java.awt.Color(0x444651));
        lblThresholdCaption.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblThresholdCaption.setText("Ngưỡng cảnh báo");
        lblThresholdCaption.setPreferredSize(new java.awt.Dimension(120, 14));
        pnlThreshold.add(lblThresholdCaption, java.awt.BorderLayout.NORTH);

        lblThreshold.setForeground(new java.awt.Color(0x0b1c30));
        lblThreshold.setFont(new java.awt.Font("Consolas", 0, 12));
        lblThreshold.setText("5 cái");
        pnlThreshold.add(lblThreshold, java.awt.BorderLayout.CENTER);
        pnlAttributes.add(pnlThreshold);
        pnlIdentity.add(pnlAttributes, java.awt.BorderLayout.CENTER);
        pnlSummary.add(pnlIdentity, java.awt.BorderLayout.CENTER);
        pnlBody.add(pnlSummary, java.awt.BorderLayout.NORTH);

        pnlContent.setBackground(new java.awt.Color(0xffffff));
        pnlContent.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        pnlDescription.setBackground(new java.awt.Color(0xf8f9ff));
        pnlDescription.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 9, 9, 9));
        pnlDescription.setLayout(new java.awt.BorderLayout(0, 4));

        lblDescription.setForeground(new java.awt.Color(0x0b1c30));
        lblDescription.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblDescription.setText("Mô tả sản phẩm");
        lblDescription.setPreferredSize(new java.awt.Dimension(120, 16));
        pnlDescription.add(lblDescription, java.awt.BorderLayout.NORTH);

        txtDescription.setBackground(new java.awt.Color(0xf8f9ff));
        txtDescription.setForeground(new java.awt.Color(0x444651));
        txtDescription.setFont(new java.awt.Font("Segoe UI", 0, 12));
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setEditable(false);
        txtDescription.setText("Thiết kế 2 quạt Axial-tech nhỏ gọn, phù hợp nhiều vỏ case ATX và mATX. Hỗ trợ DLSS 3.5 và Ray Tracing thế hệ 3.");
        pnlDescription.add(txtDescription, java.awt.BorderLayout.CENTER);
        pnlContent.add(pnlDescription);

        pnlSpecs.setBackground(new java.awt.Color(0xf8f9ff));
        pnlSpecs.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 9, 9, 9));
        pnlSpecs.setLayout(new java.awt.BorderLayout(0, 4));

        lblSpecs.setForeground(new java.awt.Color(0x0b1c30));
        lblSpecs.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblSpecs.setText("Thông số kỹ thuật");
        lblSpecs.setPreferredSize(new java.awt.Dimension(120, 16));
        pnlSpecs.add(lblSpecs, java.awt.BorderLayout.NORTH);

        txtSpecs.setBackground(new java.awt.Color(0xf8f9ff));
        txtSpecs.setForeground(new java.awt.Color(0x444651));
        txtSpecs.setFont(new java.awt.Font("Consolas", 0, 12));
        txtSpecs.setLineWrap(true);
        txtSpecs.setWrapStyleWord(true);
        txtSpecs.setEditable(false);
        txtSpecs.setText("VRAM: 12GB GDDR6X | Bus: 192-bit | Nguồn đề xuất: 650W | Cổng: 1x HDMI 2.1a, 3x DP 1.4a");
        pnlSpecs.add(txtSpecs, java.awt.BorderLayout.CENTER);
        pnlContent.add(pnlSpecs);
        pnlBody.add(pnlContent, java.awt.BorderLayout.CENTER);
        scrollBody.setViewportView(pnlBody);
        pnlDialog.add(scrollBody, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(0xffffff));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 8, 16, 8));
        pnlFooter.setPreferredSize(new java.awt.Dimension(766, 55));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnClose.setBackground(new java.awt.Color(0xffffff));
        btnClose.setForeground(new java.awt.Color(0x00236f));
        btnClose.setText("Đóng");
        btnClose.setPreferredSize(new java.awt.Dimension(71, 30));
        pnlFooter.add(btnClose);

        btnAdjustStock.setBackground(new java.awt.Color(0xffffff));
        btnAdjustStock.setForeground(new java.awt.Color(0x00236f));
        btnAdjustStock.setText("Điều chỉnh tồn kho");
        btnAdjustStock.setPreferredSize(new java.awt.Dimension(159, 30));
        pnlFooter.add(btnAdjustStock);

        btnEdit.setBackground(new java.awt.Color(0x00236f));
        btnEdit.setForeground(new java.awt.Color(0xffffff));
        btnEdit.setText("Chỉnh sửa");
        btnEdit.setPreferredSize(new java.awt.Dimension(101, 30));
        pnlFooter.add(btnEdit);
        pnlDialog.add(pnlFooter, java.awt.BorderLayout.SOUTH);
        getContentPane().add(pnlDialog, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdjustStock;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnDismiss;
    private javax.swing.JButton btnEdit;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblBrandCaption;
    private javax.swing.JLabel lblCategory;
    private javax.swing.JLabel lblCategoryCaption;
    private javax.swing.JLabel lblCost;
    private javax.swing.JLabel lblCostCaption;
    private javax.swing.JLabel lblDescription;
    private javax.swing.JLabel lblPreview;
    private javax.swing.JLabel lblPrice;
    private javax.swing.JLabel lblPriceCaption;
    private javax.swing.JLabel lblProductName;
    private javax.swing.JLabel lblSku;
    private javax.swing.JLabel lblSpecs;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStock;
    private javax.swing.JLabel lblStockCaption;
    private javax.swing.JLabel lblThreshold;
    private javax.swing.JLabel lblThresholdCaption;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUnit;
    private javax.swing.JLabel lblUnitCaption;
    private javax.swing.JLabel lblWarranty;
    private javax.swing.JLabel lblWarrantyCaption;
    private javax.swing.JPanel pnlAttributes;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlCategory;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlCost;
    private javax.swing.JPanel pnlDescription;
    private javax.swing.JPanel pnlDialog;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlIdentity;
    private javax.swing.JPanel pnlName;
    private javax.swing.JPanel pnlPreview;
    private javax.swing.JPanel pnlPrice;
    private javax.swing.JPanel pnlSpecs;
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JPanel pnlStock;
    private javax.swing.JPanel pnlSummary;
    private javax.swing.JPanel pnlThreshold;
    private javax.swing.JPanel pnlUnit;
    private javax.swing.JPanel pnlWarranty;
    private javax.swing.JScrollPane scrollBody;
    private javax.swing.JTextArea txtDescription;
    private javax.swing.JTextArea txtSpecs;
    // End of variables declaration//GEN-END:variables
}
