package com.pcstore.ui.product.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;

/** Thêm / sửa sản phẩm - design this dialog in NetBeans GUI Builder. */
public class ProductFormDialog extends JDialog {
    public ProductFormDialog() {
        this((Window) null);
    }

    public ProductFormDialog(Window owner) {
        super(owner, "Thêm / sửa sản phẩm", ModalityType.APPLICATION_MODAL);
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
