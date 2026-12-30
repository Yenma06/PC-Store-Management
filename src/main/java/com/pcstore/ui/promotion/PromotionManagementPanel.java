package com.pcstore.ui.promotion;

import com.pcstore.service.PromotionService;
import com.pcstore.ui.m5.M5View;
import com.pcstore.ui.promotion.dialog.PromotionFormDialog;
import com.pcstore.ui.theme.UITheme;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Khuyến mãi và voucher - M5 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class PromotionManagementPanel extends JPanel {
    private final PromotionService service = new PromotionService();
    private M5View.Rows rows;

    public PromotionManagementPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("PromotionManagementPanel");
        buildView();
    }


    private void buildView() {
        rows = new M5View.Rows(promotionTable, new String[]{"Mã KM", "Tên chương trình", "Loại giảm", "Giá trị", "Đơn tối thiểu",
                "Mức tối đa", "Bắt đầu", "Kết thúc", "Trạng thái"},
            "promotion_code", "promotion_name", "discount_label", "discount_value", "minimum_order_value",
            "maximum_discount", "start_at", "end_at", "display_status");
        M5View.styleDesignerPage(pagePanel, pageTitle);
        M5View.stylePrimary(create);
        M5View.styleToolbar(toolbar);
        M5View.styleCard(promotionActions);
        metrics.removeAll();
        metrics.add(M5View.metric("Tổng chương trình", total, M5View.NAVY));
        metrics.add(M5View.metric("Đang diễn ra", ongoing, UITheme.SUCCESS));
        metrics.add(M5View.metric("Sắp diễn ra", upcoming, UITheme.WARNING));
        metrics.add(M5View.metric("Đã kết thúc", ended, UITheme.TEXT));
        updateMetrics(List.of());
        promotionTable.getColumnModel().getColumn(1).setPreferredWidth(210);
        promotionTable.getColumnModel().getColumn(4).setPreferredWidth(104);
        promotionTable.getColumnModel().getColumn(6).setPreferredWidth(148);
        promotionTable.getColumnModel().getColumn(7).setPreferredWidth(148);
        load.addActionListener(event -> refresh());
        keyword.addActionListener(event -> refresh());
        create.addActionListener(event -> openPromotionForm());
        edit.addActionListener(event -> editSelected());
        toggle.addActionListener(event -> toggleSelected());
        copyCode.setEnabled(false);
        promotionTable.getSelectionModel().addListSelectionListener(event -> {
            Map<String, Object> selected = rows.selected();
            copyCode.setEnabled(selected != null && !M5View.text(selected, "promotion_code").isBlank());
        });
        copyCode.addActionListener(event -> {
            Map<String, Object> selected = rows.selected();
            if (selected != null) M5View.copyVoucher(M5View.text(selected, "promotion_code"), status);
        });
        M5View.whenShown(this, this::refresh);
    }

    private void refresh() {
        if (!load.isEnabled()) return;
        String search = keyword.getText();
        boolean vouchersOnly = category.getSelectedIndex() == 1;
        int phaseIndex = phase.getSelectedIndex();
        int typeIndex = type.getSelectedIndex();
        rows.showRows(List.of());
        updateMetrics(List.of());
        M5View.run(status, "Đang tải khuyến mãi…", () -> service.searchPromotions(search, vouchersOnly, null),
                result -> {
                    updateMetrics(result);
                    String selectedPhase = phase.getItemAt(phaseIndex);
                    List<Map<String, Object>> filtered = result.stream()
                            .filter(item -> phaseIndex == 0 || selectedPhase.equals(displayStatus(item)))
                            .filter(item -> typeIndex == 0
                                    || (typeIndex == 1 ? "PERCENT" : "FIXED").equals(item.get("discount_type")))
                            .map(PromotionManagementPanel::displayRow)
                            .toList();
                    rows.showRows(filtered);
                    status.setText(filtered.isEmpty() ? "Không tìm thấy chương trình." : filtered.size() + " chương trình");
                }, load, create, edit, toggle);
    }

    private void updateMetrics(List<Map<String, Object>> result) {
        total.setText(Integer.toString(result.size()));
        ongoing.setText(Long.toString(count(result, "RUNNING")));
        upcoming.setText(Long.toString(count(result, "UPCOMING")));
        ended.setText(Long.toString(count(result, "ENDED")));
    }

    private static long count(List<Map<String, Object>> rows, String phase) {
        return rows.stream().filter(row -> phase.equals(row.get("promotion_phase"))).count();
    }

    private static Map<String, Object> displayRow(Map<String, Object> row) {
        Map<String, Object> displayed = new java.util.LinkedHashMap<>(row);
        displayed.put("display_status", displayStatus(row));
        displayed.put("discount_label", "PERCENT".equals(row.get("discount_type")) ? "Phần trăm" : "Số tiền");
        return displayed;
    }

    private static String displayStatus(Map<String, Object> row) {
        return switch (M5View.text(row, "promotion_phase")) {
            case "UPCOMING" -> "Sắp diễn ra";
            case "ENDED" -> "Đã kết thúc";
            case "RUNNING" -> "Đang diễn ra";
            default -> "Ngừng hoạt động";
        };
    }

    private void editSelected() {
        Map<String, Object> selected = rows.selected();
        if (selected == null) {
            status.setText("Hãy chọn chương trình cần sửa.");
            return;
        }
        showEditor(selected);
    }

    private void toggleSelected() {
        Map<String, Object> selected = rows.selected();
        if (selected == null) {
            status.setText("Hãy chọn chương trình cần đổi trạng thái.");
            return;
        }
        boolean active = !"ACTIVE".equals(selected.get("status"));
        long id = M5View.id(selected, "promotion_id");
        M5View.run(status, "Đang cập nhật…", () -> {
            service.setPromotionActive(id, active);
            return id;
        }, saved -> refresh(), load, create, edit, toggle);
    }

    private void showEditor(Map<String, Object> selected) {
        PromotionFormDialog dialog = new PromotionFormDialog(SwingUtilities.getWindowAncestor(this), selected);
        dialog.setVisible(true);
        if (dialog.wasSaved()) refresh();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        promotionContent = new javax.swing.JPanel();
        promotionFilters = new javax.swing.JPanel();
        metrics = new javax.swing.JPanel();
        total = new javax.swing.JLabel();
        ongoing = new javax.swing.JLabel();
        upcoming = new javax.swing.JLabel();
        ended = new javax.swing.JLabel();
        toolbar = new javax.swing.JPanel();
        keywordField = new javax.swing.JPanel();
        keywordLabel = new javax.swing.JLabel();
        keyword = new javax.swing.JTextField();
        category = new javax.swing.JComboBox<>();
        phase = new javax.swing.JComboBox<>();
        type = new javax.swing.JComboBox<>();
        load = new javax.swing.JButton();
        create = new javax.swing.JButton();
        promotionScroll = new javax.swing.JScrollPane();
        promotionTable = new javax.swing.JTable();
        promotionActions = new javax.swing.JPanel();
        copyCode = new javax.swing.JButton();
        edit = new javax.swing.JButton();
        toggle = new javax.swing.JButton();
        status = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Quản lý khuyến mãi");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        promotionContent.setLayout(new java.awt.BorderLayout(0, 8));
        promotionFilters.setLayout(new java.awt.BorderLayout(0, 8));
        metrics.setLayout(new java.awt.GridLayout(0, 4, 12, 8));
        total.setText("Tổng chương trình: 0");
        metrics.add(total);
        ongoing.setText("Đang diễn ra: 0");
        metrics.add(ongoing);
        upcoming.setText("Sắp diễn ra: 0");
        metrics.add(upcoming);
        ended.setText("Đã kết thúc: 0");
        metrics.add(ended);
        promotionFilters.add(metrics, java.awt.BorderLayout.NORTH);
        toolbar.setLayout(new java.awt.FlowLayout(0, 8, 5));
        keywordField.setLayout(new java.awt.BorderLayout(0, 3));
        keywordLabel.setText("Mã hoặc tên");
        keywordField.add(keywordLabel, java.awt.BorderLayout.NORTH);
        keyword.setColumns(15);
        keywordField.add(keyword, java.awt.BorderLayout.CENTER);
        toolbar.add(keywordField);
        category.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Chương trình khuyến mãi", "Mã voucher"}));
        toolbar.add(category);
        phase.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tất cả trạng thái", "Đang diễn ra", "Sắp diễn ra", "Đã kết thúc", "Ngừng hoạt động"}));
        toolbar.add(phase);
        type.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tất cả loại giảm", "Phần trăm", "Số tiền"}));
        toolbar.add(type);
        load.setText("Tìm / Tải lại");
        toolbar.add(load);
        create.setText("Tạo khuyến mãi");
        toolbar.add(create);
        promotionFilters.add(toolbar, java.awt.BorderLayout.SOUTH);
        promotionContent.add(promotionFilters, java.awt.BorderLayout.NORTH);
        promotionTable.setModel(new javax.swing.table.DefaultTableModel(new Object[0][9],
                new String[] {"Mã KM", "Tên chương trình", "Loại giảm", "Giá trị", "Đơn tối thiểu", "Mức tối đa", "Bắt đầu", "Kết thúc", "Trạng thái"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        promotionTable.setRowHeight(29);
        promotionTable.setFillsViewportHeight(true);
        promotionScroll.setViewportView(promotionTable);
        promotionContent.add(promotionScroll, java.awt.BorderLayout.CENTER);
        promotionActions.setLayout(new java.awt.FlowLayout(0, 8, 5));
        copyCode.setText("Sao chép mã");
        promotionActions.add(copyCode);
        edit.setText("Chỉnh sửa");
        promotionActions.add(edit);
        toggle.setText("Bật / Tắt");
        promotionActions.add(toggle);
        promotionContent.add(promotionActions, java.awt.BorderLayout.SOUTH);
        pagePanel.add(promotionContent, java.awt.BorderLayout.CENTER);
        status.setText(" ");
        pagePanel.add(status, java.awt.BorderLayout.SOUTH);
        add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents
    public void openPromotionForm() {
        showEditor(null);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton copyCode;
    private javax.swing.JButton create;
    private javax.swing.JButton edit;
    private javax.swing.JButton load;
    private javax.swing.JButton toggle;
    private javax.swing.JComboBox<String> category;
    private javax.swing.JComboBox<String> phase;
    private javax.swing.JComboBox<String> type;
    private javax.swing.JLabel ended;
    private javax.swing.JLabel keywordLabel;
    private javax.swing.JLabel ongoing;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel status;
    private javax.swing.JLabel total;
    private javax.swing.JLabel upcoming;
    private javax.swing.JPanel keywordField;
    private javax.swing.JPanel metrics;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel promotionActions;
    private javax.swing.JPanel promotionContent;
    private javax.swing.JPanel promotionFilters;
    private javax.swing.JPanel toolbar;
    private javax.swing.JScrollPane promotionScroll;
    private javax.swing.JTable promotionTable;
    private javax.swing.JTextField keyword;
    // End of variables declaration//GEN-END:variables
}
