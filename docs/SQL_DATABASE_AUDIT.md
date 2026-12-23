# SQL database audit – employee application

## 1. Schema hiện hành

Dùng `Database/pc_store_management_sqlserver.sql` làm schema nền. File tạo 17 bảng: stores, employees, customers, categories, brands, products, inventory, suppliers, purchase_receipts, purchase_receipt_items, promotions, sales_orders, sales_order_items, pc_builds, pc_build_items, warranty_cards và return_requests.

Không cần `02_customer_storefront_migration.sql`. Không có `customer_accounts`, order_channel, trường recipient/shipping hoặc đơn online trong phạm vi branch này.

## 2. Quy tắc dữ liệu

- `employees.password_hash` lưu hash, không lưu mật khẩu thô. Nhân viên phải ACTIVE và có store_id.
- `sales_orders.employee_id` NOT NULL vì mọi đơn được tạo từ POS bởi nhân viên.
- `sales_orders.customer_id` nullable, tham chiếu hồ sơ người mua nếu có; bỏ trống vẫn có thể tạo đơn POS.
- `pc_builds.employee_id` NOT NULL; bản build được tạo trong nghiệp vụ nội bộ.
- Bảng `customers` vẫn được dùng làm dữ liệu liên hệ tham chiếu trong đơn hàng và hậu mãi. Không có login credentials.

## 3. Thứ tự cài đặt

1. Backup nếu CSDL có dữ liệu cần giữ.
2. Chạy schema nền trên database thử nghiệm mới; lưu ý schema script DROP database cùng tên.
3. Chạy seed một lần.
4. Chạy `Database/03_verify_seed.sql`.
5. Chạy `DatabaseConnectionTest` trong NetBeans và xác nhận kết nối đến `pc_store_management`.

Maven Verify không thay thế kiểm thử SQL trên SQL Server.

## 4. Lưu ý phạm vi

Không có payment gateway, shipper tracking, e-invoice, return_items, service_tickets hoặc bảng invoice riêng. Không thiết kế các luồng này như thể đã được lưu trong DB.
