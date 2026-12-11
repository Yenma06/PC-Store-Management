package com.pcstore.ui.product;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Quản lý sản phẩm - M2 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class ProductManagementPanel extends JPanel {
    public ProductManagementPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("ProductManagementPanel");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents
    public void openProductForm() {
        new com.pcstore.ui.product.dialog.ProductFormDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }
    public void openProductDetail() {
        new com.pcstore.ui.product.dialog.ProductDetailDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
