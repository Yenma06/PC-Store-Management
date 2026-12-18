# Properties – cấu hình kết nối local

## Thiết lập lần đầu

1. Chạy ứng dụng hoặc thực hiện thao tác cần SQL Server. Nếu `db.properties` chưa tồn tại, ứng dụng tự tạo file này bằng cách sao chép `db.properties.example`.
2. Chọn **Mở file cấu hình** khi ứng dụng hỏi, hoặc tự mở `Properties/db.properties` bằng Notepad/VS Code.
3. Sửa các giá trị:
   - `db.url`: JDBC URL tới SQL Server trên máy bạn.
   - `db.user`: tài khoản SQL Server.
   - `db.password`: mật khẩu tài khoản đó; thay `CHANGE_ME` bằng mật khẩu thật.
4. Lưu file, quay lại ứng dụng và thử đăng nhập/đăng ký lại. Ứng dụng sẽ đọc lại cấu hình mới khi thử lại.
5. Có thể chạy `DatabaseConnectionTest` trong NetBeans để kiểm tra riêng kết nối.

## Bảo mật

File local `db.properties` đã được `.gitignore` loại trừ. Không commit, upload lên GitHub hoặc gửi mật khẩu cho thành viên khác. Mỗi người tự cấu hình file này trên máy của mình.

Chi tiết thứ tự tạo database nằm trong `Database/README.md`; hướng dẫn mở project nằm trong README.md ở thư mục gốc.
