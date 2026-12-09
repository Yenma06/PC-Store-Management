package com.pcstore;

import com.pcstore.config.AppSession;
import com.pcstore.ui.main.MainForm;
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
            // Mở MainForm ở chế độ giao diện để nhóm có thể thiết kế trước khi hoàn thiện đăng nhập.
            // M1 sẽ thay điểm vào này bằng LoginForm sau khi hoàn thành F01.
            AppSession.startDesignSession();
            new MainForm().setVisible(true);
        });
    }
}
