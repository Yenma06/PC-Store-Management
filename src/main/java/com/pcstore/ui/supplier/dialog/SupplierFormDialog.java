package com.pcstore.ui.supplier.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;

/** Thêm / sửa nhà cung cấp - design this dialog in NetBeans GUI Builder. */
public class SupplierFormDialog extends JDialog {
    public SupplierFormDialog() {
        this((Window) null);
    }

    public SupplierFormDialog(Window owner) {
        super(owner, "Thêm / sửa nhà cung cấp", ModalityType.APPLICATION_MODAL);
        initComponents();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 420));
        setSize(820, 560);
        setLocationRelativeTo(owner);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        //GEN-BEGIN:initComponents
        getContentPane().setLayout(new BorderLayout());
        //GEN-END:initComponents
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
