# Feature-to-SQL mapping – base schema + storefront migration

## Schema

Schema gốc `Database/pc_store_management_sqlserver.sql` tạo 17 bảng: stores, employees, customers, categories, brands, products, inventory, suppliers, purchase_receipts, purchase_receipt_items, promotions, sales_orders, sales_order_items, pc_builds, pc_build_items, warranty_cards, return_requests.

Migration `Database/02_customer_storefront_migration.sql` thêm:
- `customer_accounts`;
- `sales_orders.order_channel`, `recipient_name`, `recipient_phone`, `shipping_address`, `customer_note`;
- cho phép `sales_orders.employee_id` NULL cho đơn CUSTOMER;
- cho phép `pc_builds.employee_id` NULL khi cấu hình của khách có customer_id.

Sau migration có 18 bảng. Thứ tự chạy và kiểm tra nằm trong README và SQL_DATABASE_AUDIT.md.

## Mapping

| Hạng mục | Bảng | Owner | Lưu ý |
|---|---|---|---|
| Đăng nhập nhân viên | employees | M1 | Seed password_hash NULL, M1 cần quy trình khởi tạo hash |
| Đăng ký/đăng nhập khách | customers, customer_accounts | M1 | Tạo hồ sơ + credential trong transaction |
| Hồ sơ khách đang đăng nhập | customers/customer_accounts | M1 | Không lộ hash; CustomerProfilePanel thuộc M1 |
| Quản lý danh sách khách nội bộ | customers | M3 | CustomerDAO chỉ phục vụ nhân viên |
| Store/catalog/detail | products, categories, brands | M2 | ProductService cung cấp read API |
| Tồn theo cửa hàng | inventory | M4 | Dùng InventoryService.availableQuantity(storeId, productId) |
| Trang chủ khách | products/categories; tổng tồn dùng tham khảo | M1 đọc ProductService M2 | featuredProducts giới hạn 12; không dùng tổng tồn để hứa còn hàng tại chi nhánh |
| PC build khách | pc_builds, pc_build_items | M2 | customer_id; employee_id NULL; lọc theo session |
| Cart | In-memory | M3 | Không lưu SQL ở phiên bản này |
| Đặt đơn online | sales_orders, sales_order_items, inventory, promotions | M3 + M4 + M5 | Customer channel, employee_id NULL, recipient fields required |
| POS | sales_orders, sales_order_items, inventory | M3 + M4 | Store channel, employee_id required |
| Lịch sử đơn khách | sales_orders/items | M3 | Bắt buộc filter current customer_id |
| Voucher | promotions | M5 (service), M3 caller | Không map tới SKU/category |
| Warranty | warranty_cards + order items | M5 | Lọc theo khách |
| Return | return_requests | M5 | Cấp đơn, không item level |
| Nhập hàng/nhà cung cấp | suppliers, purchase_receipts, purchase_receipt_items, inventory | M4 | M4 ghi tồn kho khi xác nhận phiếu |
| Báo cáo doanh thu | sales_orders | M5 | Theo thời gian, loại đơn hủy |
| F43/stock report | inventory + sales_order_items | M4 | M4 owner |

## Giới hạn schema

Không có cổng ngân hàng, thanh toán COD thực, theo dõi shipper, hóa đơn VAT/e-invoice, wishlist, product reviews, chat, service_tickets hoặc return_items. Không có bảng invoice riêng. Không có quan hệ promotion-product/category. Do đó không thiết kế các chức năng này như đã được lưu trong DB.

## Checkout contract

1. Lấy customer_id/employee_id từ AppSession tương ứng.
2. Chọn store_id hợp lệ; không dùng -1.
3. Đọc lại giá và trạng thái sản phẩm từ ProductService M2 trước khi ghi đơn.
4. Kiểm tra voucher qua PromotionService M5.
5. Kiểm tra/khóa/trừ tồn qua InventoryService M4 bằng cùng JDBC Connection.
6. Insert sales_orders + sales_order_items trong một transaction; rollback nếu bất kỳ bước nào thất bại.
7. Không tin tổng tiền, employee_id hoặc customer_id do client gửi.
