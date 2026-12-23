package com.pcstore.ui.auth;

import com.pcstore.config.AppSession;
import com.pcstore.service.EmployeeAccountService;
import com.pcstore.ui.main.MainForm;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/** Employee-only login window. Components stay editable in NetBeans GUI Builder. */
public class LoginForm extends JFrame {
    private static final Color NAVY = new Color(8, 37, 91);
    private static final Color BLUE = new Color(25, 91, 204);
    private static final Color TEXT = new Color(31, 43, 61);
    private static final Color MUTED = new Color(105, 119, 139);
    private static final Color BORDER = new Color(213, 221, 232);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private final EmployeeAccountService accountService = new EmployeeAccountService();

    public LoginForm() {
        initComponents();
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("PC STORE MANAGEMENT - Đăng nhập");
        setMinimumSize(new Dimension(960, 700));
        setSize(1120, 780);
        setResizable(true);
        setLocationRelativeTo(null);
        styleComponents();
        wireActions();
        txtUsername.requestFocusInWindow();
    }

    private void wireActions() {
        btnLogin.addActionListener(e -> submitLogin());
        txtUsername.addActionListener(e -> submitLogin());
        pwdPassword.addActionListener(e -> submitLogin());
    }

    private void styleComponents() {
        mainPanel.setBackground(Color.WHITE);
        brandPanel.setBackground(NAVY);
        brandPanel.setPreferredSize(new Dimension(340, 0));
        brandTopPanel.setOpaque(false);
        brandNamePanel.setOpaque(false);
        brandBodyPanel.setOpaque(false);
        brandFooterPanel.setOpaque(false);
        brandTopPanel.setBorder(new EmptyBorder(28, 28, 0, 20));
        brandBodyPanel.setBorder(new EmptyBorder(68, 34, 24, 30));
        brandFooterPanel.setBorder(new EmptyBorder(10, 34, 26, 20));

        lblBrandLogo.setOpaque(true);
        lblBrandLogo.setBackground(BLUE);
        lblBrandLogo.setForeground(Color.WHITE);
        lblBrandLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrandLogo.setHorizontalAlignment(SwingConstants.CENTER);
        lblBrandLogo.setVerticalAlignment(SwingConstants.CENTER);
        lblBrandLogo.setPreferredSize(new Dimension(48, 48));
        lblBrandLogo.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        lblBrandName.setForeground(Color.WHITE);
        lblBrandName.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblBrandMeta.setForeground(new Color(177, 198, 230));
        lblBrandMeta.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        lblBrandHeadline.setForeground(Color.WHITE);
        lblBrandHeadline.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblBrandHeadline.setText("<html>Hệ thống quản lý<br>bán lẻ máy tính</html>");
        lblBrandHeadline.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblBrandHeadline.setMaximumSize(new Dimension(270, 72));
        lblBrandDescription.setForeground(new Color(190, 207, 235));
        lblBrandDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblBrandDescription.setText("<html><div style='width:258px'>Phần mềm nghiệp vụ dành cho quản trị viên, nhân viên bán hàng, thủ kho và bộ phận hậu mãi.</div></html>");
        lblBrandDescription.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblBrandDescription.setMaximumSize(new Dimension(270, 100));
        styleBrandFeature(lblBrandFeatureOne);
        styleBrandFeature(lblBrandFeatureTwo);
        styleBrandFeature(lblBrandFeatureThree);
        lblBrandFooter.setForeground(new Color(160, 184, 222));
        lblBrandFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(24, 34, 24, 34));
        authCardsPanel.setBackground(Color.WHITE);
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setBorder(new EmptyBorder(38, 42, 22, 42));
        loginHeaderPanel.setOpaque(false);
        loginHeaderPanel.setBorder(new EmptyBorder(0, 0, 22, 0));
        lblLoginTitle.setText("Đăng nhập hệ thống");
        lblLoginTitle.setForeground(TEXT);
        lblLoginTitle.setFont(new Font("Segoe UI", Font.BOLD, 29));
        lblLoginTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblLoginDescription.setText("Sử dụng tài khoản do quản trị viên cấp để vào hệ thống quản lý.");
        lblLoginDescription.setForeground(MUTED);
        lblLoginDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblLoginDescription.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginBodyPanel.setOpaque(false);
        loginBodyPanel.setBorder(new EmptyBorder(4, 0, 0, 0));
        styleMessageLabel(lblLoginStatus);
        styleFieldLabel(lblUsername);
        styleFieldLabel(lblPassword);
        styleInput(txtUsername);
        styleInput(pwdPassword);
        stylePrimaryButton(btnLogin);
        loginFooterPanel.setOpaque(false);
        loginFooterPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        lblLoginFooter.setForeground(new Color(137, 149, 166));
        lblLoginFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    }

    private void styleBrandFeature(JLabel label) {
        label.setForeground(new Color(218, 229, 247));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setMaximumSize(new Dimension(270, 42));
        label.setBorder(new EmptyBorder(10, 0, 0, 0));
    }

    private void styleFieldLabel(JLabel label) {
        label.setForeground(TEXT);
        label.setFont(LABEL_FONT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(7, 0, 4, 0));
    }

    private void styleInput(JComponent input) {
        input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        input.setForeground(TEXT);
        input.setBackground(new Color(249, 251, 254));
        input.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(9, 12, 9, 12)));
        input.setPreferredSize(new Dimension(520, 40));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleMessageLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(9, 12, 9, 12));
        label.setVisible(false);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
    }

    private void stylePrimaryButton(JButton button) {
        button.setText("Đăng nhập");
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        button.setPreferredSize(new Dimension(520, 46));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void submitLogin() {
        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        char[] password = pwdPassword.getPassword();
        if (username.isBlank() || password.length == 0) {
            showMessage(lblLoginStatus, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.", false);
            Arrays.fill(password, '\0');
            pwdPassword.setText("");
            return;
        }
        try {
            EmployeeAccountService.LoginResult result = accountService.loginEmployee(username, password);
            if (result == null) {
                showMessage(lblLoginStatus, "Tên đăng nhập hoặc mật khẩu không chính xác.", false);
                return;
            }
            AppSession.setAuthenticatedUser(result.employeeId(), result.storeId(),
                    result.fullName(), result.role());
            new MainForm().setVisible(true);
            dispose();
        } catch (EmployeeAccountService.AccountException ex) {
            showMessage(lblLoginStatus, ex.getMessage(), false);
        } catch (java.sql.SQLException ex) {
            showMessage(lblLoginStatus,
                    "Không thể truy cập CSDL. Hãy kiểm tra SQL Server và Properties/db.properties. "
                    + safeMessage(ex.getMessage()), false);
            ex.printStackTrace(System.err);
        } finally {
            Arrays.fill(password, '\0');
            pwdPassword.setText("");
        }
    }

    private void showMessage(JLabel target, String message, boolean success) {
        String value = message == null ? "" : message.trim();
        target.setText(value.isEmpty() ? " " : "<html><div style='width:440px'>"
                + escapeHtml(value) + "</div></html>");
        target.setOpaque(!value.isEmpty());
        target.setBackground(success ? new Color(226, 245, 235) : new Color(255, 235, 233));
        target.setForeground(success ? new Color(25, 115, 73) : new Color(165, 44, 44));
        target.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(success ? new Color(164, 218, 185) : new Color(239, 176, 171), 1, true),
                new EmptyBorder(9, 12, 9, 12)));
        target.setVisible(!value.isEmpty());
        if (target.getParent() != null) target.getParent().revalidate();
    }

    private static String safeMessage(String message) {
        if (message == null || message.isBlank()) return "";
        String value = message.length() > 100 ? message.substring(0, 100) + "..." : message;
        return escapeHtml(value);
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        mainPanel = new JPanel();
        brandPanel = new JPanel();
        brandTopPanel = new JPanel();
        lblBrandLogo = new JLabel();
        brandNamePanel = new JPanel();
        lblBrandName = new JLabel();
        lblBrandMeta = new JLabel();
        brandBodyPanel = new JPanel();
        lblBrandHeadline = new JLabel();
        lblBrandDescription = new JLabel();
        lblBrandFeatureOne = new JLabel();
        lblBrandFeatureTwo = new JLabel();
        lblBrandFeatureThree = new JLabel();
        brandFooterPanel = new JPanel();
        lblBrandFooter = new JLabel();
        contentPanel = new JPanel();
        authCardsPanel = new JPanel();
        loginPanel = new JPanel();
        loginHeaderPanel = new JPanel();
        lblLoginTitle = new JLabel();
        lblLoginDescription = new JLabel();
        loginBodyPanel = new JPanel();
        lblLoginStatus = new JLabel();
        lblUsername = new JLabel();
        txtUsername = new JTextField();
        lblPassword = new JLabel();
        pwdPassword = new JPasswordField();
        btnLogin = new JButton();
        loginFooterPanel = new JPanel();
        lblLoginFooter = new JLabel();

        mainPanel.setLayout(new BorderLayout());
        brandPanel.setLayout(new BorderLayout());
        brandTopPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brandNamePanel.setLayout(new BoxLayout(brandNamePanel, BoxLayout.Y_AXIS));
        brandBodyPanel.setLayout(new BoxLayout(brandBodyPanel, BoxLayout.Y_AXIS));
        brandFooterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        lblBrandLogo.setText("PC");
        brandTopPanel.add(lblBrandLogo);
        lblBrandName.setText("PC STORE");
        brandNamePanel.add(lblBrandName);
        lblBrandMeta.setText("MANAGEMENT SYSTEM");
        brandNamePanel.add(lblBrandMeta);
        brandTopPanel.add(brandNamePanel);
        brandPanel.add(brandTopPanel, BorderLayout.NORTH);
        lblBrandHeadline.setText("<html>Hệ thống quản lý<br/>bán lẻ máy tính</html>");
        brandBodyPanel.add(lblBrandHeadline);
        lblBrandDescription.setText("<html>Phần mềm nghiệp vụ dành cho quản trị viên, nhân viên bán hàng, thủ kho và bộ phận hậu mãi.</html>");
        brandBodyPanel.add(lblBrandDescription);
        lblBrandFeatureOne.setText("-  Quản lý bán hàng và đơn hàng");
        brandBodyPanel.add(lblBrandFeatureOne);
        lblBrandFeatureTwo.setText("-  Theo dõi kho và bảo hành");
        brandBodyPanel.add(lblBrandFeatureTwo);
        lblBrandFeatureThree.setText("-  Quản lý nhân sự và vận hành cửa hàng");
        brandBodyPanel.add(lblBrandFeatureThree);
        brandPanel.add(brandBodyPanel, BorderLayout.CENTER);
        lblBrandFooter.setText("PC STORE MANAGEMENT  •  DESKTOP");
        brandFooterPanel.add(lblBrandFooter);
        brandPanel.add(brandFooterPanel, BorderLayout.SOUTH);
        mainPanel.add(brandPanel, BorderLayout.WEST);

        contentPanel.setLayout(new BorderLayout());
        authCardsPanel.setLayout(new java.awt.CardLayout());
        loginPanel.setLayout(new BorderLayout());
        loginHeaderPanel.setLayout(new BoxLayout(loginHeaderPanel, BoxLayout.Y_AXIS));
        lblLoginTitle.setText("Đăng nhập hệ thống");
        loginHeaderPanel.add(lblLoginTitle);
        lblLoginDescription.setText("Sử dụng tài khoản do quản trị viên cấp để vào hệ thống quản lý.");
        loginHeaderPanel.add(lblLoginDescription);
        loginPanel.add(loginHeaderPanel, BorderLayout.NORTH);
        loginBodyPanel.setLayout(new BoxLayout(loginBodyPanel, BoxLayout.Y_AXIS));
        lblLoginStatus.setText(" ");
        loginBodyPanel.add(lblLoginStatus);
        lblUsername.setText("Tên đăng nhập *");
        loginBodyPanel.add(lblUsername);
        txtUsername.setToolTipText("Nhập tên đăng nhập");
        loginBodyPanel.add(txtUsername);
        lblPassword.setText("Mật khẩu *");
        loginBodyPanel.add(lblPassword);
        loginBodyPanel.add(pwdPassword);
        btnLogin.setText("Đăng nhập");
        loginBodyPanel.add(btnLogin);
        loginPanel.add(loginBodyPanel, BorderLayout.CENTER);
        loginFooterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        lblLoginFooter.setText("Mật khẩu được bảo vệ bằng cơ chế băm an toàn.");
        loginFooterPanel.add(lblLoginFooter);
        loginPanel.add(loginFooterPanel, BorderLayout.SOUTH);
        authCardsPanel.add(loginPanel, "login");
        contentPanel.add(authCardsPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(mainPanel, BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel mainPanel;
    private JPanel brandPanel;
    private JPanel brandTopPanel;
    private JLabel lblBrandLogo;
    private JPanel brandNamePanel;
    private JLabel lblBrandName;
    private JLabel lblBrandMeta;
    private JPanel brandBodyPanel;
    private JLabel lblBrandHeadline;
    private JLabel lblBrandDescription;
    private JLabel lblBrandFeatureOne;
    private JLabel lblBrandFeatureTwo;
    private JLabel lblBrandFeatureThree;
    private JPanel brandFooterPanel;
    private JLabel lblBrandFooter;
    private JPanel contentPanel;
    private JPanel authCardsPanel;
    private JPanel loginPanel;
    private JPanel loginHeaderPanel;
    private JLabel lblLoginTitle;
    private JLabel lblLoginDescription;
    private JPanel loginBodyPanel;
    private JLabel lblLoginStatus;
    private JLabel lblUsername;
    private JTextField txtUsername;
    private JLabel lblPassword;
    private JPasswordField pwdPassword;
    private JButton btnLogin;
    private JPanel loginFooterPanel;
    private JLabel lblLoginFooter;
    // End of variables declaration//GEN-END:variables
}
