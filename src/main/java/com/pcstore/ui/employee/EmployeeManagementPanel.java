package com.pcstore.ui.employee;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 * Quản lý nhân viên - M1 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class EmployeeManagementPanel extends JPanel {
    public EmployeeManagementPanel() {
        initComponents();
        setBackground(new Color(246, 248, 251));
        setName("EmployeeManagementPanel");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents
    public void openEmployeeForm() {
        new com.pcstore.ui.employee.dialog.EmployeeFormDialog(javax.swing.SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
