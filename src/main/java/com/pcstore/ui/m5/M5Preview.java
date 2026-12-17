package com.pcstore.ui.m5;

import com.pcstore.config.AppSession;
import com.pcstore.ui.aftersales.WarrantyReturnPanel;
import com.pcstore.ui.aftersales.dialog.ReturnDetailDialog;
import com.pcstore.ui.aftersales.dialog.ReturnRequestDialog;
import com.pcstore.ui.aftersales.dialog.WarrantyDetailDialog;
import com.pcstore.ui.promotion.PromotionManagementPanel;
import com.pcstore.ui.promotion.dialog.PromotionFormDialog;
import com.pcstore.ui.report.ReportsPanel;
import com.pcstore.ui.storefront.CustomerPromotionPanel;
import com.pcstore.ui.storefront.CustomerReturnRequestDialog;
import com.pcstore.ui.storefront.CustomerWarrantyPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** NetBeans Run File entry point for the five M5 panels and five dialogs. */
public final class M5Preview {
    private M5Preview() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException error) {
                System.err.println(error.getMessage());
            }
            open();
        });
    }

    private static void open() {
        AppSession.startDesignSession();
        JFrame window = new JFrame("PC Store – M5 của Phước");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setMinimumSize(new Dimension(920, 590));
        window.setSize(1200, 760);

        JTabbedPane screens = new JTabbedPane();
        screens.addTab("Khuyến mãi và voucher", new PromotionManagementPanel());
        screens.addTab("Bảo hành và đổi trả", new WarrantyReturnPanel());
        screens.addTab("Báo cáo doanh thu", new ReportsPanel());
        screens.addTab("Ưu đãi phía khách", new CustomerPromotionPanel());
        screens.addTab("Bảo hành phía khách", new CustomerWarrantyPanel());
        window.add(screens, BorderLayout.CENTER);
        window.add(dialogChooser(window), BorderLayout.SOUTH);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private record PreviewDialog(String label, Supplier<JDialog> create) {
        @Override public String toString() { return label; }
    }

    private static JPanel dialogChooser(JFrame owner) {
        JComboBox<PreviewDialog> dialogs = new JComboBox<>(new PreviewDialog[]{
            new PreviewDialog("Thêm hoặc sửa khuyến mãi", () -> new PromotionFormDialog(owner)),
            new PreviewDialog("Chi tiết bảo hành", () -> new WarrantyDetailDialog(owner, Map.of(
                    "warranty_id", 1L, "warranty_code", "BH-MẪU", "product_name", "Sản phẩm mẫu",
                    "serial_number", "M5-001", "start_date", "2026-12-01", "end_date", "2027-12-01",
                    "status", "ACTIVE"))),
            new PreviewDialog("Tạo yêu cầu đổi trả", () -> new ReturnRequestDialog(owner)),
            new PreviewDialog("Chi tiết đổi trả", () -> new ReturnDetailDialog(owner, Map.of(
                    "return_id", 1L, "return_code", "DT-MẪU", "order_code", "ĐH-MẪU",
                    "customer_name", "Khách hàng mẫu", "status", "PENDING", "reason", "Yêu cầu mẫu"))),
            new PreviewDialog("Gửi yêu cầu đổi trả phía khách", () -> new CustomerReturnRequestDialog(owner, true))
        });
        JButton open = new JButton("Mở");
        open.addActionListener(event -> {
            if (dialogs.getSelectedItem() instanceof PreviewDialog selected) {
                selected.create().get().setVisible(true);
            }
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 8));
        JLabel dialogLabel = new JLabel("Cửa sổ con của M5");
        dialogLabel.setLabelFor(dialogs);
        footer.add(dialogLabel);
        footer.add(dialogs);
        footer.add(open);
        return footer;
    }
}
