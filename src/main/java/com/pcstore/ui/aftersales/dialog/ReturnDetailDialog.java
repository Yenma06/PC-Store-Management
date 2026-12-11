package com.pcstore.ui.aftersales.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;

/** Chi tiết yêu cầu đổi trả - design this dialog in NetBeans GUI Builder. */
public class ReturnDetailDialog extends JDialog {
    public ReturnDetailDialog() {
        this((Window) null);
    }

    public ReturnDetailDialog(Window owner) {
        super(owner, "Chi tiết yêu cầu đổi trả", ModalityType.APPLICATION_MODAL);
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
