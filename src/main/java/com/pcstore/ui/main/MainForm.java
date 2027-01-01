package com.pcstore.ui.main;

import com.pcstore.config.AppSession;
import com.pcstore.ui.auth.LoginForm;
import com.pcstore.ui.dashboard.DashboardPanel;
import com.pcstore.ui.employee.EmployeeManagementPanel;
import com.pcstore.ui.product.ProductManagementPanel;
import com.pcstore.ui.product.CatalogManagementPanel;
import com.pcstore.ui.pcbuilder.PCBuilderPanel;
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
import java.awt.Component;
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
import javax.swing.SwingConstants;

/**
 * JFrame shell cho nhân viên.
 * Bố cục tĩnh được quản lý bằng NetBeans GUI Builder; các trang nghiệp vụ
 * được đăng ký và điều hướng bằng CardLayout.
 */
public class MainForm extends JFrame {

    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private final Map<String, String> pageTitles = new LinkedHashMap<>();
    private DashboardPanel dashboardPanel;
    private EmployeeManagementPanel employeePanel;

    public MainForm() {
        initComponents();
        setMinimumSize(new Dimension(1180, 760));
        setSize(1440, 900);
        setLocationRelativeTo(null);

        configureShell();
        registerPages();
        showPage("dashboard");
    }

    private void configureShell() {
        setTitle("PC STORE MANAGEMENT");
        sidebarPanel.setBackground(UITheme.NAVY);
        menuPanel.setBackground(UITheme.NAVY);
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setIcon(new NavIcon("brand"));
        lblBrand.setIconTextGap(10);
        lblSubtitle.setForeground(new Color(190, 207, 235));
        lblSectionOverview.setForeground(new Color(170, 190, 220));
        lblSectionBusiness.setForeground(new Color(170, 190, 220));
        lblSectionProducts.setForeground(new Color(170, 190, 220));
        lblSectionWarehouse.setForeground(new Color(170, 190, 220));
        lblSectionServices.setForeground(new Color(170, 190, 220));
        lblSidebarFooter.setForeground(new Color(170, 190, 220));
        lblPageTitle.setForeground(UITheme.TEXT);
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(18, 12, 14, 12));
        brandPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 2, 0));
        lblSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 11, 22, 0));
        lblSidebarFooter.setBorder(BorderFactory.createEmptyBorder(14, 10, 0, 0));
        menuScroll.setBorder(null);
        menuScroll.setOpaque(false);
        menuScroll.getViewport().setOpaque(false);
        menuScroll.setHorizontalScrollBarPolicy(
                javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        menuScroll.getVerticalScrollBar().setUnitIncrement(16);

        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(12, 24, 12, 22)));
        lblAvatar.setHorizontalAlignment(SwingConstants.CENTER);
        lblAvatar.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        btnAccount.setFont(UITheme.FONT_BOLD);
        btnAccount.setText("Tài khoản");
        btnAccount.setIcon(new NavIcon("account"));
        btnAccount.setIconTextGap(8);
        btnAccount.setForeground(UITheme.TEXT);
        btnAccount.setBackground(Color.WHITE);
        btnAccount.setFocusPainted(false);
        btnAccount.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btnLogout.setFont(UITheme.FONT);
        btnLogout.setIcon(new NavIcon("logout"));
        btnLogout.setIconTextGap(7);
        btnLogout.setForeground(new Color(166, 55, 55));
        btnLogout.setBackground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 0));

        lblUserName.setText(AppSession.getFullName());
        lblRole.setText(roleText(AppSession.getRole()));
        lblAvatar.setText(initials(AppSession.getFullName()));

        configureNavButton("dashboard", btnDashboard);
        configureNavButton("sales", btnSales);
        configureNavButton("orders", btnOrders);
        configureNavButton("products", btnProducts);
        configureNavButton("catalog", btnCatalog);
        configureNavButton("pcbuilder", btnPcBuilder);
        configureNavButton("inventory", btnInventory);
        configureNavButton("stockHistory", btnStockHistory);
        configureNavButton("supplierImport", btnSupplierImport);
        configureNavButton("promotion", btnPromotion);
        configureNavButton("warrantyReturns", btnWarrantyReturns);
        configureNavButton("reports", btnReports);
        configureNavButton("employees", btnEmployees);
        btnEmployees.setVisible("ADMIN".equalsIgnoreCase(AppSession.getRole()));

        btnAccount.addActionListener(e -> showAccountMenu(btnAccount));
        btnLogout.addActionListener(e -> logout());
    }

    private void configureNavButton(String key, JButton button) {
        button.setName("nav_" + key);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setIcon(new NavIcon(key));
        button.setIconTextGap(12);
        UITheme.styleNavButton(button, false);
        button.addActionListener(e -> showPage(key));
        navigationButtons.put(key, button);
    }

    private void registerPages() {
        workspacePanel.removeAll();
        dashboardPanel = new DashboardPanel(this::showPage);
 
        addPage("dashboard", "Tổng quan", dashboardPanel, "M1",
                "dashboard/DashboardPanel.java");
        employeePanel = new EmployeeManagementPanel();
        addPage("employees", "Quản lý nhân viên",
                employeePanel, "M1",
                "employee/EmployeeManagementPanel.java");
        addPage("products", "Quản lý sản phẩm",
                new ProductManagementPanel(), "M2",
                "product/ProductManagementPanel.java");
        addPage("catalog", "Danh mục và thương hiệu",
                new CatalogManagementPanel(), "M2",
                "product/CatalogManagementPanel.java");
        addPage("pcbuilder", "Xây dựng cấu hình PC",
                new PCBuilderPanel(), "M2",
                "pcbuilder/PCBuilderPanel.java");
        addPage("sales", "Bán hàng POS",
                new SalesPanel(), "M3",
                "sales/SalesPanel.java");
        addPage("orders", "Quản lý đơn hàng",
                new OrderManagementPanel(), "M3",
                "sales/OrderManagementPanel.java");
        addPage("inventory", "Quản lý kho",
                new InventoryPanel(), "M4",
                "inventory/InventoryPanel.java");
        addPage("stockHistory", "Lịch sử nhập/xuất",
                new StockHistoryPanel(), "M4",
                "inventory/StockHistoryPanel.java");
        addPage("supplierImport", "Nhà cung cấp và nhập hàng",
                new SupplierImportPanel(), "M4",
                "supplier/SupplierImportPanel.java");
        addPage("promotion", "Khuyến mãi và voucher",
                new PromotionManagementPanel(), "M5",
                "promotion/PromotionManagementPanel.java");
        addPage("warrantyReturns", "Bảo hành và đổi trả",
                new WarrantyReturnPanel(), "M5",
                "aftersales/WarrantyReturnPanel.java");
        addPage("reports", "Báo cáo và thống kê",
                new ReportsPanel(), "M5",
                "report/ReportsPanel.java");
    }

    private void addPage(
            String key, String title, JPanel page, String owner, String sourcePath) {
        pageTitles.put(key, title);
        page.setBackground(UITheme.WORKSPACE);
        page.setName(key + "Page");

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.WORKSPACE);
        card.add(page, BorderLayout.CENTER);

        if (page.getComponentCount() == 0) {
            JLabel hint = new JLabel("  " + owner + " | Mở " + sourcePath
                    + " để thiết kế trang này trong NetBeans Design.");
            hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            hint.setForeground(UITheme.MUTED);
            hint.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            card.add(hint, BorderLayout.SOUTH);
            page.addContainerListener(new ContainerAdapter() {
                @Override
                public void componentAdded(ContainerEvent e) {
                    card.remove(hint);
                    card.revalidate();
                    card.repaint();
                    page.removeContainerListener(this);
                }
            });
        }

        workspacePanel.add(card, key);
    }

    /**
     * Selects a registered workspace card and synchronizes sidebar state.
     * Dashboard quick actions use this same route map.
     */
    public void showPage(String key) {
        if (key == null || !pageTitles.containsKey(key)) {
            return;
        }
        if ("employees".equals(key)
                && !"ADMIN".equalsIgnoreCase(AppSession.getRole())) {
            JOptionPane.showMessageDialog(this,
                    "Chỉ quản trị viên mới được truy cập chức năng quản lý nhân viên.",
                    "Không đủ quyền", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ((CardLayout) workspacePanel.getLayout()).show(workspacePanel, key);
        if ("employees".equals(key)) employeePanel.refreshData();
        lblPageTitle.setText(pageTitles.get(key));
        navigationButtons.forEach((id, button) ->
                UITheme.styleNavButton(button, id.equals(key)));

        if ("dashboard".equals(key) && dashboardPanel != null) {
            dashboardPanel.refreshData();
        }

        workspacePanel.revalidate();
        workspacePanel.repaint();
    }

    private void showAccountMenu(Component anchor) {
        javax.swing.JPopupMenu popup = new javax.swing.JPopupMenu();

        javax.swing.JMenuItem info = new javax.swing.JMenuItem("Thông tin tài khoản");
        info.addActionListener(e -> new AccountInfoDialog(this).setVisible(true));

        javax.swing.JMenuItem password = new javax.swing.JMenuItem("Đổi mật khẩu");
        password.addActionListener(e -> new ChangePasswordDialog(this).setVisible(true));

        javax.swing.JMenuItem storeInfo =
                new javax.swing.JMenuItem("Thông tin cửa hàng và chính sách");
        storeInfo.addActionListener(e -> new StoreInfoDialog(this).setVisible(true));

        popup.add(info);
        popup.add(password);
        popup.addSeparator();
        popup.add(storeInfo);
        popup.show(anchor, 0, anchor.getHeight());
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Bạn muốn thoát khỏi phiên làm việc hiện tại?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            AppSession.clear();
            dispose();
            new LoginForm().setVisible(true);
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
        if (name == null || name.isBlank()) {
            return "PC";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[parts.length - 2].substring(0, 1)
                + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
    

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        sidebarPanel = new javax.swing.JPanel();
        brandPanel = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        menuScroll = new javax.swing.JScrollPane();
        menuPanel = new javax.swing.JPanel();
        lblSectionOverview = new javax.swing.JLabel();
        btnDashboard = new javax.swing.JButton();
        lblSectionBusiness = new javax.swing.JLabel();
        btnSales = new javax.swing.JButton();
        btnOrders = new javax.swing.JButton();
        lblSectionProducts = new javax.swing.JLabel();
        btnProducts = new javax.swing.JButton();
        btnCatalog = new javax.swing.JButton();
        btnPcBuilder = new javax.swing.JButton();
        lblSectionWarehouse = new javax.swing.JLabel();
        btnInventory = new javax.swing.JButton();
        btnStockHistory = new javax.swing.JButton();
        btnSupplierImport = new javax.swing.JButton();
        lblSectionServices = new javax.swing.JLabel();
        btnPromotion = new javax.swing.JButton();
        btnWarrantyReturns = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        btnEmployees = new javax.swing.JButton();
        lblSidebarFooter = new javax.swing.JLabel();
        mainAreaPanel = new javax.swing.JPanel();
        headerPanel = new javax.swing.JPanel();
        lblPageTitle = new javax.swing.JLabel();
        headerActionsPanel = new javax.swing.JPanel();
        lblAvatar = new javax.swing.JLabel();
        userInfoPanel = new javax.swing.JPanel();
        lblUserName = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        btnAccount = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        workspacePanel = new javax.swing.JPanel();
        workspacePlaceholderPanel = new javax.swing.JPanel();
        lblWorkspaceHint = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("PC STORE MANAGEMENT");

        mainPanel.setBackground(new java.awt.Color(246, 248, 251));
        mainPanel.setLayout(new java.awt.BorderLayout());

        sidebarPanel.setBackground(new java.awt.Color(20, 35, 59));
        sidebarPanel.setPreferredSize(new java.awt.Dimension(238, 0));
        sidebarPanel.setLayout(new java.awt.BorderLayout());

        brandPanel.setOpaque(false);
        brandPanel.setLayout(new javax.swing.BoxLayout(brandPanel, javax.swing.BoxLayout.Y_AXIS));
        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 22));
        lblBrand.setForeground(new java.awt.Color(255, 255, 255));
        lblBrand.setText("PC STORE");
        brandPanel.add(lblBrand);
        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 9));
        lblSubtitle.setForeground(new java.awt.Color(174, 192, 214));
        lblSubtitle.setText("MANAGEMENT SYSTEM");
        brandPanel.add(lblSubtitle);
        sidebarPanel.add(brandPanel, java.awt.BorderLayout.NORTH);

        menuScroll.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new javax.swing.BoxLayout(menuPanel, javax.swing.BoxLayout.Y_AXIS));
        lblSectionOverview.setFont(new java.awt.Font("Segoe UI", 1, 9));
        lblSectionOverview.setForeground(new java.awt.Color(143, 164, 190));
        lblSectionOverview.setText("TỔNG QUAN");
        menuPanel.add(lblSectionOverview);
        btnDashboard.setText("Tổng quan");
        menuPanel.add(btnDashboard);
        lblSectionBusiness.setFont(new java.awt.Font("Segoe UI", 1, 9));
        lblSectionBusiness.setForeground(new java.awt.Color(143, 164, 190));
        lblSectionBusiness.setText("KINH DOANH");
        menuPanel.add(lblSectionBusiness);
        btnSales.setText("Bán hàng");
        menuPanel.add(btnSales);
        btnOrders.setText("Đơn hàng");
        menuPanel.add(btnOrders);
        lblSectionProducts.setFont(new java.awt.Font("Segoe UI", 1, 9));
        lblSectionProducts.setForeground(new java.awt.Color(143, 164, 190));
        lblSectionProducts.setText("SẢN PHẨM");
        menuPanel.add(lblSectionProducts);
        btnProducts.setText("Sản phẩm");
        menuPanel.add(btnProducts);
        btnCatalog.setText("Danh mục & thương hiệu");
        menuPanel.add(btnCatalog);
        btnPcBuilder.setText("Xây dựng PC");
        menuPanel.add(btnPcBuilder);
        lblSectionWarehouse.setFont(new java.awt.Font("Segoe UI", 1, 9));
        lblSectionWarehouse.setForeground(new java.awt.Color(143, 164, 190));
        lblSectionWarehouse.setText("KHO & NHÀ CUNG CẤP");
        menuPanel.add(lblSectionWarehouse);
        btnInventory.setText("Kho hàng");
        menuPanel.add(btnInventory);
        btnStockHistory.setText("Lịch sử nhập/xuất");
        menuPanel.add(btnStockHistory);
        btnSupplierImport.setText("Nhà cung cấp & nhập hàng");
        menuPanel.add(btnSupplierImport);
        lblSectionServices.setFont(new java.awt.Font("Segoe UI", 1, 9));
        lblSectionServices.setForeground(new java.awt.Color(143, 164, 190));
        lblSectionServices.setText("DỊCH VỤ");
        menuPanel.add(lblSectionServices);
        btnPromotion.setText("Khuyến mãi & voucher");
        menuPanel.add(btnPromotion);
        btnWarrantyReturns.setText("Bảo hành & đổi trả");
        menuPanel.add(btnWarrantyReturns);
        btnReports.setText("Báo cáo");
        menuPanel.add(btnReports);
        btnEmployees.setText("Nhân viên");
        menuPanel.add(btnEmployees);
        menuScroll.setViewportView(menuPanel);
        sidebarPanel.add(menuScroll, java.awt.BorderLayout.CENTER);
        lblSidebarFooter.setForeground(new java.awt.Color(153, 171, 194));
        lblSidebarFooter.setText("Java Swing | SQL Server");
        sidebarPanel.add(lblSidebarFooter, java.awt.BorderLayout.SOUTH);

        mainAreaPanel.setBackground(new java.awt.Color(246, 248, 251));
        mainAreaPanel.setLayout(new java.awt.BorderLayout());
        headerPanel.setBackground(java.awt.Color.WHITE);
        headerPanel.setLayout(new java.awt.BorderLayout());
        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 19));
        lblPageTitle.setForeground(new java.awt.Color(35, 47, 62));
        lblPageTitle.setText("Tổng quan");
        headerPanel.add(lblPageTitle, java.awt.BorderLayout.WEST);
        headerActionsPanel.setOpaque(false);
        headerActionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 12, 0));
        lblAvatar.setBackground(new java.awt.Color(225, 237, 253));
        lblAvatar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblAvatar.setForeground(new java.awt.Color(45, 105, 190));
        lblAvatar.setOpaque(true);
        lblAvatar.setPreferredSize(new java.awt.Dimension(36, 36));
        lblAvatar.setText("PC");
        headerActionsPanel.add(lblAvatar);
        userInfoPanel.setOpaque(false);
        userInfoPanel.setLayout(new javax.swing.BoxLayout(userInfoPanel, javax.swing.BoxLayout.Y_AXIS));
        lblUserName.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblUserName.setForeground(new java.awt.Color(35, 47, 62));
        lblUserName.setText("Chế độ thiết kế");
        userInfoPanel.add(lblUserName);
        lblRole.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblRole.setForeground(new java.awt.Color(111, 125, 144));
        lblRole.setText("Quản trị viên");
        userInfoPanel.add(lblRole);
        headerActionsPanel.add(userInfoPanel);
        btnAccount.setText("Tài khoản");
        headerActionsPanel.add(btnAccount);
        btnLogout.setText("Đăng xuất");
        headerActionsPanel.add(btnLogout);
        headerPanel.add(headerActionsPanel, java.awt.BorderLayout.EAST);
        mainAreaPanel.add(headerPanel, java.awt.BorderLayout.NORTH);

        workspacePanel.setBackground(new java.awt.Color(246, 248, 251));
        workspacePanel.setLayout(new java.awt.CardLayout());
        workspacePlaceholderPanel.setBackground(new java.awt.Color(246, 248, 251));
        workspacePlaceholderPanel.setLayout(new java.awt.BorderLayout());
        lblWorkspaceHint.setForeground(new java.awt.Color(111, 125, 144));
        lblWorkspaceHint.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblWorkspaceHint.setText("Khu vực nội dung: các màn hình nghiệp vụ sẽ được nạp tại đây.");
        workspacePlaceholderPanel.add(lblWorkspaceHint, java.awt.BorderLayout.CENTER);
        workspacePanel.add(workspacePlaceholderPanel, "design-preview");
        mainAreaPanel.add(workspacePanel, java.awt.BorderLayout.CENTER);

        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(mainPanel, java.awt.BorderLayout.CENTER);
        mainPanel.add(sidebarPanel, java.awt.BorderLayout.WEST);
        mainPanel.add(mainAreaPanel, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JPanel brandPanel;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JScrollPane menuScroll;
    private javax.swing.JPanel menuPanel;
    private javax.swing.JLabel lblSectionOverview;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JLabel lblSectionBusiness;
    private javax.swing.JButton btnSales;
    private javax.swing.JButton btnOrders;
    private javax.swing.JLabel lblSectionProducts;
    private javax.swing.JButton btnProducts;
    private javax.swing.JButton btnCatalog;
    private javax.swing.JButton btnPcBuilder;
    private javax.swing.JLabel lblSectionWarehouse;
    private javax.swing.JButton btnInventory;
    private javax.swing.JButton btnStockHistory;
    private javax.swing.JButton btnSupplierImport;
    private javax.swing.JLabel lblSectionServices;
    private javax.swing.JButton btnPromotion;
    private javax.swing.JButton btnWarrantyReturns;
    private javax.swing.JButton btnReports;
    private javax.swing.JButton btnEmployees;
    private javax.swing.JLabel lblSidebarFooter;
    private javax.swing.JPanel mainAreaPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JPanel headerActionsPanel;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JPanel userInfoPanel;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JLabel lblRole;
    private javax.swing.JButton btnAccount;
    private javax.swing.JButton btnLogout;
    private javax.swing.JPanel workspacePanel;
    private javax.swing.JPanel workspacePlaceholderPanel;
    private javax.swing.JLabel lblWorkspaceHint;
    // End of variables declaration//GEN-END:variables
}
