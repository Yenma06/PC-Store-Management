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


/** Thông tin tài khoản - design this dialog in NetBeans GUI Builder. */
public class AccountInfoDialog extends JDialog {
    public AccountInfoDialog() {
        this((Window) null);
    }

    public AccountInfoDialog(Window owner) {
        super(owner, "Thông tin tài khoản", ModalityType.APPLICATION_MODAL);
        initComponents();
        setupAccount();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 420));
        setSize(820, 560);
        setLocationRelativeTo(owner);
    }
    private void setupAccount() {
    for (JLabel label : new JLabel[]{lblFullName, lblAvatar, lblStatus, lblMeta,
            lblRoleValue, lblStoreValue, lblPhoneValue, lblEmailValue})
        label.setText("—");
    addWindowListener(new java.awt.event.WindowAdapter() {
        @Override public void windowOpened(java.awt.event.WindowEvent e) {
            UiTask.run(btnChangePass, btnChangePass, new ProfileService()::account, r -> {
                String name = Objects.toString(r.get("full_name"), "").strip();
                lblFullName.setText(name);
                String[] parts = name.split("\\s+");
                String first = name.isEmpty() ? "?" : parts[0].substring(0, 1);
                String last = parts.length < 2 ? "" : parts[parts.length-1].substring(0, 1);
                lblAvatar.setText((first + last).toUpperCase(Locale.ROOT));
                lblMeta.setText("Mã NV: " + r.get("employee_code") + "  •  @" + r.get("username"));
                lblRoleValue.setText(Objects.toString(r.get("role"), "—"));
                lblStoreValue.setText(Objects.toString(r.get("store_name"), "—"));
                lblPhoneValue.setText(Objects.toString(r.get("phone"), "—"));
                lblEmailValue.setText(Objects.toString(r.get("email"), "—"));
                lblStatus.setText("ACTIVE".equals(r.get("status")) ? "Đang hoạt động" : "Đang khóa");
            });
        }
    });
}
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnClose = new javax.swing.JButton();
        pnlBody = new javax.swing.JPanel();
        pnlProfile = new javax.swing.JPanel();
        lblAvatar = new javax.swing.JLabel();
        pnlIdentity = new javax.swing.JPanel();
        pnlNameRow = new javax.swing.JPanel();
        lblFullName = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        lblMeta = new javax.swing.JLabel();
        sepTop = new javax.swing.JSeparator();
        pnlInfoGrid = new javax.swing.JPanel();
        pnlRole = new javax.swing.JPanel();
        lblRoleTitle = new javax.swing.JLabel();
        lblRoleValue = new javax.swing.JLabel();
        pnlStore = new javax.swing.JPanel();
        lblStoreTitle = new javax.swing.JLabel();
        lblStoreValue = new javax.swing.JLabel();
        pnlPhone = new javax.swing.JPanel();
        lblPhoneTitle = new javax.swing.JLabel();
        lblPhoneValue = new javax.swing.JLabel();
        pnlEmail = new javax.swing.JPanel();
        lblEmailTitle = new javax.swing.JLabel();
        lblEmailValue = new javax.swing.JLabel();
        pnlFooterWrap = new javax.swing.JPanel();
        sepBottom = new javax.swing.JSeparator();
        pnlFooter = new javax.swing.JPanel();
        btnCloseFooter = new javax.swing.JButton();
        btnChangePass = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setModal(true);
        setUndecorated(true);
        setResizable(false);

        pnlRoot.setBackground(new java.awt.Color(255, 255, 255));
        pnlRoot.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));
        pnlRoot.setPreferredSize(new java.awt.Dimension(460, 325));
        pnlRoot.setLayout(new java.awt.BorderLayout());

        pnlHeader.setBackground(new java.awt.Color(7, 33, 102));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 12));
        pnlHeader.setPreferredSize(new java.awt.Dimension(460, 44));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Thông tin tài khoản");
        pnlHeader.add(lblTitle, java.awt.BorderLayout.CENTER);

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
        pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 16, 24));
        pnlBody.setLayout(new javax.swing.BoxLayout(pnlBody, javax.swing.BoxLayout.PAGE_AXIS));

        pnlProfile.setBackground(new java.awt.Color(255, 255, 255));
        pnlProfile.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlProfile.setLayout(new java.awt.BorderLayout(16, 0));

        lblAvatar.setBackground(new java.awt.Color(30, 58, 138));
        lblAvatar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblAvatar.setForeground(new java.awt.Color(255, 255, 255));
        lblAvatar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAvatar.setText("NA");
        lblAvatar.setMaximumSize(new java.awt.Dimension(58, 58));
        lblAvatar.setMinimumSize(new java.awt.Dimension(58, 58));
        lblAvatar.setOpaque(true);
        lblAvatar.setPreferredSize(new java.awt.Dimension(58, 58));
        pnlProfile.add(lblAvatar, java.awt.BorderLayout.LINE_START);

        pnlIdentity.setBackground(new java.awt.Color(255, 255, 255));
        pnlIdentity.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 0, 0));
        pnlIdentity.setLayout(new javax.swing.BoxLayout(pnlIdentity, javax.swing.BoxLayout.PAGE_AXIS));

        pnlNameRow.setBackground(new java.awt.Color(255, 255, 255));
        pnlNameRow.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));

        lblFullName.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblFullName.setForeground(new java.awt.Color(15, 23, 42));
        lblFullName.setText("Nguyễn Văn An");
        lblFullName.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 10));
        pnlNameRow.add(lblFullName);

        lblStatus.setBackground(new java.awt.Color(220, 252, 231));
        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(21, 128, 61));
        lblStatus.setText("Đang hoạt động");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 10, 3, 10));
        lblStatus.setOpaque(true);
        pnlNameRow.add(lblStatus);

        pnlIdentity.add(pnlNameRow);

        lblMeta.setForeground(new java.awt.Color(100, 116, 139));
        lblMeta.setText("Mã NV: NV-001  •  @an.nv");
        lblMeta.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        pnlIdentity.add(lblMeta);

        pnlProfile.add(pnlIdentity, java.awt.BorderLayout.CENTER);

        pnlBody.add(pnlProfile);

        sepTop.setBackground(new java.awt.Color(226, 232, 240));
        sepTop.setForeground(new java.awt.Color(226, 232, 240));
        sepTop.setMaximumSize(new java.awt.Dimension(32767, 1));
        sepTop.setPreferredSize(new java.awt.Dimension(412, 1));
        pnlBody.add(sepTop);

        pnlInfoGrid.setBackground(new java.awt.Color(255, 255, 255));
        pnlInfoGrid.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        pnlInfoGrid.setLayout(new java.awt.GridLayout(2, 2, 20, 14));

        pnlRole.setBackground(new java.awt.Color(255, 255, 255));
        pnlRole.setLayout(new javax.swing.BoxLayout(pnlRole, javax.swing.BoxLayout.PAGE_AXIS));

        lblRoleTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblRoleTitle.setText("Vai trò");
        lblRoleTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        pnlRole.add(lblRoleTitle);

        lblRoleValue.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblRoleValue.setForeground(new java.awt.Color(15, 23, 42));
        lblRoleValue.setText("Quản trị viên (ADMIN)");
        pnlRole.add(lblRoleValue);

        pnlInfoGrid.add(pnlRole);

        pnlStore.setBackground(new java.awt.Color(255, 255, 255));
        pnlStore.setLayout(new javax.swing.BoxLayout(pnlStore, javax.swing.BoxLayout.PAGE_AXIS));

        lblStoreTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblStoreTitle.setText("Cửa hàng");
        lblStoreTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        pnlStore.add(lblStoreTitle);

        lblStoreValue.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStoreValue.setForeground(new java.awt.Color(15, 23, 42));
        lblStoreValue.setText("Hà Nội 01");
        pnlStore.add(lblStoreValue);

        pnlInfoGrid.add(pnlStore);

        pnlPhone.setBackground(new java.awt.Color(255, 255, 255));
        pnlPhone.setLayout(new javax.swing.BoxLayout(pnlPhone, javax.swing.BoxLayout.PAGE_AXIS));

        lblPhoneTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblPhoneTitle.setText("Số điện thoại");
        lblPhoneTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        pnlPhone.add(lblPhoneTitle);

        lblPhoneValue.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPhoneValue.setForeground(new java.awt.Color(15, 23, 42));
        lblPhoneValue.setText("0901234567");
        pnlPhone.add(lblPhoneValue);

        pnlInfoGrid.add(pnlPhone);

        pnlEmail.setBackground(new java.awt.Color(255, 255, 255));
        pnlEmail.setLayout(new javax.swing.BoxLayout(pnlEmail, javax.swing.BoxLayout.PAGE_AXIS));

        lblEmailTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblEmailTitle.setText("Email");
        lblEmailTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        pnlEmail.add(lblEmailTitle);

        lblEmailValue.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblEmailValue.setForeground(new java.awt.Color(15, 23, 42));
        lblEmailValue.setText("an.nv@pcstore.vn");
        pnlEmail.add(lblEmailValue);

        pnlInfoGrid.add(pnlEmail);

        pnlBody.add(pnlInfoGrid);

        pnlRoot.add(pnlBody, java.awt.BorderLayout.CENTER);

        pnlFooterWrap.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooterWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        pnlFooterWrap.setLayout(new java.awt.BorderLayout());

        sepBottom.setBackground(new java.awt.Color(226, 232, 240));
        sepBottom.setForeground(new java.awt.Color(226, 232, 240));
        sepBottom.setPreferredSize(new java.awt.Dimension(412, 1));
        pnlFooterWrap.add(sepBottom, java.awt.BorderLayout.PAGE_START);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 14, 0));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnCloseFooter.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCloseFooter.setForeground(new java.awt.Color(30, 41, 59));
        btnCloseFooter.setText("Đóng");
        btnCloseFooter.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        btnCloseFooter.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCloseFooter.setFocusPainted(false);
        btnCloseFooter.setPreferredSize(new java.awt.Dimension(76, 34));
        btnCloseFooter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseFooterActionPerformed(evt);
            }
        });
        pnlFooter.add(btnCloseFooter);

        btnChangePass.setBackground(new java.awt.Color(7, 33, 102));
        btnChangePass.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnChangePass.setForeground(new java.awt.Color(255, 255, 255));
        btnChangePass.setText("Đổi mật khẩu");
        btnChangePass.setBorderPainted(false);
        btnChangePass.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnChangePass.setOpaque(true);
        btnChangePass.setPreferredSize(new java.awt.Dimension(130, 34));
        btnChangePass.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChangePassActionPerformed(evt);
            }
        });
        pnlFooter.add(btnChangePass);

        pnlFooterWrap.add(pnlFooter, java.awt.BorderLayout.CENTER);

        pnlRoot.add(pnlFooterWrap, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCloseFooterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseFooterActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseFooterActionPerformed

    private void btnChangePassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangePassActionPerformed
        new ChangePasswordDialog(this).setVisible(true);
    }//GEN-LAST:event_btnChangePassActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();       
    }//GEN-LAST:event_btnCloseActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChangePass;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnCloseFooter;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblEmailTitle;
    private javax.swing.JLabel lblEmailValue;
    private javax.swing.JLabel lblFullName;
    private javax.swing.JLabel lblMeta;
    private javax.swing.JLabel lblPhoneTitle;
    private javax.swing.JLabel lblPhoneValue;
    private javax.swing.JLabel lblRoleTitle;
    private javax.swing.JLabel lblRoleValue;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStoreTitle;
    private javax.swing.JLabel lblStoreValue;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlEmail;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlFooterWrap;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlIdentity;
    private javax.swing.JPanel pnlInfoGrid;
    private javax.swing.JPanel pnlNameRow;
    private javax.swing.JPanel pnlPhone;
    private javax.swing.JPanel pnlProfile;
    private javax.swing.JPanel pnlRole;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPanel pnlStore;
    private javax.swing.JSeparator sepBottom;
    private javax.swing.JSeparator sepTop;
    // End of variables declaration//GEN-END:variables
}
