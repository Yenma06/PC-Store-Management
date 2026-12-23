package com.pcstore.ui.product;

import com.pcstore.ui.pcbuilder.dialog.ComponentPickerDialog;
import com.pcstore.ui.pcbuilder.dialog.PCBuildSaveDialog;
import com.pcstore.ui.product.dialog.ProductDetailDialog;
import com.pcstore.ui.product.dialog.ProductFormDialog;
import java.awt.*;
import java.util.function.Function;
import javax.swing.*;
import static com.pcstore.ui.product.ProductManagementPreview.Page;
import static com.pcstore.ui.m2.Stitch.*;

/** Standalone M2 gallery. No SQL Server, login or production MainForm. */
public final class M2Preview {
    private final JFrame frame = new JFrame("PC Store • Xem trước 7 giao diện M2");
    private final CardLayout layout = new CardLayout();
    private final JPanel screens = new JPanel(layout);
    private final JMenuBar bar = new JMenuBar();
    private final ButtonGroup pages = new ButtonGroup();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new M2Preview().open());
    }

    private void open() {
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,OUTLINE));
        addPage("Sản phẩm", Page.PRODUCTS);
        addPage("Danh mục & thương hiệu", Page.CATALOG);
        addPage("Xây dựng PC", Page.BUILDER);
        bar.add(Box.createHorizontalGlue());
        addDialog("Thêm sản phẩm", ProductFormDialog::new);
        addDialog("Chi tiết sản phẩm", ProductDetailDialog::new);
        addDialog("Chọn linh kiện", ComponentPickerDialog::new);
        addDialog("Lưu cấu hình", PCBuildSaveDialog::new);
        frame.setJMenuBar(bar);
        frame.setContentPane(screens);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.pack();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(screen.width,frame.getWidth()), Math.min(screen.height,frame.getHeight()));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void addPage(String name, Page key) {
        screens.add(new ProductManagementPreview(key), key.name());
        JToggleButton tab = new JToggleButton(name);
        style(tab);
        pages.add(tab);
        tab.addItemListener(e -> {
            tab.setBackground(tab.isSelected() ? LOW : Color.WHITE);
            if (tab.isSelected()) layout.show(screens, key.name());
        });
        if (key==Page.CATALOG) tab.setSelected(true);
    }

    private void addDialog(String name, Function<Window, JDialog> factory) {
        JButton button = new JButton(name);
        style(button);
        button.addActionListener(e -> factory.apply(frame).setVisible(true));
    }

    private void style(AbstractButton button) {
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        button.setFont(LABEL);
        button.setForeground(PRIMARY);
        button.setBackground(Color.WHITE);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bar.add(button);
    }
}
