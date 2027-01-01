package com.pcstore.ui.employee.dialog;

import java.awt.Dimension;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.WindowConstants;
import com.pcstore.config.AppSession;
import com.pcstore.service.EmployeeService;
import com.pcstore.ui.UiTask;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import javax.swing.*;
import javax.swing.DefaultComboBoxModel;

/** Giao diện thêm nhân viên trong NetBeans GUI Builder. */
public class EmployeeFormDialog extends JDialog {
    private long editingId;
    public EmployeeFormDialog() {
        this((Window) null);
    }

    public EmployeeFormDialog(Window owner) {
        super(owner, ModalityType.APPLICATION_MODAL);
        initComponents();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 420));
        setSize(820, 560);
        btnLuu.setEnabled(false);
        setLocationRelativeTo(owner);
    }
    public EmployeeFormDialog(Window owner, Map<String,Object> row) {
    this(owner);
    editingId = ((Number) row.get("employee_id")).longValue();
    txtMaNV.setText(Objects.toString(row.get("employee_code"), ""));
    txtMaNV.setEditable(false);
    txtHoTen.setText(Objects.toString(row.get("full_name"), ""));
    txtTenDangNhap.setText(Objects.toString(row.get("username"), ""));
    txtEmail.setText(Objects.toString(row.get("email"), ""));
    txtSĐT.setText(Objects.toString(row.get("phone"), ""));
    cboTrangThai.setModel(new DefaultComboBoxModel<>(
            new String[]{"Đang hoạt động", "Đang khóa"}));
    cboTrangThai.setSelectedIndex(
            "LOCKED".equals(row.get("status")) ? 1 : 0);
    long storeId = row.get("store_id") instanceof Number n
            ? n.longValue() : -1L;
    prepare(Objects.toString(row.get("role"), ""), storeId);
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

        setTitle("Thêm nhân viên mới");
        setModal(true);
        setUndecorated(true);
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(10, 33, 86));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 12));
        pnlHeader.setPreferredSize(new java.awt.Dimension(740, 48));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Thêm nhân viên mới");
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
        btnLuu.setText("Tạo nhân viên");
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
        lblErrMaNV.setText(" ");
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
        lblErrMaNV1.setText(" ");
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
        lblErrHoten.setText(" ");
        lblErrHoten.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlHoTen.add(lblErrHoten, java.awt.BorderLayout.PAGE_END);

        pnlFormGrid.add(pnlHoTen);

        pnlTendangnhap.setBackground(new java.awt.Color(255, 255, 255));
        pnlTendangnhap.setLayout(new java.awt.BorderLayout(0, 3));

        lblTendangnhap.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTendangnhap.setForeground(new java.awt.Color(15, 23, 42));
        lblTendangnhap.setText("Tên đăng nhập *");
        pnlTendangnhap.add(lblTendangnhap, java.awt.BorderLayout.PAGE_START);

        txtTenDangNhap.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTenDangNhap.setToolTipText("Nhập tên đăng nhập...");
        txtTenDangNhap.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        txtTenDangNhap.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlTendangnhap.add(txtTenDangNhap, java.awt.BorderLayout.CENTER);

        lblErrMaNV3.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrMaNV3.setForeground(new java.awt.Color(220, 38, 38));
        lblErrMaNV3.setText(" ");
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
        lblErrMaNV4.setText(" ");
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
        txtSĐT.setText("");
        txtSĐT.setToolTipText("Nhập số điện thoại");
        txtSĐT.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225)), javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        txtSĐT.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlSĐT.add(txtSĐT, java.awt.BorderLayout.CENTER);

        lblErrMaNV5.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblErrMaNV5.setForeground(new java.awt.Color(220, 38, 38));
        lblErrMaNV5.setText(" ");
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
        lblErrMaNV6.setText(" ");
        lblErrMaNV6.setPreferredSize(new java.awt.Dimension(0, 15));
        pnlVaitro.add(lblErrMaNV6, java.awt.BorderLayout.PAGE_END);

        cboVaiTro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Quản trị viên", "Bán hàng", "Kho", "Hậu mãi" }));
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
        lblErrMaNV7.setText(" ");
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

        lblMatKhau.setText("Mật khẩu *");
        pnlMK1.add(lblMatKhau, java.awt.BorderLayout.PAGE_START);

        txtMatKhau.setText("");
        txtMatKhau.setPreferredSize(new java.awt.Dimension(0, 36));
        pnlMK1.add(txtMatKhau, java.awt.BorderLayout.CENTER);

        pnlMatKhauGrid.add(pnlMK1);

        pnlMK2.setOpaque(false);
        pnlMK2.setLayout(new java.awt.BorderLayout(0, 4));

        lblXacNhanMK.setText("Xác nhận mật khẩu *");
        pnlMK2.add(lblXacNhanMK, java.awt.BorderLayout.PAGE_START);

        txtXacNhanMK.setText("");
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

    private final EmployeeService service = new EmployeeService();
    private final EmployeeOptions options = new EmployeeOptions();
    private boolean saved;
    public boolean isSaved() { return saved; }
    private void prepare(String role, long storeId) {
    cboTrangThai.setModel(new DefaultComboBoxModel<>(new String[]{"Đang hoạt động"}));
    cboTrangThai.setEnabled(false);
    prepare("SALES", AppSession.getStoreId());
    cboCuaHang.removeAllItems();
    cboVaiTro.setEnabled(false);
    cboCuaHang.setEnabled(false);
    btnLuu.addActionListener(e -> saveEmployee());
    addWindowListener(new java.awt.event.WindowAdapter() {
        @Override public void windowOpened(java.awt.event.WindowEvent e) {
            btnLuu.setEnabled(true);
            UiTask.load(btnLuu, service::findStores, rows -> {
                options.fill(cboVaiTro, cboCuaHang, rows, role, storeId);
                cboVaiTro.setEnabled(true);
                cboCuaHang.setEnabled(true);
                btnLuu.setEnabled(!rows.isEmpty());
                if (rows.isEmpty()) JOptionPane.showMessageDialog(
                        btnLuu, "Chưa có cửa hàng đang hoạt động.");
            });
        }
    });
}

    private void finishSave() {
        saved = true;
        dispose();
    }

    private void saveEmployee() {
    String code = txtMaNV.getText(), name = txtHoTen.getText();
    String login = txtTenDangNhap.getText(), email = txtEmail.getText();
    String phone = txtSĐT.getText(), role = options.role(cboVaiTro);
    long store = options.store(cboCuaHang);
    if (store <= 0 || role.isBlank()) {
        JOptionPane.showMessageDialog(this, "Hãy chọn vai trò và cửa hàng.");
        return;
    }
    char[] pass = txtMatKhau.getPassword(), confirm = txtXacNhanMK.getPassword();
    boolean match = Arrays.equals(pass, confirm);
    Arrays.fill(confirm, '\0');
    if (!match || pass.length < 8) {
        Arrays.fill(pass, '\0');
        JOptionPane.showMessageDialog(this, "Mật khẩu phải có ít nhất 8 ký tự và khớp xác nhận.");
        return;
    }
    txtMatKhau.setText("");
    txtXacNhanMK.setText("");
    UiTask.run(this, btnLuu, () -> {
        try {
            service.create(code, name, login, email, phone, role, store, pass);
            return true;
        } finally {
            Arrays.fill(pass, '\0');
        }
    }, ok -> finishSave());
}
    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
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
