# Hướng dẫn 5 thành viên – phân công PC STORE (khách hàng + nhân viên)

## Nguyên tắc bắt buộc

1. Dự án dùng Java 17, Swing, NetBeans GUI Builder và SQL Server; không chuyển sang web.
2. Một Form có đúng một owner. Không sửa file .java/.form do thành viên khác sở hữu.
3. M1 duy nhất sửa LoginForm, AppSession, Main.java, MainForm và CustomerMainForm.
4. MainForm dành cho nhân viên; CustomerMainForm dành cho khách hàng. Không thay sidebar MainForm theo role.
5. Chỉ M1 đăng ký route trong hai shell. M2–M5 tạo JPanel/JDialog theo danh sách được giao.
6. GUI Builder Forms phải commit cả cặp .java + .form. Hai shell JFrame source-managed do M1 viết bằng source.
7. Không đặt Java source thứ hai vào các thư mục Form-* tại root.
8. Chạy Database/02_customer_storefront_migration.sql sau schema và seed để bật customer login/online order.

## Tổng quan phân công

| Thành viên | Mục tiêu | GUI Builder | Source-managed |
|---|---:|---:|---:|
| M1 – L | 11 | 9 | 2 |
| M2 – Hoàn | 10 | 10 | 0 |
| M3 – Trang | 12 | 12 | 0 |
| M4 – Hải | 6 | 6 | 0 |
| M5 – Phước | 10 | 10 | 0 |
| **Tổng** | **49** | **47** | **2** |

---

## M1 – L: Xác thực, hai shell, trang chủ và hồ sơ khách

**Sở hữu 11 mục tiêu: 9 GUI Builder + 2 JFrame source-managed.**

| Form/tác vụ | File |
|---|---|
| Đăng nhập/đăng ký – chọn Nhân viên/Khách hàng | `src/main/java/com/pcstore/ui/auth/LoginForm.java` |
| MainForm – JFrame nhân viên, source-managed | `src/main/java/com/pcstore/ui/main/MainForm.java` |
| CustomerMainForm – JFrame khách hàng, source-managed | `src/main/java/com/pcstore/ui/main/CustomerMainForm.java` |
| Dashboard nhân viên | `src/main/java/com/pcstore/ui/dashboard/DashboardPanel.java` |
| Quản lý nhân viên | `src/main/java/com/pcstore/ui/employee/EmployeeManagementPanel.java` |
| Thêm/sửa nhân viên | `src/main/java/com/pcstore/ui/employee/dialog/EmployeeFormDialog.java` |
| Thông tin tài khoản nhân viên | `src/main/java/com/pcstore/ui/dialog/AccountInfoDialog.java` |
| Đổi mật khẩu nhân viên | `src/main/java/com/pcstore/ui/dialog/ChangePasswordDialog.java` |
| Thông tin cửa hàng | `src/main/java/com/pcstore/ui/dialog/StoreInfoDialog.java` |
| Trang chủ cửa hàng khách | `src/main/java/com/pcstore/ui/storefront/StoreHomePanel.java` |
| Hồ sơ tài khoản khách | `src/main/java/com/pcstore/ui/storefront/CustomerProfilePanel.java` |

**Chức năng:** F01–F08, F45, C01, C02, C10.

**Ranh giới:** M1 sở hữu xác thực và hồ sơ của chính khách đang đăng nhập (CustomerAccountService/CustomerProfileDAO), không sở hữu chức năng quản lý danh sách khách của nhân viên. M1 sở hữu bố cục trang chủ, nhưng gọi API đọc sản phẩm/danh mục của M2 và chương trình khuyến mãi của M5. M1 không sửa ProductDAO/PromotionDAO của họ.

**CustomerMainForm routes:** home (StoreHomePanel – M1), catalog (StoreCatalogPanel – M2), pcbuilder (CustomerPCBuilderPanel – M2), promotions (CustomerPromotionPanel – M5), cart (CustomerCartPanel – M3), orders (CustomerOrderHistoryPanel – M3), warranty (CustomerWarrantyPanel – M5), profile (CustomerProfilePanel – M1).

Đăng ký công khai chỉ tạo CUSTOMER. Không có public signup nhân viên; tài khoản nhân viên do quản trị viên tạo.

---

## M2 – Hoàn: Sản phẩm, catalog và Build PC

**Sở hữu 10 GUI Builder Forms.**

| Form | File mở bằng Design |
|---|---|
| Quản lý sản phẩm nhân viên | `ui/product/ProductManagementPanel.java` |
| Quản lý danh mục & thương hiệu | `ui/product/CatalogManagementPanel.java` |
| Thêm/sửa sản phẩm | `ui/product/dialog/ProductFormDialog.java` |
| Chi tiết sản phẩm quản trị | `ui/product/dialog/ProductDetailDialog.java` |
| Build PC nhân viên | `ui/pcbuilder/PCBuilderPanel.java` |
| Chọn linh kiện | `ui/pcbuilder/dialog/ComponentPickerDialog.java` |
| Lưu cấu hình | `ui/pcbuilder/dialog/PCBuildSaveDialog.java` |
| Catalog cửa hàng khách | `ui/storefront/StoreCatalogPanel.java` |
| Chi tiết sản phẩm khách | `ui/storefront/StoreProductDetailDialog.java` |
| Build PC khách | `ui/storefront/CustomerPCBuilderPanel.java` |

**Chức năng:** F09–F18, C03–C05.

**Ranh giới:** M2 sở hữu ProductDAO, category/brand queries, giá và thông số sản phẩm. M2 không UPDATE inventory; khi cần hiển thị tồn, gọi query contract read-only do M4 cung cấp. M2 không sửa StoreHomePanel (M1), CustomerProfilePanel (M1), CustomerMainForm (M1) hoặc SalesService (M3).

---

## M3 – Trang: Khách hàng nội bộ, POS và đơn hàng

**Sở hữu 12 GUI Builder Forms.**

| Form | File mở bằng Design |
|---|---|
| Quản lý danh sách khách (nhân viên) | `ui/customer/CustomerManagementPanel.java` |
| Thêm/sửa hồ sơ khách nội bộ | `ui/customer/dialog/CustomerFormDialog.java` |
| Lịch sử mua nội bộ | `ui/customer/dialog/CustomerHistoryDialog.java` |
| Bán hàng tại quầy POS | `ui/sales/SalesPanel.java` |
| Checkout tại quầy | `ui/sales/dialog/CheckoutDialog.java` |
| Hóa đơn | `ui/sales/dialog/InvoiceDialog.java` |
| Quản lý đơn nội bộ | `ui/sales/OrderManagementPanel.java` |
| Chi tiết đơn nội bộ | `ui/sales/dialog/OrderDetailDialog.java` |
| Giỏ hàng khách | `ui/storefront/CustomerCartPanel.java` |
| Checkout online | `ui/storefront/CustomerCheckoutDialog.java` |
| Lịch sử đơn khách | `ui/storefront/CustomerOrderHistoryPanel.java` |
| Chi tiết đơn khách | `ui/storefront/CustomerOrderDetailDialog.java` |

**Chức năng:** F19–F27, C06–C09.

**Ranh giới:** M3 sở hữu CustomerDAO (quản trị khách), SalesOrderDAO và SalesService/transaction tạo đơn. M3 không sửa CustomerProfilePanel/CustomerProfileDAO của M1. M3 gọi InventoryService của M4 và PromotionService của M5; không tự viết SQL cập nhật tồn hoặc logic voucher.

---

## M4 – Hải: Kho và nhà cung cấp

**Sở hữu 6 GUI Builder Forms.**

| Form | File mở bằng Design |
|---|---|
| Quản lý kho | `ui/inventory/InventoryPanel.java` |
| Lịch sử nhập/xuất | `ui/inventory/StockHistoryPanel.java` |
| Điều chỉnh tồn | `ui/inventory/dialog/StockAdjustmentDialog.java` |
| Nhà cung cấp & nhập hàng | `ui/supplier/SupplierImportPanel.java` |
| Thêm/sửa nhà cung cấp | `ui/supplier/dialog/SupplierFormDialog.java` |
| Lập phiếu nhập | `ui/supplier/dialog/ImportReceiptDialog.java` |

**Chức năng:** F29–F36, F43, C14 (data/query contract).

**Ranh giới:** M4 sở hữu InventoryDAO/InventoryService, SupplierDAO, PurchaseReceiptDAO và tất cả truy vấn/cập nhật inventory. M2 và M3 chỉ gọi public methods được M4 công bố; không UPDATE inventory trực tiếp.

---

## M5 – Phước: Khuyến mãi, hậu mãi và báo cáo

**Sở hữu 10 GUI Builder Forms.**

| Form | File mở bằng Design |
|---|---|
| Quản lý khuyến mãi/voucher | `ui/promotion/PromotionManagementPanel.java` |
| Thêm/sửa khuyến mãi | `ui/promotion/dialog/PromotionFormDialog.java` |
| Bảo hành/đổi trả nhân viên | `ui/aftersales/WarrantyReturnPanel.java` |
| Chi tiết bảo hành | `ui/aftersales/dialog/WarrantyDetailDialog.java` |
| Tạo yêu cầu đổi trả nội bộ | `ui/aftersales/dialog/ReturnRequestDialog.java` |
| Chi tiết yêu cầu đổi trả | `ui/aftersales/dialog/ReturnDetailDialog.java` |
| Báo cáo doanh thu | `ui/report/ReportsPanel.java` |
| Ưu đãi phía khách | `ui/storefront/CustomerPromotionPanel.java` |
| Tra cứu bảo hành khách | `ui/storefront/CustomerWarrantyPanel.java` |
| Gửi yêu cầu đổi trả khách | `ui/storefront/CustomerReturnRequestDialog.java` |

**Chức năng:** F28, F37–F42, F44, F46–F47, C11–C13.

**Ranh giới:** M5 sở hữu PromotionDAO/PromotionService và after-sales/report DAO. M3 chỉ gọi service voucher; không sửa form hoặc service của M5.

---

## Cách mở Form trong NetBeans

1. File → Open Project → chọn thư mục có `pom.xml`.
2. Projects → Source Packages → `com.pcstore` → `ui` → package được giao.
3. Double-click file `.java`; chọn tab **Design**.
4. Palette → kéo thả JPanel, JLabel, JButton, JTextField, JComboBox, JTable, JScrollPane, JTabbedPane.
5. Properties → Code → Variable Name để đặt tên component.
6. Ctrl+S; commit cả `.java` và `.form`.

Đường dẫn bảng bên trên là tương đối từ `src/main/java/com/pcstore/` nếu không ghi đầy đủ. Hai shell MainForm/CustomerMainForm là source-managed, không mở Design.

## Bàn giao và tránh xung đột

- M1 duy nhất sửa LoginForm, Main.java, AppSession, MainForm, CustomerMainForm, StoreHomePanel và CustomerProfilePanel.
- M2 không sửa StoreHomePanel/CustomerProfilePanel hoặc các form của M1/M3/M4/M5.
- M3 không sửa CustomerProfilePanel/CustomerProfileDAO; CustomerProfilePanel do M1 sở hữu.
- M4 là người duy nhất cập nhật inventory.
- M5 là người duy nhất triển khai kiểm tra voucher.
- Trước khi làm, pull develop và làm trên branch riêng.
- PR vào develop; ghi rõ file ownership, API được gọi và migration cần chạy.
- Chạy `mvn --batch-mode clean verify`; mở Design các form thay đổi trên NetBeans trước khi merge.
