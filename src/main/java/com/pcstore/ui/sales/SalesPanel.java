package com.pcstore.ui.sales;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Bán hàng POS - M3 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class SalesPanel extends JPanel {
    public SalesPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("SalesPanel");
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        //GEN-BEGIN:initComponents
        setLayout(new BorderLayout());
        //GEN-END:initComponents
    }
    public void openCheckoutDialog() {
        new com.pcstore.ui.sales.dialog.CheckoutDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }
    public void openInvoiceDialog() {
        new com.pcstore.ui.sales.dialog.InvoiceDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
