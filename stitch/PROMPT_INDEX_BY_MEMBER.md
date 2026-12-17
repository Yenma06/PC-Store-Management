# Stitch Prompt Index – 49 màn hình PC STORE

**Tổng mục tiêu:** 49 màn hình/cửa sổ = 49 cặp `.java` + `.form`; MainForm và CustomerMainForm là JFrame GUI Builder.

| Hàng canvas | Owner | Tổng | Nội dung |
|---|---|---:|---|
| 1 | M1 – L | 11 | Login, hai shell, trang chủ/hồ sơ khách, Dashboard/nhân viên |
| 2 | M2 – Hoàn | 10 | Product, catalog, PC Builder |
| 3 | M3 – Trang | 12 | Customer admin, POS, cart, checkout, order |
| 4 | M4 – Hải | 6 | Inventory, supplier, receipt |
| 5 | M5 – Phước | 10 | Promotion, after-sales, reports |

## M1 – L (11)

**Cột khách hàng – bên trái:** LoginForm (cửa ngõ chung), CustomerMainForm (GUI Builder JFrame shell), StoreHomePanel, CustomerProfilePanel.

**Cột nhân viên – bên phải:** MainForm (GUI Builder JFrame shell), DashboardPanel, EmployeeManagementPanel, EmployeeFormDialog, AccountInfoDialog, ChangePasswordDialog, StoreInfoDialog.

## M2 – Hoàn (10)

**Cột khách hàng – bên trái:** StoreCatalogPanel, StoreProductDetailDialog, CustomerPCBuilderPanel.

**Cột nhân viên – bên phải:** ProductManagementPanel, CatalogManagementPanel, ProductFormDialog, ProductDetailDialog, PCBuilderPanel, ComponentPickerDialog, PCBuildSaveDialog.

## M3 – Trang (12)

**Cột khách hàng – bên trái:** CustomerCartPanel, CustomerCheckoutDialog, CustomerOrderHistoryPanel, CustomerOrderDetailDialog.

**Cột nhân viên – bên phải:** CustomerManagementPanel, CustomerFormDialog, CustomerHistoryDialog, SalesPanel, CheckoutDialog, InvoiceDialog, OrderManagementPanel, OrderDetailDialog.

## M4 – Hải (6)

**Cột khách hàng – bên trái:** không có Form riêng. Thêm một note/integration card: M4 cung cấp dữ liệu tồn theo cửa hàng cho catalog, chi tiết sản phẩm, giỏ hàng; chỉ M4 sở hữu InventoryService.

**Cột nhân viên – bên phải:** InventoryPanel, StockHistoryPanel, StockAdjustmentDialog, SupplierImportPanel, SupplierFormDialog, ImportReceiptDialog.

## M5 – Phước (10)

**Cột khách hàng – bên trái:** CustomerPromotionPanel, CustomerWarrantyPanel, CustomerReturnRequestDialog.

**Cột nhân viên – bên phải:** PromotionManagementPanel, PromotionFormDialog, WarrantyReturnPanel, WarrantyDetailDialog, ReturnRequestDialog, ReturnDetailDialog, ReportsPanel.

## Prompt sắp xếp canvas 2 cột × 5 hàng

Dán nguyên prompt sau vào project Stitch hiện tại:

```text
Reorganize the EXISTING PC STORE Stitch project into one clear assignment board for the five-member Java Swing team. Reuse and move/group existing screens; do not regenerate all screens and do not duplicate any screen.

CANVAS STRUCTURE:
- Make exactly TWO vertical columns:
  LEFT COLUMN title: "KHÁCH HÀNG – CUSTOMER STOREFRONT"
  RIGHT COLUMN title: "NHÂN VIÊN – STAFF MANAGEMENT"
- Make exactly FIVE horizontal rows, ordered TOP TO BOTTOM:
  Row 1: M1 – L
  Row 2: M2 – Hoàn
  Row 3: M3 – Trang
  Row 4: M4 – Hải
  Row 5: M5 – Phước
- Each row spans both columns. Put that member's customer-owned screens in the LEFT cell and staff-owned screens in the RIGHT cell.
- Add a clear row header with member name and form count.
- Every screen card must show its exact Java class name, Swing type (JFrame/JPanel/JDialog), and one owner only.
- Maintain enough space for screen thumbnails; use a large landscape board. Do not arrange all forms as one long vertical list.

ROW 1 – M1 / L:
LEFT / CUSTOMER:
1. LoginForm – JFrame / shared entry; includes Employee or Customer account selector and Customer Register mode.
2. CustomerMainForm – JFrame GUI Builder shell; edit its header/navigation layout in NetBeans Design.
3. StoreHomePanel – JPanel.
4. CustomerProfilePanel – JPanel.
RIGHT / STAFF:
1. MainForm – JFrame GUI Builder shell; edit its sidebar/header layout in NetBeans Design.
2. DashboardPanel – JPanel.
3. EmployeeManagementPanel – JPanel.
4. EmployeeFormDialog – JDialog.
5. AccountInfoDialog – JDialog.
6. ChangePasswordDialog – JDialog.
7. StoreInfoDialog – JDialog.

ROW 2 – M2 / HOÀN:
LEFT / CUSTOMER:
1. StoreCatalogPanel – JPanel.
2. StoreProductDetailDialog – JDialog.
3. CustomerPCBuilderPanel – JPanel.
RIGHT / STAFF:
1. ProductManagementPanel – JPanel.
2. CatalogManagementPanel – JPanel.
3. ProductFormDialog – JDialog.
4. ProductDetailDialog – JDialog.
5. PCBuilderPanel – JPanel.
6. ComponentPickerDialog – JDialog.
7. PCBuildSaveDialog – JDialog.

ROW 3 – M3 / TRANG:
LEFT / CUSTOMER:
1. CustomerCartPanel – JPanel.
2. CustomerCheckoutDialog – JDialog.
3. CustomerOrderHistoryPanel – JPanel.
4. CustomerOrderDetailDialog – JDialog.
RIGHT / STAFF:
1. CustomerManagementPanel – JPanel.
2. CustomerFormDialog – JDialog.
3. CustomerHistoryDialog – JDialog.
4. SalesPanel – JPanel (POS).
5. CheckoutDialog – JDialog (staff POS checkout).
6. InvoiceDialog – JDialog.
7. OrderManagementPanel – JPanel.
8. OrderDetailDialog – JDialog.

ROW 4 – M4 / HẢI:
LEFT / CUSTOMER:
- Do not create a separate customer form. Add one small integration note card: "Inventory availability data supplied by M4 to M2/M3 screens. M4 owns InventoryDAO/InventoryService and every inventory update."
RIGHT / STAFF:
1. InventoryPanel – JPanel.
2. StockHistoryPanel – JPanel.
3. StockAdjustmentDialog – JDialog.
4. SupplierImportPanel – JPanel.
5. SupplierFormDialog – JDialog.
6. ImportReceiptDialog – JDialog.

ROW 5 – M5 / PHƯỚC:
LEFT / CUSTOMER:
1. CustomerPromotionPanel – JPanel.
2. CustomerWarrantyPanel – JPanel.
3. CustomerReturnRequestDialog – JDialog.
RIGHT / STAFF:
1. PromotionManagementPanel – JPanel.
2. PromotionFormDialog – JDialog.
3. WarrantyReturnPanel – JPanel.
4. WarrantyDetailDialog – JDialog.
5. ReturnRequestDialog – JDialog.
6. ReturnDetailDialog – JDialog.
7. ReportsPanel – JPanel.

DESIGN RULES:
- The customer column is always LEFT; the employee column is always RIGHT.
- Member rows are always in M1, M2, M3, M4, M5 order from top to bottom.
- Keep the two application shells visually distinct. CustomerMainForm has a retail storefront top header, search bar, account/cart actions and horizontal category nav. MainForm keeps the existing navy employee sidebar and fixed top header.
- Do not draw parent shell header/sidebar inside an individual JPanel. JDialogs are separate modal windows without shell duplication.
- Use desktop Java Swing design references (1440x900); Vietnamese labels; use components that can be recreated in NetBeans: JPanel, JLabel, JButton, JTextField, JComboBox, JTable, JScrollPane, JTabbedPane and JDialog.
- Use PC STORE branding. Do not copy HACOM logos, exact artwork or brand assets.
- Keep screen thumbnails/cards grouped in the correct row and column. If a screen already exists, move/group it instead of creating a copy.
- Do not move a screen into two owners. M1 owns StoreHomePanel and CustomerProfilePanel. M2 owns catalog/product detail/PC Builder. M3 owns cart/checkout/order screens. M4 owns inventory implementation. M5 owns promotion/after-sales forms.
- The total counts must remain: M1=11, M2=10, M3=12, M4=6, M5=10; 49 total. Every target has a .java + .form pair.
- Mark MainForm and CustomerMainForm as GUI Builder JFrame screens. Their dynamic pages are still registered in Java Source.
- Keep one index/overview at the top of the canvas summarizing the two columns and five member rows.
```

## Quy tắc dùng prompt riêng

Sau khi sắp xếp canvas, từng thành viên chỉ tạo/hoàn thiện màn hình nằm trong đúng ô hàng của mình. Prompt chi tiết từng màn hình nằm trong STITCH_PROMPTS.md. M1 sở hữu Prompt 36 (StoreHomePanel), Prompt 44 (CustomerProfilePanel) và Prompt 48 (chỉnh CustomerMainForm để hiển thị StoreHomePanel làm trang mặc định, bỏ các nhãn kỹ thuật khỏi giao diện khách). Khi thiết kế lại trang chủ, dùng Prompt 36 cho nội dung và Prompt 48 để đặt nội dung đó vào khung CustomerMainForm.
