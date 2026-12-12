# Database – SQL Server

## Thứ tự chạy

1. `pc_store_management_sqlserver.sql` – tạo schema nền; script DROP rồi tạo lại database cùng tên, vì vậy phải backup trước hoặc chỉ chạy trên DB mới.
2. `pc_store_management_hacom_seed_sqlserver.sql` – nạp seed, chạy một lần trên database mới.
3. `02_customer_storefront_migration.sql` – mở rộng cho tài khoản khách, đơn trực tuyến và PC build do khách lưu.
4. `03_verify_seed.sql` – kiểm tra seed, migration, cột, nullability và constraint cần thiết cho customer storefront.

Sau migration 02, database dự kiến có 18 bảng (17 bảng schema nền + customer_accounts).

## Migration storefront

Migration 02 tạo customer_accounts liên kết 1-1 với customers, thêm order_channel và thông tin người nhận/giao hàng vào sales_orders, cho phép employee_id NULL chỉ với đơn CUSTOMER, và cho phép khách lưu PC build không cần employee_id.

Migration 02 không DROP database. Tuy vậy, phải chạy trên database thử nghiệm trước và kiểm tra kết quả bằng script 03; Maven Verify không thực thi SQL Server DDL.

## Cảnh báo

- Schema gốc có DROP database cùng tên. Không chạy lại trên DB có dữ liệu cần giữ nếu chưa backup.
- Seed chỉ chạy một lần trên DB mới để tránh dữ liệu mẫu bị nhân đôi.
- Không lưu mật khẩu dạng rõ trong SQL hoặc source code.
- Thông tin kết nối local đặt trong Properties/db.properties; chỉ commit file db.properties.example.
- Xem thêm ../docs/CUSTOMER_STOREFRONT_ARCHITECTURE.md và ../docs/SQL_DATABASE_AUDIT.md.
