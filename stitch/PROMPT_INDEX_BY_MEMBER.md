# Mục lục Stitch theo bảng phân công JAVA chính thức

Nguồn phân công: `Bảng phân công JAVA.docx` do nhóm cung cấp.

**Tổng mục tiêu: 36 Form = 8 + 7 + 8 + 6 + 7.** Trong đó MainForm là JFrame source-managed, không mở bằng GUI Builder; 35 Form còn lại có cặp `.java` + `.form`.

## M1 – L: Hệ thống, MainForm, đăng nhập, nhân viên

**8 Form mục tiêu**
1. `MainForm` — JFrame, source-managed, không có tab Design.
2. `LoginForm` — JFrame.
3. `DashboardPanel` — JPanel.
4. `EmployeeManagementPanel` — JPanel.
5. `EmployeeFormDialog` — JDialog.
6. `AccountInfoDialog` — JDialog.
7. `ChangePasswordDialog` — JDialog.
8. `StoreInfoDialog` — JDialog, F45.

**Chức năng:** F01 đăng nhập; F02 đăng xuất; F03 phân quyền Admin/Bán hàng/Kho/Hậu mãi; F04 quản lý nhân viên; F05 Dashboard số liệu; F06 menu và chuyển màn hình; F07 thông tin tài khoản đang đăng nhập; F08 đổi mật khẩu; F45 thông tin cửa hàng và chính sách.

**Source Java:** `src/main/java/com/pcstore/ui/main`, `ui/auth`, `ui/dashboard`, `ui/employee`, `ui/dialog`, `ui/theme`, `Main.java`, `config/AppSession.java`.

## M2 – Hoàn: Sản phẩm và Build PC

**7 Form mục tiêu**
1. `ProductManagementPanel` — JPanel.
2. `CatalogManagementPanel` — JPanel, tab Danh mục/Thương hiệu.
3. `ProductFormDialog` — JDialog.
4. `ProductDetailDialog` — JDialog.
5. `PCBuilderPanel` — JPanel.
6. `ComponentPickerDialog` — JDialog.
7. `PCBuildSaveDialog` — JDialog.

**Chức năng:** F09 thêm/sửa/ẩn sản phẩm; F10 quản lý danh mục; F11 quản lý thương hiệu; F12 quản lý ảnh sản phẩm; F13 tìm kiếm mã/tên; F14 lọc danh mục/thương hiệu/giá; F15 sắp xếp giá/tên/tình trạng; F16 chi tiết và thông số; F17 chọn linh kiện theo nhóm; F18 tính giá và kiểm tra tương thích cơ bản.

**Source Java:** `ui/product`, `ui/product/dialog`, `ui/pcbuilder`, `ui/pcbuilder/dialog`.

## M3 – Trang: Khách hàng và bán hàng

**8 Form mục tiêu**
1. `CustomerManagementPanel` — JPanel.
2. `CustomerFormDialog` — JDialog.
3. `CustomerHistoryDialog` — JDialog.
4. `SalesPanel` — JPanel.
5. `CheckoutDialog` — JDialog.
6. `InvoiceDialog` — JDialog.
7. `OrderManagementPanel` — JPanel.
8. `OrderDetailDialog` — JDialog.

**Chức năng:** F19 quản lý khách hàng; F20 lịch sử mua hàng; F21 giỏ hàng; F22 tạo đơn hàng; F23 quản lý trạng thái đơn; F24 thanh toán tiền mặt/chuyển khoản mô phỏng; F25 xem và in hóa đơn; F26 áp dụng mã giảm giá tại checkout; F27 tra cứu đơn bằng mã đơn và số điện thoại.

**Source Java:** `ui/customer`, `ui/customer/dialog`, `ui/sales`, `ui/sales/dialog`.

**Ranh giới:** M3 sở hữu CheckoutDialog và thao tác áp dụng voucher trong checkout. M5 chỉ sở hữu màn hình/quản trị khuyến mãi và cung cấp logic voucher; không sửa Form bán hàng của M3.

## M4 – Hải: Kho và nhà cung cấp

**6 Form mục tiêu**
1. `InventoryPanel` — JPanel.
2. `StockHistoryPanel` — JPanel.
3. `StockAdjustmentDialog` — JDialog.
4. `SupplierImportPanel` — JPanel, tab Nhà cung cấp/Phiếu nhập.
5. `SupplierFormDialog` — JDialog.
6. `ImportReceiptDialog` — JDialog.

**Chức năng:** F29 quản lý nhà cung cấp; F30 tạo phiếu nhập nháp; F31 xác nhận phiếu nhập; F32 xem tồn theo cửa hàng; F33 điều chỉnh tồn kho; F34 lịch sử nhập/xuất; F35 cảnh báo tồn thấp; F36 kiểm tra tồn kho khi bán; F43 báo cáo tồn kho và sản phẩm bán chạy.

**Source Java:** `ui/inventory`, `ui/inventory/dialog`, `ui/supplier`, `ui/supplier/dialog`.

**Lưu ý:** F43 thuộc M4 theo bảng phân công. Có thể thể hiện số liệu báo cáo tồn/bán chạy trong tab của InventoryPanel/StockHistoryPanel; không tự tạo thêm Form thứ bảy. M3 vẫn sở hữu luồng bán hàng; M4 sở hữu logic và truy vấn kho.

## M5 – Phước: Khuyến mãi và hậu mãi

**7 Form mục tiêu**
1. `PromotionManagementPanel` — JPanel.
2. `PromotionFormDialog` — JDialog.
3. `WarrantyReturnPanel` — JPanel, tab Bảo hành/Đổi trả.
4. `WarrantyDetailDialog` — JDialog.
5. `ReturnRequestDialog` — JDialog.
6. `ReturnDetailDialog` — JDialog.
7. `ReportsPanel` — JPanel.

**Chức năng:** F28 xem chương trình khuyến mãi; F37 tạo phiếu/đăng ký bảo hành; F38 tra cứu và cập nhật bảo hành; F39 tạo yêu cầu đổi trả; F40 duyệt/từ chối đổi trả; F41 ghi nhận phản hồi/khiếu nại; F42 báo cáo doanh thu theo ngày/tháng; F44 xuất báo cáo CSV; F46 quản lý chương trình khuyến mãi; F47 quản lý mã voucher.

**Source Java:** `ui/promotion`, `ui/promotion/dialog`, `ui/aftersales`, `ui/aftersales/dialog`, `ui/report`.

## Master prompt để sắp xếp canvas Stitch

Dán prompt bên dưới vào **project Stitch hiện tại**. Yêu cầu Stitch sắp xếp lại những màn hình đã có trước; không tạo lại toàn bộ thiết kế nếu màn hình đó đã tồn tại.

```text
You are organizing the existing PC STORE MANAGEMENT Stitch project for a five-member Java Swing team.

Use the uploaded project assignment as the single source of truth. Organize the existing canvas into exactly five clearly separated member areas. Do not invent owners, forms, screens or features. Do not change the existing approved MainForm design system.

Create these five labeled canvas areas:

01_M1_SYSTEM — Owner: L
Forms (8):
- MainForm (JFrame, source-managed reference only; do not treat it as a NetBeans GUI Builder form)
- LoginForm (JFrame)
- DashboardPanel (JPanel)
- EmployeeManagementPanel (JPanel)
- EmployeeFormDialog (JDialog)
- AccountInfoDialog (JDialog)
- ChangePasswordDialog (JDialog)
- StoreInfoDialog (JDialog)

Functions: F01-F08 and F45.
M1 alone owns the app shell, fixed sidebar, fixed header, global navigation, UI theme and navigation icons.

02_M2_PRODUCT_PC_BUILDER — Owner: Hoan
Forms (7):
- ProductManagementPanel (JPanel)
- CatalogManagementPanel (JPanel; tabs Danh mục and Thương hiệu)
- ProductFormDialog (JDialog)
- ProductDetailDialog (JDialog)
- PCBuilderPanel (JPanel)
- ComponentPickerDialog (JDialog)
- PCBuildSaveDialog (JDialog)

Functions: F09-F18.

03_M3_CUSTOMER_SALES — Owner: Trang
Forms (8):
- CustomerManagementPanel (JPanel)
- CustomerFormDialog (JDialog)
- CustomerHistoryDialog (JDialog)
- SalesPanel (JPanel)
- CheckoutDialog (JDialog)
- InvoiceDialog (JDialog)
- OrderManagementPanel (JPanel)
- OrderDetailDialog (JDialog)

Functions: F19-F27. M3 owns checkout and applying a voucher during checkout. M3 must not own or redesign the promotion administration forms.

04_M4_INVENTORY_SUPPLIER — Owner: Hai
Forms (6):
- InventoryPanel (JPanel)
- StockHistoryPanel (JPanel)
- StockAdjustmentDialog (JDialog)
- SupplierImportPanel (JPanel; tabs Nhà cung cấp and Phiếu nhập)
- SupplierFormDialog (JDialog)
- ImportReceiptDialog (JDialog)

Functions: F29-F36 and F43. F43 inventory and best-selling report data belongs to M4. Present it as a tab/section in InventoryPanel or StockHistoryPanel; do not add a seventh Form.

05_M5_PROMOTION_AFTERSALES_REPORTS — Owner: Phuoc
Forms (7):
- PromotionManagementPanel (JPanel)
- PromotionFormDialog (JDialog)
- WarrantyReturnPanel (JPanel; tabs Bảo hành and Đổi trả)
- WarrantyDetailDialog (JDialog)
- ReturnRequestDialog (JDialog)
- ReturnDetailDialog (JDialog)
- ReportsPanel (JPanel)

Functions: F28, F37-F42, F44, F46-F47. M5 owns promotion display/administration, warranty, returns, customer feedback, revenue reporting and CSV export. M5 supplies voucher validation logic to M3 but does not redesign or own CheckoutDialog.

CANVAS AND NAMING:
- Put each existing screen into the correct member area.
- Prefix screen labels with member and class name, for example M3_CheckoutDialog.
- Show the Java class name and Swing type beside each design.
- If a design already exists, move/group it instead of generating a duplicate.
- Create a missing reference design only for StoreInfoDialog.
- Show a small owner tag on each screen.
- Create an overview/index board linking the five member areas.

SHARED DESIGN SYSTEM:
- Preserve the approved MainForm visual identity: dark navy sidebar, white header, blue accent, light workspace, same typography and spacing.
- All JPanel designs represent only the central workspace. Do not redraw the sidebar/header within a JPanel.
- All JDialogs are modal child windows and must not contain the parent sidebar/header.
- Use Vietnamese interface labels and desktop 1440x900 references.
- Use Swing-friendly controls: JPanel, JLabel, JButton, JTextField, JComboBox, JTable, JScrollPane, JTabbedPane and JDialog.
- Do not create mobile layouts or web React pages.

DATABASE BOUNDARY:
- Follow the existing official SQL Server schema. Do not invent unsupported stored fields or tables.
- Do not show a separate payment table, invoice table, voucher table, stock movement ledger, return item table or customer support ticket table as if they exist.
- Do not invent VAT/e-invoice data or real bank gateway confirmation.
- Preserve the functional owner assignments above even where modules interact.

Do not generate all detailed screens again. First organize the current canvas and show the five owner areas with the exact form counts 8, 7, 8, 6, 7 (36 total including source-managed MainForm).
```

## Prompt bổ sung duy nhất – StoreInfoDialog (M1/F45)

```text
Create one modal JDialog reference screen named M1_StoreInfoDialog for PC STORE MANAGEMENT.

Purpose: display store information and customer-facing store policies, owned by M1 and mapped to F45.

Use the existing PC STORE navy/blue visual design system. This is a modal child dialog, not a new application page. Do not draw the parent sidebar or header. Use a clean 820x560 desktop dialog.

Sections:
- Store name and store logo area
- Store address, phone and email
- Business hours
- Customer support contact
- Policy tabs or sections: Đổi trả, Bảo hành, Thanh toán, Giao hàng
- Buttons: Chỉnh sửa, Lưu thay đổi, Đóng

Use Vietnamese labels. Do not invent legal terms, tax numbers or real contact details; use clearly marked sample placeholders. The design must be recreatable with Java Swing JDialog, JPanel, JLabel, JTextField, JTextArea, JTabbedPane and JButton.

Java class: com.pcstore.ui.dialog.StoreInfoDialog.
Owner: M1.
Feature: F45.
```

## Quy tắc khi từng thành viên dùng Stitch

1. Chỉ thiết kế màn hình thuộc khu vực của mình.
2. Không tạo lại MainForm, Sidebar, Header hoặc icon toàn cục nếu không phải M1.
3. JPanel chỉ là phần nội dung trung tâm.
4. JDialog không chứa Sidebar/Header.
5. Tạo một màn hình mỗi lần; duyệt màn hình đó trước khi tiếp tục.
6. Lưu ảnh trong `Resources/Stitch/M1` đến `Resources/Stitch/M5`, dùng đúng tên class Java.
7. Khi thiết kế xong, dựng lại bằng NetBeans GUI Builder và commit cả `.java` lẫn `.form`.
