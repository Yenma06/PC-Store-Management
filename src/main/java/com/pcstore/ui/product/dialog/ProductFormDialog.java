package com.pcstore.ui.product.dialog;

import java.awt.Window;
import javax.swing.JDialog;

import static com.pcstore.ui.m2.Stitch.*;

/** Display-only Stitch sample. Edit the component hierarchy in NetBeans Design. */
public class ProductFormDialog extends JDialog {
    public ProductFormDialog() {
        this((Window) null);
    }

    public ProductFormDialog(Window owner) {
        super(owner, "Thêm / sửa sản phẩm", ModalityType.APPLICATION_MODAL);
        initComponents();
        styleDialog();
        dialog(this, owner, 896, 563);
    }

    private void styleDialog() {
        lblTitle.setFont(TITLE.deriveFont(15f));
        ProductDialogStyle.frame(this, pnlDialog, btnDismiss, scrollBody, pnlFooter);
        lblSku.setFont(LABEL);
        field(txtSku, null);
        lblSku.setLabelFor(txtSku);
        txtSku.setFont(MONO);
        lblProductName.setFont(LABEL);
        field(txtProductName, null);
        lblProductName.setLabelFor(txtProductName);
        lblCategory.setFont(LABEL);
        combo(cboCategory);
        lblCategory.setLabelFor(cboCategory);
        lblBrand.setFont(LABEL);
        combo(cboBrand);
        lblBrand.setLabelFor(cboBrand);
        lblUnit.setFont(LABEL);
        field(txtUnit, null);
        lblUnit.setLabelFor(txtUnit);
        lblCost.setFont(LABEL);
        field(txtCost, null);
        lblCost.setLabelFor(txtCost);
        txtCost.setFont(MONO);
        lblPrice.setFont(LABEL);
        field(txtPrice, null);
        lblPrice.setLabelFor(txtPrice);
        txtPrice.setFont(MONO);
        lblWarranty.setFont(LABEL);
        field(txtWarranty, null);
        lblWarranty.setLabelFor(txtWarranty);
        txtWarranty.setFont(MONO);
        lblThreshold.setFont(LABEL);
        field(txtThreshold, null);
        lblThreshold.setLabelFor(txtThreshold);
        txtThreshold.setFont(MONO);
        lblStatus.setFont(LABEL);
        combo(cboStatus);
        lblStatus.setLabelFor(cboStatus);
        txtWarning.setFont(BODY);
        txtWarranty.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 9, 0, 24));
        ProductDialogStyle.card(pnlPriceCard, false);
        ProductDialogStyle.errorField(txtThreshold);
        ProductDialogStyle.note(txtWarning);
        lblImagePath.setFont(LABEL);
        field(txtImagePath, null);
        lblImagePath.setLabelFor(txtImagePath);
        txtImagePath.setFont(MONO);
        button(btnChoose, false);
        btnChoose.setForeground(PRIMARY);
        btnChoose.setFont(LABEL);
        lblPreview.setFont(BODY);
        ProductDialogStyle.preview(pnlPreview, lblPreview, false);
        lblDescription.setFont(LABEL);
        txtDescription.setFont(BODY);
        ProductDialogStyle.textArea(scrollDescription, txtDescription);
        lblDescription.setLabelFor(txtDescription);
        lblSpecs.setFont(LABEL);
        txtSpecs.setFont(MONO);
        ProductDialogStyle.textArea(scrollSpecs, txtSpecs);
        lblSpecs.setLabelFor(txtSpecs);
        button(btnCancel, false);
        btnCancel.setForeground(PRIMARY);
        button(btnSave, true);
        btnCancel.addActionListener(e -> dispose());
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
        pnlBasics = new javax.swing.JPanel();
        pnlIdentity = new javax.swing.JPanel();
        pnlSku = new javax.swing.JPanel();
        lblSku = new javax.swing.JLabel();
        txtSku = new javax.swing.JTextField();
        pnlProductName = new javax.swing.JPanel();
        lblProductName = new javax.swing.JLabel();
        txtProductName = new javax.swing.JTextField();
        pnlClassification = new javax.swing.JPanel();
        pnlCategory = new javax.swing.JPanel();
        lblCategory = new javax.swing.JLabel();
        cboCategory = new javax.swing.JComboBox<>();
        pnlBrand = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        cboBrand = new javax.swing.JComboBox<>();
        pnlUnit = new javax.swing.JPanel();
        lblUnit = new javax.swing.JLabel();
        txtUnit = new javax.swing.JTextField();
        pnlPriceCard = new javax.swing.JPanel();
        pnlPrices = new javax.swing.JPanel();
        pnlCost = new javax.swing.JPanel();
        lblCost = new javax.swing.JLabel();
        txtCost = new javax.swing.JTextField();
        pnlPrice = new javax.swing.JPanel();
        lblPrice = new javax.swing.JLabel();
        txtPrice = new javax.swing.JTextField();
        pnlWarranty = new javax.swing.JPanel();
        lblWarranty = new javax.swing.JLabel();
        txtWarranty = new javax.swing.JTextField();
        pnlThreshold = new javax.swing.JPanel();
        lblThreshold = new javax.swing.JLabel();
        txtThreshold = new javax.swing.JTextField();
        pnlStatus = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        cboStatus = new javax.swing.JComboBox<>();
        pnlWarning = new javax.swing.JPanel();
        txtWarning = new javax.swing.JTextArea();
        pnlContent = new javax.swing.JPanel();
        pnlImage = new javax.swing.JPanel();
        pnlPath = new javax.swing.JPanel();
        lblImagePath = new javax.swing.JLabel();
        txtImagePath = new javax.swing.JTextField();
        btnChoose = new javax.swing.JButton();
        pnlPreview = new javax.swing.JPanel();
        lblPreview = new javax.swing.JLabel();
        pnlDescriptions = new javax.swing.JPanel();
        pnlDescription = new javax.swing.JPanel();
        lblDescription = new javax.swing.JLabel();
        scrollDescription = new javax.swing.JScrollPane();
        txtDescription = new javax.swing.JTextArea();
        pnlSpecs = new javax.swing.JPanel();
        lblSpecs = new javax.swing.JLabel();
        scrollSpecs = new javax.swing.JScrollPane();
        txtSpecs = new javax.swing.JTextArea();
        pnlFooter = new javax.swing.JPanel();
        btnCancel = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();
        setUndecorated(true);
        setResizable(false);
        getContentPane().setLayout(new java.awt.BorderLayout());

        pnlDialog.setBackground(new java.awt.Color(0xffffff));
        pnlDialog.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        pnlDialog.setPreferredSize(new java.awt.Dimension(896, 563));
        pnlDialog.setLayout(new java.awt.BorderLayout(0, 0));

        pnlHeader.setBackground(new java.awt.Color(0x00236f));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        pnlHeader.setPreferredSize(new java.awt.Dimension(894, 40));
        pnlHeader.setLayout(new java.awt.BorderLayout(0, 0));

        lblTitle.setForeground(new java.awt.Color(0xffffff));
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        lblTitle.setText("Thêm sản phẩm (ProductFormDialog)");
        pnlHeader.add(lblTitle, java.awt.BorderLayout.CENTER);

        btnDismiss.setBackground(new java.awt.Color(0x00236f));
        btnDismiss.setForeground(new java.awt.Color(0xffffff));
        btnDismiss.setToolTipText("Đóng");
        btnDismiss.setText("×");
        btnDismiss.setPreferredSize(new java.awt.Dimension(15, 24));
        pnlHeader.add(btnDismiss, java.awt.BorderLayout.EAST);
        pnlDialog.add(pnlHeader, java.awt.BorderLayout.NORTH);

        scrollBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollBody.setPreferredSize(new java.awt.Dimension(894, 466));

        pnlBody.setBackground(new java.awt.Color(0xffffff));
        pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pnlBody.setPreferredSize(new java.awt.Dimension(894, 466));
        pnlBody.setLayout(new java.awt.BorderLayout(0, 16));

        pnlBasics.setBackground(new java.awt.Color(0xffffff));
        pnlBasics.setPreferredSize(new java.awt.Dimension(862, 120));
        pnlBasics.setLayout(new java.awt.GridLayout(2, 1, 0, 8));

        pnlIdentity.setBackground(new java.awt.Color(0xffffff));
        pnlIdentity.setLayout(new java.awt.BorderLayout(8, 0));

        pnlSku.setBackground(new java.awt.Color(0xffffff));
        pnlSku.setPreferredSize(new java.awt.Dimension(282, 56));
        pnlSku.setLayout(new java.awt.BorderLayout(0, 4));

        lblSku.setForeground(new java.awt.Color(0x0b1c30));
        lblSku.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblSku.setText("Mã sản phẩm (SKU) *");
        lblSku.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlSku.add(lblSku, java.awt.BorderLayout.NORTH);

        txtSku.setText("CPU-I7-14700K");
        pnlSku.add(txtSku, java.awt.BorderLayout.CENTER);
        pnlIdentity.add(pnlSku, java.awt.BorderLayout.WEST);

        pnlProductName.setBackground(new java.awt.Color(0xffffff));
        pnlProductName.setLayout(new java.awt.BorderLayout(0, 4));

        lblProductName.setForeground(new java.awt.Color(0x0b1c30));
        lblProductName.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblProductName.setText("Tên sản phẩm *");
        lblProductName.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlProductName.add(lblProductName, java.awt.BorderLayout.NORTH);

        txtProductName.setText("CPU Intel Core i7-14700K (3.4GHz Up to 5.6GHz, 20 nhân 28 luồng)");
        pnlProductName.add(txtProductName, java.awt.BorderLayout.CENTER);
        pnlIdentity.add(pnlProductName, java.awt.BorderLayout.CENTER);
        pnlBasics.add(pnlIdentity);

        pnlClassification.setBackground(new java.awt.Color(0xffffff));
        pnlClassification.setLayout(new java.awt.GridLayout(1, 3, 8, 0));

        pnlCategory.setBackground(new java.awt.Color(0xffffff));
        pnlCategory.setLayout(new java.awt.BorderLayout(0, 4));

        lblCategory.setForeground(new java.awt.Color(0x0b1c30));
        lblCategory.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblCategory.setText("Danh mục *");
        lblCategory.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlCategory.add(lblCategory, java.awt.BorderLayout.NORTH);

        cboCategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "CPU - Bộ vi xử lý", "Mainboard - Bo mạch chủ", "RAM - Bộ nhớ trong", "VGA - Card màn hình", "SSD - Ổ cứng" }));
        pnlCategory.add(cboCategory, java.awt.BorderLayout.CENTER);
        pnlClassification.add(pnlCategory);

        pnlBrand.setBackground(new java.awt.Color(0xffffff));
        pnlBrand.setLayout(new java.awt.BorderLayout(0, 4));

        lblBrand.setForeground(new java.awt.Color(0x0b1c30));
        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblBrand.setText("Thương hiệu *");
        lblBrand.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlBrand.add(lblBrand, java.awt.BorderLayout.NORTH);

        cboBrand.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Intel", "AMD", "ASUS", "MSI", "Gigabyte" }));
        pnlBrand.add(cboBrand, java.awt.BorderLayout.CENTER);
        pnlClassification.add(pnlBrand);

        pnlUnit.setBackground(new java.awt.Color(0xffffff));
        pnlUnit.setLayout(new java.awt.BorderLayout(0, 4));

        lblUnit.setForeground(new java.awt.Color(0x0b1c30));
        lblUnit.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblUnit.setText("Đơn vị tính");
        lblUnit.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlUnit.add(lblUnit, java.awt.BorderLayout.NORTH);

        txtUnit.setText("Cái");
        pnlUnit.add(txtUnit, java.awt.BorderLayout.CENTER);
        pnlClassification.add(pnlUnit);
        pnlBasics.add(pnlClassification);
        pnlBody.add(pnlBasics, java.awt.BorderLayout.NORTH);

        pnlPriceCard.setBackground(new java.awt.Color(0xeff4ff));
        pnlPriceCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 9, 9, 9));
        pnlPriceCard.setLayout(new java.awt.BorderLayout(0, 4));

        pnlPrices.setBackground(new java.awt.Color(0xeff4ff));
        pnlPrices.setPreferredSize(new java.awt.Dimension(844, 56));
        pnlPrices.setLayout(new java.awt.GridLayout(1, 5, 8, 0));

        pnlCost.setBackground(new java.awt.Color(0xeff4ff));
        pnlCost.setLayout(new java.awt.BorderLayout(0, 4));

        lblCost.setForeground(new java.awt.Color(0x0b1c30));
        lblCost.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblCost.setText("Giá nhập (VND) *");
        lblCost.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlCost.add(lblCost, java.awt.BorderLayout.NORTH);

        txtCost.setText("9.200.000");
        txtCost.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        pnlCost.add(txtCost, java.awt.BorderLayout.CENTER);
        pnlPrices.add(pnlCost);

        pnlPrice.setBackground(new java.awt.Color(0xeff4ff));
        pnlPrice.setLayout(new java.awt.BorderLayout(0, 4));

        lblPrice.setForeground(new java.awt.Color(0x0b1c30));
        lblPrice.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblPrice.setText("Giá bán (VND) *");
        lblPrice.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlPrice.add(lblPrice, java.awt.BorderLayout.NORTH);

        txtPrice.setText("10.490.000");
        txtPrice.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        pnlPrice.add(txtPrice, java.awt.BorderLayout.CENTER);
        pnlPrices.add(pnlPrice);

        pnlWarranty.setBackground(new java.awt.Color(0xeff4ff));
        pnlWarranty.setLayout(new java.awt.BorderLayout(0, 4));

        lblWarranty.setForeground(new java.awt.Color(0x0b1c30));
        lblWarranty.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblWarranty.setText("Bảo hành (tháng)");
        lblWarranty.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlWarranty.add(lblWarranty, java.awt.BorderLayout.NORTH);

        txtWarranty.setText("36");
        txtWarranty.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        pnlWarranty.add(txtWarranty, java.awt.BorderLayout.CENTER);
        pnlPrices.add(pnlWarranty);

        pnlThreshold.setBackground(new java.awt.Color(0xeff4ff));
        pnlThreshold.setLayout(new java.awt.BorderLayout(0, 4));

        lblThreshold.setForeground(new java.awt.Color(0x0b1c30));
        lblThreshold.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblThreshold.setText("Cảnh báo tồn *");
        lblThreshold.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlThreshold.add(lblThreshold, java.awt.BorderLayout.NORTH);

        txtThreshold.setText("-2");
        txtThreshold.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        pnlThreshold.add(txtThreshold, java.awt.BorderLayout.CENTER);
        pnlPrices.add(pnlThreshold);

        pnlStatus.setBackground(new java.awt.Color(0xeff4ff));
        pnlStatus.setLayout(new java.awt.BorderLayout(0, 4));

        lblStatus.setForeground(new java.awt.Color(0x0b1c30));
        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblStatus.setText("Trạng thái");
        lblStatus.setPreferredSize(new java.awt.Dimension(110, 16));
        pnlStatus.add(lblStatus, java.awt.BorderLayout.NORTH);

        cboStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang bán", "Ngừng kinh doanh" }));
        pnlStatus.add(cboStatus, java.awt.BorderLayout.CENTER);
        pnlPrices.add(pnlStatus);
        pnlPriceCard.add(pnlPrices, java.awt.BorderLayout.NORTH);

        pnlWarning.setBackground(new java.awt.Color(0xeff4ff));
        pnlWarning.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 511, 0, 170));
        pnlWarning.setLayout(new java.awt.BorderLayout(0, 0));

        txtWarning.setBackground(new java.awt.Color(0xeff4ff));
        txtWarning.setForeground(new java.awt.Color(0xba1a1a));
        txtWarning.setFont(new java.awt.Font("Segoe UI", 0, 12));
        txtWarning.setLineWrap(true);
        txtWarning.setWrapStyleWord(true);
        txtWarning.setEditable(false);
        txtWarning.setText("Ngưỡng cảnh báo không được âm.");
        pnlWarning.add(txtWarning, java.awt.BorderLayout.CENTER);
        pnlPriceCard.add(pnlWarning, java.awt.BorderLayout.CENTER);
        pnlBody.add(pnlPriceCard, java.awt.BorderLayout.CENTER);

        pnlContent.setBackground(new java.awt.Color(0xffffff));
        pnlContent.setPreferredSize(new java.awt.Dimension(862, 172));
        pnlContent.setLayout(new java.awt.BorderLayout(8, 0));

        pnlImage.setBackground(new java.awt.Color(0xffffff));
        pnlImage.setPreferredSize(new java.awt.Dimension(282, 172));
        pnlImage.setLayout(new java.awt.BorderLayout(0, 4));

        pnlPath.setBackground(new java.awt.Color(0xffffff));
        pnlPath.setPreferredSize(new java.awt.Dimension(282, 56));
        pnlPath.setLayout(new java.awt.BorderLayout(4, 4));

        lblImagePath.setForeground(new java.awt.Color(0x0b1c30));
        lblImagePath.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblImagePath.setText("Đường dẫn ảnh");
        lblImagePath.setPreferredSize(new java.awt.Dimension(90, 16));
        pnlPath.add(lblImagePath, java.awt.BorderLayout.NORTH);

        txtImagePath.setText("images/products/i7-14700k.png");
        pnlPath.add(txtImagePath, java.awt.BorderLayout.CENTER);

        btnChoose.setBackground(new java.awt.Color(0xffffff));
        btnChoose.setForeground(new java.awt.Color(0x00236f));
        btnChoose.setText("Chọn ảnh");
        btnChoose.setPreferredSize(new java.awt.Dimension(74, 36));
        pnlPath.add(btnChoose, java.awt.BorderLayout.EAST);
        pnlImage.add(pnlPath, java.awt.BorderLayout.NORTH);

        pnlPreview.setBackground(new java.awt.Color(0xeff4ff));
        pnlPreview.setPreferredSize(new java.awt.Dimension(282, 112));
        pnlPreview.setLayout(new java.awt.BorderLayout(0, 0));

        lblPreview.setForeground(new java.awt.Color(0x444651));
        lblPreview.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPreview.setText("Xem trước ảnh sản phẩm");
        lblPreview.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlPreview.add(lblPreview, java.awt.BorderLayout.CENTER);
        pnlImage.add(pnlPreview, java.awt.BorderLayout.CENTER);
        pnlContent.add(pnlImage, java.awt.BorderLayout.WEST);

        pnlDescriptions.setBackground(new java.awt.Color(0xffffff));
        pnlDescriptions.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 24, 0));
        pnlDescriptions.setLayout(new java.awt.GridLayout(2, 1, 0, 8));

        pnlDescription.setBackground(new java.awt.Color(0xffffff));
        pnlDescription.setLayout(new java.awt.BorderLayout(0, 4));

        lblDescription.setForeground(new java.awt.Color(0x0b1c30));
        lblDescription.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblDescription.setText("Mô tả sản phẩm");
        lblDescription.setPreferredSize(new java.awt.Dimension(140, 16));
        pnlDescription.add(lblDescription, java.awt.BorderLayout.NORTH);

        scrollDescription.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 9, 9, 9));

        txtDescription.setBackground(new java.awt.Color(0xf8f9ff));
        txtDescription.setForeground(new java.awt.Color(0x0b1c30));
        txtDescription.setFont(new java.awt.Font("Segoe UI", 0, 12));
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setText("Vi xử lý Intel thế hệ 14 Raptor Lake Refresh, hỗ trợ RAM DDR4 và DDR5, phù hợp PC gaming cao cấp và đồ họa.");
        scrollDescription.setViewportView(txtDescription);
        pnlDescription.add(scrollDescription, java.awt.BorderLayout.CENTER);
        pnlDescriptions.add(pnlDescription);

        pnlSpecs.setBackground(new java.awt.Color(0xffffff));
        pnlSpecs.setLayout(new java.awt.BorderLayout(0, 4));

        lblSpecs.setForeground(new java.awt.Color(0x0b1c30));
        lblSpecs.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblSpecs.setText("Thông số kỹ thuật");
        lblSpecs.setPreferredSize(new java.awt.Dimension(140, 16));
        pnlSpecs.add(lblSpecs, java.awt.BorderLayout.NORTH);

        scrollSpecs.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 9, 9, 9));

        txtSpecs.setBackground(new java.awt.Color(0xf8f9ff));
        txtSpecs.setForeground(new java.awt.Color(0x0b1c30));
        txtSpecs.setFont(new java.awt.Font("Consolas", 0, 12));
        txtSpecs.setLineWrap(true);
        txtSpecs.setWrapStyleWord(true);
        txtSpecs.setText("Socket: LGA1700 | Nhân/Luồng: 20/28 | Xung nhịp: 3.4 - 5.6 GHz | Cache: 33MB | TDP: 125W");
        scrollSpecs.setViewportView(txtSpecs);
        pnlSpecs.add(scrollSpecs, java.awt.BorderLayout.CENTER);
        pnlDescriptions.add(pnlSpecs);
        pnlContent.add(pnlDescriptions, java.awt.BorderLayout.CENTER);
        pnlBody.add(pnlContent, java.awt.BorderLayout.SOUTH);
        scrollBody.setViewportView(pnlBody);
        pnlDialog.add(scrollBody, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(0xffffff));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 8, 16, 8));
        pnlFooter.setPreferredSize(new java.awt.Dimension(894, 55));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnCancel.setBackground(new java.awt.Color(0xffffff));
        btnCancel.setForeground(new java.awt.Color(0x00236f));
        btnCancel.setText("Hủy");
        btnCancel.setPreferredSize(new java.awt.Dimension(61, 30));
        pnlFooter.add(btnCancel);

        btnSave.setBackground(new java.awt.Color(0x00236f));
        btnSave.setForeground(new java.awt.Color(0xffffff));
        btnSave.setText("Lưu sản phẩm");
        btnSave.setPreferredSize(new java.awt.Dimension(127, 30));
        pnlFooter.add(btnSave);
        pnlDialog.add(pnlFooter, java.awt.BorderLayout.SOUTH);
        getContentPane().add(pnlDialog, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnChoose;
    private javax.swing.JButton btnDismiss;
    private javax.swing.JButton btnSave;
    private javax.swing.JComboBox<String> cboBrand;
    private javax.swing.JComboBox<String> cboCategory;
    private javax.swing.JComboBox<String> cboStatus;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblCategory;
    private javax.swing.JLabel lblCost;
    private javax.swing.JLabel lblDescription;
    private javax.swing.JLabel lblImagePath;
    private javax.swing.JLabel lblPreview;
    private javax.swing.JLabel lblPrice;
    private javax.swing.JLabel lblProductName;
    private javax.swing.JLabel lblSku;
    private javax.swing.JLabel lblSpecs;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblThreshold;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUnit;
    private javax.swing.JLabel lblWarranty;
    private javax.swing.JPanel pnlBasics;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlCategory;
    private javax.swing.JPanel pnlClassification;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlCost;
    private javax.swing.JPanel pnlDescription;
    private javax.swing.JPanel pnlDescriptions;
    private javax.swing.JPanel pnlDialog;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlIdentity;
    private javax.swing.JPanel pnlImage;
    private javax.swing.JPanel pnlPath;
    private javax.swing.JPanel pnlPreview;
    private javax.swing.JPanel pnlPrice;
    private javax.swing.JPanel pnlPriceCard;
    private javax.swing.JPanel pnlPrices;
    private javax.swing.JPanel pnlProductName;
    private javax.swing.JPanel pnlSku;
    private javax.swing.JPanel pnlSpecs;
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JPanel pnlThreshold;
    private javax.swing.JPanel pnlUnit;
    private javax.swing.JPanel pnlWarning;
    private javax.swing.JPanel pnlWarranty;
    private javax.swing.JScrollPane scrollBody;
    private javax.swing.JScrollPane scrollDescription;
    private javax.swing.JScrollPane scrollSpecs;
    private javax.swing.JTextArea txtDescription;
    private javax.swing.JTextArea txtSpecs;
    private javax.swing.JTextArea txtWarning;
    private javax.swing.JTextField txtCost;
    private javax.swing.JTextField txtImagePath;
    private javax.swing.JTextField txtPrice;
    private javax.swing.JTextField txtProductName;
    private javax.swing.JTextField txtSku;
    private javax.swing.JTextField txtThreshold;
    private javax.swing.JTextField txtUnit;
    private javax.swing.JTextField txtWarranty;
    // End of variables declaration//GEN-END:variables
}
