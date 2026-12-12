# Hướng dẫn 5 thành viên – phân công cuối cùng

## Nguyên tắc

1. Java 17 + Swing + NetBeans GUI Builder; không chuyển sang web.
2. Một màn hình – một owner. Không sửa source/.form của thành viên khác.
3. M1 sở hữu LoginForm, AppSession, MainForm, CustomerMainForm, Main.java.
4. MainForm dành cho nhân viên; CustomerMainForm dành cho khách. Không đổi sidebar theo role.
5. Chỉ M1 thêm route vào shell. Các member khác chỉ tạo JPanel/JDialog đã được giao.
6. Các folder Form-* root chỉ là tài liệu/ảnh; Java thật ở `src/main/java/com/pcstore/`.
7. Chạy migration 02 sau schema và seed để bật login khách và đơn online.

## M1 – L: Auth, hai app shell, nền tảng nhân viên (9 mục)

| Form/tác vụ | File |
|---|---|
| Login/Đăng ký (chọn Nhân viên/Khách hàng) | `ui/auth/LoginForm.java` |
| Staff MainForm – source-managed | `ui/main/MainForm.java` |
| CustomerMainForm – source-managed | `ui/main/CustomerMainForm.java` |
| Dashboard | `ui/dashboard/DashboardPanel.java` |
| Quản lý nhân viên | `ui/employee/EmployeeManagementPanel.java` |
| Thêm/sửa nhân viên | `ui/employee/dialog/EmployeeFormDialog.java` |
| Thông tin tài khoản | `ui/dialog/AccountInfoDialog.java` |
| Đổi mật khẩu | `ui/dialog/ChangePasswordDialog.java` |
| Thông tin cửa hàng | `ui/dialog/StoreInfoDialog.java` |

Chức năng F01–F08, F45, C01. M1 làm customer authentication, đăng ký theo transaction customers + customer_accounts, AppSession và điều hướng sau login. Chỉ customer được tự đăng ký; employee do admin tạo.

CustomerMainForm route keys: `home`, `catalog`, `pcbuilder`, `promotions`, `cart`, `orders`, `warranty`, `profile`. M1 đăng ký các JPanel đã được thành viên khác tạo, không viết nội dung các panel.

## M2 – Hoàn: Product và PC Builder (11 GUI Builder Forms)

| Form | File tương đối từ com.pcstore |
|---|---|
| Quản lý sản phẩm | `ui/product/ProductManagementPanel.java` |
| Danh mục & thương hiệu | `ui/product/CatalogManagementPanel.java` |
| Thêm/sửa sản phẩm | `ui/product/dialog/ProductFormDialog.java` |
| Chi tiết quản trị | `ui/product/dialog/ProductDetailDialog.java` |
| PC Builder nhân viên | `ui/pcbuilder/PCBuilderPanel.java` |
| Chọn linh kiện | `ui/pcbuilder/dialog/ComponentPickerDialog.java` |
| Lưu cấu hình | `ui/pcbuilder/dialog/PCBuildSaveDialog.java` |
| Trang chủ khách | `ui/storefront/StoreHomePanel.java` |
| Danh mục khách | `ui/storefront/StoreCatalogPanel.java` |
| Chi tiết khách | `ui/storefront/StoreProductDetailDialog.java` |
| PC Builder khách | `ui/storefront/CustomerPCBuilderPanel.java` |

F09–F18, C02–C05. M2 sở hữu ProductDAO và truy vấn products/categories/brands. Muốn hiển thị tồn thì gọi API read-only M4; không UPDATE inventory.

## M3 – Trang: Khách hàng, POS và đơn hàng (13 GUI Builder Forms)

| Form | File tương đối từ com.pcstore |
|---|---|
| Quản lý khách nội bộ | `ui/customer/CustomerManagementPanel.java` |
| Thêm/sửa khách | `ui/customer/dialog/CustomerFormDialog.java` |
| Lịch sử mua nội bộ | `ui/customer/dialog/CustomerHistoryDialog.java` |
| POS | `ui/sales/SalesPanel.java` |
| Checkout tại quầy | `ui/sales/dialog/CheckoutDialog.java` |
| Hóa đơn | `ui/sales/dialog/InvoiceDialog.java` |
| Quản lý đơn nội bộ | `ui/sales/OrderManagementPanel.java` |
| Chi tiết đơn nội bộ | `ui/sales/dialog/OrderDetailDialog.java` |
| Giỏ khách | `ui/storefront/CustomerCartPanel.java` |
| Checkout online | `ui/storefront/CustomerCheckoutDialog.java` |
| Lịch sử đơn khách | `ui/storefront/CustomerOrderHistoryPanel.java` |
| Chi tiết đơn khách | `ui/storefront/CustomerOrderDetailDialog.java` |
| Hồ sơ khách | `ui/storefront/CustomerProfilePanel.java` |

F19–F27, C06–C10. M3 sở hữu SalesService/OrderDAO và transaction tạo đơn. M3 gọi InventoryService M4 và PromotionService M5; không sửa code module khác.

## M4 – Hải: Kho và nhà cung cấp (6 GUI Builder Forms)

`ui/inventory/InventoryPanel.java`, `ui/inventory/StockHistoryPanel.java`, `ui/inventory/dialog/StockAdjustmentDialog.java`, `ui/supplier/SupplierImportPanel.java`, `ui/supplier/dialog/SupplierFormDialog.java`, `ui/supplier/dialog/ImportReceiptDialog.java`.

F29–F36, F43, C14 data contract. M4 là owner duy nhất mọi query/mutation inventory. M2/M3 chỉ gọi public InventoryService. F43 – báo cáo tồn/bán chạy thuộc M4.

## M5 – Phước: Khuyến mãi, hậu mãi, báo cáo (10 GUI Builder Forms)

`ui/promotion/PromotionManagementPanel.java`, `ui/promotion/dialog/PromotionFormDialog.java`, `ui/aftersales/WarrantyReturnPanel.java`, `ui/aftersales/dialog/WarrantyDetailDialog.java`, `ui/aftersales/dialog/ReturnRequestDialog.java`, `ui/aftersales/dialog/ReturnDetailDialog.java`, `ui/report/ReportsPanel.java`, `ui/storefront/CustomerPromotionPanel.java`, `ui/storefront/CustomerWarrantyPanel.java`, `ui/storefront/CustomerReturnRequestDialog.java`.

F28, F37–F42, F44, F46–F47, C11–C13. M5 sở hữu PromotionService và AfterSalesDAO. M3 gọi voucher service; không sửa CheckoutDialog của M3.

## Cách mở form trong NetBeans

1. Mở project bằng File → Open Project, chọn thư mục có pom.xml.
2. Projects → Source Packages → com.pcstore → ui → package được giao.
3. Double-click .java → tab Design.
4. Mở Palette, kéo thả JPanel, JLabel, JButton, JTextField, JComboBox, JTable, JScrollPane, JTabbedPane.
5. Chỉnh Variable Name ở Properties → Code.
6. Ctrl+S; commit cả .java + .form.

Hai MainForm là source-managed; không có tab Design. Không xóa .form, không sửa code initComponents thủ công.

## Quy tắc giao việc và bàn giao

- Không thành viên nào sửa MainForm/CustomerMainForm trừ M1.
- Không ai khác sửa DAO/service của M4/M5.
- Trước khi làm: pull develop, làm nhánh riêng.
- PR vào develop; ghi rõ file ownership, schema migration cần có, API được gọi và test đã chạy.
- Chạy `mvn --batch-mode clean verify`; mở Design trên NetBeans thực tế trước khi merge.
