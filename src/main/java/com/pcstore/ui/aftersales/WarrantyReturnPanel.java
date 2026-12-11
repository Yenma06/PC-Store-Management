package com.pcstore.ui.aftersales;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Bảo hành và đổi trả - M5 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class WarrantyReturnPanel extends JPanel {
    public WarrantyReturnPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("WarrantyReturnPanel");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents
    public void openWarrantyDetailDialog() {
        new com.pcstore.ui.aftersales.dialog.WarrantyDetailDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }
    public void openReturnRequestDialog() {
        new com.pcstore.ui.aftersales.dialog.ReturnRequestDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }
    public void openReturnDetailDialog() {
        new com.pcstore.ui.aftersales.dialog.ReturnDetailDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
