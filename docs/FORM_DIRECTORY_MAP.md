# Form directory map – 33 Form nhân viên

Tất cả mục dưới đây thuộc ứng dụng quản lý nội bộ. Mỗi Form có cặp `.java` + `.form` để chỉnh bằng NetBeans GUI Builder. `MainForm` là JFrame shell của nhân viên.

| Owner | Class | Đường dẫn Java |
|---|---|---|
| M1 | LoginForm | `ui/auth/LoginForm.java` |
| M1 | MainForm | `ui/main/MainForm.java` |
| M1 | DashboardPanel | `ui/dashboard/DashboardPanel.java` |
| M1 | EmployeeManagementPanel | `ui/employee/EmployeeManagementPanel.java` |
| M1 | EmployeeFormDialog | `ui/employee/dialog/EmployeeFormDialog.java` |
| M1 | AccountInfoDialog | `ui/dialog/AccountInfoDialog.java` |
| M1 | ChangePasswordDialog | `ui/dialog/ChangePasswordDialog.java` |
| M1 | StoreInfoDialog | `ui/dialog/StoreInfoDialog.java` |
| M2 | ProductManagementPanel | `ui/product/ProductManagementPanel.java` |
| M2 | CatalogManagementPanel | `ui/product/CatalogManagementPanel.java` |
| M2 | ProductFormDialog | `ui/product/dialog/ProductFormDialog.java` |
| M2 | ProductDetailDialog | `ui/product/dialog/ProductDetailDialog.java` |
| M2 | PCBuilderPanel | `ui/pcbuilder/PCBuilderPanel.java` |
| M2 | ComponentPickerDialog | `ui/pcbuilder/dialog/ComponentPickerDialog.java` |
| M2 | PCBuildSaveDialog | `ui/pcbuilder/dialog/PCBuildSaveDialog.java` |
| M3 | SalesPanel | `ui/sales/SalesPanel.java` |
| M3 | CheckoutDialog | `ui/sales/dialog/CheckoutDialog.java` |
| M3 | InvoiceDialog | `ui/sales/dialog/InvoiceDialog.java` |
| M3 | OrderManagementPanel | `ui/sales/OrderManagementPanel.java` |
| M3 | OrderDetailDialog | `ui/sales/dialog/OrderDetailDialog.java` |
| M4 | InventoryPanel | `ui/inventory/InventoryPanel.java` |
| M4 | StockHistoryPanel | `ui/inventory/StockHistoryPanel.java` |
| M4 | StockAdjustmentDialog | `ui/inventory/dialog/StockAdjustmentDialog.java` |
| M4 | SupplierImportPanel | `ui/supplier/SupplierImportPanel.java` |
| M4 | SupplierFormDialog | `ui/supplier/dialog/SupplierFormDialog.java` |
| M4 | ImportReceiptDialog | `ui/supplier/dialog/ImportReceiptDialog.java` |
| M5 | PromotionManagementPanel | `ui/promotion/PromotionManagementPanel.java` |
| M5 | PromotionFormDialog | `ui/promotion/dialog/PromotionFormDialog.java` |
| M5 | WarrantyReturnPanel | `ui/aftersales/WarrantyReturnPanel.java` |
| M5 | WarrantyDetailDialog | `ui/aftersales/dialog/WarrantyDetailDialog.java` |
| M5 | ReturnRequestDialog | `ui/aftersales/dialog/ReturnRequestDialog.java` |
| M5 | ReturnDetailDialog | `ui/aftersales/dialog/ReturnDetailDialog.java` |
| M5 | ReportsPanel | `ui/report/ReportsPanel.java` |

Các lớp DAO, Model, Service và cấu hình dùng chung nằm ngoài danh sách Form. Không tạo lại Form nếu class đã tồn tại.
