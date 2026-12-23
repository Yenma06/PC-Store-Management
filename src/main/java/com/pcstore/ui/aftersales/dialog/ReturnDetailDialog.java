package com.pcstore.ui.aftersales.dialog;

import com.pcstore.service.AfterSalesService;
import com.pcstore.ui.m5.M5View;
import java.util.Map;
import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;

/** Chi tiết yêu cầu đổi trả - design this dialog in NetBeans GUI Builder. */
public class ReturnDetailDialog extends JDialog {
    private enum Action { RECEIVE, APPROVE, REJECT, COMPLETE }
    private final AfterSalesService service = new AfterSalesService();
    private boolean saved;
    public ReturnDetailDialog() {
        this((Window) null);
    }

    public ReturnDetailDialog(Window owner) {
        this(owner, null);
    }

    public ReturnDetailDialog(Window owner, Map<String, Object> record) {
        super(owner, "Chi tiết yêu cầu đổi trả", ModalityType.APPLICATION_MODAL);
        initComponents();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(580, 380));
        buildView(record);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean wasSaved() { return saved; }

    private void buildView(Map<String, Object> record) {
        M5View.styleDialog(pagePanel, pageTitle, returnDetail, decisionButtons);
        close.addActionListener(event -> dispose());
        M5View.stylePrimary(approve);
        if (record == null) {
            requestFields.setVisible(false);
            receive.setVisible(false);
            reject.setVisible(false);
            approve.setVisible(false);
            complete.setVisible(false);
            status.setText("Hãy chọn một yêu cầu từ danh sách đổi trả.");
            return;
        }
        returnCode.setText(M5View.text(record, "return_code"));
        orderCode.setText(M5View.text(record, "order_code"));
        customerName.setText(M5View.text(record, "customer_name"));
        String state = M5View.text(record, "status");
        stateLabel.setText(M5View.statusText(state));
        M5View.styleChip(stateLabel);
        reason.setText(M5View.text(record, "reason"));
        note.setText(M5View.text(record, "note"));
        boolean canDecide = "PENDING".equals(state) || "RECEIVED".equals(state);
        boolean canComplete = "APPROVED".equals(state);
        note.setEditable(canDecide || canComplete);
        receive.setVisible("PENDING".equals(state));
        reject.setVisible(canDecide);
        approve.setVisible(canDecide);
        complete.setVisible(canComplete);
        M5View.stylePrimary(complete);
        long id = M5View.id(record, "return_id");
        receive.addActionListener(event -> update(id, Action.RECEIVE));
        reject.addActionListener(event -> update(id, Action.REJECT));
        approve.addActionListener(event -> update(id, Action.APPROVE));
        complete.addActionListener(event -> update(id, Action.COMPLETE));
    }

    private void update(long id, Action action) {
        String message = note.getText();
        M5View.run(status, "Đang cập nhật…", () -> {
            switch (action) {
                case RECEIVE -> service.receiveReturn(id, message);
                case APPROVE -> service.decideReturn(id, true, message);
                case REJECT -> service.decideReturn(id, false, message);
                case COMPLETE -> service.completeReturn(id, message);
            }
            return id;
        }, result -> {
            saved = true;
            dispose();
        }, receive, approve, reject, complete, close);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        returnDetail = new javax.swing.JPanel();
        requestFields = new javax.swing.JPanel();
        returnCodeField = new javax.swing.JPanel();
        returnCodeLabel = new javax.swing.JLabel();
        returnCode = new javax.swing.JLabel();
        orderCodeField = new javax.swing.JPanel();
        orderCodeLabel = new javax.swing.JLabel();
        orderCode = new javax.swing.JLabel();
        customerNameField = new javax.swing.JPanel();
        customerNameLabel = new javax.swing.JLabel();
        customerName = new javax.swing.JLabel();
        stateLabelField = new javax.swing.JPanel();
        stateLabelLabel = new javax.swing.JLabel();
        stateLabel = new javax.swing.JLabel();
        reasonScrollField = new javax.swing.JPanel();
        reasonScrollLabel = new javax.swing.JLabel();
        reasonScroll = new javax.swing.JScrollPane();
        reason = new javax.swing.JTextArea();
        noteScrollField = new javax.swing.JPanel();
        noteScrollLabel = new javax.swing.JLabel();
        noteScroll = new javax.swing.JScrollPane();
        note = new javax.swing.JTextArea();
        decisionButtons = new javax.swing.JPanel();
        close = new javax.swing.JButton();
        receive = new javax.swing.JButton();
        reject = new javax.swing.JButton();
        approve = new javax.swing.JButton();
        complete = new javax.swing.JButton();
        status = new javax.swing.JLabel();

        getContentPane().setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Chi tiết đổi trả");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        returnDetail.setLayout(new java.awt.BorderLayout(0, 8));
        requestFields.setLayout(new java.awt.GridLayout(0, 2, 12, 8));
        returnCodeField.setLayout(new java.awt.BorderLayout(0, 3));
        returnCodeLabel.setText("Mã đổi trả");
        returnCodeField.add(returnCodeLabel, java.awt.BorderLayout.NORTH);
        returnCode.setText(" ");
        returnCodeField.add(returnCode, java.awt.BorderLayout.CENTER);
        requestFields.add(returnCodeField);
        orderCodeField.setLayout(new java.awt.BorderLayout(0, 3));
        orderCodeLabel.setText("Mã đơn hàng");
        orderCodeField.add(orderCodeLabel, java.awt.BorderLayout.NORTH);
        orderCode.setText(" ");
        orderCodeField.add(orderCode, java.awt.BorderLayout.CENTER);
        requestFields.add(orderCodeField);
        customerNameField.setLayout(new java.awt.BorderLayout(0, 3));
        customerNameLabel.setText("Khách hàng");
        customerNameField.add(customerNameLabel, java.awt.BorderLayout.NORTH);
        customerName.setText(" ");
        customerNameField.add(customerName, java.awt.BorderLayout.CENTER);
        requestFields.add(customerNameField);
        stateLabelField.setLayout(new java.awt.BorderLayout(0, 3));
        stateLabelLabel.setText("Trạng thái");
        stateLabelField.add(stateLabelLabel, java.awt.BorderLayout.NORTH);
        stateLabel.setText(" ");
        stateLabelField.add(stateLabel, java.awt.BorderLayout.CENTER);
        requestFields.add(stateLabelField);
        reasonScrollField.setLayout(new java.awt.BorderLayout(0, 3));
        reasonScrollLabel.setText("Lý do đổi trả");
        reasonScrollField.add(reasonScrollLabel, java.awt.BorderLayout.NORTH);
        reason.setRows(4);
        reason.setColumns(24);
        reason.setEditable(false);
        reason.setLineWrap(true);
        reason.setWrapStyleWord(true);
        reasonScroll.setViewportView(reason);
        reasonScrollField.add(reasonScroll, java.awt.BorderLayout.CENTER);
        requestFields.add(reasonScrollField);
        noteScrollField.setLayout(new java.awt.BorderLayout(0, 3));
        noteScrollLabel.setText("Ghi chú xử lý");
        noteScrollField.add(noteScrollLabel, java.awt.BorderLayout.NORTH);
        note.setRows(4);
        note.setColumns(24);
        note.setEditable(true);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        noteScroll.setViewportView(note);
        noteScrollField.add(noteScroll, java.awt.BorderLayout.CENTER);
        requestFields.add(noteScrollField);
        returnDetail.add(requestFields, java.awt.BorderLayout.CENTER);
        decisionButtons.setLayout(new java.awt.FlowLayout(0, 8, 5));
        close.setText("Đóng");
        decisionButtons.add(close);
        receive.setText("Tiếp nhận");
        decisionButtons.add(receive);
        reject.setText("Từ chối");
        decisionButtons.add(reject);
        approve.setText("Duyệt yêu cầu");
        decisionButtons.add(approve);
        complete.setText("Hoàn tất");
        decisionButtons.add(complete);
        returnDetail.add(decisionButtons, java.awt.BorderLayout.SOUTH);
        pagePanel.add(returnDetail, java.awt.BorderLayout.CENTER);
        status.setText(" ");
        pagePanel.add(status, java.awt.BorderLayout.SOUTH);
        getContentPane().add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton approve;
    private javax.swing.JButton close;
    private javax.swing.JButton complete;
    private javax.swing.JButton receive;
    private javax.swing.JButton reject;
    private javax.swing.JLabel customerName;
    private javax.swing.JLabel customerNameLabel;
    private javax.swing.JLabel noteScrollLabel;
    private javax.swing.JLabel orderCode;
    private javax.swing.JLabel orderCodeLabel;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel reasonScrollLabel;
    private javax.swing.JLabel returnCode;
    private javax.swing.JLabel returnCodeLabel;
    private javax.swing.JLabel stateLabel;
    private javax.swing.JLabel stateLabelLabel;
    private javax.swing.JLabel status;
    private javax.swing.JPanel customerNameField;
    private javax.swing.JPanel decisionButtons;
    private javax.swing.JPanel noteScrollField;
    private javax.swing.JPanel orderCodeField;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel reasonScrollField;
    private javax.swing.JPanel requestFields;
    private javax.swing.JPanel returnCodeField;
    private javax.swing.JPanel returnDetail;
    private javax.swing.JPanel stateLabelField;
    private javax.swing.JScrollPane noteScroll;
    private javax.swing.JScrollPane reasonScroll;
    private javax.swing.JTextArea note;
    private javax.swing.JTextArea reason;
    // End of variables declaration//GEN-END:variables
}
