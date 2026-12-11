package com.pcstore.ui.sales;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Quản lý đơn hàng - M3 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class OrderManagementPanel extends JPanel {
    public OrderManagementPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("OrderManagementPanel");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents
    public void openOrderDetailDialog() {
        new com.pcstore.ui.sales.dialog.OrderDetailDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
