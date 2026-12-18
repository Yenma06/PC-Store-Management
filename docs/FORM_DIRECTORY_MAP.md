# Form Directory Map – 49 màn hình/cửa sổ

Các đường dẫn dưới đây tương đối từ `src/main/java/com/pcstore/`.

## M1 – 11 mục (11 cặp .java + .form; StoreHomePanel dựng nội dung bằng Source)

| Class | Path | Swing | Design |
|---|---|---|---|
| MainForm | `ui/main/MainForm.java` + `.form` | JFrame | GUI Builder |
| CustomerMainForm | `ui/main/CustomerMainForm.java` + `.form` | JFrame | GUI Builder |
| LoginForm | `ui/auth/LoginForm.java` + `.form` | JFrame | GUI Builder |
| DashboardPanel | `ui/dashboard/DashboardPanel.java` | JPanel | GUI Builder |
| EmployeeManagementPanel | `ui/employee/EmployeeManagementPanel.java` | JPanel | GUI Builder |
| EmployeeFormDialog | `ui/employee/dialog/EmployeeFormDialog.java` | JDialog | GUI Builder |
| AccountInfoDialog | `ui/dialog/AccountInfoDialog.java` | JDialog | GUI Builder |
| ChangePasswordDialog | `ui/dialog/ChangePasswordDialog.java` | JDialog | GUI Builder |
| StoreInfoDialog | `ui/dialog/StoreInfoDialog.java` | JDialog | GUI Builder |
| StoreHomePanel | `ui/storefront/StoreHomePanel.java` | JPanel | GUI Builder |
| CustomerProfilePanel | `ui/storefront/CustomerProfilePanel.java` | JPanel | GUI Builder |

## M2 – 10 mục

| Class | Path | Swing |
|---|---|---|
| ProductManagementPanel | `ui/product/ProductManagementPanel.java` | JPanel |
| CatalogManagementPanel | `ui/product/CatalogManagementPanel.java` | JPanel |
| ProductFormDialog | `ui/product/dialog/ProductFormDialog.java` | JDialog |
| ProductDetailDialog | `ui/product/dialog/ProductDetailDialog.java` | JDialog |
| PCBuilderPanel | `ui/pcbuilder/PCBuilderPanel.java` | JPanel |
| ComponentPickerDialog | `ui/pcbuilder/dialog/ComponentPickerDialog.java` | JDialog |
| PCBuildSaveDialog | `ui/pcbuilder/dialog/PCBuildSaveDialog.java` | JDialog |
| StoreCatalogPanel | `ui/storefront/StoreCatalogPanel.java` | JPanel |
| StoreProductDetailDialog | `ui/storefront/StoreProductDetailDialog.java` | JDialog |
| CustomerPCBuilderPanel | `ui/storefront/CustomerPCBuilderPanel.java` | JPanel |

## M3 – 12 mục

| Class | Path | Swing |
|---|---|---|
| CustomerManagementPanel | `ui/customer/CustomerManagementPanel.java` | JPanel |
| CustomerFormDialog | `ui/customer/dialog/CustomerFormDialog.java` | JDialog |
| CustomerHistoryDialog | `ui/customer/dialog/CustomerHistoryDialog.java` | JDialog |
| SalesPanel | `ui/sales/SalesPanel.java` | JPanel |
| CheckoutDialog | `ui/sales/dialog/CheckoutDialog.java` | JDialog |
| InvoiceDialog | `ui/sales/dialog/InvoiceDialog.java` | JDialog |
| OrderManagementPanel | `ui/sales/OrderManagementPanel.java` | JPanel |
| OrderDetailDialog | `ui/sales/dialog/OrderDetailDialog.java` | JDialog |
| CustomerCartPanel | `ui/storefront/CustomerCartPanel.java` | JPanel |
| CustomerCheckoutDialog | `ui/storefront/CustomerCheckoutDialog.java` | JDialog |
| CustomerOrderHistoryPanel | `ui/storefront/CustomerOrderHistoryPanel.java` | JPanel |
| CustomerOrderDetailDialog | `ui/storefront/CustomerOrderDetailDialog.java` | JDialog |

## M4 – 6 mục

| Class | Path | Swing |
|---|---|---|
| InventoryPanel | `ui/inventory/InventoryPanel.java` | JPanel |
| StockHistoryPanel | `ui/inventory/StockHistoryPanel.java` | JPanel |
| StockAdjustmentDialog | `ui/inventory/dialog/StockAdjustmentDialog.java` | JDialog |
| SupplierImportPanel | `ui/supplier/SupplierImportPanel.java` | JPanel |
| SupplierFormDialog | `ui/supplier/dialog/SupplierFormDialog.java` | JDialog |
| ImportReceiptDialog | `ui/supplier/dialog/ImportReceiptDialog.java` | JDialog |

## M5 – 10 mục

| Class | Path | Swing |
|---|---|---|
| PromotionManagementPanel | `ui/promotion/PromotionManagementPanel.java` | JPanel |
| PromotionFormDialog | `ui/promotion/dialog/PromotionFormDialog.java` | JDialog |
| WarrantyReturnPanel | `ui/aftersales/WarrantyReturnPanel.java` | JPanel |
| WarrantyDetailDialog | `ui/aftersales/dialog/WarrantyDetailDialog.java` | JDialog |
| ReturnRequestDialog | `ui/aftersales/dialog/ReturnRequestDialog.java` | JDialog |
| ReturnDetailDialog | `ui/aftersales/dialog/ReturnDetailDialog.java` | JDialog |
| ReportsPanel | `ui/report/ReportsPanel.java` | JPanel |
| CustomerPromotionPanel | `ui/storefront/CustomerPromotionPanel.java` | JPanel |
| CustomerWarrantyPanel | `ui/storefront/CustomerWarrantyPanel.java` | JPanel |
| CustomerReturnRequestDialog | `ui/storefront/CustomerReturnRequestDialog.java` | JDialog |

## Tổng kết

- GUI Builder: M1 11 + M2 10 + M3 12 + M4 6 + M5 10 = **49 Form**.
- Source-managed shell JFrame: **0**. StoreHomePanel vẫn dựng các section bằng Java Source dù có cặp `.java` + `.form`.
- Tổng = **49 màn hình/cửa sổ**.

Các thư mục Form-* tại root chỉ dùng chứa tài liệu/ảnh tham chiếu; không đặt source Java trùng tên.
