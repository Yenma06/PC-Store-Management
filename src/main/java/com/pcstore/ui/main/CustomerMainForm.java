package com.pcstore.ui.main;

import com.pcstore.config.AppSession;
import com.pcstore.ui.auth.LoginForm;
import com.pcstore.ui.storefront.*;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * JFrame shell cho khách hàng mua sắm.
 * Bố cục tĩnh được quản lý bằng NetBeans GUI Builder.
 * Các trang khách hàng được nạp động trong workspacePanel bằng CardLayout.
 */
public class CustomerMainForm extends JFrame {

    private final Map<String, JButton> navigation = new LinkedHashMap<>();

    public CustomerMainForm() {
        initComponents();
        setMinimumSize(new Dimension(1180, 760));
        setSize(1440, 900);
        setLocationRelativeTo(null);

        configureShell();
        registerPages();
        showPage("home");
    }

    private void configureShell() {
        setTitle("PC STORE - Cửa hàng máy tính");

        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 231, 239)),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)));
        navigationPanel.setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, new Color(225, 231, 239)));

        btnSearch.setForeground(Color.WHITE);
        btnSearch.setBackground(new Color(36, 104, 190));
        btnSearch.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        btnSearch.setFocusPainted(false);
        btnSearch.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnSearch.addActionListener(e -> showPage("catalog"));

        btnAccount.addActionListener(e -> showPage("profile"));
        btnCart.addActionListener(e -> showPage("cart"));
        btnLogout.addActionListener(e -> {
            AppSession.clear();
            dispose();
            new LoginForm().setVisible(true);
        });

        configureNavigation("home", btnHome);
        configureNavigation("catalog", btnCatalog);
        configureNavigation("pcbuilder", btnPcBuilder);
        configureNavigation("promotions", btnPromotions);
        configureNavigation("warranty", btnWarranty);
        configureNavigation("orders", btnOrders);

        stylePrimary(btnCart);
        styleSecondary(btnAccount);
        styleSecondary(btnLogout);
    }

    private void configureNavigation(String key, JButton button) {
        styleNavigation(button, false);
        button.addActionListener(e -> showPage(key));
        navigation.put(key, button);
    }

    private void registerPages() {
        workspacePanel.removeAll();

        addPage("home", new StoreHomePanel());
        addPage("catalog", new StoreCatalogPanel());
        addPage("pcbuilder", new CustomerPCBuilderPanel());
        addPage("promotions", new CustomerPromotionPanel());
        addPage("cart", new CustomerCartPanel());
        addPage("orders", new CustomerOrderHistoryPanel());
        addPage("warranty", new CustomerWarrantyPanel());
        addPage("profile", new CustomerProfilePanel());
    }

    private void addPage(String key, JPanel page) {
        page.setName(key + "Page");
        page.setBackground(new Color(246, 248, 251));
        workspacePanel.add(page, key);
    }

    /** Public route API; module members must not modify this shell. */
    public void showPage(String key) {
        boolean registered = false;
        for (java.awt.Component component : workspacePanel.getComponents()) {
            if ((key + "Page").equals(component.getName())) {
                registered = true;
                break;
            }
        }
        if (!registered) {
            return;
        }

        ((CardLayout) workspacePanel.getLayout()).show(workspacePanel, key);
        navigation.forEach((route, button) ->
                styleNavigation(button, route.equals(key)));
    }

    public String getSearchKeyword() {
        return searchField == null ? "" : searchField.getText().trim();
    }

    private void stylePrimary(JButton button) {
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(36, 104, 190));
        button.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
    }

    private void styleSecondary(JButton button) {
        button.setForeground(new Color(35, 55, 80));
        button.setBackground(Color.WHITE);
        button.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 219, 230)),
                BorderFactory.createEmptyBorder(9, 13, 9, 13)));
    }

    private void styleNavigation(JButton button, boolean selected) {
        button.setForeground(selected ? new Color(25, 88, 166) : new Color(55, 70, 90));
        button.setBackground(selected ? new Color(226, 238, 253) : new Color(248, 250, 253));
        button.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        rootPanel = new javax.swing.JPanel();
        topPanel = new javax.swing.JPanel();
        headerPanel = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        searchPanel = new javax.swing.JPanel();
        searchField = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        actionsPanel = new javax.swing.JPanel();
        btnAccount = new javax.swing.JButton();
        btnCart = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        navigationPanel = new javax.swing.JPanel();
        btnHome = new javax.swing.JButton();
        btnCatalog = new javax.swing.JButton();
        btnPcBuilder = new javax.swing.JButton();
        btnPromotions = new javax.swing.JButton();
        btnWarranty = new javax.swing.JButton();
        btnOrders = new javax.swing.JButton();
        workspacePanel = new javax.swing.JPanel();
        workspacePlaceholderPanel = new javax.swing.JPanel();
        lblWorkspaceHint = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("PC STORE - Cửa hàng máy tính");

        rootPanel.setBackground(new java.awt.Color(246, 248, 251));
        rootPanel.setLayout(new java.awt.BorderLayout());

        topPanel.setLayout(new java.awt.BorderLayout());

        headerPanel.setBackground(java.awt.Color.WHITE);
        headerPanel.setLayout(new java.awt.BorderLayout());

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 25));
        lblBrand.setForeground(new java.awt.Color(20, 43, 76));
        lblBrand.setText("PC STORE");
        headerPanel.add(lblBrand, java.awt.BorderLayout.WEST);

        searchPanel.setOpaque(false);
        searchPanel.setLayout(new java.awt.BorderLayout(8, 0));
        searchField.setFont(new java.awt.Font("Segoe UI", 0, 14));
        searchField.setToolTipText("Tìm laptop, PC, linh kiện...");
        searchField.setColumns(20);
        searchPanel.add(searchField, java.awt.BorderLayout.CENTER);
        btnSearch.setText("Tìm kiếm");
        searchPanel.add(btnSearch, java.awt.BorderLayout.EAST);
        headerPanel.add(searchPanel, java.awt.BorderLayout.CENTER);

        actionsPanel.setOpaque(false);
        actionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        btnAccount.setText("Tài khoản");
        actionsPanel.add(btnAccount);
        btnCart.setText("Giỏ hàng");
        actionsPanel.add(btnCart);
        btnLogout.setText("Đăng xuất");
        actionsPanel.add(btnLogout);
        headerPanel.add(actionsPanel, java.awt.BorderLayout.EAST);
        topPanel.add(headerPanel, java.awt.BorderLayout.NORTH);

        navigationPanel.setBackground(new java.awt.Color(248, 250, 253));
        navigationPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 8));
        btnHome.setText("Trang chủ");
        navigationPanel.add(btnHome);
        btnCatalog.setText("Sản phẩm");
        navigationPanel.add(btnCatalog);
        btnPcBuilder.setText("Xây dựng PC");
        navigationPanel.add(btnPcBuilder);
        btnPromotions.setText("Khuyến mãi");
        navigationPanel.add(btnPromotions);
        btnWarranty.setText("Bảo hành");
        navigationPanel.add(btnWarranty);
        btnOrders.setText("Đơn hàng của tôi");
        navigationPanel.add(btnOrders);
        topPanel.add(navigationPanel, java.awt.BorderLayout.SOUTH);

        rootPanel.add(topPanel, java.awt.BorderLayout.NORTH);

        workspacePanel.setBackground(new java.awt.Color(246, 248, 251));
        workspacePanel.setLayout(new java.awt.CardLayout());
        workspacePlaceholderPanel.setBackground(new java.awt.Color(246, 248, 251));
        workspacePlaceholderPanel.setLayout(new java.awt.BorderLayout());
        lblWorkspaceHint.setForeground(new java.awt.Color(111, 125, 144));
        lblWorkspaceHint.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblWorkspaceHint.setText("Nội dung cửa hàng sẽ hiển thị tại khu vực này.");
        workspacePlaceholderPanel.add(lblWorkspaceHint, java.awt.BorderLayout.CENTER);
        workspacePanel.add(workspacePlaceholderPanel, "design-preview");
        rootPanel.add(workspacePanel, java.awt.BorderLayout.CENTER);

        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(rootPanel, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel rootPanel;
    private javax.swing.JPanel topPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JPanel searchPanel;
    private javax.swing.JTextField searchField;
    private javax.swing.JButton btnSearch;
    private javax.swing.JPanel actionsPanel;
    private javax.swing.JButton btnAccount;
    private javax.swing.JButton btnCart;
    private javax.swing.JButton btnLogout;
    private javax.swing.JPanel navigationPanel;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnCatalog;
    private javax.swing.JButton btnPcBuilder;
    private javax.swing.JButton btnPromotions;
    private javax.swing.JButton btnWarranty;
    private javax.swing.JButton btnOrders;
    private javax.swing.JPanel workspacePanel;
    private javax.swing.JPanel workspacePlaceholderPanel;
    private javax.swing.JLabel lblWorkspaceHint;
    // End of variables declaration//GEN-END:variables
}
