# Integration contract – employee application

## 1. Phạm vi xác thực và shell

- Ứng dụng chỉ xác thực tài khoản nhân viên từ bảng `employees`.
- `LoginForm` gọi `EmployeeAccountService.loginEmployee(username, password)`.
- Kết quả hợp lệ phải có employee_id, store_id, full_name, role; tài khoản phải ACTIVE và có password_hash.
- `AppSession` chỉ lưu employeeId, storeId, fullName, role và trạng thái authenticated.
- `MainForm` là shell duy nhất; M1 sở hữu route và sidebar.

## 2. Ranh giới module

- M1 sở hữu LoginForm, AppSession, MainForm, Dashboard, nhân viên và các dialog tài khoản/cửa hàng.
- M2 sở hữu ProductDAO/ProductService và các màn hình sản phẩm, danh mục, Build PC.
- M3 sở hữu POS, SalesOrderDAO, SalesService, tạo hóa đơn và quản lý đơn.
- M4 sở hữu InventoryDAO/InventoryService, nhà cung cấp, phiếu nhập và mọi thao tác ghi tồn kho.
- M5 sở hữu khuyến mãi/voucher, hậu mãi, bảo hành/đổi trả và báo cáo.

## 3. Hợp đồng tạo đơn POS

`OrderDraft` chỉ mô tả đơn tại quầy: customerId (nullable), employeeId (bắt buộc), storeId, orderCode, promotionCode, paymentMethod, paymentStatus, orderStatus và items.

- POS luôn chạy trong phiên nhân viên đã xác thực.
- employeeId trong OrderDraft phải trùng AppSession.getEmployeeId().
- customerId chỉ là tham chiếu tùy chọn đến bản ghi `customers`; không có đăng nhập/đặt hàng online cho khách.
- SalesService đọc lại giá sản phẩm qua ProductService M2, kiểm tra voucher qua PromotionService M5, gọi InventoryService M4 và ghi sales_orders + sales_order_items trong cùng transaction.
- Không nhận subtotal, discount hoặc total do giao diện gửi làm giá trị có thẩm quyền.
- Dùng schema nền: sales_orders.employee_id NOT NULL; không ghi order_channel/recipient/shipping/customer_note.

## 4. Dữ liệu khách hàng tham chiếu

Không còn CustomerMainForm, CustomerManagementPanel, CustomerDAO hoặc CustomerAccountService. Bảng `customers` và khóa ngoại customer_id vẫn được giữ để:
- Gắn người mua tùy chọn vào đơn POS đã tạo bởi nhân viên.
- Hiển thị tên/số liên hệ trong đơn, bảo hành và đổi trả.
- Tránh mất liên kết của dữ liệu đơn hàng/hậu mãi hiện hữu.

Các module khác không được tự ý xóa bảng customers hoặc các JOIN khách hàng trong SalesOrderDAO/AfterSalesDAO.

## 5. PC build

PCBuildDAO chỉ cung cấp truy vấn build theo nhân viên qua findByEmployee(employeeId). Schema nền yêu cầu employee_id trên pc_builds. Không thêm API customer-profile/storefront.

## 6. Quy tắc tích hợp

- Không đổi chữ ký public Service nếu chưa báo các owner gọi API.
- M4 là owner duy nhất của inventory mutations.
- M5 là owner duy nhất của voucher validation.
- Sử dụng PreparedStatement và parameterized query; không nối chuỗi input người dùng vào SQL.
- Mọi thao tác nhiều bảng liên quan đến đơn bán phải nằm trong transaction, rollback khi có lỗi.
