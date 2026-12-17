package com.pcstore.ui.aftersales;

import com.pcstore.service.AfterSalesService;
import com.pcstore.ui.aftersales.dialog.ReturnDetailDialog;
import com.pcstore.ui.aftersales.dialog.ReturnRequestDialog;
import com.pcstore.ui.aftersales.dialog.WarrantyDetailDialog;
import com.pcstore.ui.m5.M5View;
import java.util.List;
import java.util.Map;
import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Bảo hành và đổi trả - M5 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class WarrantyReturnPanel extends JPanel {
    private final AfterSalesService service = new AfterSalesService();
    private M5View.Rows warranties;
    private M5View.Rows returns;
    public WarrantyReturnPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("WarrantyReturnPanel");
        buildView();
    }



    private void buildView() {
        returns = new M5View.Rows(returnTable, new String[]{"Mã đổi trả", "Mã đơn", "Khách hàng", "Ngày yêu cầu", "Lý do", "Trạng thái"},
            "return_code", "order_code", "customer_name", "request_date", "reason", "status");
        warranties = new M5View.Rows(warrantyTable, new String[]{"Mã BH", "Khách hàng", "Sản phẩm", "Serial", "Bắt đầu", "Kết thúc", "Trạng thái"},
            "warranty_code", "customer_name", "product_name", "serial_number", "start_date", "end_date", "status");
        M5View.styleDesignerPage(pagePanel, pageTitle);
        M5View.styleToolbar(warrantyFilters);
        M5View.styleToolbar(returnFilters);
        M5View.styleCard(warrantyActions);
        M5View.styleCard(returnActions);
        M5View.stylePrimary(find);
        M5View.stylePrimary(addWarranty);
        M5View.stylePrimary(addReturn);
        find.addActionListener(event -> refreshWarranties());
        search.addActionListener(event -> refreshWarranties());
        addWarranty.addActionListener(event -> showWarranty(null));
        updateWarranty.addActionListener(event -> openWarrantyDetailDialog());
        loadReturns.addActionListener(event -> refreshReturns());
        addReturn.addActionListener(event -> openReturnRequestDialog());
        showReturn.addActionListener(event -> openReturnDetailDialog());
        feedback.addActionListener(event -> showFeedbackDraft());
        tabs.addChangeListener(event -> refreshSelectedTab());
        M5View.whenShown(this, this::refreshSelectedTab);
    }

    private void refreshSelectedTab() {
        if (tabs.getSelectedIndex() == 0) refreshWarranties(); else refreshReturns();
    }

    private void refreshWarranties() {
        if (!find.isEnabled()) return;
        String keyword = search.getText();
        warranties.showRows(List.of());
        M5View.run(warrantyStatus, "Đang tải phiếu bảo hành…", () -> service.warranties(keyword), result -> {
            warranties.showRows(result);
            warrantyStatus.setText(result.isEmpty() ? "Không tìm thấy phiếu bảo hành." : result.size() + " phiếu");
        }, find, addWarranty, updateWarranty);
    }

    private void refreshReturns() {
        if (!loadReturns.isEnabled()) return;
        returns.showRows(List.of());
        M5View.run(returnStatus, "Đang tải yêu cầu đổi trả…", service::returns, result -> {
            returns.showRows(result);
            returnStatus.setText(result.isEmpty() ? "Chưa có yêu cầu đổi trả." : result.size() + " yêu cầu");
        }, loadReturns, addReturn, showReturn);
    }

    private void showWarranty(Map<String, Object> selected) {
        WarrantyDetailDialog dialog = new WarrantyDetailDialog(SwingUtilities.getWindowAncestor(this), selected);
        dialog.setVisible(true);
        if (dialog.wasSaved()) refreshWarranties();
    }

    private void showFeedbackDraft() {
        JTextArea draft = new JTextArea(6, 35);
        draft.setLineWrap(true);
        draft.setWrapStyleWord(true);
        JPanel form = M5View.card(new JLabel("Bản nháp để chuyển cho cửa hàng. Nội dung không lưu vào hệ thống."),
                new JScrollPane(draft), null);
        Object[] actions = {"Sao chép", "Đóng"};
        int result = JOptionPane.showOptionDialog(this, form, "Soạn phản hồi", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, actions, actions[0]);
        if (result == 0 && !draft.getText().isBlank()) {
            draft.selectAll();
            draft.copy();
            returnStatus.setText("Đã sao chép bản nháp phản hồi.");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        warrantyPage = new javax.swing.JPanel();
        warrantyFilters = new javax.swing.JPanel();
        searchField = new javax.swing.JPanel();
        searchLabel = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        find = new javax.swing.JButton();
        addWarranty = new javax.swing.JButton();
        warrantyScroll = new javax.swing.JScrollPane();
        warrantyTable = new javax.swing.JTable();
        warrantyActions = new javax.swing.JPanel();
        updateWarranty = new javax.swing.JButton();
        warrantyStatus = new javax.swing.JLabel();
        returnPage = new javax.swing.JPanel();
        returnFilters = new javax.swing.JPanel();
        loadReturns = new javax.swing.JButton();
        addReturn = new javax.swing.JButton();
        returnScroll = new javax.swing.JScrollPane();
        returnTable = new javax.swing.JTable();
        returnActions = new javax.swing.JPanel();
        showReturn = new javax.swing.JButton();
        feedback = new javax.swing.JButton();
        returnStatus = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Bảo hành và đổi trả");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        warrantyPage.setLayout(new java.awt.BorderLayout(0, 8));
        warrantyFilters.setLayout(new java.awt.FlowLayout(0, 8, 5));
        searchField.setLayout(new java.awt.BorderLayout(0, 3));
        searchLabel.setText("Mã bảo hành, serial hoặc số điện thoại");
        searchField.add(searchLabel, java.awt.BorderLayout.NORTH);
        search.setColumns(18);
        searchField.add(search, java.awt.BorderLayout.CENTER);
        warrantyFilters.add(searchField);
        find.setText("Tra cứu");
        warrantyFilters.add(find);
        addWarranty.setText("Đăng ký bảo hành");
        warrantyFilters.add(addWarranty);
        warrantyPage.add(warrantyFilters, java.awt.BorderLayout.NORTH);
        warrantyTable.setModel(new javax.swing.table.DefaultTableModel(new Object[0][7],
                new String[] {"Mã BH", "Khách hàng", "Sản phẩm", "Serial", "Bắt đầu", "Kết thúc", "Trạng thái"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        warrantyTable.setRowHeight(29);
        warrantyTable.setFillsViewportHeight(true);
        warrantyScroll.setViewportView(warrantyTable);
        warrantyPage.add(warrantyScroll, java.awt.BorderLayout.CENTER);
        warrantyActions.setLayout(new java.awt.FlowLayout(0, 8, 5));
        updateWarranty.setText("Chi tiết / Cập nhật");
        warrantyActions.add(updateWarranty);
        warrantyStatus.setText(" ");
        warrantyActions.add(warrantyStatus);
        warrantyPage.add(warrantyActions, java.awt.BorderLayout.SOUTH);
        tabs.addTab("Phiếu bảo hành", warrantyPage);
        returnPage.setLayout(new java.awt.BorderLayout(0, 8));
        returnFilters.setLayout(new java.awt.FlowLayout(0, 8, 5));
        loadReturns.setText("Tải lại");
        returnFilters.add(loadReturns);
        addReturn.setText("Tạo yêu cầu đổi trả");
        returnFilters.add(addReturn);
        returnPage.add(returnFilters, java.awt.BorderLayout.NORTH);
        returnTable.setModel(new javax.swing.table.DefaultTableModel(new Object[0][6],
                new String[] {"Mã đổi trả", "Mã đơn", "Khách hàng", "Ngày yêu cầu", "Lý do", "Trạng thái"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        returnTable.setRowHeight(29);
        returnTable.setFillsViewportHeight(true);
        returnScroll.setViewportView(returnTable);
        returnPage.add(returnScroll, java.awt.BorderLayout.CENTER);
        returnActions.setLayout(new java.awt.FlowLayout(0, 8, 5));
        showReturn.setText("Chi tiết / Xử lý");
        returnActions.add(showReturn);
        feedback.setText("Soạn phản hồi");
        returnActions.add(feedback);
        returnStatus.setText(" ");
        returnActions.add(returnStatus);
        returnPage.add(returnActions, java.awt.BorderLayout.SOUTH);
        tabs.addTab("Yêu cầu đổi trả", returnPage);
        pagePanel.add(tabs, java.awt.BorderLayout.CENTER);
        add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents
    public void openWarrantyDetailDialog() {
        Map<String, Object> selected = warranties.selected();
        if (selected == null) {
            warrantyStatus.setText("Hãy chọn phiếu bảo hành.");
            return;
        }
        showWarranty(selected);
    }
    public void openReturnRequestDialog() {
        ReturnRequestDialog dialog = new ReturnRequestDialog(SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);
        if (dialog.wasSubmitted()) refreshReturns();
    }
    public void openReturnDetailDialog() {
        Map<String, Object> selected = returns.selected();
        if (selected == null) {
            returnStatus.setText("Hãy chọn một yêu cầu đổi trả.");
            return;
        }
        ReturnDetailDialog dialog = new ReturnDetailDialog(SwingUtilities.getWindowAncestor(this), selected);
        dialog.setVisible(true);
        if (dialog.wasSaved()) refreshReturns();
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addReturn;
    private javax.swing.JButton addWarranty;
    private javax.swing.JButton feedback;
    private javax.swing.JButton find;
    private javax.swing.JButton loadReturns;
    private javax.swing.JButton showReturn;
    private javax.swing.JButton updateWarranty;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel returnStatus;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JLabel warrantyStatus;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel returnActions;
    private javax.swing.JPanel returnFilters;
    private javax.swing.JPanel returnPage;
    private javax.swing.JPanel searchField;
    private javax.swing.JPanel warrantyActions;
    private javax.swing.JPanel warrantyFilters;
    private javax.swing.JPanel warrantyPage;
    private javax.swing.JScrollPane returnScroll;
    private javax.swing.JScrollPane warrantyScroll;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable returnTable;
    private javax.swing.JTable warrantyTable;
    private javax.swing.JTextField search;
    // End of variables declaration//GEN-END:variables
}
