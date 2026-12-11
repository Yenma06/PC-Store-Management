package com.pcstore.ui.sales.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;

/** Chi tiết đơn hàng - design this dialog in NetBeans GUI Builder. */
public class OrderDetailDialog extends JDialog {
    public OrderDetailDialog() {
        this((Window) null);
    }

    public OrderDetailDialog(Window owner) {
        super(owner, "Chi tiết đơn hàng", ModalityType.APPLICATION_MODAL);
        initComponents();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 420));
        setSize(820, 560);
        setLocationRelativeTo(owner);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        getContentPane().setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
