package com.pcstore.ui.employee.dialog;

import com.pcstore.config.AppSession;
import com.pcstore.service.EmployeeService;
import com.pcstore.ui.theme.NavIcon;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;

/** Dialog thêm/sửa tài khoản nhân viên; mật khẩu luôn được băm trước khi lưu. */
public class EmployeeFormDialog extends JDialog {
    private final EmployeeService employeeService;
    private final Map<String, Object> employeeToEdit;
    private final Runnable onSaved;
    private final Map<String, Long> storeIds = new LinkedHashMap<>();

    public EmployeeFormDialog() {
        this((Window) null);
    }

    public EmployeeFormDialog(Window owner) {
        this(owner, new EmployeeService(), null, null);
    }

    public EmployeeFormDialog(
            Window owner, EmployeeService employeeService,
            Map<String, Object> employee, Runnable onSaved) {
        super(owner, "Thông tin nhân viên", ModalityType.APPLICATION_MODAL);
        this.employeeService = employeeService == null
                ? new EmployeeService() : employeeService;
        this.employeeToEdit = employee;
        this.onSaved = onSaved;
        initComponents();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 420));
        setSize(820, 560);
        configureForm();
        wireActions();
        setLocationRelativeTo(owner);
    }

    private void configureForm() {
        boolean editing = employeeToEdit != null;
        String title = editing ? "Cập nhật thông tin nhân viên" : "Thêm nhân viên mới";
        setTitle(title);
        lblTitle.setText(title);

        lblMaNV.setText("Mã nhân viên *");
        lblMaNV1.setText("Trạng thái");
        lblHoten.setText("Họ và tên *");
        lblTendangnhap.setText("Tên đăng nhập *");
        lblEmail.setText("Email");
        lblSĐT.setText("Số điện thoại");
        lblVaitro.setText("Vai trò *");
        lblCuahang.setText("Cửa hàng *");
        lblMatKhau.setText(editing ? "Mật khẩu mới" : "Mật khẩu *");
        lblXacNhanMK.setText(editing ? "Xác nhận mật khẩu mới" : "Xác nhận mật khẩu *");
        txtMaNV.setToolTipText("Ví dụ: NV-001");
        txtTenDangNhap.setToolTipText("Chỉ dùng chữ thường, số, dấu chấm, gạch dưới hoặc gạch ngang");
        txtSĐT.setText("");
        txtMatKhau.setText("");
        txtXacNhanMK.setText("");

        lblErrMaNV.setText("");
        lblErrMaNV1.setText("");
        lblErrHoten.setText("");
        lblErrMaNV3.setText("");
        lblErrMaNV4.setText("");
        lblErrMaNV5.setText("");
        lblErrMaNV6.setText("");
        lblErrMaNV7.setText("");

        cboVaiTro.setModel(new DefaultComboBoxModel<>(new String[]{
            "Quản trị viên", "Bán hàng", "Kho", "Hậu mãi"
        }));
        cboTrangThai.setModel(new DefaultComboBoxModel<>(new String[]{
            "Đang hoạt động", "Đang khóa"
        }));
        cboCuaHang.setModel(new DefaultComboBoxModel<>());
        cboCuaHang.setRenderer(new DefaultListCellRenderer());
        loadStoreOptions();

        if (editing) {
            txtMaNV.setText(value(employeeToEdit, "employee_code"));
            txtHoTen.setText(value(employeeToEdit, "full_name"));
            txtTenDangNhap.setText(value(employeeToEdit, "username"));
            txtEmail.setText(value(employeeToEdit, "email"));
            txtSĐT.setText(value(employeeToEdit, "phone"));
            cboVaiTro.setSelectedItem(roleLabel(value(employeeToEdit, "role")));
            cboTrangThai.setSelectedItem(statusLabel(value(employeeToEdit, "status")));
            Object storeId = employeeToEdit.get("store_id");
            if (storeId instanceof Number number) {
                storeIds.forEach((label, id) -> {
                    if (id.longValue() == number.longValue()) cboCuaHang.setSelectedItem(label);
                });
            }
            lblLuuYMK.setText("<html>Để trống hai ô mật khẩu nếu không muốn đổi mật khẩu hiện tại. "
                    + "Mật khẩu mới sẽ được băm trước khi lưu.</html>");
            btnLuu.setText("Lưu thay đổi");
            btnLuu.setIcon(new NavIcon("save"));
        } else {
            cboTrangThai.setSelectedItem("Đang hoạt động");
            cboTrangThai.setEnabled(false);
            lblLuuYMK.setText("<html>Mật khẩu tối thiểu 8 ký tự. Hệ thống lưu giá trị băm "
                    + "PBKDF2 vào <code>employees.password_hash</code>, không lưu mật khẩu gốc.</html>");
            btnLuu.setText("Tạo nhân viên");
            btnLuu.setIcon(new NavIcon("add"));
        }
        btnHuy.setIcon(new NavIcon("close"));
        btnClose.setToolTipText("Đóng cửa sổ");
    }

    private void loadStoreOptions() {
        try {
            List<Map<String, Object>> stores = employeeService.findStores();
            for (Map<String, Object> store : stores) {
                Object idValue = store.get("store_id");
                if (!(idValue instanceof Number id)) continue;
                String label = id.longValue() + " - " + value(store, "store_name");
                storeIds.put(label, id.longValue());
                cboCuaHang.addItem(label);
            }
            if (employeeToEdit != null
                    && employeeToEdit.get("store_id") instanceof Number currentStore) {
                long currentStoreId = currentStore.longValue();
                boolean exists = storeIds.values().stream()
                        .anyMatch(id -> id.longValue() == currentStoreId);
                if (!exists) {
                    String label = currentStoreId + " - Cửa hàng hiện tại (ngừng hoạt động)";
                    storeIds.put(label, currentStoreId);
                    cboCuaHang.addItem(label);
                }
            }
            if (cboCuaHang.getItemCount() == 0 && AppSession.getStoreId() > 0) {
                String label = AppSession.getStoreId() + " - Cửa hàng hiện tại";
                storeIds.put(label, AppSession.getStoreId());
                cboCuaHang.addItem(label);
            }
        } catch (SQLException ex) {
            lblLuuYMK.setText("<html>Không tải được danh sách cửa hàng: "
                    + escapeHtml(ex.getMessage()) + "</html>");
        }
    }

    private void wireActions() {
        btnLuu.addActionListener(e -> saveEmployee());
    }

    private void saveEmployee() {
        String code = txtMaNV.getText();
        String fullName = txtHoTen.getText();
        String username = txtTenDangNhap.getText();
        String email = txtEmail.getText();
        String phone = txtSĐT.getText();
        String role = roleCode((String) cboVaiTro.getSelectedItem());
        String status = statusCode((String) cboTrangThai.getSelectedItem());
        Long storeId = storeIds.get((String) cboCuaHang.getSelectedItem());
        char[] password = txtMatKhau.getPassword();
        char[] confirm = txtXacNhanMK.getPassword();

        try {
            if (storeId == null) {
                throw new IllegalArgumentException("Vui lòng chọn cửa hàng.");
            }
            if (employeeToEdit == null) {
                if (!Arrays.equals(password, confirm)) {
                    throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
                }
                employeeService.create(code, fullName, username, email, phone,
                        role, storeId, password);
            } else {
                if (password.length > 0 && !Arrays.equals(password, confirm)) {
                    throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
                }
                employeeService.update(number(employeeToEdit.get("employee_id")),
                        code, fullName, username, email, phone, role, storeId,
                        status, password);
            }

            if (onSaved != null) onSaved.run();
            dispose();
        } catch (SQLException | IllegalArgumentException | SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không thể lưu tài khoản nhân viên", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, (char) 0);
            Arrays.fill(confirm, (char) 0);
        }
    }

    private static String roleCode(String label) {
        if (label == null) return "SALES";
        return switch (label) {
            case "Quản trị viên" -> "ADMIN";
            case "Kho" -> "WAREHOUSE";
            case "Hậu mãi" -> "AFTERSALES";
            default -> "SALES";
        };
    }

    private static String roleLabel(String role) {
        return switch (role == null ? "" : role.toUpperCase(java.util.Locale.ROOT)) {
            case "ADMIN" -> "Quản trị viên";
            case "WAREHOUSE" -> "Kho";
            case "AFTERSALES" -> "Hậu mãi";
            default -> "Bán hàng";
        };
    }

    private static String statusCode(String label) {
        return "Đang khóa".equals(label) ? "LOCKED" : "ACTIVE";
    }

    private static String statusLabel(String status) {
        return "LOCKED".equalsIgnoreCase(status) ? "Đang khóa" : "Đang hoạt động";
    }

    private static String value(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value == null ? "" : value.toString();
    }

    private static long number(Object value) {
        return value instanceof Number number ? number.longValue() : -1L;
    }

    private static String escapeHtml(String value) {
        if (value == null) return "Lỗi cơ sở dữ liệu.";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnClose = new javax.swing.JButton();
        pnlFooter = new javax.swing.JPanel();
        btnHuy = new javax.swing.JButton();
        btnLuu = new javax.swing.JButton();
        pnlBody = new javax.swing.JPanel();
        pnlFormGrid = new javax.swing.JPanel();
        pnlMaNV = new javax.swing.JPanel();
        lblMaNV = new javax.swing.JLabel();
        txtMaNV = new javax.swing.JTextField();
        lblErrMaNV = new javax.swing.JLabel();
        pnlTrangThai = new javax.swing.JPanel();
        lblMaNV1 = new javax.swing.JLabel();
        lblErrMaNV1 = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        pnlHoTen = new javax.swing.JPanel();
        lblHoten = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        lblErrHoten = new javax.swing.JLabel();
        pnlTendangnhap = new javax.swing.JPanel();
        lblTendangnhap = new javax.swing.JLabel();
        txtTenDangNhap = new javax.swing.JTextField();
        lblErrMaNV3 = new javax.swing.JLabel();
        pnlEmail = new javax.swing.JPanel();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblErrMaNV4 = new javax.swing.JLabel();
        pnlSĐT = new javax.swing.JPanel();
        lblSĐT = new javax.swing.JLabel();
        txtSĐT = new javax.swing.JTextField();
        lblErrMaNV5 = new javax.swing.JLabel();
        pnlVaitro = new javax.swing.JPanel();
        lblVaitro = new javax.swing.JLabel();
        lblErrMaNV6 = new javax.swing.JLabel();
        cboVaiTro = new javax.swing.JComboBox<>();
        pnlCuahang = new javax.swing.JPanel();
        lblCuahang = new javax.swing.JLabel();
        lblErrMaNV7 = new javax.swing.JLabel();
        cboCuaHang = new javax.swing.JComboBox<>();
        pnlMatKhauBox = new javax.swing.JPanel();
        pnlMatKhauGrid = new javax.swing.JPanel();
        pnlMK1 = new javax.swing.JPanel();
        lblMatKhau = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JPasswordField();
        pnlMK2 = new javax.swing.JPanel();
        lblXacNhanMK = new javax.swing.JLabel();
        txtXacNhanMK = new javax.swing.JPasswordField();
        lblLuuYMK = new javax.swing.JLabel();

        setTitle("Thêm nhân viên (EmployeeFormDialog)");
        setModal(true);
        setUndecorated(true);
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(10, 33, 86));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 12));
        pnlHeader.setPreferredSize(new java.awt.Dimension(740, 48));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Thêm nhân viên (EmployeeFormDialog)");
        pnlHeader.add(lblTitle, java.awt.BorderLayout.CENTER);

        btnClose.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnClose.setForeground(new java.awt.Color(255, 255, 255));
        btnClose.setText("×");
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnClose.setFocusPainted(false);
        btnClose.setPreferredSize(new java.awt.Dimension(36, 36));
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });
        pnlHeader.add(btnClose, java.awt.BorderLayout.LINE_END);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(12, 24, 14, 24)));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 5));

        btnHuy.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHuy.setForeground(new java.awt.Color(15, 23, 42));
        btnHuy.setText("Hủy");
        btnHuy.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)));
        btnHuy.setPreferredSize(new java.awt.Dimension(78, 36));
        btnHuy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHuyActionPerformed(evt);
            }
        });
        pnlFooter.add(btnHuy);

        btnLuu.setBackground(new java.awt.Color(10, 33, 86));
        btnLuu.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLuu.setForeground(new java.awt.Color(255, 255, 255));
        btnLuu.setText("Lưu nhân viên");
        btnLuu.setBorderPainted(false);
        btnLuu.setOpaque(true);
        btnLuu.setPreferredSize(new java.awt.Dimension(136, 36));
        pnlFooter.add(btnLuu);

        getContentPane().add(pnlFooter, java.awt.BorderLayout.PAGE_END);

        pnlBody.setBackground(new java.awt.Color(255, 255, 255));
        pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 24, 16, 24));
        pnlBody.setLayout(new java.awt.BorderLayout(0, 12));

        pnlFormGrid.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormGrid.setLayout(new java.awt.GridLayout(4, 2, 18, 6));

        pnlMaNV.setBackground(new java.awt.Color(255, 255, 255));
        pnlMaNV.setLayout(new java.awt.BorderLayout(0, 3));

        lblMaNV.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaNV.setForeground(new java.awt.Color(15, 23, 42));
        lblMaNV.setText("Mã nhân viên *");
        pnlMaNV.add(lblMaNV, java.awt.BorderLayout.PAGE_START);

        txtMaNV.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtMaNV.setToolTipText("Nhập mã nhân viên...");
        txtMaNV.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        txtMaNV.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlMaNV.add(txtMaNV, java.awt.BorderLayout.CENTER);

        lblErrMaNV.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrMaNV.setForeground(new java.awt.Color(220, 38, 38));
        lblErrMaNV.setText("\" \"");
        lblErrMaNV.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlMaNV.add(lblErrMaNV, java.awt.BorderLayout.PAGE_END);

        pnlFormGrid.add(pnlMaNV);

        pnlTrangThai.setBackground(new java.awt.Color(255, 255, 255));
        pnlTrangThai.setLayout(new java.awt.BorderLayout(0, 3));

        lblMaNV1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaNV1.setForeground(new java.awt.Color(15, 23, 42));
        lblMaNV1.setText("Trạng thái");
        pnlTrangThai.add(lblMaNV1, java.awt.BorderLayout.PAGE_START);

        lblErrMaNV1.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrMaNV1.setForeground(new java.awt.Color(220, 38, 38));
        lblErrMaNV1.setText("\" \"");
        lblErrMaNV1.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlTrangThai.add(lblErrMaNV1, java.awt.BorderLayout.PAGE_END);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang hoạt động", "Ngừng hoạt động" }));
        pnlTrangThai.add(cboTrangThai, java.awt.BorderLayout.CENTER);

        pnlFormGrid.add(pnlTrangThai);

        pnlHoTen.setBackground(new java.awt.Color(255, 255, 255));
        pnlHoTen.setLayout(new java.awt.BorderLayout(0, 3));

        lblHoten.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblHoten.setForeground(new java.awt.Color(15, 23, 42));
        lblHoten.setText("Họ và tên *");
        pnlHoTen.add(lblHoten, java.awt.BorderLayout.PAGE_START);

        txtHoTen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtHoTen.setToolTipText("Nhập họ và tên...");
        txtHoTen.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        txtHoTen.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlHoTen.add(txtHoTen, java.awt.BorderLayout.CENTER);

        lblErrHoten.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrHoten.setForeground(new java.awt.Color(220, 38, 38));
        lblErrHoten.setText("\" \"");
        lblErrHoten.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlHoTen.add(lblErrHoten, java.awt.BorderLayout.PAGE_END);

        pnlFormGrid.add(pnlHoTen);

        pnlTendangnhap.setBackground(new java.awt.Color(255, 255, 255));
        pnlTendangnhap.setLayout(new java.awt.BorderLayout(0, 3));

        lblTendangnhap.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTendangnhap.setForeground(new java.awt.Color(15, 23, 42));
        lblTendangnhap.setText("jLabel1");
        pnlTendangnhap.add(lblTendangnhap, java.awt.BorderLayout.PAGE_START);

        txtTenDangNhap.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTenDangNhap.setToolTipText("Nhập tên đăng nhập...");
        txtTenDangNhap.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        txtTenDangNhap.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlTendangnhap.add(txtTenDangNhap, java.awt.BorderLayout.CENTER);

        lblErrMaNV3.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrMaNV3.setForeground(new java.awt.Color(220, 38, 38));
        lblErrMaNV3.setText("\" \"");
        lblErrMaNV3.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlTendangnhap.add(lblErrMaNV3, java.awt.BorderLayout.PAGE_END);

        pnlFormGrid.add(pnlTendangnhap);

        pnlEmail.setBackground(new java.awt.Color(255, 255, 255));
        pnlEmail.setLayout(new java.awt.BorderLayout(0, 3));

        lblEmail.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblEmail.setForeground(new java.awt.Color(15, 23, 42));
        lblEmail.setText("Email");
        pnlEmail.add(lblEmail, java.awt.BorderLayout.PAGE_START);

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtEmail.setToolTipText("Nhập Email");
        txtEmail.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        txtEmail.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlEmail.add(txtEmail, java.awt.BorderLayout.CENTER);

        lblErrMaNV4.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrMaNV4.setForeground(new java.awt.Color(220, 38, 38));
        lblErrMaNV4.setText("\" \"");
        lblErrMaNV4.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlEmail.add(lblErrMaNV4, java.awt.BorderLayout.PAGE_END);

        pnlFormGrid.add(pnlEmail);

        pnlSĐT.setBackground(new java.awt.Color(255, 255, 255));
        pnlSĐT.setLayout(new java.awt.BorderLayout(0, 3));

        lblSĐT.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSĐT.setForeground(new java.awt.Color(15, 23, 42));
        lblSĐT.setText("Số điện thoại");
        lblSĐT.setToolTipText("");
        pnlSĐT.add(lblSĐT, java.awt.BorderLayout.PAGE_START);

        txtSĐT.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtSĐT.setText("0");
        txtSĐT.setToolTipText("Nhập số điện thoại");
        txtSĐT.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        txtSĐT.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlSĐT.add(txtSĐT, java.awt.BorderLayout.CENTER);

        lblErrMaNV5.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrMaNV5.setForeground(new java.awt.Color(220, 38, 38));
        lblErrMaNV5.setText("\" \"");
        lblErrMaNV5.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlSĐT.add(lblErrMaNV5, java.awt.BorderLayout.PAGE_END);

        pnlFormGrid.add(pnlSĐT);

        pnlVaitro.setBackground(new java.awt.Color(255, 255, 255));
        pnlVaitro.setLayout(new java.awt.BorderLayout(0, 3));

        lblVaitro.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblVaitro.setForeground(new java.awt.Color(15, 23, 42));
        lblVaitro.setText("Vai trò * ");
        pnlVaitro.add(lblVaitro, java.awt.BorderLayout.PAGE_START);

        lblErrMaNV6.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrMaNV6.setForeground(new java.awt.Color(220, 38, 38));
        lblErrMaNV6.setText("\" \"");
        lblErrMaNV6.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlVaitro.add(lblErrMaNV6, java.awt.BorderLayout.PAGE_END);

        cboVaiTro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlVaitro.add(cboVaiTro, java.awt.BorderLayout.CENTER);

        pnlFormGrid.add(pnlVaitro);

        pnlCuahang.setBackground(new java.awt.Color(255, 255, 255));
        pnlCuahang.setLayout(new java.awt.BorderLayout(0, 3));

        lblCuahang.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCuahang.setForeground(new java.awt.Color(15, 23, 42));
        lblCuahang.setText("Cửa hàng *");
        lblCuahang.setToolTipText("");
        pnlCuahang.add(lblCuahang, java.awt.BorderLayout.PAGE_START);

        lblErrMaNV7.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrMaNV7.setForeground(new java.awt.Color(220, 38, 38));
        lblErrMaNV7.setText("\" \"");
        lblErrMaNV7.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlCuahang.add(lblErrMaNV7, java.awt.BorderLayout.PAGE_END);

        cboCuaHang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hà Nội", "TP. Hồ Chí Minh" }));
        pnlCuahang.add(cboCuaHang, java.awt.BorderLayout.CENTER);

        pnlFormGrid.add(pnlCuahang);

        pnlBody.add(pnlFormGrid, java.awt.BorderLayout.CENTER);

        pnlMatKhauBox.setBackground(new java.awt.Color(241, 245, 250));
        pnlMatKhauBox.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        pnlMatKhauBox.setLayout(new java.awt.BorderLayout(0, 8));

        pnlMatKhauGrid.setOpaque(false);
        pnlMatKhauGrid.setLayout(new java.awt.GridLayout(1, 2, 18, 0));

        pnlMK1.setOpaque(false);
        pnlMK1.setLayout(new java.awt.BorderLayout(0, 4));

        lblMatKhau.setText("jLabel1");
        pnlMK1.add(lblMatKhau, java.awt.BorderLayout.PAGE_START);

        txtMatKhau.setText("jPasswordField1");
        txtMatKhau.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlMK1.add(txtMatKhau, java.awt.BorderLayout.CENTER);

        pnlMatKhauGrid.add(pnlMK1);

        pnlMK2.setOpaque(false);
        pnlMK2.setLayout(new java.awt.BorderLayout(0, 4));

        lblXacNhanMK.setText("jLabel1");
        pnlMK2.add(lblXacNhanMK, java.awt.BorderLayout.PAGE_START);

        txtXacNhanMK.setText("jPasswordField1");
        txtXacNhanMK.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlMK2.add(txtXacNhanMK, java.awt.BorderLayout.CENTER);

        pnlMatKhauGrid.add(pnlMK2);

        pnlMatKhauBox.add(pnlMatKhauGrid, java.awt.BorderLayout.CENTER);

        lblLuuYMK.setForeground(new java.awt.Color(71, 85, 105));
        lblLuuYMK.setText("<html>Chỉ hiển thị khi tạo tài khoản mới; mật khẩu được băm trước khi lưu vào <code>employees.password_hash</code>.</html>");
        pnlMatKhauBox.add(lblLuuYMK, java.awt.BorderLayout.PAGE_END);

        pnlBody.add(pnlMatKhauBox, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlBody, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    
    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();        // TODO add your handling code here:
    }//GEN-LAST:event_btnCloseActionPerformed

    private void btnHuyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHuyActionPerformed
        dispose();
    }//GEN-LAST:event_btnHuyActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JComboBox<String> cboCuaHang;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JComboBox<String> cboVaiTro;
    private javax.swing.JLabel lblCuahang;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblErrHoten;
    private javax.swing.JLabel lblErrMaNV;
    private javax.swing.JLabel lblErrMaNV1;
    private javax.swing.JLabel lblErrMaNV3;
    private javax.swing.JLabel lblErrMaNV4;
    private javax.swing.JLabel lblErrMaNV5;
    private javax.swing.JLabel lblErrMaNV6;
    private javax.swing.JLabel lblErrMaNV7;
    private javax.swing.JLabel lblHoten;
    private javax.swing.JLabel lblLuuYMK;
    private javax.swing.JLabel lblMaNV;
    private javax.swing.JLabel lblMaNV1;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JLabel lblSĐT;
    private javax.swing.JLabel lblTendangnhap;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblVaitro;
    private javax.swing.JLabel lblXacNhanMK;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCuahang;
    private javax.swing.JPanel pnlEmail;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlFormGrid;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHoTen;
    private javax.swing.JPanel pnlMK1;
    private javax.swing.JPanel pnlMK2;
    private javax.swing.JPanel pnlMaNV;
    private javax.swing.JPanel pnlMatKhauBox;
    private javax.swing.JPanel pnlMatKhauGrid;
    private javax.swing.JPanel pnlSĐT;
    private javax.swing.JPanel pnlTendangnhap;
    private javax.swing.JPanel pnlTrangThai;
    private javax.swing.JPanel pnlVaitro;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtMaNV;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtSĐT;
    private javax.swing.JTextField txtTenDangNhap;
    private javax.swing.JPasswordField txtXacNhanMK;
    // End of variables declaration//GEN-END:variables
}
