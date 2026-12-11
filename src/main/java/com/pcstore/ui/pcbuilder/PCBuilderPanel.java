package com.pcstore.ui.pcbuilder;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Xây dựng cấu hình PC - M2 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class PCBuilderPanel extends JPanel {
    public PCBuilderPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("PCBuilderPanel");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents
    public void openComponentPicker() {
        new com.pcstore.ui.pcbuilder.dialog.ComponentPickerDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }
    public void openSaveBuildDialog() {
        new com.pcstore.ui.pcbuilder.dialog.PCBuildSaveDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
