package com.pcstore.ui.auth;

import com.pcstore.config.AppSession;
import com.pcstore.config.DatabaseConnection;
import com.pcstore.service.CustomerAccountService;
import com.pcstore.ui.main.CustomerMainForm;
import com.pcstore.ui.main.MainForm;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Login and customer registration window.
 * The component tree is kept in LoginForm.form so it remains editable in NetBeans Design view.
 */
public class LoginForm extends JFrame {
    private static final Color NAVY = new Color(8, 37, 91);
    private static final Color BLUE = new Color(25, 91, 204);
    private static final Color TEXT = new Color(31, 43, 61);
    private static final Color MUTED = new Color(105, 119, 139);
    private static final Color BORDER = new Color(213, 221, 232);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);

    private final CustomerAccountService accountService = new CustomerAccountService();
    private boolean customerMode = true;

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
        setAccountMode(true);
        showLoginPage();
    }

    private void wireActions() {
        btnCustomerMode.addActionListener(e -> setAccountMode(true));
        btnEmployeeMode.addActionListener(e -> setAccountMode(false));
        btnOpenRegister.addActionListener(e -> showRegisterPage());
        btnBackToLogin.addActionListener(e -> showLoginPage());
        btnLogin.addActionListener(e -> submitLogin());
        btnRegister.addActionListener(e -> submitRegistration());
        txtUsername.addActionListener(e -> submitLogin());
        pwdPassword.addActionListener(e -> submitLogin());
        pwdRegisterPassword.addActionListener(e -> submitRegistration());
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
        lblLoginTitle.setForeground(TEXT);
        lblLoginTitle.setFont(new Font("Segoe UI", Font.BOLD, 29));
        lblLoginTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblLoginDescription.setForeground(MUTED);
        lblLoginDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblLoginDescription.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginBodyPanel.setOpaque(false);
        loginBodyPanel.setBorder(new EmptyBorder(4, 0, 0, 0));
        modePanel.setOpaque(false);
        modePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        styleModeButton(btnCustomerMode, true);
        styleModeButton(btnEmployeeMode, false);

        styleMessageLabel(lblLoginStatus);
        styleFieldLabel(lblUsername);
        styleFieldLabel(lblPassword);
        styleInput(txtUsername);
        styleInput(pwdPassword);

        loginOptionsPanel.setOpaque(false);
        loginOptionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnOpenRegister.setForeground(BLUE);
        btnOpenRegister.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnOpenRegister.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        btnOpenRegister.setContentAreaFilled(false);
        btnOpenRegister.setFocusPainted(false);
        btnOpenRegister.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        stylePrimaryButton(btnLogin);
        loginFooterPanel.setOpaque(false);
        loginFooterPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        lblLoginFooter.setForeground(new Color(137, 149, 166));
        lblLoginFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        registerPanel.setBackground(Color.WHITE);
        registerPanel.setBorder(new EmptyBorder(16, 42, 10, 42));
        registerHeaderPanel.setOpaque(false);
        registerNavPanel.setOpaque(false);
        registerNavPanel.setBorder(new EmptyBorder(0, 0, 12, 0));
        btnBackToLogin.setForeground(BLUE);
        btnBackToLogin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBackToLogin.setContentAreaFilled(false);
        btnBackToLogin.setFocusPainted(false);
        btnBackToLogin.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        btnBackToLogin.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        registerTitlePanel.setOpaque(false);
        lblRegisterTitle.setForeground(TEXT);
        lblRegisterTitle.setFont(new Font("Segoe UI", Font.BOLD, 25));
        lblRegisterTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblRegisterDescription.setForeground(MUTED);
        lblRegisterDescription.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblRegisterDescription.setAlignmentX(Component.LEFT_ALIGNMENT);

        registerBodyPanel.setOpaque(false);
        registerBodyPanel.setBorder(new EmptyBorder(12, 0, 0, 0));
        styleMessageLabel(lblRegisterStatus);
        styleFieldLabel(lblFullName);
        styleFieldLabel(lblPhone);
        styleFieldLabel(lblEmail);
        styleFieldLabel(lblAddress);
        styleFieldLabel(lblRegisterUsername);
        styleFieldLabel(lblRegisterPassword);
        styleInput(txtFullName);
        styleInput(txtPhone);
        styleInput(txtEmail);
        styleInput(txtAddress);
        styleInput(txtRegisterUsername);
        styleInput(pwdRegisterPassword);
        lblRegisterPasswordHint.setForeground(MUTED);
        lblRegisterPasswordHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRegisterPasswordHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        stylePrimaryButton(btnRegister);

        registerFooterPanel.setOpaque(false);
        registerFooterPanel.setBorder(new EmptyBorder(12, 0, 0, 0));
        lblRegisterFooter.setForeground(new Color(137, 149, 166));
        lblRegisterFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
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
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(9, 12, 9, 12)));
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

    private void styleModeButton(JButton button, boolean selected) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(150, 40));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(selected ? BLUE : BORDER, 1, true),
                new EmptyBorder(8, 14, 8, 14)));
        button.setBackground(selected ? new Color(232, 240, 253) : Color.WHITE);
        button.setForeground(selected ? new Color(17, 68, 150) : MUTED);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void stylePrimaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setOpaque(true);
        button.setEnabled(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        button.setPreferredSize(new Dimension(520, 46));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void setAccountMode(boolean customer) {
        customerMode = customer;
        styleModeButton(btnCustomerMode, customer);
        styleModeButton(btnEmployeeMode, !customer);
        lblLoginTitle.setText(customer ? "Chào mừng trở lại" : "Đăng nhập nhân viên");
        lblLoginDescription.setText(customer
                ? "Đăng nhập để mua sắm, theo dõi đơn hàng và bảo hành."
                : "Sử dụng tài khoản do quản trị viên cấp để vào hệ thống quản lý.");
        btnLogin.setText(customer ? "Đăng nhập khách hàng" : "Đăng nhập hệ thống");
        btnOpenRegister.setVisible(customer);
        showMessage(lblLoginStatus, "", false);
    }

    private void showLoginPage() {
        ((CardLayout) authCardsPanel.getLayout()).show(authCardsPanel, "login");
        setAccountMode(true);
        txtUsername.requestFocusInWindow();
    }

    private void showRegisterPage() {
        setAccountMode(true);
        showMessage(lblRegisterStatus, "", false);
        ((CardLayout) authCardsPanel.getLayout()).show(authCardsPanel, "register");
        txtFullName.requestFocusInWindow();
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
            CustomerAccountService.LoginResult result = customerMode
                    ? accountService.loginCustomer(username, password)
                    : accountService.loginEmployee(username, password);

            if (result == null) {
                showMessage(lblLoginStatus, "Tên đăng nhập hoặc mật khẩu không chính xác.", false);
                return;
            }

            if (result.customer()) {
                AppSession.setAuthenticatedCustomer(result.accountId(), result.fullName());
                new CustomerMainForm().setVisible(true);
            } else {
                AppSession.setAuthenticatedUser(result.accountId(), result.storeId(),
                        result.fullName(), result.role());
                new MainForm().setVisible(true);
            }
            dispose();
        } catch (CustomerAccountService.AccountException ex) {
            showMessage(lblLoginStatus, ex.getMessage(), false);
        } catch (SQLException ex) {
            showDatabaseError(lblLoginStatus, "Không thể truy cập CSDL.", ex);
        } finally {
            Arrays.fill(password, '\0');
            pwdPassword.setText("");
        }
    }

    private void submitRegistration() {
        char[] password = pwdRegisterPassword.getPassword();
        String username = txtRegisterUsername.getText() == null
                ? "" : txtRegisterUsername.getText().trim();

        try {
            accountService.registerCustomer(
                    txtFullName.getText(),
                    txtPhone.getText(),
                    txtEmail.getText(),
                    txtAddress.getText(),
                    username,
                    password);

            txtUsername.setText(username);
            pwdPassword.setText("");
            showLoginPage();
            showMessage(lblLoginStatus,
                    "Đăng ký thành công. Hãy đăng nhập bằng tài khoản vừa tạo.", true);
            clearRegistrationFields();
        } catch (IllegalArgumentException | CustomerAccountService.AccountException ex) {
            showMessage(lblRegisterStatus, ex.getMessage(), false);
        } catch (SQLException ex) {
            showDatabaseError(
                    lblRegisterStatus,
                    "Không thể lưu tài khoản. Kiểm tra kết nối SQL Server và migration 02.",
                    ex);
        } finally {
            Arrays.fill(password, '\0');
            pwdRegisterPassword.setText("");
        }
    }


    /**
     * Displays actionable setup guidance for local SQL Server configuration errors.
     * The configuration file is local and is never written to the repository.
     */
    private void showDatabaseError(JLabel target, String fallback, SQLException error) {
        DatabaseConnection.reloadConfiguration();

        if (error instanceof DatabaseConnection.ConfigurationException configError) {
            showMessage(target,
                    "Cấu hình SQL Server chưa hoàn tất. Hãy kiểm tra db.authentication và db.url theo chế độ xác thực đang dùng.",
                    false);

            String[] options = {"Mở file cấu hình", "Đóng"};
            int choice = JOptionPane.showOptionDialog(
                    this,
                    configError.getMessage() + "\n\nMở file cấu hình để nhập thông tin SQL Server?",
                    "Cấu hình kết nối SQL Server",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choice == 0) {
                openDatabaseConfiguration(configError.getConfigPath(), target);
            }
            return;
        }

        String technicalDetails = collectDatabaseErrorDetails(error);
        System.err.println("[PC STORE] Database operation failed:");
        error.printStackTrace(System.err);

        if (technicalDetails.contains("integrated authentication")
                || technicalDetails.contains("mssql-jdbc_auth")
                || technicalDetails.contains("not configured for integrated")) {
            showMessage(target,
                    "Thiếu thư viện Windows Authentication của Microsoft JDBC Driver. "
                    + "Chạy mvn process-resources tại thư mục gốc project, sau đó khởi động lại. "
                    + "Nếu vẫn lỗi, kiểm tra DLL và JDK cùng kiến trúc 64-bit/32-bit.",
                    false);
            return;
        }

        if (technicalDetails.contains("login failed")) {
            showMessage(target,
                    "SQL Server từ chối tài khoản kết nối. Hãy kiểm tra db.user, db.password "
                    + "và quyền truy cập database trong Properties/db.properties.",
                    false);
            return;
        }

        if (technicalDetails.contains("invalid object name")
                || technicalDetails.contains("invalid column name")
                || technicalDetails.contains("customer_accounts")) {
            showMessage(target,
                    "CSDL chưa có đủ cấu trúc cho cửa hàng trực tuyến. Hãy chạy migration "
                    + "Database/02_customer_storefront_migration.sql sau schema và seed.",
                    false);
            return;
        }

        if (technicalDetails.contains("connection refused")
                || technicalDetails.contains("connect timed out")
                || technicalDetails.contains("login timeout")
                || technicalDetails.contains("server was not found")) {
            showMessage(target,
                    "Không thể kết nối tới SQL Server. Hãy kiểm tra dịch vụ SQL Server, "
                    + "TCP/IP, cổng kết nối và db.url.",
                    false);
            return;
        }

        showMessage(target,
                fallback + " Vui lòng kiểm tra cấu hình kết nối và các bước khởi tạo database.",
                false);
    }

    private static String collectDatabaseErrorDetails(SQLException error) {
        StringBuilder details = new StringBuilder();
        for (SQLException current = error; current != null; current = current.getNextException()) {
            appendErrorMessage(details, current);
        }
        return details.toString().toLowerCase(java.util.Locale.ROOT);
    }

    private static void appendErrorMessage(StringBuilder details, Throwable error) {
        for (Throwable current = error; current != null; current = current.getCause()) {
            if (current.getMessage() != null) {
                details.append(' ').append(current.getMessage());
            }
        }
    }

    private void openDatabaseConfiguration(Path configPath, JLabel target) {
        Path pathToOpen = Files.exists(configPath)
                ? configPath
                : configPath.toAbsolutePath().getParent();

        if (pathToOpen == null || !Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            showMessage(target,
                    "Không thể tự mở file. Hãy mở thủ công: " + configPath.toAbsolutePath(),
                    false);
            return;
        }

        try {
            Desktop.getDesktop().open(pathToOpen.toFile());
        } catch (IOException | UnsupportedOperationException | SecurityException ex) {
            showMessage(target,
                    "Không thể mở file cấu hình tự động. Hãy mở thủ công: "
                            + configPath.toAbsolutePath(),
                    false);
        }
    }

    private void clearRegistrationFields() {
        txtFullName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        txtRegisterUsername.setText("");
        pwdRegisterPassword.setText("");
        showMessage(lblRegisterStatus, "", false);
    }

    private void showMessage(JLabel target, String message, boolean success) {
        String value = message == null ? "" : message.trim();
        int wrapWidth = target.getParent() == null ? 520 : target.getParent().getWidth() - 24;
        if (wrapWidth < 260) {
            wrapWidth = 520;
        }
        target.setText(value.isEmpty() ? " " : "<html><div style='width:"
                + wrapWidth + "px'>" + escapeHtml(value).replace("\n", "<br>") + "</div></html>");
        target.setOpaque(!value.isEmpty());
        target.setBackground(success ? new Color(226, 245, 235) : new Color(255, 235, 233));
        target.setForeground(success ? new Color(25, 115, 73) : new Color(165, 44, 44));
        target.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(success ? new Color(164, 218, 185) : new Color(239, 176, 171), 1, true),
                new EmptyBorder(9, 12, 9, 12)));
        target.setVisible(!value.isEmpty());
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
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
        modePanel = new JPanel();
        btnCustomerMode = new JButton();
        btnEmployeeMode = new JButton();
        lblLoginStatus = new JLabel();
        lblUsername = new JLabel();
        txtUsername = new JTextField();
        lblPassword = new JLabel();
        pwdPassword = new JPasswordField();
        loginOptionsPanel = new JPanel();
        btnOpenRegister = new JButton();
        btnLogin = new JButton();
        loginFooterPanel = new JPanel();
        lblLoginFooter = new JLabel();
        registerPanel = new JPanel();
        registerHeaderPanel = new JPanel();
        registerNavPanel = new JPanel();
        btnBackToLogin = new JButton();
        registerTitlePanel = new JPanel();
        lblRegisterTitle = new JLabel();
        lblRegisterDescription = new JLabel();
        registerBodyPanel = new JPanel();
        lblRegisterStatus = new JLabel();
        lblFullName = new JLabel();
        txtFullName = new JTextField();
        lblPhone = new JLabel();
        txtPhone = new JTextField();
        lblEmail = new JLabel();
        txtEmail = new JTextField();
        lblAddress = new JLabel();
        txtAddress = new JTextField();
        lblRegisterUsername = new JLabel();
        txtRegisterUsername = new JTextField();
        lblRegisterPassword = new JLabel();
        pwdRegisterPassword = new JPasswordField();
        lblRegisterPasswordHint = new JLabel();
        btnRegister = new JButton();
        registerFooterPanel = new JPanel();
        lblRegisterFooter = new JLabel();

        mainPanel.setLayout(new BorderLayout());
        brandPanel.setLayout(new BorderLayout());
        brandTopPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brandNamePanel.setLayout(new BoxLayout(brandNamePanel, BoxLayout.Y_AXIS));
        brandBodyPanel.setLayout(new BoxLayout(brandBodyPanel, BoxLayout.Y_AXIS));
        brandFooterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        lblBrandLogo.setText("PC");
        brandTopPanel.add(lblBrandLogo);
        lblBrandName.setText("PC STORE");
        brandNamePanel.add(lblBrandName);
        lblBrandMeta.setText("MANAGEMENT SYSTEM");
        brandNamePanel.add(lblBrandMeta);
        brandTopPanel.add(brandNamePanel);
        brandPanel.add(brandTopPanel, BorderLayout.NORTH);

        lblBrandHeadline.setText("<html>Hệ thống quản lý<br>bán lẻ máy tính</html>");
        brandBodyPanel.add(lblBrandHeadline);
        lblBrandDescription.setText("<html><div style='width:258px'>Phần mềm nghiệp vụ dành cho quản trị viên, nhân viên bán hàng, thủ kho và bộ phận hậu mãi.</div></html>");
        brandBodyPanel.add(lblBrandDescription);
        lblBrandFeatureOne.setText("-  Quản lý bán hàng và đơn hàng");
        brandBodyPanel.add(lblBrandFeatureOne);
        lblBrandFeatureTwo.setText("-  Theo dõi kho và bảo hành");
        brandBodyPanel.add(lblBrandFeatureTwo);
        lblBrandFeatureThree.setText("-  Mua sắm trực tuyến cho khách hàng");
        brandBodyPanel.add(lblBrandFeatureThree);
        brandPanel.add(brandBodyPanel, BorderLayout.CENTER);

        lblBrandFooter.setText("PC STORE MANAGEMENT  •  DESKTOP 2.4");
        brandFooterPanel.add(lblBrandFooter);
        brandPanel.add(brandFooterPanel, BorderLayout.SOUTH);
        mainPanel.add(brandPanel, BorderLayout.WEST);

        contentPanel.setLayout(new BorderLayout());
        authCardsPanel.setLayout(new CardLayout());

        loginPanel.setLayout(new BorderLayout());
        loginHeaderPanel.setLayout(new BoxLayout(loginHeaderPanel, BoxLayout.Y_AXIS));
        lblLoginTitle.setText("Chào mừng trở lại");
        loginHeaderPanel.add(lblLoginTitle);
        lblLoginDescription.setText("Đăng nhập để mua sắm, theo dõi đơn hàng và bảo hành.");
        loginHeaderPanel.add(lblLoginDescription);
        loginPanel.add(loginHeaderPanel, BorderLayout.NORTH);

        loginBodyPanel.setLayout(new BoxLayout(loginBodyPanel, BoxLayout.Y_AXIS));
        modePanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnCustomerMode.setText("Khách hàng");
        modePanel.add(btnCustomerMode);
        btnEmployeeMode.setText("Nhân viên");
        modePanel.add(btnEmployeeMode);
        loginBodyPanel.add(modePanel);
        lblLoginStatus.setText(" ");
        loginBodyPanel.add(lblLoginStatus);
        lblUsername.setText("Tên đăng nhập *");
        loginBodyPanel.add(lblUsername);
        txtUsername.setToolTipText("Nhập tên đăng nhập");
        loginBodyPanel.add(txtUsername);
        lblPassword.setText("Mật khẩu *");
        loginBodyPanel.add(lblPassword);
        loginBodyPanel.add(pwdPassword);
        loginOptionsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnOpenRegister.setText("Chưa có tài khoản? Đăng ký khách hàng");
        loginOptionsPanel.add(btnOpenRegister);
        loginBodyPanel.add(loginOptionsPanel);
        btnLogin.setText("Đăng nhập khách hàng");
        loginBodyPanel.add(btnLogin);
        loginPanel.add(loginBodyPanel, BorderLayout.CENTER);

        loginFooterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        lblLoginFooter.setText("Mật khẩu được bảo vệ bằng cơ chế băm an toàn.");
        loginFooterPanel.add(lblLoginFooter);
        loginPanel.add(loginFooterPanel, BorderLayout.SOUTH);
        authCardsPanel.add(loginPanel, "login");

        registerPanel.setLayout(new BorderLayout());
        registerHeaderPanel.setLayout(new BorderLayout());
        registerNavPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnBackToLogin.setText("← Quay lại đăng nhập");
        registerNavPanel.add(btnBackToLogin);
        registerHeaderPanel.add(registerNavPanel, BorderLayout.NORTH);
        registerTitlePanel.setLayout(new BoxLayout(registerTitlePanel, BoxLayout.Y_AXIS));
        lblRegisterTitle.setText("Tạo tài khoản khách hàng");
        registerTitlePanel.add(lblRegisterTitle);
        lblRegisterDescription.setText("Điền thông tin để mua sắm, theo dõi đơn hàng và bảo hành.");
        registerTitlePanel.add(lblRegisterDescription);
        registerHeaderPanel.add(registerTitlePanel, BorderLayout.CENTER);
        registerPanel.add(registerHeaderPanel, BorderLayout.NORTH);

        registerBodyPanel.setLayout(new BoxLayout(registerBodyPanel, BoxLayout.Y_AXIS));
        lblRegisterStatus.setText(" ");
        registerBodyPanel.add(lblRegisterStatus);
        lblFullName.setText("Họ và tên *");
        registerBodyPanel.add(lblFullName);
        txtFullName.setToolTipText("Nhập họ và tên");
        registerBodyPanel.add(txtFullName);
        lblPhone.setText("Số điện thoại *");
        registerBodyPanel.add(lblPhone);
        txtPhone.setToolTipText("Số điện thoại liên hệ");
        registerBodyPanel.add(txtPhone);
        lblEmail.setText("Email *");
        registerBodyPanel.add(lblEmail);
        txtEmail.setToolTipText("example@email.com");
        registerBodyPanel.add(txtEmail);
        lblAddress.setText("Địa chỉ nhận hàng *");
        registerBodyPanel.add(lblAddress);
        txtAddress.setToolTipText("Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành");
        registerBodyPanel.add(txtAddress);
        lblRegisterUsername.setText("Tên đăng nhập *");
        registerBodyPanel.add(lblRegisterUsername);
        txtRegisterUsername.setToolTipText("4–60 ký tự: chữ, số, dấu chấm, gạch dưới hoặc gạch ngang");
        registerBodyPanel.add(txtRegisterUsername);
        lblRegisterPassword.setText("Mật khẩu *");
        registerBodyPanel.add(lblRegisterPassword);
        registerBodyPanel.add(pwdRegisterPassword);
        lblRegisterPasswordHint.setText("Mật khẩu phải có ít nhất 8 ký tự.");
        registerBodyPanel.add(lblRegisterPasswordHint);
        btnRegister.setText("Tạo tài khoản khách hàng");
        registerBodyPanel.add(btnRegister);
        registerPanel.add(registerBodyPanel, BorderLayout.CENTER);

        registerFooterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        lblRegisterFooter.setText("Thông tin tài khoản được lưu trong CSDL PC STORE.");
        registerFooterPanel.add(lblRegisterFooter);
        registerPanel.add(registerFooterPanel, BorderLayout.SOUTH);
        authCardsPanel.add(registerPanel, "register");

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
    private JPanel modePanel;
    private JButton btnCustomerMode;
    private JButton btnEmployeeMode;
    private JLabel lblLoginStatus;
    private JLabel lblUsername;
    private JTextField txtUsername;
    private JLabel lblPassword;
    private JPasswordField pwdPassword;
    private JPanel loginOptionsPanel;
    private JButton btnOpenRegister;
    private JButton btnLogin;
    private JPanel loginFooterPanel;
    private JLabel lblLoginFooter;
    private JPanel registerPanel;
    private JPanel registerHeaderPanel;
    private JPanel registerNavPanel;
    private JButton btnBackToLogin;
    private JPanel registerTitlePanel;
    private JLabel lblRegisterTitle;
    private JLabel lblRegisterDescription;
    private JPanel registerBodyPanel;
    private JLabel lblRegisterStatus;
    private JLabel lblFullName;
    private JTextField txtFullName;
    private JLabel lblPhone;
    private JTextField txtPhone;
    private JLabel lblEmail;
    private JTextField txtEmail;
    private JLabel lblAddress;
    private JTextField txtAddress;
    private JLabel lblRegisterUsername;
    private JTextField txtRegisterUsername;
    private JLabel lblRegisterPassword;
    private JPasswordField pwdRegisterPassword;
    private JLabel lblRegisterPasswordHint;
    private JButton btnRegister;
    private JPanel registerFooterPanel;
    private JLabel lblRegisterFooter;
    // End of variables declaration//GEN-END:variables
}
