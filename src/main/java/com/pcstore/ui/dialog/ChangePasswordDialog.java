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

/** Đổi mật khẩu - design this dialog in NetBeans GUI Builder. */
public class ChangePasswordDialog extends JDialog {
    public ChangePasswordDialog() {
        this((Window) null);
    }

    public ChangePasswordDialog(Window owner) {
        super(owner, "Đổi mật khẩu", ModalityType.APPLICATION_MODAL);
        initComponents();
        bindEye(btnEyeCurrent, txtCurrentPass);
        bindEye(btnEyeNew, txtNewPass);
        bindEye(btnEyeConfirm, txtConfirmPass);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 420));
        setSize(820, 560);
        setLocationRelativeTo(owner);
    }
    private void bindEye(JToggleButton button, JPasswordField field) {
        char mask = field.getEchoChar();
        button.setText("Hiện");
        button.addItemListener(e -> {
              boolean visible = button.isSelected();
              field.setEchoChar(visible ? (char)0 : mask);
              button.setText(visible ? "Ẩn" : "Hiện");
    });
}

    private void submitPassword() {
        char[] old = txtCurrentPass.getPassword();
        char[] next = txtNewPass.getPassword();
        char[] confirm = txtConfirmPass.getPassword();
        txtCurrentPass.setText("");
        txtNewPass.setText("");
        txtConfirmPass.setText("");
        btnEyeCurrent.setSelected(false);
        btnEyeNew.setSelected(false);
        btnEyeConfirm.setSelected(false);
        UiTask.run(this, btnUpdatePass, () -> {
            try {
                new ProfileService().changePassword(old, next, confirm);
                return true;
            } finally {
                Arrays.fill(old, '\0');
                Arrays.fill(next, '\0');
                Arrays.fill(confirm, '\0');
            }
        }, ok -> {
            JOptionPane.showMessageDialog(this, "Đã đổi mật khẩu.");
            dispose();
        });
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnClose = new javax.swing.JButton();
        pnlBody = new javax.swing.JPanel();
        lblCurrentPass = new javax.swing.JLabel();
        pnlCurrentBox = new javax.swing.JPanel();
        txtCurrentPass = new javax.swing.JPasswordField();
        btnEyeCurrent = new javax.swing.JToggleButton();
        lblNewPass = new javax.swing.JLabel();
        pnlNewBox1 = new javax.swing.JPanel();
        txtNewPass = new javax.swing.JPasswordField();
        btnEyeNew = new javax.swing.JToggleButton();
        lblConfirmPass = new javax.swing.JLabel();
        pnlConfirmBox2 = new javax.swing.JPanel();
        txtConfirmPass = new javax.swing.JPasswordField();
        btnEyeConfirm = new javax.swing.JToggleButton();
        pnlFooter = new javax.swing.JPanel();
        btnCancel = new javax.swing.JButton();
        btnUpdatePass = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setModal(true);
        setUndecorated(true);
        setResizable(false);

        pnlRoot.setBackground(new java.awt.Color(255, 255, 255));
        pnlRoot.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));
        pnlRoot.setPreferredSize(new java.awt.Dimension(460, 390));
        pnlRoot.setLayout(new java.awt.BorderLayout());

        pnlHeader.setBackground(new java.awt.Color(7, 33, 102));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 12));
        pnlHeader.setPreferredSize(new java.awt.Dimension(460, 44));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Đổi mật khẩu");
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
        pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 24, 14, 24));
        pnlBody.setLayout(new javax.swing.BoxLayout(pnlBody, javax.swing.BoxLayout.PAGE_AXIS));

        lblCurrentPass.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCurrentPass.setForeground(new java.awt.Color(15, 23, 42));
        lblCurrentPass.setText("Mật khẩu hiện tại *");
        lblCurrentPass.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 6, 0));
        pnlBody.add(lblCurrentPass);

        pnlCurrentBox.setBackground(new java.awt.Color(255, 255, 255));
        pnlCurrentBox.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));
        pnlCurrentBox.setMaximumSize(new java.awt.Dimension(32767, 38));
        pnlCurrentBox.setPreferredSize(new java.awt.Dimension(412, 38));
        pnlCurrentBox.setLayout(new java.awt.BorderLayout());

        txtCurrentPass.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCurrentPass.setForeground(new java.awt.Color(15, 23, 42));
        txtCurrentPass.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 4));
        pnlCurrentBox.add(txtCurrentPass, java.awt.BorderLayout.CENTER);

        btnEyeCurrent.setText("\"Hiện\"");
        btnEyeCurrent.setBorderPainted(false);
        btnEyeCurrent.setContentAreaFilled(false);
        btnEyeCurrent.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEyeCurrent.setFocusPainted(false);
        btnEyeCurrent.setMargin(new java.awt.Insets(2, 4, 3, 4));
        btnEyeCurrent.setPreferredSize(new java.awt.Dimension(72, 36));
        pnlCurrentBox.add(btnEyeCurrent, java.awt.BorderLayout.LINE_END);

        pnlBody.add(pnlCurrentBox);

        lblNewPass.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNewPass.setForeground(new java.awt.Color(15, 23, 42));
        lblNewPass.setText("Mật khẩu mới *");
        lblNewPass.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 6, 0));
        pnlBody.add(lblNewPass);

        pnlNewBox1.setBackground(new java.awt.Color(255, 255, 255));
        pnlNewBox1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));
        pnlNewBox1.setMaximumSize(new java.awt.Dimension(32767, 38));
        pnlNewBox1.setPreferredSize(new java.awt.Dimension(412, 38));
        pnlNewBox1.setLayout(new java.awt.BorderLayout());

        txtNewPass.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNewPass.setForeground(new java.awt.Color(15, 23, 42));
        txtNewPass.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 4));
        pnlNewBox1.add(txtNewPass, java.awt.BorderLayout.CENTER);

        btnEyeNew.setText("\"Hiện\"");
        btnEyeNew.setBorderPainted(false);
        btnEyeNew.setContentAreaFilled(false);
        btnEyeNew.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEyeNew.setFocusPainted(false);
        btnEyeNew.setMargin(new java.awt.Insets(2, 4, 3, 4));
        btnEyeNew.setPreferredSize(new java.awt.Dimension(72, 36));
        pnlNewBox1.add(btnEyeNew, java.awt.BorderLayout.LINE_END);

        pnlBody.add(pnlNewBox1);

        lblConfirmPass.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblConfirmPass.setForeground(new java.awt.Color(15, 23, 42));
        lblConfirmPass.setText("Xác nhận mật khẩu mới *");
        lblConfirmPass.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 6, 0));
        pnlBody.add(lblConfirmPass);

        pnlConfirmBox2.setBackground(new java.awt.Color(255, 255, 255));
        pnlConfirmBox2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));
        pnlConfirmBox2.setMaximumSize(new java.awt.Dimension(32767, 38));
        pnlConfirmBox2.setPreferredSize(new java.awt.Dimension(412, 38));
        pnlConfirmBox2.setLayout(new java.awt.BorderLayout());

        txtConfirmPass.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtConfirmPass.setForeground(new java.awt.Color(15, 23, 42));
        txtConfirmPass.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 4));
        pnlConfirmBox2.add(txtConfirmPass, java.awt.BorderLayout.CENTER);

        btnEyeConfirm.setText("\"Hiện\"");
        btnEyeConfirm.setBorderPainted(false);
        btnEyeConfirm.setContentAreaFilled(false);
        btnEyeConfirm.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEyeConfirm.setFocusPainted(false);
        btnEyeConfirm.setMargin(new java.awt.Insets(2, 4, 3, 4));
        btnEyeConfirm.setPreferredSize(new java.awt.Dimension(72, 36));
        pnlConfirmBox2.add(btnEyeConfirm, java.awt.BorderLayout.LINE_END);

        pnlBody.add(pnlConfirmBox2);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 14, 0));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnCancel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(30, 41, 59));
        btnCancel.setText("Hủy");
        btnCancel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        btnCancel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancel.setFocusPainted(false);
        btnCancel.setPreferredSize(new java.awt.Dimension(76, 34));
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });
        pnlFooter.add(btnCancel);

        btnUpdatePass.setBackground(new java.awt.Color(7, 33, 102));
        btnUpdatePass.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnUpdatePass.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdatePass.setText("Cập nhật mật khẩu");
        btnUpdatePass.setBorderPainted(false);
        btnUpdatePass.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUpdatePass.setOpaque(true);
        btnUpdatePass.setPreferredSize(new java.awt.Dimension(150, 34));
        btnUpdatePass.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdatePassActionPerformed(evt);
            }
        });
        pnlFooter.add(btnUpdatePass);

        pnlBody.add(pnlFooter);

        pnlRoot.add(pnlBody, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnUpdatePassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdatePassActionPerformed
        submitPassword();
    }//GEN-LAST:event_btnUpdatePassActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnClose;
    private javax.swing.JToggleButton btnEyeConfirm;
    private javax.swing.JToggleButton btnEyeCurrent;
    private javax.swing.JToggleButton btnEyeNew;
    private javax.swing.JButton btnUpdatePass;
    private javax.swing.JLabel lblConfirmPass;
    private javax.swing.JLabel lblCurrentPass;
    private javax.swing.JLabel lblNewPass;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlConfirmBox2;
    private javax.swing.JPanel pnlCurrentBox;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlNewBox1;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPasswordField txtConfirmPass;
    private javax.swing.JPasswordField txtCurrentPass;
    private javax.swing.JPasswordField txtNewPass;
    // End of variables declaration//GEN-END:variables
}
