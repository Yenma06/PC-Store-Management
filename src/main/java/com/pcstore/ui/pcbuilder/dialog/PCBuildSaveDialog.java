package com.pcstore.ui.pcbuilder.dialog;

import java.awt.*;
import javax.swing.*;
import static com.pcstore.ui.m2.Stitch.*;

/** Save build dialog with the static example values from Stitch. */
public class PCBuildSaveDialog extends JDialog {
    public PCBuildSaveDialog() {
        this((Window) null);
    }

    public PCBuildSaveDialog(Window owner) {
        super(owner, "Lưu cấu hình PC", ModalityType.APPLICATION_MODAL);
        initComponents();
        BuildDialogStyle.decorate(this, pnlWindow, lblTitle, btnClose, scrollBody, pnlFooter, btnCancel);
        for (JLabel label : new JLabel[]{lblCode, lblCustomer, lblName, lblNotes, lblSummary}) {
            label.setFont(LABEL);
        }
        field(txtCode, null);
        txtCode.setFont(MONO);
        txtCode.setBackground(LOW);
        txtCode.setForeground(MUTED);
        txtCode.setFocusable(false);
        combo(cboCustomer);
        field(txtName, null);
        txtNotes.setFont(BODY);
        txtNotes.setBorder(null);
        scrollNotes.setViewportBorder(null);
        scrollNotes.setOpaque(false);
        scrollNotes.setBorder(new BuildDialogStyle.RoundedBorder(9, 8, SURFACE, OUTLINE));
        pnlSummary.setOpaque(false);
        pnlSummary.setBorder(new BuildDialogStyle.RoundedBorder(9, 8, LOW, OUTLINE));
        lblParts1.setFont(BODY);
        lblParts2.setFont(BODY);
        lblTotal.setFont(MONO.deriveFont(15f));
        button(btnSave, true);
        dialog(this, owner, 576, 405);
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
        pnlBuild = new javax.swing.JPanel();
        pnlPair = new javax.swing.JPanel();
        pnlCode = new javax.swing.JPanel();
        lblCode = new javax.swing.JLabel();
        txtCode = new javax.swing.JTextField();
        pnlCustomer = new javax.swing.JPanel();
        lblCustomer = new javax.swing.JLabel();
        cboCustomer = new javax.swing.JComboBox<>();
        pnlName = new javax.swing.JPanel();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        pnlNotes = new javax.swing.JPanel();
        lblNotes = new javax.swing.JLabel();
        scrollNotes = new javax.swing.JScrollPane();
        txtNotes = new javax.swing.JTextArea();
        pnlSummary = new javax.swing.JPanel();
        pnlTotal = new javax.swing.JPanel();
        lblSummary = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        pnlParts = new javax.swing.JPanel();
        lblParts1 = new javax.swing.JLabel();
        lblParts2 = new javax.swing.JLabel();
        pnlFooter = new javax.swing.JPanel();
        pnlActions = new javax.swing.JPanel();
        btnCancel = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();

        setUndecorated(true);
        setResizable(false);

        pnlWindow.setBackground(new java.awt.Color(0xffffff));
        pnlWindow.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        pnlWindow.setLayout(new java.awt.BorderLayout(0, 0));

        pnlHeader.setBackground(new java.awt.Color(0x00236f));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        pnlHeader.setPreferredSize(new java.awt.Dimension(574, 40));
        pnlHeader.setLayout(new java.awt.BorderLayout(0, 0));

        lblTitle.setForeground(new java.awt.Color(0xffffff));
        lblTitle.setText("Lưu cấu hình PC (SavePCBuildDialog)");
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
        pnlBody.setPreferredSize(new java.awt.Dimension(574, 363));
        pnlBody.setLayout(new java.awt.BorderLayout(0, 8));

        pnlBuild.setBackground(new java.awt.Color(0xffffff));
        pnlBuild.setLayout(new java.awt.BorderLayout(0, 8));

        pnlPair.setBackground(new java.awt.Color(0xffffff));
        pnlPair.setPreferredSize(new java.awt.Dimension(542, 56));
        pnlPair.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        pnlCode.setBackground(new java.awt.Color(0xffffff));
        pnlCode.setPreferredSize(new java.awt.Dimension(267, 56));
        pnlCode.setLayout(new java.awt.BorderLayout(0, 4));

        lblCode.setForeground(new java.awt.Color(0x0b1c30));
        lblCode.setText("Mã cấu hình");
        lblCode.setPreferredSize(new java.awt.Dimension(267, 16));
        pnlCode.add(lblCode, java.awt.BorderLayout.NORTH);

        txtCode.setBackground(new java.awt.Color(0xeff4ff));
        txtCode.setForeground(new java.awt.Color(0x444651));
        txtCode.setText("BUILD-2026-014");
        txtCode.setEditable(false);
        pnlCode.add(txtCode, java.awt.BorderLayout.CENTER);
        pnlPair.add(pnlCode);

        pnlCustomer.setBackground(new java.awt.Color(0xffffff));
        pnlCustomer.setPreferredSize(new java.awt.Dimension(267, 56));
        pnlCustomer.setLayout(new java.awt.BorderLayout(0, 4));

        lblCustomer.setForeground(new java.awt.Color(0x0b1c30));
        lblCustomer.setText("Khách hàng (tùy chọn)");
        lblCustomer.setPreferredSize(new java.awt.Dimension(267, 16));
        pnlCustomer.add(lblCustomer, java.awt.BorderLayout.NORTH);

        cboCustomer.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Khách vãng lai --", "Trần Minh Đức (0912345678)", "Lê Thu Hà (0987654321)" }));
        cboCustomer.setSelectedIndex(1);
        pnlCustomer.add(cboCustomer, java.awt.BorderLayout.CENTER);
        pnlPair.add(pnlCustomer);
        pnlBuild.add(pnlPair, java.awt.BorderLayout.NORTH);

        pnlName.setBackground(new java.awt.Color(0xffffff));
        pnlName.setPreferredSize(new java.awt.Dimension(542, 56));
        pnlName.setLayout(new java.awt.BorderLayout(0, 4));

        lblName.setForeground(new java.awt.Color(0x0b1c30));
        lblName.setText("Tên cấu hình *");
        lblName.setPreferredSize(new java.awt.Dimension(542, 16));
        pnlName.add(lblName, java.awt.BorderLayout.NORTH);

        txtName.setBackground(new java.awt.Color(0xf8f9ff));
        txtName.setForeground(new java.awt.Color(0x0b1c30));
        txtName.setText("PC Gaming RTX 4070 Super - i7 14700K");
        pnlName.add(txtName, java.awt.BorderLayout.CENTER);
        pnlBuild.add(pnlName, java.awt.BorderLayout.CENTER);

        pnlNotes.setBackground(new java.awt.Color(0xffffff));
        pnlNotes.setPreferredSize(new java.awt.Dimension(542, 70));
        pnlNotes.setLayout(new java.awt.BorderLayout(0, 4));

        lblNotes.setForeground(new java.awt.Color(0x0b1c30));
        lblNotes.setText("Ghi chú");
        lblNotes.setPreferredSize(new java.awt.Dimension(542, 16));
        pnlNotes.add(lblNotes, java.awt.BorderLayout.NORTH);


        txtNotes.setBackground(new java.awt.Color(0xf8f9ff));
        txtNotes.setForeground(new java.awt.Color(0x0b1c30));
        txtNotes.setText("Khách yêu cầu lắp sẵn tản nhiệt nước AIO 240mm và cài Windows.");
        txtNotes.setRows(2);
        txtNotes.setLineWrap(true);
        txtNotes.setWrapStyleWord(true);
        scrollNotes.setViewportView(txtNotes);
        pnlNotes.add(scrollNotes, java.awt.BorderLayout.CENTER);
        pnlBuild.add(pnlNotes, java.awt.BorderLayout.SOUTH);
        pnlBody.add(pnlBuild, java.awt.BorderLayout.NORTH);

        pnlSummary.setBackground(new java.awt.Color(0xeff4ff));
        pnlSummary.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 9, 9, 9));
        pnlSummary.setLayout(new java.awt.BorderLayout(0, 6));

        pnlTotal.setBackground(new java.awt.Color(0xeff4ff));
        pnlTotal.setPreferredSize(new java.awt.Dimension(524, 22));
        pnlTotal.setLayout(new java.awt.BorderLayout(0, 0));

        lblSummary.setForeground(new java.awt.Color(0x0b1c30));
        lblSummary.setText("Tóm tắt linh kiện đã chọn (7 món)");
        pnlTotal.add(lblSummary, java.awt.BorderLayout.CENTER);

        lblTotal.setForeground(new java.awt.Color(0x00236f));
        lblTotal.setText("38.650.000 ₫");
        pnlTotal.add(lblTotal, java.awt.BorderLayout.EAST);
        pnlSummary.add(pnlTotal, java.awt.BorderLayout.NORTH);

        pnlParts.setBackground(new java.awt.Color(0xeff4ff));
        pnlParts.setLayout(new java.awt.GridLayout(2, 1, 0, 0));

        lblParts1.setForeground(new java.awt.Color(0x444651));
        lblParts1.setText("i7-14700K · Z790 Gaming · 32GB DDR5 · RTX 4070");
        pnlParts.add(lblParts1);

        lblParts2.setForeground(new java.awt.Color(0x444651));
        lblParts2.setText("Super · SSD 1TB NVMe · PSU 750W · Case ATX");
        pnlParts.add(lblParts2);
        pnlSummary.add(pnlParts, java.awt.BorderLayout.CENTER);
        pnlBody.add(pnlSummary, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(0xffffff));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 0, 0, 0));
        pnlFooter.setPreferredSize(new java.awt.Dimension(542, 39));
        pnlFooter.setLayout(new java.awt.BorderLayout(0, 0));

        pnlActions.setBackground(new java.awt.Color(0xffffff));
        pnlActions.setLayout(new java.awt.BorderLayout(8, 0));

        btnCancel.setForeground(new java.awt.Color(0x00236f));
        btnCancel.setText("Hủy");
        btnCancel.setPreferredSize(new java.awt.Dimension(60, 30));
        pnlActions.add(btnCancel, java.awt.BorderLayout.WEST);

        btnSave.setBackground(new java.awt.Color(0x00236f));
        btnSave.setForeground(new java.awt.Color(0xffffff));
        btnSave.setText("Lưu cấu hình");
        btnSave.setPreferredSize(new java.awt.Dimension(119, 30));
        pnlActions.add(btnSave, java.awt.BorderLayout.CENTER);
        pnlFooter.add(pnlActions, java.awt.BorderLayout.EAST);
        pnlBody.add(pnlFooter, java.awt.BorderLayout.SOUTH);
        scrollBody.setViewportView(pnlBody);
        pnlWindow.add(scrollBody, java.awt.BorderLayout.CENTER);
        getContentPane().add(pnlWindow, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnSave;
    private javax.swing.JComboBox<String> cboCustomer;
    private javax.swing.JLabel lblCode;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblNotes;
    private javax.swing.JLabel lblParts1;
    private javax.swing.JLabel lblParts2;
    private javax.swing.JLabel lblSummary;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlBuild;
    private javax.swing.JPanel pnlCode;
    private javax.swing.JPanel pnlCustomer;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlName;
    private javax.swing.JPanel pnlNotes;
    private javax.swing.JPanel pnlPair;
    private javax.swing.JPanel pnlParts;
    private javax.swing.JPanel pnlSummary;
    private javax.swing.JPanel pnlTotal;
    private javax.swing.JPanel pnlWindow;
    private javax.swing.JScrollPane scrollBody;
    private javax.swing.JScrollPane scrollNotes;
    private javax.swing.JTextArea txtNotes;
    private javax.swing.JTextField txtCode;
    private javax.swing.JTextField txtName;
    // End of variables declaration//GEN-END:variables
}
