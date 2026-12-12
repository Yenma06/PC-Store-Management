# Integration Contract – hợp đồng nền dùng chung cho M1–M5

Tài liệu này là nguồn chuẩn về ranh giới module. Các API nền bên dưới đã được chuẩn hóa trong nhánh `fix/pre-handoff-integration`; thành viên không cần tự viết lại các phần này.

## 1. Shell và quyền sở hữu

- M1 duy nhất sửa `LoginForm`, `AppSession`, `Main.java`, `MainForm`, `CustomerMainForm`, `StoreHomePanel`, `CustomerProfilePanel`.
- `MainForm` là cửa sổ nhân viên; `CustomerMainForm` là cửa hàng khách hàng.
- M1 đăng ký tất cả route. M2–M5 chỉ làm nội dung JPanel/JDialog của mình, không sửa shell.
- Đăng xuất ở cả hai shell đưa người dùng trở về LoginForm.

Customer routes: home (M1), catalog (M2), pcbuilder (M2), promotions (M5), cart (M3), orders (M3), warranty (M5), profile (M1).

## 2. API dùng chung đã chuẩn hóa

### M2 – Product read API

M2 sở hữu `ProductDAO` và `ProductService`.

- M1 lấy danh sách ngắn cho trang chủ bằng `new ProductService().featuredProducts(4)`.
- Không gọi `ProductDAO` trực tiếp từ UI của M1.
- `featuredProducts(limit)` chỉ trả tối đa 12 sản phẩm đang SELLING; `total_stock` trong danh sách này là tổng tồn toàn hệ thống vì khách chưa chọn cửa hàng.
- Catalog/chi tiết sản phẩm muốn hiển thị tồn tại một cửa hàng cụ thể phải gọi M4 `InventoryService.availableQuantity(storeId, productId)`; không dùng tổng tồn toàn hệ thống để kết luận còn hàng ở một cửa hàng.

### M4 – Inventory API

M4 duy nhất sở hữu `InventoryDAO`, `InventoryService`, và mọi câu SQL ghi vào `dbo.inventory`.

Public methods:
- `listByStore(long storeId)`
- `lowStock(long storeId)`
- `availableQuantity(long storeId, long productId)`
- `lockAndReadQuantity(Connection connection, long storeId, long productId)`
- `decrementForSale(Connection connection, long storeId, long productId, int quantity)`

M3 gọi `decrementForSale` bằng đúng JDBC Connection thuộc transaction đang tạo đơn. Không viết SQL UPDATE inventory trong SalesService/UI. M2 chỉ gọi API đọc tồn.

### M5 – Promotion API

M5 sở hữu `PromotionDAO`/`PromotionService` và quy tắc áp voucher. M3 là bên gọi khi checkout; M3 không tự viết SQL hoặc tính lại quy tắc voucher. API validation chi tiết phải được M5 công bố trước khi M3 nối checkout.

## 3. Hợp đồng đơn hàng

`OrderDraft` là DTO dùng chung cho POS và đơn online. Canonical constructor nhận:

- `orderChannel`: STORE hoặc CUSTOMER.
- `customerId`, `employeeId`, `storeId`, `orderCode`.
- `recipientName`, `recipientPhone`, `shippingAddress`, `customerNote`.
- Các trường tiền, phương thức/trạng thái thanh toán, `promotionId`, `items`.

Ràng buộc được kiểm tra ngay khi tạo DTO:
- STORE: `employeeId` bắt buộc.
- CUSTOMER: `customerId` bắt buộc, `employeeId == null), tên người nhận, điện thoại và địa chỉ bắt buộc.
- Cả hai loại đơn đều cần `storeId > 0).
- Constructor POS cũ vẫn được giữ để tránh phá vỡ lời gọi hiện có; đơn online dùng canonical constructor.

M3 sở hữu SalesService và transaction. SalesService insert `order_channel`, thông tin người nhận và các trường order trong migration 02. Thao tác kiểm tra/khóa/trừ kho gọi M4 InventoryService trên cùng connection.

`SalesOrderDAO.findRecent(storeId)` dùng LEFT JOIN employees để đơn online không bị loại khỏi danh sách khi employee_id là NULL.

## 4. PC build và customer profile

- M2 sở hữu PCBuildDAO; API `findByCustomer(customerId)` được chuẩn bị để truy vấn cấu hình thuộc khách đăng nhập.
- M1 sở hữu CustomerProfilePanel và credentials/account service.
- M3 sở hữu CustomerDAO cho quản lý khách tại quầy; không sửa CustomerProfilePanel/CustomerProfileDAO của M1.

## 5. Giao dịch và bảo mật

- Đơn online dùng `order_channel=CUSTOMER`, `customer_id` lấy từ AppSession, `employee_id=NULL), `store_id) được chọn tại checkout và dữ liệu người nhận bắt buộc.
- POS dùng `order_channel=STORE`, employee_id lấy từ session nhân viên.
- M3 và M4 dùng cùng một connection trong giao dịch bán hàng; lỗi thiếu tồn phải rollback cả order và order items.
- Mọi truy vấn profile/order/warranty/return khách phải lọc theo customer_id trong session; không nhận customer_id tùy ý từ UI.
- Không hiển thị/log password_hash.
- Schema không có bảng invoice, payment history, stock_transactions, return_items, support_tickets, reviews, wishlist hoặc chat.

## 6. Quy tắc sửa code

- Không sửa file của owner khác để né lỗi tích hợp; yêu cầu owner công bố/chỉnh API qua PR.
- Không đổi chữ ký các API nêu trên nếu chưa thống nhất toàn nhóm.
- Mọi GUI Builder Form phải commit cặp .java + .form.
- PR vào develop; M1 review hợp đồng liên module.
