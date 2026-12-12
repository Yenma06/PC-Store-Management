# Stitch Prompt Index – 49 màn hình cho 5 thành viên

**Mục tiêu:** 49 màn hình/cửa sổ = 47 GUI Builder Forms + 2 JFrame source-managed.

| Owner | Số form | Phạm vi |
|---|---:|---|
| M1 – L | 9 (7 builder + 2 source) | Auth, hai shell, Dashboard, nhân viên |
| M2 – Hoàn | 11 | Product, PC Builder, customer catalog |
| M3 – Trang | 13 | Customer admin, POS, cart, checkout, order/profile |
| M4 – Hải | 6 | Inventory, supplier, receipts |
| M5 – Phước | 10 | Promotion, aftersales, reports, customer warranty/return |

## M1 – Auth & shells

MainForm (source-managed), CustomerMainForm (source-managed), LoginForm (login chọn Nhân viên/Khách hàng + đăng ký khách), DashboardPanel, EmployeeManagementPanel, EmployeeFormDialog, AccountInfoDialog, ChangePasswordDialog, StoreInfoDialog. F01–F08, F45, C01.

## M2 – Product & PC

ProductManagementPanel, CatalogManagementPanel, ProductFormDialog, ProductDetailDialog, PCBuilderPanel, ComponentPickerDialog, PCBuildSaveDialog, StoreHomePanel, StoreCatalogPanel, StoreProductDetailDialog, CustomerPCBuilderPanel. F09–F18, C02–C05.

## M3 – Customer & sales

CustomerManagementPanel, CustomerFormDialog, CustomerHistoryDialog, SalesPanel, CheckoutDialog, InvoiceDialog, OrderManagementPanel, OrderDetailDialog, CustomerCartPanel, CustomerCheckoutDialog, CustomerOrderHistoryPanel, CustomerOrderDetailDialog, CustomerProfilePanel. F19–F27, C06–C10.

## M4 – Inventory & supplier

InventoryPanel, StockHistoryPanel, StockAdjustmentDialog, SupplierImportPanel, SupplierFormDialog, ImportReceiptDialog. F29–F36, F43, C14 data contract.

## M5 – Promotion & after-sales

PromotionManagementPanel, PromotionFormDialog, WarrantyReturnPanel, WarrantyDetailDialog, ReturnRequestDialog, ReturnDetailDialog, ReportsPanel, CustomerPromotionPanel, CustomerWarrantyPanel, CustomerReturnRequestDialog. F28, F37–F42, F44, F46–F47, C11–C13.

## Master prompt sắp xếp canvas

```text
Organize the existing PC STORE Stitch project for a Java Swing / NetBeans desktop application with TWO distinct user experiences. Do not create a web app, mobile app, HTML or React source. Reuse/group existing screens; do not regenerate all of them.

M1 – L: AUTH & SHELL (9): MainForm (source-managed employee JFrame), CustomerMainForm (source-managed customer JFrame), LoginForm (shared login, account type Employee/Customer, customer registration only), DashboardPanel, EmployeeManagementPanel, EmployeeFormDialog, AccountInfoDialog, ChangePasswordDialog, StoreInfoDialog.

M2 – HOAN: PRODUCT & PC (11): ProductManagementPanel, CatalogManagementPanel, ProductFormDialog, ProductDetailDialog, PCBuilderPanel, ComponentPickerDialog, PCBuildSaveDialog, StoreHomePanel, StoreCatalogPanel, StoreProductDetailDialog, CustomerPCBuilderPanel.

M3 – TRANG: CUSTOMER & SALES (13): CustomerManagementPanel, CustomerFormDialog, CustomerHistoryDialog, SalesPanel, CheckoutDialog, InvoiceDialog, OrderManagementPanel, OrderDetailDialog, CustomerCartPanel, CustomerCheckoutDialog, CustomerOrderHistoryPanel, CustomerOrderDetailDialog, CustomerProfilePanel.

M4 – HAI: INVENTORY & SUPPLIER (6): InventoryPanel, StockHistoryPanel, StockAdjustmentDialog, SupplierImportPanel, SupplierFormDialog, ImportReceiptDialog.

M5 – PHUOC: PROMOTION & AFTER-SALES (10): PromotionManagementPanel, PromotionFormDialog, WarrantyReturnPanel, WarrantyDetailDialog, ReturnRequestDialog, ReturnDetailDialog, ReportsPanel, CustomerPromotionPanel, CustomerWarrantyPanel, CustomerReturnRequestDialog.

Keep the employee MainForm's fixed navy sidebar, header and CardLayout. CustomerMainForm must instead have an ecommerce desktop header with PC STORE brand, prominent search, account/cart actions, horizontal category bar and central workspace. All pages are desktop 1440x900 and Swing-friendly. JPanel screens only design the central content; JDialogs do not redraw either shell. Use Vietnamese labels. M1 alone owns both shells and route registration. Do not duplicate any class or owner.
Data boundaries: M4 owns inventory updates; M5 owns voucher validation; M3 owns order transactions and calls those services; M1 owns customer authentication. No public employee registration. No bank gateway/e-invoice/shipping tracking/wishlist/reviews/chat/return-items unless a future migration is approved.
Group the existing frames into five named member areas and only add customer storefront screens that are missing.
```

## Quy tắc

Dùng cùng một project Stitch. Dùng app shell nhân viên làm tham chiếu cho module quản lý và prompt storefront riêng cho màn hình khách. Không tạo project riêng hoặc copy sidebar nhân viên sang khách hàng.
