# Integration Contract – tránh xung đột giữa module

## Shells

M1 duy nhất sửa LoginForm, AppSession, MainForm, CustomerMainForm, Main.java. MainForm là nhân viên; CustomerMainForm là cửa hàng khách. Route khách ổn định: home, catalog, pcbuilder, promotions, cart, orders, warranty, profile. M1 đăng ký page; module owner không sửa shell.

## API/DAO boundaries

- **M2 Product:** sở hữu ProductDAO, product models và trang product/storefront. Không UPDATE inventory.
- **M4 Inventory:** sở hữu InventoryDAO/InventoryService. Công bố API query availability, verify quantity, decrement stock trong transaction, receive stock. Chỉ M4 viết inventory SQL.
- **M5 Promotion:** sở hữu PromotionDAO/PromotionService và aftersales. Công bố API kiểm tra voucher trả promotion id, discount và lý do lỗi. Chỉ M5 sửa logic khuyến mãi.
- **M3 Sales:** sở hữu SalesService và order DAO. Tạo POS + online order; gọi ProductDAO M2, InventoryService M4 và PromotionService M5.
- **M1 Auth:** sở hữu customer_accounts/customer registration/login. Public signup chỉ CUSTOMER.

Mỗi owner phải ghi signature DTO/public service trong PR đầu tiên của module. Không tự đổi chữ ký do thành viên khác sở hữu.

## Transaction rules

M3 tạo đơn bằng một Connection và một transaction: re-read price, check promotion, check inventory, insert order/items, decrement inventory qua API transactional M4, commit/rollback. M4 tự quản lý transaction phiếu nhập. Không dùng nhiều connection riêng lẻ trong một transaction.

Online order: order_channel=CUSTOMER, customer_id từ session, employee_id=NULL, store_id đã chọn, recipient_name/phone/address required. POS: order_channel=STORE, employee_id required.
