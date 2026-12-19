# form-giaodienlog – Đăng nhập nhân viên

- Phụ trách: M1.
- File chạy thực tế: `src/main/java/com/pcstore/ui/auth/LoginForm.java` và `LoginForm.form`.
- Màn hình chỉ gồm tên đăng nhập, mật khẩu và nút Đăng nhập.
- Xác thực tài khoản từ bảng `employees` qua `EmployeeAccountService`.
- Tài khoản phải ACTIVE, có `password_hash` hợp lệ và được gán cửa hàng.
- Mở file `.java` trong NetBeans rồi chọn Design để chỉnh giao diện; luôn commit cả cặp `.java` + `.form`.
- Không có chế độ khách hàng, đăng ký khách hoặc luồng chuyển sang CustomerMainForm.
- Không gửi hoặc commit `Properties/db.properties`; file này đã được gitignore.
