# Kiến trúc PC STORE – Customer Storefront + Staff Management

## Quyết định MainForm

Giữ `MainForm` hiện tại cho nhân viên và tạo `CustomerMainForm` riêng cho khách. Không thay sidebar của một JFrame theo role.

- MainForm: sidebar trái, header trên, CardLayout quản trị.
- CustomerMainForm: thương hiệu PC STORE, tìm kiếm, tài khoản, giỏ hàng, thanh danh mục ngang và workspace mua sắm; không có sidebar nhân viên.

M1 duy nhất sở hữu cả hai shell, login/session và đăng ký route. Module members không sửa shell.

## Luồng xác thực

`Main.main() -> LoginForm`
- Chọn Nhân viên → kiểm tra employees → AppSession EMPLOYEE → MainForm.
- Chọn Khách hàng → kiểm tra customer_accounts → AppSession CUSTOMER → CustomerMainForm.
- Đăng ký chỉ dành cho khách; tạo customers + customer_accounts trong một transaction.
- Đăng xuất → clear AppSession → LoginForm.

Tài khoản nhân viên do Admin tạo, không có public employee registration.

## CustomerMainForm routes

| Route | Form | Owner |
|---|---|---|
| home | StoreHomePanel | M1 |
| catalog | StoreCatalogPanel | M2 |
| pcbuilder | CustomerPCBuilderPanel | M2 |
| promotions | CustomerPromotionPanel | M5 |
| cart | CustomerCartPanel | M3 |
| orders | CustomerOrderHistoryPanel | M3 |
| warranty | CustomerWarrantyPanel | M5 |
| profile | CustomerProfilePanel | M1 |

M1 đăng ký route và tạo shell; không lấy ownership các Form của M2/M3/M5. Module owners triển khai nội dung riêng.

## Phân chia ownership

| Thành viên | Phần khách hàng (cột trái Stitch) | Phần nhân viên (cột phải Stitch) |
|---|---|---|
| M1 | LoginForm (cửa ngõ chung), CustomerMainForm shell, StoreHomePanel, CustomerProfilePanel | MainForm shell, Dashboard, EmployeeManagement, EmployeeForm, AccountInfo, ChangePassword, StoreInfo |
| M2 | StoreCatalogPanel, StoreProductDetailDialog, CustomerPCBuilderPanel | ProductManagement, CatalogManagement, ProductForm, ProductDetail, PCBuilder, ComponentPicker, PCBuildSave |
| M3 | CustomerCartPanel, CustomerCheckoutDialog, CustomerOrderHistoryPanel, CustomerOrderDetailDialog | CustomerManagement, CustomerForm, CustomerHistory, SalesPanel, CheckoutDialog, InvoiceDialog, OrderManagement, OrderDetail |
| M4 | Không có Form khách độc lập; cung cấp query tồn theo cửa hàng cho M2/M3 | InventoryPanel, StockHistoryPanel, StockAdjustmentDialog, SupplierImportPanel, SupplierFormDialog, ImportReceiptDialog |
| M5 | CustomerPromotionPanel, CustomerWarrantyPanel, CustomerReturnRequestDialog | PromotionManagementPanel, PromotionFormDialog, WarrantyReturnPanel, WarrantyDetailDialog, ReturnRequestDialog, ReturnDetailDialog, ReportsPanel |

### Số lượng

- M1: 11 mục (9 GUI Builder + 2 source-managed).
- M2: 10 GUI Builder.
- M3: 12 GUI Builder.
- M4: 6 GUI Builder.
- M5: 10 GUI Builder.
- Tổng: 49 mục.

## Ranh giới giữa các module

- M1 sở hữu CustomerAccountService và CustomerProfileDAO cho chính tài khoản khách; M3 sở hữu CustomerDAO cho quản lý danh sách khách tại quầy.
- M1 sở hữu StoreHomePanel nhưng lấy dữ liệu sản phẩm qua read API/DAO contract của M2 và thông tin khuyến mãi qua read service của M5.
- M2 sở hữu ProductDAO, categories, brands, technical_specs; không cập nhật inventory.
- M3 sở hữu SalesService, SalesOrderDAO và POS/online order transactions.
- M4 sở hữu InventoryDAO/InventoryService và tất cả truy vấn/cập nhật inventory.
- M5 sở hữu PromotionService/PromotionDAO, after-sales và reports.
- M3 gọi InventoryService M4 và PromotionService M5; không tự viết SQL thay module đó.
- M1 là người duy nhất đăng ký route trong MainForm và CustomerMainForm.

## CSDL storefront

Schema nền có 17 bảng. Migration `Database/02_customer_storefront_migration.sql` thêm customer_accounts, order_channel, người nhận/địa chỉ giao hàng và quy tắc cho đơn online.

- POS: order_channel=STORE, employee_id bắt buộc.
- Online: order_channel=CUSTOMER, customer_id bắt buộc, employee_id=NULL, recipient fields bắt buộc.
- PC build của khách: customer_id set, employee_id NULL.

## Các giới hạn hiện tại

Thanh toán chỉ mô phỏng tiền mặt/chuyển khoản; chưa có gateway ngân hàng/COD/đơn vị giao hàng. Không có hóa đơn VAT điện tử, wishlist, review, chat, service ticket hoặc return_items. Đổi trả ở cấp đơn. Không thiết kế những dữ liệu này như thể đã lưu trong CSDL.
