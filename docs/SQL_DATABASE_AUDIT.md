# SQL Database Audit – schema nền và storefront

Schema nền `Database/pc_store_management_sqlserver.sql` tạo 17 bảng: stores, employees, customers, categories, brands, products, inventory, suppliers, purchase_receipts, purchase_receipt_items, promotions, sales_orders, sales_order_items, pc_builds, pc_build_items, warranty_cards, return_requests.

`Database/02_customer_storefront_migration.sql` thêm 1 bảng customer_accounts và các cột sales_orders.order_channel, recipient_name, recipient_phone, shipping_address, customer_note; cho employee_id và pc_builds.employee_id nullable trong trường hợp storefront/khách. Sau migration có 18 bảng.

Base schema có 8 employee seed với password_hash NULL; M1 phải khởi tạo password hash trước khi tài khoản nhân viên đăng nhập được. customers ban đầu chỉ có hồ sơ, chưa có credential; customer_accounts là nơi lưu credential tách riêng.

## Các kiểm tra bắt buộc trước khi chạy app

1. Sao lưu DB nếu có dữ liệu cần giữ.
2. Chạy schema gốc trên DB mới; chú ý script schema gốc DROP database cùng tên.
3. Chạy seed một lần.
4. Chạy migration 02.
5. Chạy `Database/03_verify_seed.sql`. Script này kiểm tra schema nền, storefront table, order_channel và nullability của employee_id.
6. Từ NetBeans chạy `com.pcstore.config.DatabaseConnectionTest` và xác nhận 18 tables sau migration.

Migration 02 là additive và có guard để chạy lại; tuy nhiên vẫn phải chạy trên SQL Server test trước khi dùng với dữ liệu thật. Không coi Maven Verify là kiểm thử SQL migration.

## Giới hạn dữ liệu

Không có return_items, invoice riêng, payment history riêng, service_tickets, reviews, wishlist hoặc chat. Promotions không có quan hệ tới products/categories. Không có payment gateway, e-invoice hoặc shipping tracking.
