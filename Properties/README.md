# Properties – cấu hình kết nối local

## Thiết lập lần đầu

1. Chạy ứng dụng hoặc thao tác cần SQL Server. Nếu chưa có `db.properties`, ứng dụng tự sao chép `db.properties.example`.
2. Mặc định mẫu dùng **Windows Authentication**:
   - Giữ `db.authentication=windows`.
   - Dùng JDBC URL đúng với SQL Server trên máy bạn.
   - Build Maven để tải DLL xác thực phù hợp với JDK 32/64-bit và chép vào `target/native`.
3. Chạy tại thư mục gốc project:

   ```bash
   mvn process-resources
   ```

4. Khởi động lại ứng dụng. Có thể chạy `DatabaseConnectionTest` trong NetBeans để kiểm tra riêng kết nối.

## Dùng SQL Server Authentication

Chỉ chọn chế độ này khi SQL Server đã bật chế độ Mixed Mode và bạn có tài khoản SQL Login:

```properties
db.authentication=sql
db.url=jdbc:sqlserver://localhost:1433;databaseName=pc_store_management;encrypt=true;trustServerCertificate=true;loginTimeout=10
db.user=your_sql_login
db.password=your_sql_password
```

Để dùng Windows Authentication, không cần điền `db.user` hoặc `db.password`. DLL xác thực phải cùng kiến trúc với JDK đang chạy.

## Bảo mật

File local `db.properties` đã được `.gitignore` loại trừ. Không commit, upload lên GitHub hoặc gửi mật khẩu cho thành viên khác. Mỗi người tự cấu hình file này trên máy của mình.

Chi tiết thứ tự tạo database nằm trong `Database/README.md`; hướng dẫn mở project nằm trong README.md ở thư mục gốc.
