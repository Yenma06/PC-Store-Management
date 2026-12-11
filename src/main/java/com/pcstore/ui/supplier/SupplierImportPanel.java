package com.pcstore.ui.supplier;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Nhà cung cấp và nhập hàng - M4 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class SupplierImportPanel extends JPanel {
    public SupplierImportPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("SupplierImportPanel");
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        //GEN-BEGIN:initComponents
        setLayout(new BorderLayout());
        //GEN-END:initComponents
    }
    public void openSupplierForm() {
        new com.pcstore.ui.supplier.dialog.SupplierFormDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }
    public void openImportReceiptDialog() {
        new com.pcstore.ui.supplier.dialog.ImportReceiptDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
