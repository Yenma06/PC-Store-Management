# Kết nối Java với SQL Server chính thức

## 1. Chuẩn bị SQL Server

- SQL Server service đang chạy.
- Bật TCP/IP nếu kết nối qua port 1433; kiểm tra instance/port.
- Dùng SQL Authentication hoặc cấu hình xác thực tương ứng.

## 2. Chạy SQL theo thứ tự

1. `Database/pc_store_management_sqlserver.sql`
2. `Database/pc_store_management_hacom_seed_sqlserver.sql`
3. `Database/03_verify_seed.sql`

**Cảnh báo:** file schema DROP rồi tạo lại database `pc_store_management` nếu đang tồn tại. Sao lưu trước; không chạy lại nếu không muốn mất dữ liệu đã nhập.

## 3. Cấu hình local

Copy `Properties/db.properties.example` thành `Properties/db.properties`.

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=pc_store_management;encrypt=true;trustServerCertificate=true;loginTimeout=10
db.user=sa
db.password=MAT_KHAU_SQL_SERVER
```

Nếu dùng SQLEXPRESS xem ví dụ trong file. Không commit db.properties.

## 4. Mở và chạy

- Mở NetBeans → File → Open Project → thư mục có `pom.xml`.
- Reload Project để tải Maven dependencies.
- Run `com.pcstore.Main` để mở shell. Shell có thể mở ngay cả khi chưa cấu hình SQL.
- Run File `com.pcstore.config.DatabaseConnectionTest` để kiểm tra database.

## 5. Giới hạn xác thực

Seed hiện có password_hash NULL. Main mở ở chế độ thiết kế. M1 phải tạo hash/luồng đặt mật khẩu trước khi chuyển Main sang LoginForm làm điểm vào. Không dùng mật khẩu plaintext.
