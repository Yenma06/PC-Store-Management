# Database – SQL Server

## Thứ tự chạy

1. `pc_store_management_sqlserver.sql` – tạo schema nền; script DROP rồi tạo lại database cùng tên, vì vậy phải backup trước.
2. `pc_store_management_hacom_seed_sqlserver.sql` – nạp seed, chạy một lần trên database mới.
3. `02_customer_storefront_migration.sql` – mở rộng cho tài khoản khách và đặt đơn trực tuyến.

`03_verify_seed.sql` dùng để kiểm tra seed.

## Migration storefront

Migration 02 tạo `customer_accounts` liên kết 1-1 với `customers`, thêm `order_channel` và thông tin người nhận/giao hàng vào `sales_orders`, cho phép `employee_id` NULL chỉ với đơn CUSTOMER, và cho phép khách lưu PC build không cần employee_id.

Migration không DROP database. Xem `../docs/CUSTOMER_STOREFRONT_ARCHITECTURE.md` và `../docs/SQL_DATABASE_AUDIT.md`. Không lưu mật khẩu thô.
