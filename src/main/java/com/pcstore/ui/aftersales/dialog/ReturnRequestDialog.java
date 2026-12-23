package com.pcstore.ui.aftersales.dialog;

import com.pcstore.ui.m5.M5View;
import com.pcstore.ui.m5.ReturnRequestView;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;

/** Tạo yêu cầu đổi trả - design this dialog in NetBeans GUI Builder. */
public class ReturnRequestDialog extends JDialog {
    private final ReturnRequestView request;
    public ReturnRequestDialog() {
        this((Window) null);
    }

    public ReturnRequestDialog(Window owner) {
        super(owner, "Tạo yêu cầu đổi trả", ModalityType.APPLICATION_MODAL);
        initComponents();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(560, 380));
        M5View.styleDialog(pagePanel, pageTitle, requestContent, requestActions);
        M5View.stylePrimary(send);
        request = new ReturnRequestView(this, false, order, requestType, reason, description,
                status, cancel, send, find, customerName);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean wasSubmitted() {
        return request.wasSubmitted();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        requestContent = new javax.swing.JPanel();
        requestOrder = new javax.swing.JPanel();
        orderField = new javax.swing.JPanel();
        orderLabel = new javax.swing.JLabel();
        order = new javax.swing.JTextField();
        find = new javax.swing.JButton();
        customerName = new javax.swing.JLabel();
        requestTypeField = new javax.swing.JPanel();
        requestTypeLabel = new javax.swing.JLabel();
        requestType = new javax.swing.JComboBox<>();
        requestDetails = new javax.swing.JPanel();
        reasonScrollField = new javax.swing.JPanel();
        reasonScrollLabel = new javax.swing.JLabel();
        reasonScroll = new javax.swing.JScrollPane();
        reason = new javax.swing.JTextArea();
        descriptionScrollField = new javax.swing.JPanel();
        descriptionScrollLabel = new javax.swing.JLabel();
        descriptionScroll = new javax.swing.JScrollPane();
        description = new javax.swing.JTextArea();
        requestActions = new javax.swing.JPanel();
        cancel = new javax.swing.JButton();
        send = new javax.swing.JButton();
        status = new javax.swing.JLabel();

        getContentPane().setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Tạo yêu cầu đổi trả");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        requestContent.setLayout(new java.awt.BorderLayout(0, 8));
        requestOrder.setLayout(new java.awt.FlowLayout(0, 8, 5));
        orderField.setLayout(new java.awt.BorderLayout(0, 3));
        orderLabel.setText("Mã đơn hàng");
        orderField.add(orderLabel, java.awt.BorderLayout.NORTH);
        order.setColumns(18);
        orderField.add(order, java.awt.BorderLayout.CENTER);
        requestOrder.add(orderField);
        find.setText("Tìm");
        requestOrder.add(find);
        customerName.setText(" ");
        requestOrder.add(customerName);
        requestTypeField.setLayout(new java.awt.BorderLayout(0, 3));
        requestTypeLabel.setText("Loại yêu cầu");
        requestTypeField.add(requestTypeLabel, java.awt.BorderLayout.NORTH);
        requestType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Chọn loại yêu cầu", "Đổi sản phẩm", "Trả hàng hoàn tiền"}));
        requestTypeField.add(requestType, java.awt.BorderLayout.CENTER);
        requestOrder.add(requestTypeField);
        requestContent.add(requestOrder, java.awt.BorderLayout.NORTH);
        requestDetails.setLayout(new java.awt.BorderLayout(0, 8));
        reasonScrollField.setLayout(new java.awt.BorderLayout(0, 3));
        reasonScrollLabel.setText("Lý do đổi trả");
        reasonScrollField.add(reasonScrollLabel, java.awt.BorderLayout.NORTH);
        reason.setRows(6);
        reason.setColumns(32);
        reason.setEditable(true);
        reason.setLineWrap(true);
        reason.setWrapStyleWord(true);
        reasonScroll.setViewportView(reason);
        reasonScrollField.add(reasonScroll, java.awt.BorderLayout.CENTER);
        requestDetails.add(reasonScrollField, java.awt.BorderLayout.CENTER);
        descriptionScrollField.setLayout(new java.awt.BorderLayout(0, 3));
        descriptionScrollLabel.setText("Ghi chú khi gửi");
        descriptionScrollField.add(descriptionScrollLabel, java.awt.BorderLayout.NORTH);
        description.setRows(3);
        description.setColumns(32);
        description.setEditable(true);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        descriptionScroll.setViewportView(description);
        descriptionScrollField.add(descriptionScroll, java.awt.BorderLayout.CENTER);
        requestDetails.add(descriptionScrollField, java.awt.BorderLayout.SOUTH);
        requestContent.add(requestDetails, java.awt.BorderLayout.CENTER);
        requestActions.setLayout(new java.awt.FlowLayout(0, 8, 5));
        cancel.setText("Hủy");
        requestActions.add(cancel);
        send.setText("Gửi yêu cầu");
        requestActions.add(send);
        requestContent.add(requestActions, java.awt.BorderLayout.SOUTH);
        pagePanel.add(requestContent, java.awt.BorderLayout.CENTER);
        status.setText(" ");
        pagePanel.add(status, java.awt.BorderLayout.SOUTH);
        getContentPane().add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cancel;
    private javax.swing.JButton find;
    private javax.swing.JButton send;
    private javax.swing.JComboBox<String> requestType;
    private javax.swing.JLabel customerName;
    private javax.swing.JLabel descriptionScrollLabel;
    private javax.swing.JLabel orderLabel;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel reasonScrollLabel;
    private javax.swing.JLabel requestTypeLabel;
    private javax.swing.JLabel status;
    private javax.swing.JPanel descriptionScrollField;
    private javax.swing.JPanel orderField;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel reasonScrollField;
    private javax.swing.JPanel requestActions;
    private javax.swing.JPanel requestContent;
    private javax.swing.JPanel requestDetails;
    private javax.swing.JPanel requestOrder;
    private javax.swing.JPanel requestTypeField;
    private javax.swing.JScrollPane descriptionScroll;
    private javax.swing.JScrollPane reasonScroll;
    private javax.swing.JTextArea description;
    private javax.swing.JTextArea reason;
    private javax.swing.JTextField order;
    // End of variables declaration//GEN-END:variables
}
