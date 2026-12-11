package com.pcstore.ui.inventory;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Quản lý kho - M4 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class InventoryPanel extends JPanel {
    public InventoryPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("InventoryPanel");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents
    public void openStockAdjustmentDialog() {
        new com.pcstore.ui.inventory.dialog.StockAdjustmentDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
