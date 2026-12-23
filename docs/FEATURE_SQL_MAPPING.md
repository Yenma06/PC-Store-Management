# Feature-to-SQL mapping – employee application

## Schema nền

`Database/pc_store_management_sqlserver.sql` tạo 17 bảng: stores, employees, customers, categories, brands, products, inventory, suppliers, purchase_receipts, purchase_receipt_items, promotions, sales_orders, sales_order_items, pc_builds, pc_build_items, warranty_cards và return_requests.

Không có migration storefront trong nhánh hiện tại. Không có customer_accounts, order_channel hoặc các cột giao hàng trực tuyến.

| Chức năng | Bảng | Owner | Quy tắc |
|---|---|---|---|
| Đăng nhập nhân viên | employees | M1 | status ACTIVE; xác minh password_hash |
| Quản lý nhân viên | employees, stores | M1 | store_id và role hợp lệ |
| Sản phẩm | products | M2 | sale_price/cost_price và status |
| Danh mục/thương hiệu | categories, brands | M2 | Unique name |
| Build PC nội bộ | pc_builds, pc_build_items | M2 | employee_id NOT NULL |
| POS | sales_orders, sales_order_items | M3 | employee_id và store_id bắt buộc |
| Người mua trên hóa đơn | customers, sales_orders | M3 | customer_id nullable; dữ liệu tham chiếu |
| Voucher | promotions | M5 service, M3 caller | M3 gọi validateForCheckout |
| Tồn theo cửa hàng | inventory | M4 | M2/M3 chỉ gọi InventoryService |
| Nhập hàng | suppliers, purchase_receipts, purchase_receipt_items, inventory | M4 | Xác nhận phiếu cộng tồn một lần |
| Bảo hành | warranty_cards, sales_order_items, sales_orders, products, customers | M5 | Liên kết tới order item; customers chỉ để hiển thị liên hệ |
| Đổi trả | return_requests, sales_orders, customers | M5 | Lưu yêu cầu cấp đơn, không có return_items |
| Báo cáo doanh thu | sales_orders, sales_order_items | M5 | Theo thời gian/store; xử lý đơn hủy |
| Báo cáo tồn | inventory, products | M4 | M4 owner |

## Checkout POS

1. Lấy employee_id và store_id từ AppSession; không nhận chúng làm giá trị tin cậy từ UI.
2. customer_id có thể null; nếu có, phải là bản ghi hợp lệ trong customers.
3. Đọc lại giá sản phẩm qua ProductService trước khi ghi.
4. Kiểm tra voucher qua PromotionService.
5. Khóa/kiểm tra/trừ tồn qua InventoryService bằng cùng JDBC Connection.
6. Insert sales_orders và sales_order_items trong một transaction; rollback nếu bất kỳ bước nào thất bại.
7. Schema nền yêu cầu employee_id NOT NULL. Không insert order_channel hoặc các trường recipient/shipping.

## Giới hạn

Không có cổng ngân hàng, theo dõi shipper, hóa đơn VAT/e-invoice, return_items, service_tickets hoặc invoice table riêng. Không thiết kế các chức năng này như thể đã được persist.
