# SQL Database Audit – schema nền và storefront

Schema nền `Database/pc_store_management_sqlserver.sql` tạo 17 bảng: stores, employees, customers, categories, brands, products, inventory, suppliers, purchase_receipts, purchase_receipt_items, promotions, sales_orders, sales_order_items, pc_builds, pc_build_items, warranty_cards, return_requests.

`Database/02_customer_storefront_migration.sql` thêm 1 bảng customer_accounts và các cột sales_orders.order_channel, recipient_name, recipient_phone, shipping_address, customer_note; cho employee_id và pc_builds.employee_id nullable trong các trường hợp storefront/khách. Sau migration có 18 bảng.

Base schema có 8 employee seed với password_hash NULL; M1 phải tạo hash an toàn trước khi login nhân viên hoạt động. customers ban đầu chỉ có hồ sơ, chưa có credential. customer_accounts là credential tách riêng.

Các bảng warranty_cards và return_requests đã có. Schema không có return_items, invoice riêng, payment history riêng, service_tickets, reviews, wishlist hoặc chat. Promotion không link product/category. Không có payment gateway, e-invoice hoặc shipping tracking.

Thứ tự: backup; chạy schema gốc trên DB mới; chạy seed một lần; chạy migration 02; chạy 03_verify_seed. Schema gốc DROP DB hiện tại; migration 02 không DROP.
