package com.pcstore.service;

import com.pcstore.config.AppSession;
import com.pcstore.dao.ProfileDAO;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Map;

public final class ProfileService {
    private final ProfileDAO dao = new ProfileDAO();

    private void checkLogin() {
        if (!AppSession.isAuthenticated() || AppSession.getEmployeeId() <= 0
                || AppSession.getStoreId() <= 0)
            throw new SecurityException("Vui lòng đăng nhập lại.");
    }

    public Map<String,Object> account() throws SQLException {
        checkLogin();
        return dao.account(AppSession.getEmployeeId());
    }

    public Map<String,Object> store() throws SQLException {
        checkLogin();
        return dao.store(AppSession.getStoreId());
    }

    public void saveStore(String name, String phone, String address, boolean active)
            throws SQLException {
        checkLogin();
        if (!"ADMIN".equals(AppSession.getRole()))
            throw new SecurityException("Chỉ ADMIN được lưu cửa hàng.");
        if (name.isBlank() || name.length() > 120)
            throw new IllegalArgumentException("Tên cửa hàng phải từ 1 đến 120 ký tự.");
        if (!phone.matches("[0-9+() .-]{7,30}") || !phone.matches(".*[0-9].*"))
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        if (address.isBlank() || address.length() > 255)
            throw new IllegalArgumentException("Địa chỉ phải từ 1 đến 255 ký tự.");
        if (dao.saveStore(AppSession.getStoreId(), name, phone, address, active) != 1)
            throw new IllegalArgumentException("Không lưu được cửa hàng.");
    }

    public void changePassword(char[] old, char[] next, char[] confirm) throws SQLException {
        checkLogin();
        long id = AppSession.getEmployeeId();
        if (old.length == 0 || next.length < 8)
            throw new IllegalArgumentException("Nhập mật khẩu cũ và mật khẩu mới tối thiểu 8 ký tự.");
        if (!Arrays.equals(next, confirm))
            throw new IllegalArgumentException("Xác nhận mật khẩu không khớp.");
        if (Arrays.equals(old, next))
            throw new IllegalArgumentException("Mật khẩu mới phải khác mật khẩu cũ.");
        String hash = dao.currentHash(id);
        if (!PasswordService.verify(old, hash))
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        if (dao.replaceHash(id, hash, PasswordService.hash(next)) != 1)
            throw new IllegalArgumentException("Tài khoản đã thay đổi. Hãy đăng nhập lại.");
    }
}
