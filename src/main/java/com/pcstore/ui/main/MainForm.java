package com.pcstore.ui.main;

import com.pcstore.config.AppSession;
import com.pcstore.ui.dashboard.DashboardPanel;
import com.pcstore.ui.employee.EmployeeManagementPanel;
import com.pcstore.ui.product.ProductManagementPanel;
import com.pcstore.ui.product.CatalogManagementPanel;
import com.pcstore.ui.pcbuilder.PCBuilderPanel;
import com.pcstore.ui.customer.CustomerManagementPanel;
import com.pcstore.ui.sales.SalesPanel;
import com.pcstore.ui.sales.OrderManagementPanel;
import com.pcstore.ui.inventory.InventoryPanel;
import com.pcstore.ui.inventory.StockHistoryPanel;
import com.pcstore.ui.supplier.SupplierImportPanel;
import com.pcstore.ui.promotion.PromotionManagementPanel;
import com.pcstore.ui.aftersales.WarrantyReturnPanel;
import com.pcstore.ui.report.ReportsPanel;
import com.pcstore.ui.dialog.AccountInfoDialog;
import com.pcstore.ui.dialog.ChangePasswordDialog;
import com.pcstore.ui.dialog.StoreInfoDialog;
import com.pcstore.ui.theme.UITheme;
import com.pcstore.ui.theme.NavIcon;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Shared application shell. Keep this file owned by M1.
 * M2-M5 must create content inside their own JPanel Forms and must not create another JFrame.
 */
public class MainForm extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel workspace = new JPanel(cardLayout);
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private final Map<String, String> pageTitles = new LinkedHashMap<>();
    private JLabel pageTitleLabel;
    private JLabel userNameLabel;
    private JLabel roleLabel;

    public MainForm() {
        super("PC STORE MANAGEMENT");
        buildWindow();
        registerPages();
        showPage("dashboard");
    }

    private void buildWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 760));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.WORKSPACE);
        getContentPane().add(buildSidebar(), BorderLayout.WEST);
        getContentPane().add(buildMainArea(), BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(238, 0));
        sidebar.setBackground(UITheme.NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 12, 14, 12));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("PC STORE");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brand.setBorder(BorderFactory.createEmptyBorder(4, 10, 2, 0));
        JLabel subtitle = new JLabel("MANAGEMENT SYSTEM");
        subtitle.setForeground(new Color(174, 192, 214));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 11, 22, 0));
        top.add(brand);
        top.add(subtitle);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        addMenuSection(menu, "TỔNG QUAN", new String[][]{
            {"dashboard", "Tổng quan"}
        });
        addMenuSection(menu, "Kinh doanh", new String[][]{
            {"sales", "Bán hàng"},
            {"orders", "Đơn hàng"},
            {"customers", "Khách hàng"}
        });
        addMenuSection(menu, "Sản phẩm", new String[][]{
            {"products", "Sản phẩm"},
            {"catalog", "Danh mục & thương hiệu"},
            {"pcbuilder", "Xây dựng PC"}
        });
        addMenuSection(menu, "Kho & nhà cung cấp", new String[][]{
            {"inventory", "Kho hàng"},
            {"stockHistory", "Lịch sử nhập/xuất"},
            {"supplierImport", "Nhà cung cấp & nhập hàng"}
        });
        addMenuSection(menu, "Dịch vụ", new String[][]{
            {"promotion", "Khuyến mãi & voucher"},
            {"warrantyReturns", "Bảo hành & đổi trả"},
            {"reports", "Báo cáo"},
            {"employees", "Nhân viên"}
        });

        JScrollPane menuScroll = new JScrollPane(menu);
        menuScroll.setBorder(null);
        menuScroll.setOpaque(false);
        menuScroll.getViewport().setOpaque(false);
        menuScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        menuScroll.getVerticalScrollBar().setUnitIncrement(16);

        JLabel footer = new JLabel("Java Swing  •  SQL Server");
        footer.setForeground(new Color(153, 171, 194));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footer.setBorder(BorderFactory.createEmptyBorder(14, 10, 0, 0));

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(menuScroll, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addMenuSection(JPanel menu, String title, String[][] items) {
        JLabel section = new JLabel(title.toUpperCase());
        section.setForeground(new Color(143, 164, 190));
        section.setFont(new Font("Segoe UI", Font.BOLD, 9));
        section.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 0));
        section.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(section);
        for (String[] item : items) {
            JButton button = new JButton(item[1]);
            button.setIcon(new NavIcon(item[0]));
            button.setIconTextGap(12);
            button.setName("nav_" + item[0]);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            button.setAlignmentX(LEFT_ALIGNMENT);
            UITheme.styleNavButton(button, false);
            button.addActionListener(e -> showPage(item[0]));
            navigationButtons.put(item[0], button);
            menu.add(button);
            menu.add(Box.createVerticalStrut(3));
        }
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.WORKSPACE);
        main.add(buildHeader(), BorderLayout.NORTH);
        workspace.setBackground(UITheme.WORKSPACE);
        main.add(workspace, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(12, 24, 12, 22)));
        pageTitleLabel = new JLabel("Tổng quan");
        pageTitleLabel.setForeground(UITheme.TEXT);
        pageTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        JButton accountButton = new JButton("Tài khoản  ▾");
        accountButton.setFont(UITheme.FONT_BOLD);
        accountButton.setForeground(UITheme.TEXT);
        accountButton.setBackground(Color.WHITE);
        accountButton.setFocusPainted(false);
        accountButton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        accountButton.addActionListener(e -> showAccountMenu(accountButton));

        JPanel userText = new JPanel();
        userText.setOpaque(false);
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
        userNameLabel = new JLabel(AppSession.getFullName());
        userNameLabel.setFont(UITheme.FONT_BOLD);
        userNameLabel.setForeground(UITheme.TEXT);
        roleLabel = new JLabel(roleText(AppSession.getRole()));
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLabel.setForeground(UITheme.MUTED);
        userText.add(userNameLabel);
        userText.add(roleLabel);

        JLabel avatar = new JLabel(initials(AppSession.getFullName()), SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(225, 237, 253));
        avatar.setForeground(UITheme.BLUE);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setMinimumSize(new Dimension(36, 36));

        JButton logout = new JButton("Đăng xuất");
        logout.setFont(UITheme.FONT);
        logout.setForeground(new Color(166, 55, 55));
        logout.setBackground(Color.WHITE);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 0));
        logout.addActionListener(e -> logout());

        right.add(avatar);
        right.add(Box.createHorizontalStrut(9));
        right.add(userText);
        right.add(Box.createHorizontalStrut(12));
        right.add(accountButton);
        right.add(Box.createHorizontalStrut(8));
        right.add(logout);
        header.add(pageTitleLabel, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void registerPages() {
        addPage("dashboard", "Tổng quan", new DashboardPanel(), "M1", "dashboard/DashboardPanel.java");
        addPage("employees", "Quản lý nhân viên", new EmployeeManagementPanel(), "M1", "employee/EmployeeManagementPanel.java");
        addPage("products", "Quản lý sản phẩm", new ProductManagementPanel(), "M2", "product/ProductManagementPanel.java");
        addPage("catalog", "Danh mục và thương hiệu", new CatalogManagementPanel(), "M2", "product/CatalogManagementPanel.java");
        addPage("pcbuilder", "Xây dựng cấu hình PC", new PCBuilderPanel(), "M2", "pcbuilder/PCBuilderPanel.java");
        addPage("customers", "Quản lý khách hàng", new CustomerManagementPanel(), "M3", "customer/CustomerManagementPanel.java");
        addPage("sales", "Bán hàng POS", new SalesPanel(), "M3", "sales/SalesPanel.java");
        addPage("orders", "Quản lý đơn hàng", new OrderManagementPanel(), "M3", "sales/OrderManagementPanel.java");
        addPage("inventory", "Quản lý kho", new InventoryPanel(), "M4", "inventory/InventoryPanel.java");
        addPage("stockHistory", "Lịch sử nhập/xuất", new StockHistoryPanel(), "M4", "inventory/StockHistoryPanel.java");
        addPage("supplierImport", "Nhà cung cấp và nhập hàng", new SupplierImportPanel(), "M4", "supplier/SupplierImportPanel.java");
        addPage("promotion", "Khuyến mãi và voucher", new PromotionManagementPanel(), "M5", "promotion/PromotionManagementPanel.java");
        addPage("warrantyReturns", "Bảo hành và đổi trả", new WarrantyReturnPanel(), "M5", "aftersales/WarrantyReturnPanel.java");
        addPage("reports", "Báo cáo và thống kê", new ReportsPanel(), "M5", "report/ReportsPanel.java");
    }

    private void addPage(String key, String title, JPanel page, String owner, String sourcePath) {
        pageTitles.put(key, title);
        page.setBackground(UITheme.WORKSPACE);
        page.setName(key + "Page");
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.WORKSPACE);
        card.add(page, BorderLayout.CENTER);
        if (page.getComponentCount() == 0) {
            JLabel hint = new JLabel("  " + owner + " • Mở " + sourcePath + " để thiết kế trang này trong NetBeans Design.");
            hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            hint.setForeground(UITheme.MUTED);
            hint.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            card.add(hint, BorderLayout.SOUTH);
            page.addContainerListener(new ContainerAdapter() {
                @Override public void componentAdded(ContainerEvent e) {
                    card.remove(hint);
                    card.revalidate();
                    card.repaint();
                    page.removeContainerListener(this);
                }
            });
        }
        workspace.add(card, key);
    }

    public void showPage(String key) {
        if (!pageTitles.containsKey(key)) return;
        cardLayout.show(workspace, key);
        pageTitleLabel.setText(pageTitles.get(key));
        navigationButtons.forEach((id, button) -> UITheme.styleNavButton(button, id.equals(key)));
    }

    private void showAccountMenu(java.awt.Component anchor) {
        javax.swing.JPopupMenu popup = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem info = new javax.swing.JMenuItem("Thông tin tài khoản");
        info.addActionListener(e -> new AccountInfoDialog(this).setVisible(true));
        javax.swing.JMenuItem password = new javax.swing.JMenuItem("Đổi mật khẩu");
        password.addActionListener(e -> new ChangePasswordDialog(this).setVisible(true));
        javax.swing.JMenuItem storeInfo = new javax.swing.JMenuItem("Thông tin cửa hàng và chính sách");
        storeInfo.addActionListener(e -> new StoreInfoDialog(this).setVisible(true));
        popup.add(info);
        popup.add(password);
        popup.addSeparator();
        popup.add(storeInfo);
        popup.show(anchor, 0, anchor.getHeight());
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Bạn muốn thoát khỏi phiên làm việc hiện tại?",
                "Xác nhận đăng xuất", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            AppSession.clear();
            JOptionPane.showMessageDialog(this,
                    "Phiên thiết kế đã kết thúc. M1 sẽ nối thao tác này với LoginForm sau khi hoàn thiện xác thực.",
                    "Thông tin", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }
    }

    private static String roleText(String role) {
        return switch (role == null ? "" : role) {
            case "ADMIN" -> "Quản trị viên";
            case "SALES" -> "Nhân viên bán hàng";
            case "WAREHOUSE" -> "Nhân viên kho";
            case "AFTERSALES" -> "Nhân viên hậu mãi";
            default -> "Chế độ thiết kế";
        };
    }

    private static String initials(String name) {
        if (name == null || name.isBlank()) return "PC";
        String[] parts = name.trim().split("\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[parts.length - 2].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
