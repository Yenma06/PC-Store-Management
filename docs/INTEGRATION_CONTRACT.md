# Integration Contract – tránh xung đột giữa module

## Shells và xác thực

M1 duy nhất sửa LoginForm, AppSession, Main.java, MainForm và CustomerMainForm. MainForm là nhân viên; CustomerMainForm là storefront. M1 đăng ký route; các member khác không tự thêm page vào shell.

Routes customer: home (M1), catalog (M2), pcbuilder (M2), promotions (M5), cart (M3), orders (M3), warranty (M5), profile (M1).

## Stable ownership contracts

### M1 – Auth, storefront home/profile, shells
- Owns customer authentication, registration, CustomerAccountService and CustomerProfileDAO.
- Owns StoreHomePanel composition and CustomerProfilePanel.
- StoreHomePanel reads product/category data through read-only API from M2 and promotion summary through read-only service from M5.
- Does not edit ProductDAO or PromotionDAO.

### M2 – Product
- Owns ProductDAO, category/brand query and product specification services.
- Owns StoreCatalogPanel, StoreProductDetailDialog and CustomerPCBuilderPanel.
- Does not UPDATE inventory. Calls M4 availability query.

### M3 – Sales
- Owns CustomerDAO for staff customer management, SalesOrderDAO and SalesService.
- Owns POS and customer cart/checkout/order UI.
- Does not own CustomerProfilePanel or CustomerProfileDAO.
- Calls InventoryService M4 and PromotionService M5; no direct SQL inventory mutation or duplicate promotion rules.

### M4 – Inventory
- Owns InventoryDAO, InventoryService, supplier/purchase DAO and all inventory mutations.
- Publishes API for availability, verify quantity, decrement stock inside sales transaction, and receive stock.
- Only M4 writes SQL UPDATE/INSERT affecting inventory.

### M5 – Promotion / after-sales
- Owns PromotionDAO/PromotionService, after-sales DAO/service and reports.
- Publishes voucher validation returning promotion id, discount and failure reason.
- M3 calls this API; it does not edit M5 forms/services.

## Transaction rules

M3 creates POS/online orders with one JDBC Connection/transaction, re-reads product prices, validates voucher via M5, validates and decrements stock via M4 in the agreed transaction boundary, inserts sales_orders and sales_order_items, then commit/rollback.

Online order: order_channel=CUSTOMER, customer_id from AppSession, employee_id=NULL, store_id and recipient fields required.
POS order: order_channel=STORE, employee_id required.

## No cross-editing

- Do not modify another owner's .java/.form/DAO/Service to make a screen compile.
- Publish public method signatures/DTO in PR; consumers use the published API.
- M1 alone registers screen instances in both shells.
