# Integration Contract – hợp đồng nền dùng chung cho M1–M5

Tài liệu này là nguồn chuẩn về ranh giới module. Các API nền bên dưới đã được chuẩn hóa trong nhánh `fix/pre-handoff-integration`; thành viên dùng các API này, không tự viết lại logic tích hợp.

## 1. Shell và quyền sở hữu

- M1 duy nhất sửa `LoginForm`, `AppSession`, `Main.java`, `MainForm`, `CustomerMainForm`, `StoreHomePanel`, `CustomerProfilePanel`.
- `MainForm` là cửa sổ nhân viên; `CustomerMainForm` là cửa hàng khách hàng.
- M1 đăng ký tất cả route. M2–M5 chỉ làm nội dung JPanel/JDialog của mình, không sửa shell.
- Đăng xuất ở cả hai shell đưa người dùng trở về LoginForm.

Customer routes: home (M1), catalog (M2), pcbuilder (M2), promotions (M5), cart (M3), orders (M3), warranty (M5), profile (M1).

## 2. API dùng chung đã chuẩn hóa

### M2 – Product API

M2 sở hữu `ProductDAO` và `ProductService`.

- M1 lấy danh sách ngắn cho trang chủ bằng `new ProductService().featuredProducts(4)`.
- M3 lấy giá bán hiện tại trong transaction qua `ProductService.sellingPriceForOrder(connection, productId)`.
- Không gọi `ProductDAO` trực tiếp từ UI M1/M3.
- `featuredProducts(limit)` chỉ trả tối đa 12 sản phẩm đang SELLING; `total_stock` là tổng tồn toàn hệ thống vì khách chưa chọn cửa hàng.
- Catalog/chi tiết sản phẩm muốn hiển thị tồn ở một cửa hàng phải gọi M4 `InventoryService.availableQuantity(storeId, productId)`; không dùng tổng tồn toàn hệ thống để kết luận còn hàng tại chi nhánh.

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

M5 sở hữu `PromotionDAO`/`PromotionService` và quy tắc áp voucher.

- M3 gọi `PromotionService.validateForCheckout(connection, promotionCode, subtotal)`.
- API trả về `VoucherResult(promotionId, discountAmount)`; mã không hợp lệ/hết hạn hoặc chưa đạt giá trị đơn tối thiểu phải báo lỗi.
- Lookup voucher sử dụng cùng JDBC Connection với transaction checkout.
- M3 không tự viết SQL hoặc tính lại quy tắc voucher.

## 3. Hợp đồng đơn hàng

`OrderDraft` là DTO đầu vào dùng chung cho POS và đơn online. Canonical constructor nhận:

- `orderChannel`: STORE hoặc CUSTOMER.
- `customerId`, `employeeId`, `storeId`, `orderCode`.
- `recipientName`, `recipientPhone`, `shippingAddress`, `customerNote`.
- `promotionCode`, `paymentMethod`, `paymentStatus`, `orderStatus`, `items`.

DTO không nhận tổng tiền như dữ liệu có thẩm quyền. SalesService lấy giá bán hiện tại qua ProductService M2 và tính lại subtotal/discount/total trong transaction. Constructor POS cũ được giữ ở dạng deprecated để tránh phá vỡ lời gọi hiện có; code mới dùng canonical constructor. Đơn online bắt buộc dùng canonical constructor.

Ràng buộc:
- STORE: employeeId bắt buộc.
- CUSTOMER: customerId bắt buộc, employeeId=null, tên người nhận, điện thoại và địa chỉ bắt buộc.
- Cả hai loại đơn cần storeId > 0.
- SalesService kiểm tra customerId/employeeId của DTO khớp AppSession đã xác thực.

M3 sở hữu SalesService và transaction. SalesService insert `order_channel`, thông tin người nhận và các trường order trong migration 02. Thao tác kiểm tra/khóa/trừ kho gọi M4 InventoryService trên cùng connection.

`SalesOrderDAO.findRecent(storeId)` dùng LEFT JOIN employees để đơn online không bị loại khỏi danh sách khi employee_id là NULL.

## 4. PC build và customer profile

- M2 sở hữu PCBuildDAO; API `findByCustomer(customerId)` được chuẩn bị để truy vấn cấu hình thuộc khách đăng nhập.
- M1 sở hữu CustomerProfilePanel và credential/account service.
- M3 sở hữu CustomerDAO cho quản lý khách tại quầy; không sửa CustomerProfilePanel/CustomerProfileDAO của M1.

## 5. Giao dịch và bảo mật

- Đơn online dùng `order_channel=CUSTOMER`, customer_id khớp AppSession, employee_id=NULL, store_id được chọn tại checkout và dữ liệu người nhận bắt buộc.
- POS dùng `order_channel=STORE`, employee_id khớp session nhân viên.
- Giá sản phẩm, trạng thái SELLING, voucher discount và tồn kho đều được kiểm tra trong transaction trước khi commit.
- M3 và M4 dùng cùng một connection trong giao dịch bán hàng; lỗi thiếu tồn phải rollback cả order và order items.
- Mọi truy vấn profile/order/warranty/return khách phải lọc theo customer_id trong session; không nhận customer_id tùy ý từ UI.
- Không hiển thị/log password_hash.
- Schema không có bảng invoice, payment history, stock_transactions, return_items, support_tickets, reviews, wishlist hoặc chat.

## 6. Quy tắc sửa code

- Không sửa file của owner khác để né lỗi tích hợp; yêu cầu owner công bố/chỉnh API qua PR.
- Không đổi chữ ký các API nêu trên nếu chưa thống nhất toàn nhóm.
- Mọi GUI Builder Form phải commit cặp .java + .form.
- PR vào develop; M1 review hợp đồng liên module.
