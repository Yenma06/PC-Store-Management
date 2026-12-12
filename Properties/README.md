# Properties – cấu hình kết nối local

1. Copy file `db.properties.example` ngay trong thư mục này.
2. Đổi tên bản copy thành `db.properties`.
3. Mở `db.properties` bằng Notepad/VS Code và sửa:
   - `db.url`: JDBC URL tới SQL Server trên máy bạn.
   - `db.user`: tài khoản SQL Server.
   - `db.password`: mật khẩu tài khoản đó.
4. Lưu file và chạy DatabaseConnectionTest trong NetBeans để kiểm tra.

File local `db.properties` đã được .gitignore loại trừ. Không commit, upload lên GitHub hoặc gửi mật khẩu cho thành viên khác. Mỗi người tự tạo file này trên máy của mình.

Chi tiết thứ tự tạo database nằm trong `Database/README.md`; hướng dẫn mở project nằm trong README.md ở thư mục gốc.
