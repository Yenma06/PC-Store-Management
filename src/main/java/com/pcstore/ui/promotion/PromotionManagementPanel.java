package com.pcstore.ui.promotion;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Khuyến mãi và voucher - M5 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class PromotionManagementPanel extends JPanel {
    public PromotionManagementPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("PromotionManagementPanel");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents
    public void openPromotionForm() {
        new com.pcstore.ui.promotion.dialog.PromotionFormDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
