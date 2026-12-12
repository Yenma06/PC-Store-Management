# Feature-to-SQL mapping – base schema + storefront migration

## Schema nền

`pc_store_management_sqlserver.sql` tạo 17 bảng: stores, employees, customers, categories, brands, products, inventory, suppliers, purchase_receipts, purchase_receipt_items, promotions, sales_orders, sales_order_items, pc_builds, pc_build_items, warranty_cards, return_requests.

## Migration số 02

`Database/02_customer_storefront_migration.sql`:
- thêm `customer_accounts` (1 bảng);
- thêm order_channel, recipient_name, recipient_phone, shipping_address, customer_note vào sales_orders;
- cho phép sales_orders.employee_id NULL khi order_channel=CUSTOMER;
- cho phép pc_builds.employee_id NULL nếu cấu hình có customer_id.

Sau migration có 18 bảng. Không sửa schema nền hoặc seed.

## Mapping

| Hạng mục | Bảng | Owner | Lưu ý |
|---|---|---|---|
| Đăng nhập nhân viên | employees | M1 | Seed password_hash NULL |
| Đăng ký/đăng nhập khách | customers, customer_accounts | M1 | Tạo hồ sơ và hash trong transaction |
| Store/catalog/detail | products, categories, brands, inventory | M2 + M4 | M4 chỉ định nghĩa query tồn |
| PC build khách | pc_builds, pc_build_items | M2 | customer_id; employee_id NULL |
| Cart | In-memory | M3 | Không lưu SQL ở phiên bản này |
| Đặt đơn online | sales_orders, sales_order_items, inventory, promotions | M3 + M4 + M5 | Customer channel, employee_id NULL |
| POS | sales_orders, sales_order_items, inventory | M3 + M4 | Store channel, employee_id required |
| Hồ sơ khách | customers/customer_accounts | M3 (profile), M1 (credentials) | Không lộ hash |
| Lịch sử đơn | sales_orders/items | M3 | Bắt buộc filter current customer |
| Voucher | promotions | M5 (service), M3 caller | Không map tới SKU/category |
| Warranty | warranty_cards + order items | M5 | Lọc theo khách |
| Return | return_requests | M5 | Cấp đơn, không item level |
| Inventory | inventory | M4 | M2/M3 chỉ gọi API |
| F43/stock report | inventory + sales_order_items | M4 | M4 owner |
| Revenue/CSV | sales_orders/items | M5 | F42/F44 |

## Hạn chế

Không có cổng ngân hàng, thanh toán COD thực, theo dõi shipper, hóa đơn VAT/e-invoice, wishlist, product reviews, chat, service_tickets hoặc return_items. Không có bảng invoice riêng. Không có quan hệ promotion-product/category. Do đó không thiết kế các chức năng này như đã được lưu trong DB.

## Quy tắc checkout

M3 sở hữu SalesService và transaction:
1. Lấy customer_id từ AppSession, không nhận từ UI.
2. Đọc lại sản phẩm/giá từ ProductDAO M2.
3. Kiểm tra voucher qua PromotionService M5.
4. Kiểm tra và cập nhật inventory qua InventoryService M4.
5. Insert sales_orders với order_channel=CUSTOMER, employee_id=NULL, recipient data và store_id.
6. Insert sales_order_items; commit/rollback cùng transaction.
7. Không tin tổng tiền do client gửi.
