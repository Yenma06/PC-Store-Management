package com.pcstore.ui.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;
import com.pcstore.config.AppSession;
import com.pcstore.service.EmployeeService;
import com.pcstore.service.ProfileService;
import com.pcstore.ui.UiTask;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import javax.swing.*;

/** Thông tin cửa hàng và chính sách - M1 owns this dialog. */
public class StoreInfoDialog extends JDialog {

    public StoreInfoDialog() {
        this((Window) null);
    }

    public StoreInfoDialog(Window owner) {
        super(owner, "Thông tin cửa hàng và chính sách", ModalityType.APPLICATION_MODAL);
        initComponents();
        setupStore();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 420));
        setSize(820, 560);
        setLocationRelativeTo(owner);
    }
    private final ProfileService profile = new ProfileService();
    private boolean loaded;

    private void allowEdit(boolean editable) {
        txtStoreName.setEditable(editable);
        txtPhone.setEditable(editable);
        txtAddress.setEditable(editable);
        cboStatus.setEnabled(editable);
        btnSave.setEnabled(editable);
    }

    private void setupStore() {
        txtStoreCode.setEditable(false);
        txtEmail.setText("");
        txtEmail.setEnabled(false);
        txtEmail.setToolTipText("Bảng stores chưa có cột email.");
        txtStoreCode.setText("");
        txtStoreName.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        lblBannerTitle.setText("Thông tin cửa hàng");
        lblBannerMeta.setText("");
        lblStatusBadge.setText("—");
        cboStatus.setSelectedIndex(-1);
        allowEdit(false);
        btnSave.addActionListener(e -> saveStore());
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) {
                btnSave.setEnabled(true);
                UiTask.load(btnSave, profile::store, r -> {
                    String name = Objects.toString(r.get("store_name"), "");
                    String code = Objects.toString(r.get("store_code"), "");
                    txtStoreName.setText(name);
                    txtStoreCode.setText(code);
                    txtPhone.setText(Objects.toString(r.get("phone"), ""));
                    txtAddress.setText(Objects.toString(r.get("address"), ""));
                    lblBannerTitle.setText(name);
                    lblBannerMeta.setText("Mã cửa hàng: " + code);
                    Object state = r.get("is_active");
                    boolean active = Boolean.TRUE.equals(state) || "1".equals(String.valueOf(state));
                    cboStatus.setSelectedIndex(active ? 0 : 1);
                    lblStatusBadge.setText(active ? "Đang hoạt động" : "Tạm ngưng");
                    loaded = true;
                    allowEdit("ADMIN".equals(AppSession.getRole()));
                });
            }
        });
    }

    private void saveStore() {
        if (!loaded) return;
        String name = txtStoreName.getText().strip();
        String phone = txtPhone.getText().strip();
        String address = txtAddress.getText().strip();
        boolean active = cboStatus.getSelectedIndex() == 0;
        if (!active && JOptionPane.showConfirmDialog(this, "Tạm ngưng cửa hàng này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        UiTask.run(this, btnSave, () -> {
            profile.saveStore(name, phone, address, active);
            return true;
        }, ok -> {
            JOptionPane.showMessageDialog(this, "Đã lưu thông tin cửa hàng.");
            dispose();
        });
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        pnlTitleGroup = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnClose = new javax.swing.JButton();
        pnlBody = new javax.swing.JPanel();
        pnlStoreBanner = new javax.swing.JPanel();
        pnlIconWrap = new javax.swing.JPanel();
        lblStoreIcon = new javax.swing.JLabel();
        pnlBannerText = new javax.swing.JPanel();
        lblBannerTitle = new javax.swing.JLabel();
        lblBannerMeta = new javax.swing.JLabel();
        pnlBadgeWrap = new javax.swing.JPanel();
        lblStatusBadge = new javax.swing.JLabel();
        pnlRow1 = new javax.swing.JPanel();
        pnlCode = new javax.swing.JPanel();
        lblCode = new javax.swing.JLabel();
        txtStoreCode = new javax.swing.JTextField();
        pnlPhone = new javax.swing.JPanel();
        lblPhone = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        lblStoreName = new javax.swing.JLabel();
        txtStoreName = new javax.swing.JTextField();
        lblAddress = new javax.swing.JLabel();
        txtAddress = new javax.swing.JTextField();
        pnlRow4 = new javax.swing.JPanel();
        pnlEmail = new javax.swing.JPanel();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        pnlStatus = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        cboStatus = new javax.swing.JComboBox<>();
        pnlFooterWrap = new javax.swing.JPanel();
        sepBottom = new javax.swing.JSeparator();
        pnlFooter = new javax.swing.JPanel();
        btnCloseFooter = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setModal(true);
        setUndecorated(true);
        setResizable(false);

        pnlRoot.setBackground(new java.awt.Color(255, 255, 255));
        pnlRoot.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));
        pnlRoot.setPreferredSize(new java.awt.Dimension(640, 480));
        pnlRoot.setLayout(new java.awt.BorderLayout());

        pnlHeader.setBackground(new java.awt.Color(7, 33, 102));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 12));
        pnlHeader.setPreferredSize(new java.awt.Dimension(640, 44));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        pnlTitleGroup.setOpaque(false);
        pnlTitleGroup.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 10));

        lblTitle.setBackground(new java.awt.Color(29, 78, 216));
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Thông tin cửa hàng (StoreInfoDialog)");
        pnlTitleGroup.add(lblTitle);

        pnlHeader.add(pnlTitleGroup, java.awt.BorderLayout.CENTER);

        btnClose.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnClose.setForeground(new java.awt.Color(255, 255, 255));
        btnClose.setText("x");
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnClose.setFocusPainted(false);
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });
        pnlHeader.add(btnClose, java.awt.BorderLayout.LINE_END);

        pnlRoot.add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        pnlBody.setBackground(new java.awt.Color(255, 255, 255));
        pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 14, 22));
        pnlBody.setLayout(new javax.swing.BoxLayout(pnlBody, javax.swing.BoxLayout.PAGE_AXIS));

        pnlStoreBanner.setBackground(new java.awt.Color(244, 247, 252));
        pnlStoreBanner.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        pnlStoreBanner.setMaximumSize(new java.awt.Dimension(32767, 66));
        pnlStoreBanner.setPreferredSize(new java.awt.Dimension(594, 66));
        pnlStoreBanner.setLayout(new java.awt.BorderLayout(14, 0));

        pnlIconWrap.setOpaque(false);
        pnlIconWrap.setLayout(new java.awt.GridBagLayout());

        lblStoreIcon.setBackground(new java.awt.Color(30, 58, 138));
        lblStoreIcon.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblStoreIcon.setForeground(new java.awt.Color(255, 255, 255));
        lblStoreIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStoreIcon.setText("PC");
        lblStoreIcon.setMaximumSize(new java.awt.Dimension(42, 42));
        lblStoreIcon.setMinimumSize(new java.awt.Dimension(42, 42));
        lblStoreIcon.setOpaque(true);
        lblStoreIcon.setPreferredSize(new java.awt.Dimension(42, 42));
        pnlIconWrap.add(lblStoreIcon, new java.awt.GridBagConstraints());

        pnlStoreBanner.add(pnlIconWrap, java.awt.BorderLayout.LINE_START);

        pnlBannerText.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 0, 0, 0));
        pnlBannerText.setOpaque(false);
        pnlBannerText.setLayout(new javax.swing.BoxLayout(pnlBannerText, javax.swing.BoxLayout.PAGE_AXIS));

        lblBannerTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblBannerTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblBannerTitle.setText("PC STORE MANAGEMENT — Chi nhánh Hà Nội 01");
        pnlBannerText.add(lblBannerTitle);

        lblBannerMeta.setForeground(new java.awt.Color(100, 116, 139));
        lblBannerMeta.setText("Mã cửa hàng: CH-HN01");
        lblBannerMeta.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 0, 0, 0));
        pnlBannerText.add(lblBannerMeta);

        pnlStoreBanner.add(pnlBannerText, java.awt.BorderLayout.CENTER);

        pnlBadgeWrap.setOpaque(false);
        pnlBadgeWrap.setLayout(new java.awt.GridBagLayout());

        lblStatusBadge.setBackground(new java.awt.Color(220, 252, 231));
        lblStatusBadge.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblStatusBadge.setForeground(new java.awt.Color(21, 128, 61));
        lblStatusBadge.setText("Đang hoạt động");
        lblStatusBadge.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10));
        lblStatusBadge.setOpaque(true);
        pnlBadgeWrap.add(lblStatusBadge, new java.awt.GridBagConstraints());

        pnlStoreBanner.add(pnlBadgeWrap, java.awt.BorderLayout.LINE_END);

        pnlBody.add(pnlStoreBanner);

        pnlRow1.setBackground(new java.awt.Color(255, 255, 255));
        pnlRow1.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        pnlRow1.setMaximumSize(new java.awt.Dimension(32767, 69));
        pnlRow1.setPreferredSize(new java.awt.Dimension(594, 69));
        pnlRow1.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        pnlCode.setBackground(new java.awt.Color(255, 255, 255));
        pnlCode.setLayout(new javax.swing.BoxLayout(pnlCode, javax.swing.BoxLayout.PAGE_AXIS));

        lblCode.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCode.setForeground(new java.awt.Color(15, 23, 42));
        lblCode.setText("Mã cửa hàng");
        lblCode.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 5, 0));
        pnlCode.add(lblCode);

        txtStoreCode.setEditable(false);
        txtStoreCode.setBackground(new java.awt.Color(241, 245, 249));
        txtStoreCode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtStoreCode.setForeground(new java.awt.Color(51, 65, 85));
        txtStoreCode.setText("CH-HN01");
        txtStoreCode.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        txtStoreCode.setMaximumSize(new java.awt.Dimension(32767, 36));
        txtStoreCode.setPreferredSize(new java.awt.Dimension(289, 36));
        pnlCode.add(txtStoreCode);

        pnlRow1.add(pnlCode);

        pnlPhone.setBackground(new java.awt.Color(255, 255, 255));
        pnlPhone.setLayout(new javax.swing.BoxLayout(pnlPhone, javax.swing.BoxLayout.PAGE_AXIS));

        lblPhone.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPhone.setForeground(new java.awt.Color(15, 23, 42));
        lblPhone.setText("Số điện thoại *");
        lblPhone.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 5, 0));
        pnlPhone.add(lblPhone);

        txtPhone.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtPhone.setForeground(new java.awt.Color(15, 23, 42));
        txtPhone.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        txtPhone.setMaximumSize(new java.awt.Dimension(32767, 36));
        txtPhone.setPreferredSize(new java.awt.Dimension(289, 36));
        pnlPhone.add(txtPhone);

        pnlRow1.add(pnlPhone);

        pnlBody.add(pnlRow1);

        lblStoreName.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStoreName.setForeground(new java.awt.Color(15, 23, 42));
        lblStoreName.setText("Tên cửa hàng *");
        lblStoreName.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 5, 0));
        pnlBody.add(lblStoreName);

        txtStoreName.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtStoreName.setForeground(new java.awt.Color(15, 23, 42));
        txtStoreName.setText("PC Store Management — Chi nhánh Hà Nội 01");
        txtStoreName.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        txtStoreName.setMaximumSize(new java.awt.Dimension(32767, 36));
        txtStoreName.setPreferredSize(new java.awt.Dimension(594, 36));
        pnlBody.add(txtStoreName);

        lblAddress.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAddress.setForeground(new java.awt.Color(15, 23, 42));
        lblAddress.setText("Địa chỉ *");
        lblAddress.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 5, 0));
        pnlBody.add(lblAddress);

        txtAddress.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtAddress.setForeground(new java.awt.Color(15, 23, 42));
        txtAddress.setText("125 Thái Hà, Phường Trung Liệt, Quận Đống Đa, Hà Nội");
        txtAddress.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        txtAddress.setMaximumSize(new java.awt.Dimension(32767, 36));
        txtAddress.setPreferredSize(new java.awt.Dimension(594, 36));
        pnlBody.add(txtAddress);

        pnlRow4.setBackground(new java.awt.Color(255, 255, 255));
        pnlRow4.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        pnlRow4.setMaximumSize(new java.awt.Dimension(32767, 69));
        pnlRow4.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        pnlEmail.setBackground(new java.awt.Color(255, 255, 255));
        pnlEmail.setLayout(new javax.swing.BoxLayout(pnlEmail, javax.swing.BoxLayout.PAGE_AXIS));

        lblEmail.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEmail.setForeground(new java.awt.Color(15, 23, 42));
        lblEmail.setText("Email liên hệ");
        lblEmail.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 5, 0));
        pnlEmail.add(lblEmail);

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtEmail.setForeground(new java.awt.Color(51, 65, 85));
        txtEmail.setText("hanoi01@pcstore.vn");
        txtEmail.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        txtEmail.setMaximumSize(new java.awt.Dimension(32767, 36));
        txtEmail.setPreferredSize(new java.awt.Dimension(289, 36));
        pnlEmail.add(txtEmail);

        pnlRow4.add(pnlEmail);

        pnlStatus.setBackground(new java.awt.Color(255, 255, 255));
        pnlStatus.setLayout(new javax.swing.BoxLayout(pnlStatus, javax.swing.BoxLayout.PAGE_AXIS));

        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(15, 23, 42));
        lblStatus.setText("Trạng thái");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 5, 0));
        pnlStatus.add(lblStatus);

        cboStatus.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cboStatus.setForeground(new java.awt.Color(15, 23, 42));
        cboStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang hoạt động", "Tạm ngưng hoạt động" }));
        cboStatus.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));
        cboStatus.setMaximumSize(new java.awt.Dimension(32767, 36));
        cboStatus.setPreferredSize(new java.awt.Dimension(289, 36));
        pnlStatus.add(cboStatus);

        pnlRow4.add(pnlStatus);

        pnlBody.add(pnlRow4);

        pnlRoot.add(pnlBody, java.awt.BorderLayout.CENTER);

        pnlFooterWrap.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooterWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 22, 0, 22));
        pnlFooterWrap.setLayout(new java.awt.BorderLayout());

        sepBottom.setBackground(new java.awt.Color(226, 232, 240));
        sepBottom.setForeground(new java.awt.Color(226, 232, 240));
        sepBottom.setPreferredSize(new java.awt.Dimension(594, 1));
        pnlFooterWrap.add(sepBottom, java.awt.BorderLayout.PAGE_START);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 14, 0));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        btnCloseFooter.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCloseFooter.setForeground(new java.awt.Color(7, 33, 102));
        btnCloseFooter.setText("Đóng");
        btnCloseFooter.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));
        btnCloseFooter.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCloseFooter.setFocusPainted(false);
        btnCloseFooter.setPreferredSize(new java.awt.Dimension(84, 34));
        btnCloseFooter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseFooterActionPerformed(evt);
            }
        });
        pnlFooter.add(btnCloseFooter);

        btnSave.setBackground(new java.awt.Color(7, 33, 102));
        btnSave.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSave.setForeground(new java.awt.Color(255, 255, 255));
        btnSave.setText("Lưu thông tin");
        btnSave.setBorderPainted(false);
        btnSave.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSave.setFocusPainted(false);
        btnSave.setOpaque(true);
        btnSave.setPreferredSize(new java.awt.Dimension(136, 34));
        pnlFooter.add(btnSave);

        pnlFooterWrap.add(pnlFooter, java.awt.BorderLayout.CENTER);

        pnlRoot.add(pnlFooterWrap, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    private void btnCloseFooterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseFooterActionPerformed
        dispose();        
    }//GEN-LAST:event_btnCloseFooterActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnCloseFooter;
    private javax.swing.JButton btnSave;
    private javax.swing.JComboBox<String> cboStatus;
    private javax.swing.JLabel lblAddress;
    private javax.swing.JLabel lblBannerMeta;
    private javax.swing.JLabel lblBannerTitle;
    private javax.swing.JLabel lblCode;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatusBadge;
    private javax.swing.JLabel lblStoreIcon;
    private javax.swing.JLabel lblStoreName;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBadgeWrap;
    private javax.swing.JPanel pnlBannerText;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCode;
    private javax.swing.JPanel pnlEmail;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlFooterWrap;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlIconWrap;
    private javax.swing.JPanel pnlPhone;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPanel pnlRow1;
    private javax.swing.JPanel pnlRow4;
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JPanel pnlStoreBanner;
    private javax.swing.JPanel pnlTitleGroup;
    private javax.swing.JSeparator sepBottom;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JTextField txtStoreCode;
    private javax.swing.JTextField txtStoreName;
    // End of variables declaration//GEN-END:variables
}
