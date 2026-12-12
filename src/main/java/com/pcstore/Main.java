package com.pcstore;

import com.pcstore.ui.auth.LoginForm;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("Không thể đặt Look & Feel hệ thống: " + ex.getMessage());
            }
            new LoginForm().setVisible(true);
        });
    }
}
