package com.pcstore.ui.main;

import com.pcstore.config.AppSession;
import com.pcstore.ui.auth.LoginForm;
import com.pcstore.ui.storefront.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

/** Customer storefront shell. M1 owns this source-managed JFrame. */
public class CustomerMainForm extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel workspace = new JPanel(cardLayout);
    private final Map<String, JButton> navigation = new LinkedHashMap<>();
    private JTextField searchField;

    public CustomerMainForm() {
        super("PC STORE - Cửa hàng máy tính");
        buildWindow();
        registerPages();
        showPage("home");
    }

    private void buildWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 760));
        setSize(1440, 900);
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225,231,239)),
            BorderFactory.createEmptyBorder(14,24,14,24)));

        JLabel brand = new JLabel("PC STORE");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 25));
        brand.setForeground(new Color(20,43,76));

        JPanel search = new JPanel(new BorderLayout(8,0));
        search.setOpaque(false);
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setToolTipText("Tìm laptop, PC, linh kiện...");
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210,219,230)),
            BorderFactory.createEmptyBorder(9,12,9,12)));
        JButton searchButton = new JButton("Tìm kiếm");
        stylePrimary(searchButton);
        searchButton.addActionListener(e -> showPage("catalog"));
        search.add(searchField, BorderLayout.CENTER);
        search.add(searchButton, BorderLayout.EAST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        actions.setOpaque(false);
        JButton account = new JButton("Tài khoản");
        styleSecondary(account);
        account.addActionListener(e -> showPage("profile"));
        JButton cart = new JButton("Giỏ hàng");
        stylePrimary(cart);
        cart.addActionListener(e -> showPage("cart"));
        JButton logout = new JButton("Đăng xuất");
        styleSecondary(logout);
        logout.addActionListener(e -> {
            AppSession.clear();
            dispose();
            new LoginForm().setVisible(true);
        });
        actions.add(account);
        actions.add(cart);
        actions.add(logout);
        header.add(brand, BorderLayout.WEST);
        header.add(search, BorderLayout.CENTER);
        header.add(actions, BorderLayout.EAST);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        nav.setBackground(new Color(248,250,253));
        nav.setBorder(BorderFactory.createMatteBorder(0,0,1,0,new Color(225,231,239)));
        addNav(nav,"home","Trang chủ");
        addNav(nav,"catalog","Sản phẩm");
        addNav(nav,"pcbuilder","Xây dựng PC");
        addNav(nav,"promotions","Khuyến mãi");
        addNav(nav,"warranty","Bảo hành");
        addNav(nav,"orders","Đơn hàng của tôi");

        JPanel north = new JPanel(new BorderLayout());
        north.add(header,BorderLayout.NORTH);
        north.add(nav,BorderLayout.SOUTH);
        workspace.setBackground(new Color(246,248,251));
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(north,BorderLayout.NORTH);
        getContentPane().add(workspace,BorderLayout.CENTER);
    }

    private void addNav(JPanel parent,String key,String title) {
        JButton button=new JButton(title);
        styleNavigation(button,false);
        button.addActionListener(e->showPage(key));
        navigation.put(key,button);
        parent.add(button);
    }

    private void registerPages() {
        addPage("home",new StoreHomePanel());
        addPage("catalog",new StoreCatalogPanel());
        addPage("pcbuilder",new CustomerPCBuilderPanel());
        addPage("promotions",new CustomerPromotionPanel());
        addPage("cart",new CustomerCartPanel());
        addPage("orders",new CustomerOrderHistoryPanel());
        addPage("warranty",new CustomerWarrantyPanel());
        addPage("profile",new CustomerProfilePanel());
    }

    private void addPage(String key,JPanel page) {
        page.setName(key+"Page");
        page.setBackground(new Color(246,248,251));
        workspace.add(page,key);
    }

    /** Public route API; module members must not modify this shell. */
    public void showPage(String key) {
        boolean registered=false;
        for(Component component:workspace.getComponents()) {
            if((key+"Page").equals(component.getName())) { registered=true; break; }
        }
        if(!registered) return;
        cardLayout.show(workspace,key);
        navigation.forEach((route,button)->styleNavigation(button,route.equals(key)));
    }

    public String getSearchKeyword() {
        return searchField==null ? "" : searchField.getText().trim();
    }

    private void stylePrimary(JButton button) {
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(36,104,190));
        button.setFont(new Font("Segoe UI",Font.BOLD,13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10,16,10,16));
    }

    private void styleSecondary(JButton button) {
        button.setForeground(new Color(35,55,80));
        button.setBackground(Color.WHITE);
        button.setFont(new Font("Segoe UI",Font.PLAIN,13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210,219,230)),
            BorderFactory.createEmptyBorder(9,13,9,13)));
    }

    private void styleNavigation(JButton button,boolean selected) {
        button.setForeground(selected?new Color(25,88,166):new Color(55,70,90));
        button.setBackground(selected?new Color(226,238,253):new Color(248,250,253));
        button.setFont(new Font("Segoe UI",Font.BOLD,13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9,16,9,16));
    }
}
