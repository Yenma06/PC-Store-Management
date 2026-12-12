# Kiến trúc PC STORE – Customer Storefront + Staff Management

## Quyết định MainForm

Giữ `MainForm` hiện tại cho nhân viên và tạo `CustomerMainForm` riêng cho khách hàng. Không thay sidebar của cùng một JFrame theo role. Hai khu vực có mục tiêu, điều hướng và hình thức khác nhau nên phải có hai shell tách biệt.

- MainForm: sidebar trái, header trên, CardLayout quản trị.
- CustomerMainForm: thanh thương hiệu/tìm kiếm/tài khoản/giỏ hàng ở trên, thanh danh mục ngang và workspace mua hàng. Không có sidebar quản trị.

M1 sở hữu cả hai shell và việc đăng ký route. Thành viên module không sửa shell.

## Luồng xác thực

`text
Main.main() -> LoginForm
Employee selected -> verify employees -> AppSession -> MainForm
Customer selected -> verify customer_accounts -> AppSession -> CustomerMainForm
Customer Register -> insert customers + customer_accounts in one transaction
Logout -> clear session -> LoginForm
`

Đăng ký công khai chỉ dành cho khách. Nhân viên được tạo bởi quản trị viên qua EmployeeFormDialog; không có public employee registration.

## CustomerMainForm routes

`home` StoreHomePanel (M2)
`catalog` StoreCatalogPanel (M2)
`pcbuilder` CustomerPCBuilderPanel (M2)
`promotions` CustomerPromotionPanel (M5)
`cart` CustomerCartPanel (M3)
`orders` CustomerOrderHistoryPanel (M3)
`warranty` CustomerWarrantyPanel (M5)
`profile` CustomerProfilePanel (M3)

M1 đăng ký route và chỉ cung cấp `showPage(String key)`. M2/M3/M5 sở hữu nội dung panel riêng.

## Phân chia file

- M1: LoginForm, AppSession, MainForm, CustomerMainForm, Main.java, xác thực khách.
- M2: product/pcbuilder và StoreHomePanel, StoreCatalogPanel, StoreProductDetailDialog, CustomerPCBuilderPanel.
- M3: customer/sales và CustomerCartPanel, CustomerCheckoutDialog, CustomerOrderHistoryPanel, CustomerOrderDetailDialog, CustomerProfilePanel.
- M4: inventory/supplier, mọi xử lý và truy vấn tồn.
- M5: promotion/aftersales/report và CustomerPromotionPanel, CustomerWarrantyPanel, CustomerReturnRequestDialog.

## Migration CSDL

Schema nền có 17 bảng nhưng bảng customers chưa có username/password. Chạy `Database/02_customer_storefront_migration.sql` để thêm customer_accounts.

- Đơn POS: order_channel=STORE, employee_id bắt buộc.
- Đơn online: order_channel=CUSTOMER, customer_id bắt buộc, employee_id=NULL và recipient fields phải có.
- Store_id vẫn bắt buộc; checkout chọn cửa hàng xử lý/nhận.
- PC build do khách lưu có customer_id và employee_id=NULL.

## Quy tắc không xung đột

- M1 duy nhất sửa LoginForm, AppSession, MainForm, CustomerMainForm, Main.java.
- M2 không sửa tồn kho; gọi API read-only của M4.
- M3 sở hữu SalesService và tạo order; gọi InventoryService M4 và PromotionService M5.
- M4 duy nhất UPDATE inventory.
- M5 duy nhất triển khai quy tắc voucher/PromotionService.
- M3 không tự query/cập nhật promotions hoặc inventory bằng SQL trực tiếp.

## Giới hạn hiện tại

Thanh toán chỉ mô phỏng tiền mặt/chuyển khoản; không có gateway ngân hàng, COD/đơn vị vận chuyển thực, theo dõi shipper hay hóa đơn VAT điện tử. Không có wishlist, đánh giá sản phẩm, chat, service ticket hoặc return_items. Đổi trả ở cấp đơn. Không tự tạo giao diện để giả vờ các dữ liệu đó đang được lưu SQL.
