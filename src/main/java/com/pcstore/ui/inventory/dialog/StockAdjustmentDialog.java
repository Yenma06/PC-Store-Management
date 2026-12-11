package com.pcstore.ui.inventory.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;

/** Điều chỉnh tồn kho - design this dialog in NetBeans GUI Builder. */
public class StockAdjustmentDialog extends JDialog {
    public StockAdjustmentDialog() {
        this((Window) null);
    }

    public StockAdjustmentDialog(Window owner) {
        super(owner, "Điều chỉnh tồn kho", ModalityType.APPLICATION_MODAL);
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
