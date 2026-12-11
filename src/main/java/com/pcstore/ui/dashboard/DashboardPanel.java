package com.pcstore.ui.dashboard;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Tổng quan - M1 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class DashboardPanel extends JPanel {
    public DashboardPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("DashboardPanel");
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        //GEN-BEGIN:initComponents
        setLayout(new BorderLayout());
        //GEN-END:initComponents
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
