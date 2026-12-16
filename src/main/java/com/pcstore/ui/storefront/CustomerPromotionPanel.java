package com.pcstore.ui.storefront;

import com.pcstore.service.PromotionService;
import com.pcstore.ui.m5.M5View;
import java.util.List;
import javax.swing.*;

import java.awt.BorderLayout;
import javax.swing.JPanel;

/** CustomerPromotionPanel – owner M5; design in NetBeans GUI Builder. */
public class CustomerPromotionPanel extends JPanel {
    private final PromotionService service = new PromotionService();
    private M5View.Rows offers;
    public CustomerPromotionPanel() {
        initComponents();
        setName("CustomerPromotionPanel");
        buildView();
    }


    private void buildView() {
        offers = new M5View.Rows(offerTable, new String[]{"Chương trình", "Mã voucher", "Loại giảm",
            "Mức giảm", "Đơn tối thiểu", "Kết thúc", "Trạng thái"},
            "promotion_name", "promotion_code", "discount_type", "discount_value", "minimum_order_value",
            "end_at", "promotion_phase");
        M5View.styleDesignerPage(pagePanel, pageTitle);
        M5View.stylePrimary(copyCode);
        copyCode.setEnabled(false);
        copyCode.addActionListener(event -> {
            var offer = offers.selected();
            if (canCopy(offer)) M5View.copyVoucher(M5View.text(offer, "promotion_code"), status);
        });
        offerTable.getSelectionModel().addListSelectionListener(event -> {
            var offer = offers.selected();
            copyCode.setEnabled(canCopy(offer));
            if (offer == null) {
                details.setText("");
                return;
            }
            String text = M5View.text(offer, "note");
            if ("UPCOMING".equals(offer.get("promotion_phase"))) {
                text += (text.isBlank() ? "" : "\n") + "Bắt đầu: " + M5View.dateTime(offer.get("start_at"));
            }
            if (offer.get("maximum_discount") != null) {
                text += (text.isBlank() ? "" : "\n") + "Mức giảm tối đa: "
                        + M5View.text(offer, "maximum_discount") + " VND";
            }
            details.setText(text);
            details.setCaretPosition(0);
        });
        load.addActionListener(event -> refresh());
        M5View.whenShown(this, this::refresh);
    }

    private static boolean canCopy(java.util.Map<String, Object> offer) {
        return offer != null && "RUNNING".equals(offer.get("promotion_phase"))
                && !M5View.text(offer, "promotion_code").isBlank();
    }

    private void refresh() {
        if (!load.isEnabled()) return;
        offers.showRows(List.of());
        M5View.run(status, "Đang tải ưu đãi…", service::customerOffers, rows -> {
            offers.showRows(rows);
            status.setText(rows.isEmpty() ? "Hiện chưa có ưu đãi đang diễn ra hoặc sắp mở." : rows.size() + " ưu đãi");
        }, load);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        promotionContent = new javax.swing.JPanel();
        offerActions = new javax.swing.JPanel();
        copyCode = new javax.swing.JButton();
        load = new javax.swing.JButton();
        offerHint = new javax.swing.JLabel();
        offerScroll = new javax.swing.JScrollPane();
        offerTable = new javax.swing.JTable();
        conditionScrollField = new javax.swing.JPanel();
        conditionScrollLabel = new javax.swing.JLabel();
        conditionScroll = new javax.swing.JScrollPane();
        details = new javax.swing.JTextArea();
        status = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Khuyến mãi & Mã voucher hiện có");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        promotionContent.setLayout(new java.awt.BorderLayout(0, 8));
        offerActions.setLayout(new java.awt.FlowLayout(0, 8, 5));
        copyCode.setText("Sao chép mã");
        offerActions.add(copyCode);
        load.setText("Tải lại");
        offerActions.add(load);
        offerHint.setText("Chọn ưu đãi để xem điều kiện áp dụng.");
        offerActions.add(offerHint);
        promotionContent.add(offerActions, java.awt.BorderLayout.NORTH);
        offerTable.setModel(new javax.swing.table.DefaultTableModel(new Object[0][7],
                new String[] {"Chương trình", "Mã voucher", "Loại giảm", "Mức giảm", "Đơn tối thiểu", "Kết thúc", "Trạng thái"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        offerTable.setRowHeight(29);
        offerTable.setFillsViewportHeight(true);
        offerScroll.setViewportView(offerTable);
        promotionContent.add(offerScroll, java.awt.BorderLayout.CENTER);
        conditionScrollField.setLayout(new java.awt.BorderLayout(0, 3));
        conditionScrollLabel.setText("Điều kiện áp dụng");
        conditionScrollField.add(conditionScrollLabel, java.awt.BorderLayout.NORTH);
        details.setRows(3);
        details.setColumns(25);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        conditionScroll.setViewportView(details);
        conditionScrollField.add(conditionScroll, java.awt.BorderLayout.CENTER);
        promotionContent.add(conditionScrollField, java.awt.BorderLayout.SOUTH);
        pagePanel.add(promotionContent, java.awt.BorderLayout.CENTER);
        status.setText(" ");
        pagePanel.add(status, java.awt.BorderLayout.SOUTH);
        add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton copyCode;
    private javax.swing.JButton load;
    private javax.swing.JLabel conditionScrollLabel;
    private javax.swing.JLabel offerHint;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel status;
    private javax.swing.JPanel conditionScrollField;
    private javax.swing.JPanel offerActions;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel promotionContent;
    private javax.swing.JScrollPane conditionScroll;
    private javax.swing.JScrollPane offerScroll;
    private javax.swing.JTable offerTable;
    private javax.swing.JTextArea details;
    // End of variables declaration//GEN-END:variables
}
