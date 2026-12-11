# Form Directory Map

Các Form thực tế nằm trong `src/main/java/com/pcstore/ui`. Tất cả đường dẫn dưới đây tương đối từ `src/main/java/com/pcstore/`.

## Main shell và M1

| Tên | Package/path | Kiểu | Design Builder |
|---|---|---|---|
| MainForm | `ui/main/MainForm.java` | JFrame | Không – source-managed, M1 sở hữu |
| LoginForm | `ui/auth/LoginForm.java` | JFrame | Có – `.form` đi kèm |
| DashboardPanel | `ui/dashboard/DashboardPanel.java` | JPanel | Có |
| EmployeeManagementPanel | `ui/employee/EmployeeManagementPanel.java` | JPanel | Có |
| EmployeeFormDialog | `ui/employee/dialog/EmployeeFormDialog.java` | JDialog | Có |
| AccountInfoDialog | `ui/dialog/AccountInfoDialog.java` | JDialog | Có |
| ChangePasswordDialog | `ui/dialog/ChangePasswordDialog.java` | JDialog | Có |
| StoreInfoDialog | `ui/dialog/StoreInfoDialog.java` | JDialog | Có |

## M2

| Tên | Package/path | Kiểu |
|---|---|---|
| ProductManagementPanel | `ui/product/ProductManagementPanel.java` | JPanel |
| CatalogManagementPanel | `ui/product/CatalogManagementPanel.java` | JPanel |
| ProductFormDialog | `ui/product/dialog/ProductFormDialog.java` | JDialog |
| ProductDetailDialog | `ui/product/dialog/ProductDetailDialog.java` | JDialog |
| PCBuilderPanel | `ui/pcbuilder/PCBuilderPanel.java` | JPanel |
| ComponentPickerDialog | `ui/pcbuilder/dialog/ComponentPickerDialog.java` | JDialog |
| PCBuildSaveDialog | `ui/pcbuilder/dialog/PCBuildSaveDialog.java` | JDialog |

## M3

| Tên | Package/path | Kiểu |
|---|---|---|
| CustomerManagementPanel | `ui/customer/CustomerManagementPanel.java` | JPanel |
| CustomerFormDialog | `ui/customer/dialog/CustomerFormDialog.java` | JDialog |
| CustomerHistoryDialog | `ui/customer/dialog/CustomerHistoryDialog.java` | JDialog |
| SalesPanel | `ui/sales/SalesPanel.java` | JPanel |
| CheckoutDialog | `ui/sales/dialog/CheckoutDialog.java` | JDialog |
| InvoiceDialog | `ui/sales/dialog/InvoiceDialog.java` | JDialog |
| OrderManagementPanel | `ui/sales/OrderManagementPanel.java` | JPanel |
| OrderDetailDialog | `ui/sales/dialog/OrderDetailDialog.java` | JDialog |

## M4

| Tên | Package/path | Kiểu |
|---|---|---|
| InventoryPanel | `ui/inventory/InventoryPanel.java` | JPanel |
| StockHistoryPanel | `ui/inventory/StockHistoryPanel.java` | JPanel |
| StockAdjustmentDialog | `ui/inventory/dialog/StockAdjustmentDialog.java` | JDialog |
| SupplierImportPanel | `ui/supplier/SupplierImportPanel.java` | JPanel |
| SupplierFormDialog | `ui/supplier/dialog/SupplierFormDialog.java` | JDialog |
| ImportReceiptDialog | `ui/supplier/dialog/ImportReceiptDialog.java` | JDialog |

## M5

| Tên | Package/path | Kiểu |
|---|---|---|
| PromotionManagementPanel | `ui/promotion/PromotionManagementPanel.java` | JPanel |
| PromotionFormDialog | `ui/promotion/dialog/PromotionFormDialog.java` | JDialog |
| WarrantyReturnPanel | `ui/aftersales/WarrantyReturnPanel.java` | JPanel |
| WarrantyDetailDialog | `ui/aftersales/dialog/WarrantyDetailDialog.java` | JDialog |
| ReturnRequestDialog | `ui/aftersales/dialog/ReturnRequestDialog.java` | JDialog |
| ReturnDetailDialog | `ui/aftersales/dialog/ReturnDetailDialog.java` | JDialog |
| ReportsPanel | `ui/report/ReportsPanel.java` | JPanel |

Tổng số Form GUI Builder: 1 LoginForm + 14 JPanel + 20 JDialog = 35. Cộng MainForm source-managed là 36 Form mục tiêu theo bảng phân công. MainForm không mở Design Builder để bảo toàn CardLayout và điều hướng. StoreInfoDialog thuộc M1, phục vụ F45.
