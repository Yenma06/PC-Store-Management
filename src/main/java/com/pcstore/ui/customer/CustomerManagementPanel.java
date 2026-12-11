package com.pcstore.ui.customer;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Quản lý khách hàng - M3 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class CustomerManagementPanel extends JPanel {
    public CustomerManagementPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("CustomerManagementPanel");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents
    public void openCustomerForm() {
        new com.pcstore.ui.customer.dialog.CustomerFormDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }
    public void openCustomerHistory() {
        new com.pcstore.ui.customer.dialog.CustomerHistoryDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
