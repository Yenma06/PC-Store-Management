package com.pcstore.ui.storefront;

import com.pcstore.service.PromotionService;
import com.pcstore.ui.m5.M5View;
import com.pcstore.ui.theme.UITheme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;

/** CustomerPromotionPanel – owner M5; design in NetBeans GUI Builder. */
public class CustomerPromotionPanel extends JPanel {
    private final PromotionService service = new PromotionService();
    private final GridLayout offerGrid = new GridLayout(0, 3, 12, 12);
    private final JPanel cards = new JPanel(offerGrid);
    public CustomerPromotionPanel() {
        initComponents();
        setName("CustomerPromotionPanel");
        buildView();
    }


    private void buildView() {
        M5View.styleDesignerPage(pagePanel, pageTitle);
        M5View.stylePrimary(load);
        cards.setOpaque(false);
        offerDeck.setBackground(UITheme.WORKSPACE);
        offerDeck.add(cards, BorderLayout.NORTH);
        offerScroll.setBorder(BorderFactory.createEmptyBorder());
        offerScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        offerScroll.getViewport().setBackground(UITheme.WORKSPACE);
        offerScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                int columns = Math.max(1, Math.min(3, offerScroll.getViewport().getWidth() / 275));
                if (columns != offerGrid.getColumns()) {
                    offerGrid.setColumns(columns);
                    cards.revalidate();
                }
            }
        });
        load.addActionListener(event -> refresh());
        M5View.whenShown(this, this::refresh);
    }

    private JPanel offerCard(Map<String, Object> offer) {
        boolean running = "RUNNING".equals(offer.get("promotion_phase"));
        String code = M5View.text(offer, "promotion_code");
        String discount = discount(offer);
        JLabel phase = new JLabel(running ? "Đang diễn ra" : "Sắp diễn ra");
        M5View.styleChip(phase);
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        header.setOpaque(false);
        header.add(phase);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JTextArea title = textArea(M5View.text(offer, "promotion_name"), 2, 20);
        title.setFont(UITheme.FONT_BOLD.deriveFont(16f));
        title.setForeground(M5View.NAVY);
        title.setAlignmentX(LEFT_ALIGNMENT);
        body.add(title);
        JLabel amount = new JLabel(discount);
        amount.setFont(UITheme.FONT_BOLD.deriveFont(21f));
        amount.setForeground(M5View.ACCENT);
        body.add(amount);
        String validity = M5View.dateTime(offer.get(running ? "end_at" : "start_at"));
        String minimum = money(offer.get("minimum_order_value"));
        JTextArea terms = textArea((running ? "Kết thúc: " : "Bắt đầu: ") + validity
                + "\nĐơn tối thiểu: " + minimum, 2, 20);
        terms.setAlignmentX(LEFT_ALIGNMENT);
        body.add(Box.createVerticalStrut(6));
        body.add(terms);

        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setOpaque(false);
        JLabel voucher = new JLabel(code.isBlank() ? "Ưu đãi không cần mã" : code);
        voucher.putClientProperty("html.disable", true);
        voucher.setToolTipText(code.isBlank() ? null : code);
        voucher.setFont(UITheme.FONT_BOLD);
        voucher.setForeground(M5View.NAVY);
        voucher.setBackground(UITheme.WORKSPACE);
        voucher.setOpaque(true);
        voucher.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createDashedBorder(M5View.ACCENT),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        footer.add(voucher, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 2));
        actions.setOpaque(false);
        JButton copy = new JButton(running ? "Sao chép mã" : "Chưa mở");
        if (running && !code.isBlank()) M5View.stylePrimary(copy);
        else M5View.styleSecondary(copy);
        copy.setEnabled(running && !code.isBlank());
        copy.addActionListener(event -> M5View.copyVoucher(code, status));
        JButton details = new JButton("Điều kiện");
        M5View.styleSecondary(details);
        details.addActionListener(event -> showConditions(offer));
        actions.add(copy);
        actions.add(details);
        footer.add(actions, BorderLayout.SOUTH);
        return M5View.card(header, body, footer);
    }

    private static JTextArea textArea(String value, int rows, int columns) {
        JTextArea area = new JTextArea(value, rows, columns);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UITheme.FONT);
        area.setForeground(UITheme.TEXT);
        return area;
    }

    private static String discount(Map<String, Object> offer) {
        Object value = offer.get("discount_value");
        if ("PERCENT".equals(offer.get("discount_type")) && value instanceof BigDecimal percent) {
            return "Giảm " + NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(percent) + "%";
        }
        return "Giảm " + money(value);
    }

    private static String money(Object value) {
        if (!(value instanceof Number number)) return "—";
        NumberFormat currency = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
        currency.setRoundingMode(RoundingMode.HALF_UP);
        return currency.format(number) + " ₫";
    }

    private void showConditions(Map<String, Object> offer) {
        String note = M5View.text(offer, "note");
        Object maximum = offer.get("maximum_discount");
        String message = maximum == null ? note : note + (note.isBlank() ? "" : "\n\n")
                + "Mức giảm tối đa: " + money(maximum);
        JTextArea contents = textArea(message.isBlank() ? "Chương trình chưa có ghi chú thêm." : message, 6, 35);
        contents.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(contents), "Điều kiện áp dụng", JOptionPane.PLAIN_MESSAGE);
    }

    private void refresh() {
        if (!load.isEnabled()) return;
        showOffers(List.of());
        M5View.run(status, "Đang tải ưu đãi…", service::customerOffers, rows -> {
            showOffers(rows);
            status.setText(rows.isEmpty() ? "Hiện chưa có ưu đãi đang diễn ra hoặc sắp mở." : rows.size() + " ưu đãi");
        }, load);
    }

    private void showOffers(List<Map<String, Object>> offers) {
        cards.removeAll();
        offers.forEach(offer -> cards.add(offerCard(offer)));
        cards.revalidate();
        cards.repaint();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        promotionContent = new javax.swing.JPanel();
        offerActions = new javax.swing.JPanel();
        load = new javax.swing.JButton();
        offerHint = new javax.swing.JLabel();
        offerScroll = new javax.swing.JScrollPane();
        offerDeck = new javax.swing.JPanel();
        status = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Khuyến mãi & Mã voucher hiện có");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        promotionContent.setLayout(new java.awt.BorderLayout(0, 8));
        offerActions.setLayout(new java.awt.FlowLayout(0, 8, 5));
        load.setText("Tải lại");
        offerActions.add(load);
        offerHint.setText("Xem điều kiện hoặc sao chép mã ngay trên thẻ ưu đãi.");
        offerActions.add(offerHint);
        promotionContent.add(offerActions, java.awt.BorderLayout.NORTH);
        offerDeck.setLayout(new java.awt.BorderLayout());
        offerScroll.setViewportView(offerDeck);
        promotionContent.add(offerScroll, java.awt.BorderLayout.CENTER);
        pagePanel.add(promotionContent, java.awt.BorderLayout.CENTER);
        status.setText(" ");
        pagePanel.add(status, java.awt.BorderLayout.SOUTH);
        add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton load;
    private javax.swing.JLabel offerHint;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel status;
    private javax.swing.JPanel offerActions;
    private javax.swing.JPanel offerDeck;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel promotionContent;
    private javax.swing.JScrollPane offerScroll;
    // End of variables declaration//GEN-END:variables
}
