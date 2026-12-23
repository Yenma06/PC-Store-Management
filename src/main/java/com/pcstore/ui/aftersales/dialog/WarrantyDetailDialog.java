package com.pcstore.ui.aftersales.dialog;

import com.pcstore.service.AfterSalesService;
import com.pcstore.ui.m5.M5View;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;

/** Chi tiết bảo hành - design this dialog in NetBeans GUI Builder. */
public class WarrantyDetailDialog extends JDialog {
    private static final String[] STATES = {"ACTIVE", "REPAIRING", "EXPIRED", "CLOSED"};
    private final AfterSalesService service = new AfterSalesService();
    private boolean saved;
    public WarrantyDetailDialog() {
        this((Window) null);
    }

    public WarrantyDetailDialog(Window owner) {
        this(owner, null);
    }

    public WarrantyDetailDialog(Window owner, Map<String, Object> record) {
        super(owner, "Bảo hành", ModalityType.APPLICATION_MODAL);
        initComponents();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(620, 440));
        if (record == null) {
            modes.remove(detailsPage);
            M5View.styleDialog(pagePanel, pageTitle, registrationPage, registrationActions);
            pageTitle.setText("Đăng ký bảo hành");
            buildRegistration();
        } else {
            modes.remove(registrationPage);
            M5View.styleDialog(pagePanel, pageTitle, detailsPage, detailActions);
            pageTitle.setText("Chi tiết bảo hành");
            buildDetails(record);
        }
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean wasSaved() { return saved; }

    private void buildDetails(Map<String, Object> record) {
        warrantyCode.setText(M5View.text(record, "warranty_code"));
        productName.setText(M5View.text(record, "product_name"));
        serialNumber.setText(M5View.text(record, "serial_number"));
        coveragePeriod.setText(M5View.text(record, "start_date") + " – " + M5View.text(record, "end_date"));
        state.removeAllItems();
        for (String value : STATES) state.addItem(M5View.statusText(value));
        for (int index = 0; index < STATES.length; index++) {
            if (STATES[index].equals(record.get("status"))) state.setSelectedIndex(index);
        }
        detailNote.setText(M5View.text(record, "note"));
        M5View.stylePrimary(update);
        close.addActionListener(event -> dispose());
        update.addActionListener(event -> {
            String next = STATES[state.getSelectedIndex()];
            String message = detailNote.getText();
            long id = M5View.id(record, "warranty_id");
            M5View.run(status, "Đang cập nhật…", () -> {
                service.updateWarranty(id, next, message);
                return id;
            }, result -> finish(), update, close);
        });
    }

    private void buildRegistration() {
        start.setText(LocalDate.now().toString());
        M5View.stylePrimary(save);
        M5View.Rows items = new M5View.Rows(orderItemsTable, new String[]{"Mã đơn", "SKU", "Sản phẩm", "Số lượng"},
                "order_code", "sku", "product_name", "quantity");
        find.addActionListener(event -> {
            String search = order.getText();
            items.showRows(java.util.List.of());
            M5View.run(status, "Đang tìm đơn hàng…", () -> service.soldItems(search), rows -> {
                items.showRows(rows);
                status.setText(rows.isEmpty() ? "Không tìm thấy đơn đã thanh toán." : "Chọn dòng hàng cần bảo hành.");
            }, find, save);
        });
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> {
            Map<String, Object> item = items.selected();
            if (item == null || !order.getText().strip().equalsIgnoreCase(M5View.text(item, "order_code"))) {
                status.setText("Hãy tìm đơn và chọn dòng hàng cần bảo hành.");
                return;
            }
            try {
                LocalDate from = LocalDate.parse(start.getText().strip());
                LocalDate to = LocalDate.parse(end.getText().strip());
                long itemId = M5View.id(item, "order_item_id");
                String serialValue = serial.getText();
                String message = note.getText();
                M5View.run(status, "Đang tạo phiếu…",
                        () -> service.registerWarranty(itemId, serialValue, from, to, message),
                        result -> finish(), find, save, cancel);
            } catch (DateTimeParseException ex) {
                status.setText("Nhập ngày theo định dạng yyyy-MM-dd.");
            }
        });
    }

    private void finish() {
        saved = true;
        dispose();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        modes = new javax.swing.JTabbedPane();
        registrationPage = new javax.swing.JPanel();
        orderLookup = new javax.swing.JPanel();
        orderField = new javax.swing.JPanel();
        orderLabel = new javax.swing.JLabel();
        order = new javax.swing.JTextField();
        find = new javax.swing.JButton();
        orderItemsScroll = new javax.swing.JScrollPane();
        orderItemsTable = new javax.swing.JTable();
        registrationFooter = new javax.swing.JPanel();
        registrationFields = new javax.swing.JPanel();
        serialField = new javax.swing.JPanel();
        serialLabel = new javax.swing.JLabel();
        serial = new javax.swing.JTextField();
        registrationNoteScrollField = new javax.swing.JPanel();
        registrationNoteScrollLabel = new javax.swing.JLabel();
        registrationNoteScroll = new javax.swing.JScrollPane();
        note = new javax.swing.JTextArea();
        startField = new javax.swing.JPanel();
        startLabel = new javax.swing.JLabel();
        start = new javax.swing.JTextField();
        endField = new javax.swing.JPanel();
        endLabel = new javax.swing.JLabel();
        end = new javax.swing.JTextField();
        registrationActions = new javax.swing.JPanel();
        cancel = new javax.swing.JButton();
        save = new javax.swing.JButton();
        detailsPage = new javax.swing.JPanel();
        detailsFields = new javax.swing.JPanel();
        warrantyCodeField = new javax.swing.JPanel();
        warrantyCodeLabel = new javax.swing.JLabel();
        warrantyCode = new javax.swing.JLabel();
        productNameField = new javax.swing.JPanel();
        productNameLabel = new javax.swing.JLabel();
        productName = new javax.swing.JLabel();
        serialNumberField = new javax.swing.JPanel();
        serialNumberLabel = new javax.swing.JLabel();
        serialNumber = new javax.swing.JLabel();
        coveragePeriodField = new javax.swing.JPanel();
        coveragePeriodLabel = new javax.swing.JLabel();
        coveragePeriod = new javax.swing.JLabel();
        stateField = new javax.swing.JPanel();
        stateLabel = new javax.swing.JLabel();
        state = new javax.swing.JComboBox<>();
        detailNoteScrollField = new javax.swing.JPanel();
        detailNoteScrollLabel = new javax.swing.JLabel();
        detailNoteScroll = new javax.swing.JScrollPane();
        detailNote = new javax.swing.JTextArea();
        detailActions = new javax.swing.JPanel();
        close = new javax.swing.JButton();
        update = new javax.swing.JButton();
        status = new javax.swing.JLabel();

        getContentPane().setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Bảo hành");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        registrationPage.setLayout(new java.awt.BorderLayout(0, 8));
        orderLookup.setLayout(new java.awt.FlowLayout(0, 8, 5));
        orderField.setLayout(new java.awt.BorderLayout(0, 3));
        orderLabel.setText("Mã đơn hàng");
        orderField.add(orderLabel, java.awt.BorderLayout.NORTH);
        order.setColumns(15);
        orderField.add(order, java.awt.BorderLayout.CENTER);
        orderLookup.add(orderField);
        find.setText("Tìm dòng hàng");
        orderLookup.add(find);
        registrationPage.add(orderLookup, java.awt.BorderLayout.NORTH);
        orderItemsScroll.setPreferredSize(new java.awt.Dimension(580, 120));
        orderItemsTable.setModel(new javax.swing.table.DefaultTableModel(new Object[0][4],
                new String[] {"Mã đơn", "SKU", "Sản phẩm", "Số lượng"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        orderItemsTable.setRowHeight(29);
        orderItemsTable.setFillsViewportHeight(true);
        orderItemsScroll.setViewportView(orderItemsTable);
        registrationPage.add(orderItemsScroll, java.awt.BorderLayout.CENTER);
        registrationFooter.setLayout(new java.awt.BorderLayout(0, 8));
        registrationFields.setLayout(new java.awt.GridLayout(0, 2, 12, 8));
        serialField.setLayout(new java.awt.BorderLayout(0, 3));
        serialLabel.setText("Serial sản phẩm");
        serialField.add(serialLabel, java.awt.BorderLayout.NORTH);
        serial.setColumns(17);
        serialField.add(serial, java.awt.BorderLayout.CENTER);
        registrationFields.add(serialField);
        registrationNoteScrollField.setLayout(new java.awt.BorderLayout(0, 3));
        registrationNoteScrollLabel.setText("Ghi chú");
        registrationNoteScrollField.add(registrationNoteScrollLabel, java.awt.BorderLayout.NORTH);
        note.setRows(3);
        note.setColumns(22);
        note.setEditable(true);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        registrationNoteScroll.setViewportView(note);
        registrationNoteScrollField.add(registrationNoteScroll, java.awt.BorderLayout.CENTER);
        registrationFields.add(registrationNoteScrollField);
        startField.setLayout(new java.awt.BorderLayout(0, 3));
        startLabel.setText("Ngày bắt đầu (yyyy-MM-dd)");
        startField.add(startLabel, java.awt.BorderLayout.NORTH);
        start.setColumns(12);
        startField.add(start, java.awt.BorderLayout.CENTER);
        registrationFields.add(startField);
        endField.setLayout(new java.awt.BorderLayout(0, 3));
        endLabel.setText("Ngày kết thúc (yyyy-MM-dd)");
        endField.add(endLabel, java.awt.BorderLayout.NORTH);
        end.setColumns(12);
        endField.add(end, java.awt.BorderLayout.CENTER);
        registrationFields.add(endField);
        registrationFooter.add(registrationFields, java.awt.BorderLayout.CENTER);
        registrationActions.setLayout(new java.awt.FlowLayout(0, 8, 5));
        cancel.setText("Hủy");
        registrationActions.add(cancel);
        save.setText("Tạo phiếu");
        registrationActions.add(save);
        registrationFooter.add(registrationActions, java.awt.BorderLayout.SOUTH);
        registrationPage.add(registrationFooter, java.awt.BorderLayout.SOUTH);
        modes.addTab("Đăng ký", registrationPage);
        detailsPage.setLayout(new java.awt.BorderLayout(0, 8));
        detailsFields.setLayout(new java.awt.GridLayout(0, 2, 12, 8));
        warrantyCodeField.setLayout(new java.awt.BorderLayout(0, 3));
        warrantyCodeLabel.setText("Mã bảo hành");
        warrantyCodeField.add(warrantyCodeLabel, java.awt.BorderLayout.NORTH);
        warrantyCode.setText(" ");
        warrantyCodeField.add(warrantyCode, java.awt.BorderLayout.CENTER);
        detailsFields.add(warrantyCodeField);
        productNameField.setLayout(new java.awt.BorderLayout(0, 3));
        productNameLabel.setText("Sản phẩm");
        productNameField.add(productNameLabel, java.awt.BorderLayout.NORTH);
        productName.setText(" ");
        productNameField.add(productName, java.awt.BorderLayout.CENTER);
        detailsFields.add(productNameField);
        serialNumberField.setLayout(new java.awt.BorderLayout(0, 3));
        serialNumberLabel.setText("Serial");
        serialNumberField.add(serialNumberLabel, java.awt.BorderLayout.NORTH);
        serialNumber.setText(" ");
        serialNumberField.add(serialNumber, java.awt.BorderLayout.CENTER);
        detailsFields.add(serialNumberField);
        coveragePeriodField.setLayout(new java.awt.BorderLayout(0, 3));
        coveragePeriodLabel.setText("Thời hạn");
        coveragePeriodField.add(coveragePeriodLabel, java.awt.BorderLayout.NORTH);
        coveragePeriod.setText(" ");
        coveragePeriodField.add(coveragePeriod, java.awt.BorderLayout.CENTER);
        detailsFields.add(coveragePeriodField);
        stateField.setLayout(new java.awt.BorderLayout(0, 3));
        stateLabel.setText("Trạng thái bảo hành");
        stateField.add(stateLabel, java.awt.BorderLayout.NORTH);
        state.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Đang bảo hành", "Đang xử lý", "Hết hạn", "Hoàn tất"}));
        stateField.add(state, java.awt.BorderLayout.CENTER);
        detailsFields.add(stateField);
        detailNoteScrollField.setLayout(new java.awt.BorderLayout(0, 3));
        detailNoteScrollLabel.setText("Ghi chú bảo hành");
        detailNoteScrollField.add(detailNoteScrollLabel, java.awt.BorderLayout.NORTH);
        detailNote.setRows(3);
        detailNote.setColumns(22);
        detailNote.setEditable(true);
        detailNote.setLineWrap(true);
        detailNote.setWrapStyleWord(true);
        detailNoteScroll.setViewportView(detailNote);
        detailNoteScrollField.add(detailNoteScroll, java.awt.BorderLayout.CENTER);
        detailsFields.add(detailNoteScrollField);
        detailsPage.add(detailsFields, java.awt.BorderLayout.CENTER);
        detailActions.setLayout(new java.awt.FlowLayout(0, 8, 5));
        close.setText("Đóng");
        detailActions.add(close);
        update.setText("Cập nhật bảo hành");
        detailActions.add(update);
        detailsPage.add(detailActions, java.awt.BorderLayout.SOUTH);
        modes.addTab("Chi tiết", detailsPage);
        pagePanel.add(modes, java.awt.BorderLayout.CENTER);
        status.setText(" ");
        pagePanel.add(status, java.awt.BorderLayout.SOUTH);
        getContentPane().add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cancel;
    private javax.swing.JButton close;
    private javax.swing.JButton find;
    private javax.swing.JButton save;
    private javax.swing.JButton update;
    private javax.swing.JComboBox<String> state;
    private javax.swing.JLabel coveragePeriod;
    private javax.swing.JLabel coveragePeriodLabel;
    private javax.swing.JLabel detailNoteScrollLabel;
    private javax.swing.JLabel endLabel;
    private javax.swing.JLabel orderLabel;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel productName;
    private javax.swing.JLabel productNameLabel;
    private javax.swing.JLabel registrationNoteScrollLabel;
    private javax.swing.JLabel serialLabel;
    private javax.swing.JLabel serialNumber;
    private javax.swing.JLabel serialNumberLabel;
    private javax.swing.JLabel startLabel;
    private javax.swing.JLabel stateLabel;
    private javax.swing.JLabel status;
    private javax.swing.JLabel warrantyCode;
    private javax.swing.JLabel warrantyCodeLabel;
    private javax.swing.JPanel coveragePeriodField;
    private javax.swing.JPanel detailActions;
    private javax.swing.JPanel detailNoteScrollField;
    private javax.swing.JPanel detailsFields;
    private javax.swing.JPanel detailsPage;
    private javax.swing.JPanel endField;
    private javax.swing.JPanel orderField;
    private javax.swing.JPanel orderLookup;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel productNameField;
    private javax.swing.JPanel registrationActions;
    private javax.swing.JPanel registrationFields;
    private javax.swing.JPanel registrationFooter;
    private javax.swing.JPanel registrationNoteScrollField;
    private javax.swing.JPanel registrationPage;
    private javax.swing.JPanel serialField;
    private javax.swing.JPanel serialNumberField;
    private javax.swing.JPanel startField;
    private javax.swing.JPanel stateField;
    private javax.swing.JPanel warrantyCodeField;
    private javax.swing.JScrollPane detailNoteScroll;
    private javax.swing.JScrollPane orderItemsScroll;
    private javax.swing.JScrollPane registrationNoteScroll;
    private javax.swing.JTabbedPane modes;
    private javax.swing.JTable orderItemsTable;
    private javax.swing.JTextArea detailNote;
    private javax.swing.JTextArea note;
    private javax.swing.JTextField end;
    private javax.swing.JTextField order;
    private javax.swing.JTextField serial;
    private javax.swing.JTextField start;
    // End of variables declaration//GEN-END:variables
}
