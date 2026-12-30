package com.pcstore.ui.promotion.dialog;

import com.pcstore.service.PromotionService;
import com.pcstore.service.PromotionService.PromotionInput;
import com.pcstore.ui.m5.M5View;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Map;
import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;

/** Thêm / sửa khuyến mãi - design this dialog in NetBeans GUI Builder. */
public class PromotionFormDialog extends JDialog {
    private final PromotionService service = new PromotionService();
    private boolean saved;
    public PromotionFormDialog() {
        this((Window) null);
    }

    public PromotionFormDialog(Window owner) {
        this(owner, null);
    }

    public PromotionFormDialog(Window owner, Map<String, Object> promotion) {
        super(owner, "Thêm / sửa khuyến mãi", ModalityType.APPLICATION_MODAL);
        initComponents();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(620, 470));
        buildView(promotion);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean wasSaved() { return saved; }

    private void buildView(Map<String, Object> promotion) {
        Long id = promotion == null ? null : M5View.id(promotion, "promotion_id");
        if (promotion != null) {
            code.setText(M5View.text(promotion, "promotion_code"));
            name.setText(M5View.text(promotion, "promotion_name"));
            value.setText(M5View.text(promotion, "discount_value"));
            minimum.setText(M5View.text(promotion, "minimum_order_value"));
            maximum.setText(M5View.text(promotion, "maximum_discount"));
            note.setText(M5View.text(promotion, "note"));
            start.setText(M5View.dateTime(promotion.get("start_at")));
            end.setText(M5View.dateTime(promotion.get("end_at")));
            type.setSelectedIndex("FIXED".equals(promotion.get("discount_type")) ? 1 : 0);
            active.setSelected("ACTIVE".equals(promotion.get("status")));
        }
        M5View.styleDialog(pagePanel, pageTitle, promotionEditor, dialogActions);
        M5View.stylePrimary(save);
        pageTitle.setText(id == null ? "Tạo khuyến mãi" : "Sửa khuyến mãi");
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> save(id, save, cancel));
        getRootPane().setDefaultButton(save);
    }

    private void save(Long id, JButton save, JButton cancel) {
        PromotionInput input;
        try {
            input = new PromotionInput(code.getText(), name.getText(), type.getSelectedIndex() == 0 ? "PERCENT" : "FIXED",
                    new BigDecimal(value.getText().strip()), optionalAmount(minimum), optionalAmount(maximum),
                    LocalDateTime.parse(start.getText().strip(), M5View.DATE_TIME),
                    LocalDateTime.parse(end.getText().strip(), M5View.DATE_TIME), note.getText(), active.isSelected());
        } catch (NumberFormatException ex) {
            status.setText("Hãy nhập số tiền và giá trị giảm hợp lệ.");
            return;
        } catch (DateTimeParseException ex) {
            status.setText("Nhập thời gian theo định dạng yyyy-MM-dd HH:mm.");
            return;
        }
        M5View.run(status, "Đang lưu…", () -> service.savePromotion(id, input), result -> {
            saved = true;
            dispose();
        }, save, cancel);
    }

    private static BigDecimal optionalAmount(JTextField input) {
        return input.getText().isBlank() ? null : new BigDecimal(input.getText().strip());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        promotionEditor = new javax.swing.JPanel();
        fields = new javax.swing.JPanel();
        codeField = new javax.swing.JPanel();
        codeLabel = new javax.swing.JLabel();
        code = new javax.swing.JTextField();
        nameField = new javax.swing.JPanel();
        nameLabel = new javax.swing.JLabel();
        name = new javax.swing.JTextField();
        typeField = new javax.swing.JPanel();
        typeLabel = new javax.swing.JLabel();
        type = new javax.swing.JComboBox<>();
        valueField = new javax.swing.JPanel();
        valueLabel = new javax.swing.JLabel();
        value = new javax.swing.JTextField();
        minimumField = new javax.swing.JPanel();
        minimumLabel = new javax.swing.JLabel();
        minimum = new javax.swing.JTextField();
        maximumField = new javax.swing.JPanel();
        maximumLabel = new javax.swing.JLabel();
        maximum = new javax.swing.JTextField();
        startField = new javax.swing.JPanel();
        startLabel = new javax.swing.JLabel();
        start = new javax.swing.JTextField();
        endField = new javax.swing.JPanel();
        endLabel = new javax.swing.JLabel();
        end = new javax.swing.JTextField();
        noteScrollField = new javax.swing.JPanel();
        noteScrollLabel = new javax.swing.JLabel();
        noteScroll = new javax.swing.JScrollPane();
        note = new javax.swing.JTextArea();
        activeField = new javax.swing.JPanel();
        activeLabel = new javax.swing.JLabel();
        active = new javax.swing.JCheckBox();
        dialogActions = new javax.swing.JPanel();
        cancel = new javax.swing.JButton();
        save = new javax.swing.JButton();
        status = new javax.swing.JLabel();

        getContentPane().setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Tạo / sửa khuyến mãi");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        promotionEditor.setLayout(new java.awt.BorderLayout(0, 8));
        fields.setLayout(new java.awt.GridLayout(0, 2, 12, 8));
        codeField.setLayout(new java.awt.BorderLayout(0, 3));
        codeLabel.setText("Mã khuyến mãi");
        codeField.add(codeLabel, java.awt.BorderLayout.NORTH);
        code.setColumns(20);
        codeField.add(code, java.awt.BorderLayout.CENTER);
        fields.add(codeField);
        nameField.setLayout(new java.awt.BorderLayout(0, 3));
        nameLabel.setText("Tên chương trình");
        nameField.add(nameLabel, java.awt.BorderLayout.NORTH);
        name.setColumns(20);
        nameField.add(name, java.awt.BorderLayout.CENTER);
        fields.add(nameField);
        typeField.setLayout(new java.awt.BorderLayout(0, 3));
        typeLabel.setText("Loại giảm");
        typeField.add(typeLabel, java.awt.BorderLayout.NORTH);
        type.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Phần trăm (%)", "Số tiền (VND)"}));
        typeField.add(type, java.awt.BorderLayout.CENTER);
        fields.add(typeField);
        valueField.setLayout(new java.awt.BorderLayout(0, 3));
        valueLabel.setText("Giá trị giảm");
        valueField.add(valueLabel, java.awt.BorderLayout.NORTH);
        value.setColumns(12);
        valueField.add(value, java.awt.BorderLayout.CENTER);
        fields.add(valueField);
        minimumField.setLayout(new java.awt.BorderLayout(0, 3));
        minimumLabel.setText("Đơn tối thiểu (VND)");
        minimumField.add(minimumLabel, java.awt.BorderLayout.NORTH);
        minimum.setColumns(12);
        minimumField.add(minimum, java.awt.BorderLayout.CENTER);
        fields.add(minimumField);
        maximumField.setLayout(new java.awt.BorderLayout(0, 3));
        maximumLabel.setText("Giảm tối đa (VND)");
        maximumField.add(maximumLabel, java.awt.BorderLayout.NORTH);
        maximum.setColumns(12);
        maximumField.add(maximum, java.awt.BorderLayout.CENTER);
        fields.add(maximumField);
        startField.setLayout(new java.awt.BorderLayout(0, 3));
        startLabel.setText("Bắt đầu (yyyy-MM-dd HH:mm)");
        startField.add(startLabel, java.awt.BorderLayout.NORTH);
        start.setColumns(16);
        startField.add(start, java.awt.BorderLayout.CENTER);
        fields.add(startField);
        endField.setLayout(new java.awt.BorderLayout(0, 3));
        endLabel.setText("Kết thúc (yyyy-MM-dd HH:mm)");
        endField.add(endLabel, java.awt.BorderLayout.NORTH);
        end.setColumns(16);
        endField.add(end, java.awt.BorderLayout.CENTER);
        fields.add(endField);
        noteScrollField.setLayout(new java.awt.BorderLayout(0, 3));
        noteScrollLabel.setText("Ghi chú");
        noteScrollField.add(noteScrollLabel, java.awt.BorderLayout.NORTH);
        note.setRows(3);
        note.setColumns(22);
        note.setEditable(true);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        noteScroll.setViewportView(note);
        noteScrollField.add(noteScroll, java.awt.BorderLayout.CENTER);
        fields.add(noteScrollField);
        activeField.setLayout(new java.awt.BorderLayout(0, 3));
        activeLabel.setText("Trạng thái");
        activeField.add(activeLabel, java.awt.BorderLayout.NORTH);
        active.setText("Đang hoạt động");
        active.setSelected(true);
        activeField.add(active, java.awt.BorderLayout.CENTER);
        fields.add(activeField);
        promotionEditor.add(fields, java.awt.BorderLayout.CENTER);
        dialogActions.setLayout(new java.awt.FlowLayout(0, 8, 5));
        cancel.setText("Hủy");
        dialogActions.add(cancel);
        save.setText("Lưu khuyến mãi");
        dialogActions.add(save);
        promotionEditor.add(dialogActions, java.awt.BorderLayout.SOUTH);
        pagePanel.add(promotionEditor, java.awt.BorderLayout.CENTER);
        status.setText(" ");
        pagePanel.add(status, java.awt.BorderLayout.SOUTH);
        getContentPane().add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cancel;
    private javax.swing.JButton save;
    private javax.swing.JCheckBox active;
    private javax.swing.JComboBox<String> type;
    private javax.swing.JLabel activeLabel;
    private javax.swing.JLabel codeLabel;
    private javax.swing.JLabel endLabel;
    private javax.swing.JLabel maximumLabel;
    private javax.swing.JLabel minimumLabel;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JLabel noteScrollLabel;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel startLabel;
    private javax.swing.JLabel status;
    private javax.swing.JLabel typeLabel;
    private javax.swing.JLabel valueLabel;
    private javax.swing.JPanel activeField;
    private javax.swing.JPanel codeField;
    private javax.swing.JPanel dialogActions;
    private javax.swing.JPanel endField;
    private javax.swing.JPanel fields;
    private javax.swing.JPanel maximumField;
    private javax.swing.JPanel minimumField;
    private javax.swing.JPanel nameField;
    private javax.swing.JPanel noteScrollField;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel promotionEditor;
    private javax.swing.JPanel startField;
    private javax.swing.JPanel typeField;
    private javax.swing.JPanel valueField;
    private javax.swing.JScrollPane noteScroll;
    private javax.swing.JTextArea note;
    private javax.swing.JTextField code;
    private javax.swing.JTextField end;
    private javax.swing.JTextField maximum;
    private javax.swing.JTextField minimum;
    private javax.swing.JTextField name;
    private javax.swing.JTextField start;
    private javax.swing.JTextField value;
    // End of variables declaration//GEN-END:variables
}
