# Kiến trúc PC STORE – Customer Storefront + Staff Management

## Quyết định MainForm

Giữ `MainForm` cho nhân viên và `CustomerMainForm` riêng cho khách. Không thay sidebar MainForm theo role.

- MainForm: sidebar trái, header trên, CardLayout quản trị.
- CustomerMainForm: thương hiệu PC STORE, tìm kiếm, tài khoản, giỏ hàng, thanh danh mục ngang và workspace mua sắm; không có sidebar nhân viên.
- M1 là owner duy nhất của hai shell, LoginForm, AppSession và đăng ký route.

## Luồng xác thực

`Main.main() -> LoginForm`
- Chọn Nhân viên → kiểm tra employees → AppSession EMPLOYEE → MainForm.
- Chọn Khách hàng → kiểm tra customer_accounts → AppSession CUSTOMER → CustomerMainForm.
- Đăng ký chỉ dành cho khách; tạo customers + customer_accounts trong một transaction.
- Đăng xuất từ cả hai shell → clear AppSession → quay về LoginForm.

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

M1 đăng ký route và tạo shell; không lấy ownership các Form của M2/M3/M5.

## Phân chia ownership

| Thành viên | Phần khách hàng (cột trái Stitch) | Phần nhân viên (cột phải Stitch) |
|---|---|---|
| M1 | LoginForm, CustomerMainForm shell, StoreHomePanel, CustomerProfilePanel | MainForm shell, Dashboard, EmployeeManagement, EmployeeForm, AccountInfo, ChangePassword, StoreInfo |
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

## Ranh giới module đã chốt

- M1 sở hữu CustomerAccountService/CustomerProfileDAO và CustomerProfilePanel cho tài khoản khách hiện tại. M3 sở hữu CustomerDAO cho quản lý khách tại quầy.
- M1 sở hữu StoreHomePanel và lấy sản phẩm qua `ProductService.featuredProducts(limit)` của M2; không gọi ProductDAO trực tiếp.
- M2 sở hữu ProductDAO/ProductService, categories, brands, technical_specs. M2 không ghi inventory.
- M3 sở hữu SalesService, SalesOrderDAO và transaction tạo đơn.
- M4 sở hữu InventoryDAO/InventoryService, nhà cung cấp/phiếu nhập và toàn bộ truy vấn/cập nhật inventory.
- M5 sở hữu PromotionService/PromotionDAO, after-sales và reports.
- M3 gọi M4 `InventoryService.decrementForSale(connection, storeId, productId, quantity)` trên cùng connection của transaction; M3 không có SQL UPDATE inventory.
- M2/M3 đọc tồn tại chi nhánh bằng M4 `availableQuantity(storeId, productId)`, không dùng tổng tồn toàn hệ thống.
- M1 duy nhất đăng ký route trong MainForm và CustomerMainForm.

## CSDL storefront

Schema nền có 17 bảng. Migration `Database/02_customer_storefront_migration.sql` thêm customer_accounts, order_channel, thông tin người nhận và cho phép employee_id NULL ở đơn khách/cấu hình khách.

- POS: order_channel=STORE, employee_id bắt buộc.
- Online: order_channel=CUSTOMER, customer_id bắt buộc, employee_id=NULL, store_id và recipient fields bắt buộc.
- PC build khách: customer_id set, employee_id NULL.

## Các giới hạn hiện tại

Thanh toán chỉ mô phỏng tiền mặt/chuyển khoản; chưa có gateway ngân hàng/COD/đơn vị giao hàng. Không có hóa đơn VAT điện tử, wishlist, review, chat, service ticket hoặc return_items. Đổi trả ở cấp đơn. Khuyến mãi không gắn riêng với SKU/category.
