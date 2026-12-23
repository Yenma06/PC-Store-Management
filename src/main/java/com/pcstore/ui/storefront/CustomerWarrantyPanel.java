package com.pcstore.ui.storefront;

import com.pcstore.config.AppSession;
import com.pcstore.service.AfterSalesService;
import com.pcstore.ui.m5.M5View;
import java.awt.Frame;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

import java.awt.BorderLayout;
import javax.swing.JPanel;

/** CustomerWarrantyPanel – owner M5; design in NetBeans GUI Builder. */
public class CustomerWarrantyPanel extends JPanel {
    private final AfterSalesService service = new AfterSalesService();
    private M5View.Rows warranties;
    public CustomerWarrantyPanel() {
        initComponents();
        setName("CustomerWarrantyPanel");
        buildView();
    }


    private void buildView() {
        warranties = new M5View.Rows(coverageTable, new String[]{"Mã bảo hành", "Mã đơn", "Sản phẩm", "Serial", "Bắt đầu", "Kết thúc", "Trạng thái"},
            "warranty_code", "order_code", "product_name", "serial_number", "start_date", "end_date", "status");
        M5View.styleDesignerPage(pagePanel, pageTitle);
        M5View.styleToolbar(coverageFilters);
        M5View.stylePrimary(find);
        M5View.stylePrimary(request);
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(coverageTable.getModel());
        coverageTable.setRowSorter(sorter);
        Runnable filter = () -> {
            String query = search.getText().strip();
            sorter.setRowFilter(query.isEmpty() ? null : RowFilter.regexFilter("(?iu)" + Pattern.quote(query), 0, 1, 3));
        };
        search.addActionListener(event -> filter.run());
        find.addActionListener(event -> filter.run());
        load.addActionListener(event -> refresh());
        request.addActionListener(event -> {
            var owner = SwingUtilities.getWindowAncestor(this);
            Frame frame = owner instanceof Frame window ? window : null;
            new CustomerReturnRequestDialog(frame, true).setVisible(true);
        });
        M5View.whenShown(this, this::refresh);
    }

    private void refresh() {
        warranties.showRows(List.of());
        if (!load.isEnabled()) return;
        if (!AppSession.isAuthenticated() || !AppSession.isCustomer()) {
            status.setText("Đăng nhập để xem bảo hành của bạn.");
            return;
        }
        long customerId = AppSession.getCustomerId();
        M5View.run(status, "Đang tải bảo hành…", service::customerWarranties, rows -> {
            if (!AppSession.isAuthenticated() || customerId != AppSession.getCustomerId()) return;
            warranties.showRows(rows);
            status.setText(rows.isEmpty() ? "Bạn chưa có phiếu bảo hành." : rows.size() + " phiếu bảo hành");
        }, load);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pagePanel = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        coverageContent = new javax.swing.JPanel();
        coverageFilters = new javax.swing.JPanel();
        searchField = new javax.swing.JPanel();
        searchLabel = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        find = new javax.swing.JButton();
        load = new javax.swing.JButton();
        request = new javax.swing.JButton();
        coverageScroll = new javax.swing.JScrollPane();
        coverageTable = new javax.swing.JTable();
        status = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());
        pagePanel.setLayout(new java.awt.BorderLayout(0, 12));
        pageTitle.setText("Tra cứu & Theo dõi bảo hành");
        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24));
        pagePanel.add(pageTitle, java.awt.BorderLayout.NORTH);
        coverageContent.setLayout(new java.awt.BorderLayout(0, 8));
        coverageFilters.setLayout(new java.awt.FlowLayout(0, 8, 5));
        searchField.setLayout(new java.awt.BorderLayout(0, 3));
        searchLabel.setText("Mã bảo hành, mã đơn hoặc serial");
        searchField.add(searchLabel, java.awt.BorderLayout.NORTH);
        search.setColumns(19);
        searchField.add(search, java.awt.BorderLayout.CENTER);
        coverageFilters.add(searchField);
        find.setText("Tra cứu");
        coverageFilters.add(find);
        load.setText("Tải lại");
        coverageFilters.add(load);
        request.setText("Gửi yêu cầu đổi trả");
        coverageFilters.add(request);
        coverageContent.add(coverageFilters, java.awt.BorderLayout.NORTH);
        coverageTable.setModel(new javax.swing.table.DefaultTableModel(new Object[0][7],
                new String[] {"Mã bảo hành", "Mã đơn", "Sản phẩm", "Serial", "Bắt đầu", "Kết thúc", "Trạng thái"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        coverageTable.setRowHeight(29);
        coverageTable.setFillsViewportHeight(true);
        coverageScroll.setViewportView(coverageTable);
        coverageContent.add(coverageScroll, java.awt.BorderLayout.CENTER);
        pagePanel.add(coverageContent, java.awt.BorderLayout.CENTER);
        status.setText(" ");
        pagePanel.add(status, java.awt.BorderLayout.SOUTH);
        add(pagePanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton find;
    private javax.swing.JButton load;
    private javax.swing.JButton request;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JLabel status;
    private javax.swing.JPanel coverageContent;
    private javax.swing.JPanel coverageFilters;
    private javax.swing.JPanel pagePanel;
    private javax.swing.JPanel searchField;
    private javax.swing.JScrollPane coverageScroll;
    private javax.swing.JTable coverageTable;
    private javax.swing.JTextField search;
    // End of variables declaration//GEN-END:variables
}
