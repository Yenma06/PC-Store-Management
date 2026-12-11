# README hướng dẫn 5 thành viên – tìm đúng file để thiết kế

## Nguyên tắc chung

1. Mọi người clone cùng repository và làm trên nhánh riêng.
2. Mở project bằng NetBeans thông qua `pom.xml`.
3. File giao diện Java nằm trong `src/main/java/com/pcstore/ui/`.
4. Với JPanel/JDialog Form, mở file `.java` rồi chọn tab **Design**. File `.form` đi kèm phải được giữ cùng tên và cùng thư mục.
5. MainForm là app shell dùng chung, chỉ M1 quản lý. M2–M5 không tạo JFrame mới và không vẽ lại Sidebar/Header.
6. Folder `Form-*` ở root chỉ là mục lục bàn giao/ảnh tham chiếu; không đặt file Java thứ hai vào đó.

---

## M1 – MainForm, đăng nhập, Dashboard, nhân viên

### File bắt buộc sở hữu

| Công việc | Mở file |
|---|---|
| Khung ứng dụng, Sidebar, Header, CardLayout | `src/main/java/com/pcstore/ui/main/MainForm.java` |
| Màu sắc/font dùng chung | `src/main/java/com/pcstore/ui/theme/UITheme.java` |
| Điểm chạy ứng dụng | `src/main/java/com/pcstore/Main.java` |
| Phiên đăng nhập | `src/main/java/com/pcstore/config/AppSession.java` |
| Thiết kế màn hình đăng nhập | `src/main/java/com/pcstore/ui/auth/LoginForm.java` → Design |
| Dashboard | `src/main/java/com/pcstore/ui/dashboard/DashboardPanel.java` → Design |
| Quản lý nhân viên | `src/main/java/com/pcstore/ui/employee/EmployeeManagementPanel.java` → Design |
| Thêm/sửa nhân viên | `src/main/java/com/pcstore/ui/employee/dialog/EmployeeFormDialog.java` → Design |
| Thông tin tài khoản | `src/main/java/com/pcstore/ui/dialog/AccountInfoDialog.java` → Design |
| Đổi mật khẩu | `src/main/java/com/pcstore/ui/dialog/ChangePasswordDialog.java` → Design |
| Thông tin cửa hàng và chính sách (F45) | `src/main/java/com/pcstore/ui/dialog/StoreInfoDialog.java` → Design |

M1 là người duy nhất sửa `MainForm.java`. M1 cũng sở hữu `StoreInfoDialog` cho F45; cửa sổ này được mở từ menu Tài khoản trên Header. Có sẵn `service/PasswordService.java` để hash/verify PBKDF2; vẫn cần triển khai giao diện Login và cập nhật password_hash bằng thao tác khởi tạo an toàn. MainForm hiện chạy được ở chế độ thiết kế và điều hướng tới các JPanel. Login chưa được bật làm điểm vào vì seed SQL có `password_hash = NULL`; cần tạo hash/luồng khởi tạo mật khẩu trước khi xác thực.

## M2 – Sản phẩm và Build PC

| Form | File Java mở bằng Design |
|---|---|
| Quản lý sản phẩm | `ui/product/ProductManagementPanel.java` |
| Danh mục & thương hiệu | `ui/product/CatalogManagementPanel.java` |
| Thêm/sửa sản phẩm | `ui/product/dialog/ProductFormDialog.java` |
| Chi tiết sản phẩm | `ui/product/dialog/ProductDetailDialog.java` |
| Xây dựng PC | `ui/pcbuilder/PCBuilderPanel.java` |
| Chọn linh kiện | `ui/pcbuilder/dialog/ComponentPickerDialog.java` |
| Lưu cấu hình | `ui/pcbuilder/dialog/PCBuildSaveDialog.java` |

Đường dẫn đầy đủ bắt đầu từ `src/main/java/com/pcstore/`. DAO khởi đầu: `dao/ProductDAO.java`, `dao/PCBuildDAO.java`.

## M3 – Khách hàng, bán hàng, đơn hàng

| Form | File Java mở bằng Design |
|---|---|
| Quản lý khách hàng | `ui/customer/CustomerManagementPanel.java` |
| Thêm/sửa khách hàng | `ui/customer/dialog/CustomerFormDialog.java` |
| Lịch sử mua hàng | `ui/customer/dialog/CustomerHistoryDialog.java` |
| Bán hàng POS | `ui/sales/SalesPanel.java` |
| Checkout/Thanh toán | `ui/sales/dialog/CheckoutDialog.java` |
| Hóa đơn | `ui/sales/dialog/InvoiceDialog.java` |
| Quản lý đơn | `ui/sales/OrderManagementPanel.java` |
| Chi tiết đơn | `ui/sales/dialog/OrderDetailDialog.java` |

DAO khởi đầu: `dao/CustomerDAO.java`, `dao/SalesOrderDAO.java`. Có service transaction mẫu ở `service/SalesService.java`; cần M3/M4 đọc, chạy thử và hoàn thiện kiểm thử trước khi dùng trong demo.

## M4 – Kho và nhà cung cấp

| Form | File Java mở bằng Design |
|---|---|
| Quản lý kho | `ui/inventory/InventoryPanel.java` |
| Lịch sử nhập/xuất | `ui/inventory/StockHistoryPanel.java` |
| Điều chỉnh tồn | `ui/inventory/dialog/StockAdjustmentDialog.java` |
| Nhà cung cấp & nhập hàng | `ui/supplier/SupplierImportPanel.java` |
| Thêm/sửa nhà cung cấp | `ui/supplier/dialog/SupplierFormDialog.java` |
| Lập phiếu nhập | `ui/supplier/dialog/ImportReceiptDialog.java` |

DAO khởi đầu: `dao/InventoryDAO.java`, `dao/StockHistoryDAO.java`, `dao/SupplierDAO.java`, `dao/PurchaseReceiptDAO.java`; service kho/nhập: `service/InventoryService.java`, `service/PurchaseReceiptService.java`. M4 sở hữu F43 – báo cáo tồn kho và sản phẩm bán chạy (có thể đặt thành tab trong `InventoryPanel`). Schema có phiếu nhập và tồn kho nhưng không có bảng ledger `stock_transactions`; không trình bày lịch sử điều chỉnh như dữ liệu được lưu riêng.

## M5 – Khuyến mãi, bảo hành, đổi trả, báo cáo

| Form | File Java mở bằng Design |
|---|---|
| Khuyến mãi/voucher | `ui/promotion/PromotionManagementPanel.java` |
| Thêm/sửa khuyến mãi | `ui/promotion/dialog/PromotionFormDialog.java` |
| Bảo hành/đổi trả | `ui/aftersales/WarrantyReturnPanel.java` |
| Chi tiết bảo hành | `ui/aftersales/dialog/WarrantyDetailDialog.java` |
| Tạo yêu cầu đổi trả | `ui/aftersales/dialog/ReturnRequestDialog.java` |
| Chi tiết yêu cầu đổi trả | `ui/aftersales/dialog/ReturnDetailDialog.java` |
| Báo cáo | `ui/report/ReportsPanel.java` |

M5 sở hữu F28 (hiển thị chương trình khuyến mãi), F37–F42 (bảo hành, đổi trả, phản hồi và doanh thu), F44 (xuất CSV), F46 (quản lý chương trình) và F47 (quản lý voucher). F43 thuộc M4. M3 chỉ gọi nghiệp vụ voucher từ checkout và không sửa Form của M5. DAO khởi đầu: `dao/PromotionDAO.java`, `dao/AfterSalesDAO.java`, `dao/ReportDAO.java`. Voucher và chương trình cùng dùng bảng `promotions`; không tạo bảng voucher mới.

---

## Cách mở một Form trong NetBeans

1. Mở tab **Projects**.
2. Mở `Source Packages` → `com.pcstore.ui` → package được giao.
3. Double-click file `.java` tương ứng.
4. Chuyển từ tab Source sang **Design**.
5. Mở Palette và kéo thả JPanel, JLabel, JButton, JTextField, JComboBox, JTable, JScrollPane, JTabbedPane...
6. Đổi biến component trong cửa sổ Properties → Code → Variable Name.
7. Lưu bằng Ctrl+S. Commit cả `.java` và `.form`.

Nếu không thấy Design: kiểm tra file `.form` cùng tên, cùng package; không xóa hoặc di chuyển file đó. Nếu NetBeans báo form không hợp lệ, báo M1 và không tự tạo JFrame/JPanel trùng tên.

## Quy tắc sự kiện mở dialog

Mỗi JPanel có helper method sẵn, ví dụ:

```java
private void btnCheckoutActionPerformed(java.awt.event.ActionEvent evt) {
    openCheckoutDialog();
}
```

Vào Properties → Events → actionPerformed của JButton, double-click để NetBeans tạo event handler, sau đó gọi helper method tương ứng.

## Quy tắc bàn giao Git

- Mỗi người chỉ sửa module mình sở hữu và thư mục `Form-*` tương ứng.
- Không sửa `MainForm.java`, `UITheme.java`, `Main.java` nếu không phải M1.
- Không sửa `pom.xml`, `Database/` và `AppSession` nếu chưa thống nhất.
- Commit cặp `.java` + `.form`, README module và ảnh Stitch.
- Push nhánh riêng, tạo Pull Request vào `develop`; M1 review rồi merge.
