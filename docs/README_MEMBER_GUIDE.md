# Phân công 5 thành viên – PC STORE MANAGEMENT

## Quy ước chung

- Phạm vi branch này là phần mềm desktop nội bộ cho nhân viên.
- Có **33 Form** chia theo ownership bên dưới; mỗi Form có cặp `.java` + `.form`.
- Không tạo màn hình khách hàng, tài khoản khách, storefront, đăng ký khách, giỏ hàng online hoặc đơn hàng online.
- Bảng `customers` trong CSDL được giữ lại làm dữ liệu liên hệ tham chiếu cho POS/hậu mãi. Đây không phải một module giao diện độc lập.
- Mỗi thành viên chỉ sửa Form/module mình sở hữu; nếu cần đổi API dùng chung phải thống nhất trước.

## M1 – Đăng nhập, khung ứng dụng, Dashboard và nhân viên (8 Form)

| Class | Đường dẫn |
|---|---|
| LoginForm | `ui/auth/LoginForm.java` |
| MainForm | `ui/main/MainForm.java` |
| DashboardPanel | `ui/dashboard/DashboardPanel.java` |
| EmployeeManagementPanel | `ui/employee/EmployeeManagementPanel.java` |
| EmployeeFormDialog | `ui/employee/dialog/EmployeeFormDialog.java` |
| AccountInfoDialog | `ui/dialog/AccountInfoDialog.java` |
| ChangePasswordDialog | `ui/dialog/ChangePasswordDialog.java` |
| StoreInfoDialog | `ui/dialog/StoreInfoDialog.java` |

**Trách nhiệm:** xác thực từ bảng employees; duy trì AppSession (employeeId, storeId, fullName, role); quản lý MainForm/sidebar/CardLayout; quản trị nhân viên, thông tin tài khoản và cửa hàng. M1 không triển khai customer login, registration hay CustomerMainForm.

## M2 – Sản phẩm, danh mục và Build PC nội bộ (7 Form)

| Class | Đường dẫn |
|---|---|
| ProductManagementPanel | `ui/product/ProductManagementPanel.java` |
| CatalogManagementPanel | `ui/product/CatalogManagementPanel.java` |
| ProductFormDialog | `ui/product/dialog/ProductFormDialog.java` |
| ProductDetailDialog | `ui/product/dialog/ProductDetailDialog.java` |
| PCBuilderPanel | `ui/pcbuilder/PCBuilderPanel.java` |
| ComponentPickerDialog | `ui/pcbuilder/dialog/ComponentPickerDialog.java` |
| PCBuildSaveDialog | `ui/pcbuilder/dialog/PCBuildSaveDialog.java` |

**Trách nhiệm:** ProductDAO/ProductService, danh mục/thương hiệu, thông số sản phẩm và giá bán. Build PC nội bộ lưu employee_id. Không ghi trực tiếp vào inventory; dùng InventoryService của M4 khi cần xem tồn.

## M3 – Bán hàng POS và quản lý đơn (5 Form)

| Class | Đường dẫn |
|---|---|
| SalesPanel | `ui/sales/SalesPanel.java` |
| CheckoutDialog | `ui/sales/dialog/CheckoutDialog.java` |
| InvoiceDialog | `ui/sales/dialog/InvoiceDialog.java` |
| OrderManagementPanel | `ui/sales/OrderManagementPanel.java` |
| OrderDetailDialog | `ui/sales/dialog/OrderDetailDialog.java` |

**Trách nhiệm:** giỏ hàng tại quầy, checkout, SalesService, SalesOrderDAO và hóa đơn. Mọi đơn phải có employeeId/storeId từ phiên nhân viên. customerId chỉ là lựa chọn tùy chọn để tham chiếu người mua; không CRUD khách riêng và không có online checkout. Không tự UPDATE inventory hoặc tự tính voucher.

## M4 – Kho, nhà cung cấp và nhập hàng (6 Form)

| Class | Đường dẫn |
|---|---|
| InventoryPanel | `ui/inventory/InventoryPanel.java` |
| StockHistoryPanel | `ui/inventory/StockHistoryPanel.java` |
| StockAdjustmentDialog | `ui/inventory/dialog/StockAdjustmentDialog.java` |
| SupplierImportPanel | `ui/supplier/SupplierImportPanel.java` |
| SupplierFormDialog | `ui/supplier/dialog/SupplierFormDialog.java` |
| ImportReceiptDialog | `ui/supplier/dialog/ImportReceiptDialog.java` |

**Trách nhiệm:** tồn kho, lịch sử nhập/xuất, nhà cung cấp, phiếu nhập và InventoryService. M4 là owner duy nhất của mọi lệnh ghi inventory; giữ ổn định API mà M2/M3 gọi.

## M5 – Khuyến mãi, hậu mãi và báo cáo (7 Form)

| Class | Đường dẫn |
|---|---|
| PromotionManagementPanel | `ui/promotion/PromotionManagementPanel.java` |
| PromotionFormDialog | `ui/promotion/dialog/PromotionFormDialog.java` |
| WarrantyReturnPanel | `ui/aftersales/WarrantyReturnPanel.java` |
| WarrantyDetailDialog | `ui/aftersales/dialog/WarrantyDetailDialog.java` |
| ReturnRequestDialog | `ui/aftersales/dialog/ReturnRequestDialog.java` |
| ReturnDetailDialog | `ui/aftersales/dialog/ReturnDetailDialog.java` |
| ReportsPanel | `ui/report/ReportsPanel.java` |

**Trách nhiệm:** quản lý promotion/voucher, bảo hành, yêu cầu đổi trả và báo cáo. M5 sở hữu PromotionService.validateForCheckout(...). Màn hình hậu mãi là nghiệp vụ nhân viên, vẫn có thể hiển thị tên/số liên hệ khách từ bản ghi orders.

## Kiểm tra trước khi tạo Pull Request

1. Mở Form .java trong NetBeans và kiểm tra tab Design.
2. Stage cả .java và .form.
3. Kiểm tra `git status`, không commit db.properties.
4. Chạy `mvn --batch-mode clean verify`.
5. PR ghi rõ Form, DAO/Service, thay đổi schema và ca kiểm thử.


## M1 – Hoàn thiện MainForm và Dashboard

- MainForm là JFrame nội bộ duy nhất, sử dụng CardLayout và 13 route đã được liệt kê trong docs/MAINFORM_NAVIGATION.md.
- Sidebar cập nhật trạng thái đang chọn và tiêu đề header khi chuyển trang.
- DashboardPanel có bốn KPI, biểu đồ doanh thu bảy ngày, bảng năm đơn gần nhất và bảng năm sản phẩm dưới ngưỡng tồn.
- Các thao tác nhanh chuyển tới các route có sẵn: POS, sản phẩm, nhập hàng và đơn hàng; không tạo JFrame hoặc route thứ hai.
- DashboardDAO chỉ đọc dữ liệu và giới hạn các số liệu theo store_id trong AppSession. Doanh thu tính từ đơn đã thanh toán, không bị hủy; số đơn hôm nay loại đơn hủy; sản phẩm đang bán dùng trạng thái SELLING; cảnh báo kho dùng quantity <= warning_threshold.
- Truy vấn được gọi qua SwingWorker để không khóa giao diện. Khi chọn lại trang Tổng quan, dữ liệu được tải mới.
- DashboardPanel.form quản lý bố cục kéo thả: tiêu đề, 4 KPI, nút thao tác, các panel biểu đồ/bảng và footer. Mở DashboardPanel.java → Design để chỉnh giao diện. Source chỉ nạp JTable/biểu đồ động vào các panel host, cập nhật model và xử lý sự kiện.
