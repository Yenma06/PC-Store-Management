# Google Stitch prompts – Employee PC STORE

Bộ prompt này chỉ dành cho **33 Form nội bộ của nhân viên**. Không sử dụng prompt cũ cho khách hàng hoặc storefront.

## 1. Prompt hệ thống thiết kế chung

Create a consistent desktop Java Swing management application for a computer retail store named PC STORE MANAGEMENT. Design for 1440x900 desktop. Use a professional navy sidebar, clean white workspace, blue primary actions, light gray backgrounds, restrained borders, clear table hierarchy and Segoe UI typography. All visible labels must be Vietnamese with correct accents. Use desktop-friendly tables, forms, filters, dialogs and confirmation states. Do not create mobile layouts, ecommerce storefronts, customer login/registration, customer profile pages, customer shopping carts or online checkout. Do not invent database tables or fields beyond the supplied SQL Server schema. The parent MainForm owns the left sidebar and top header; individual JPanel screens must contain only workspace content. JDialog screens must not repeat the parent shell.

## 2. M1 – Xác thực, shell và nhân viên

### LoginForm
Create an employee-only LoginForm JFrame. Show PC STORE branding, fields Tên đăng nhập and Mật khẩu, a primary Đăng nhập button and concise security help. No customer mode selector, no customer registration, and no storefront entry.

### MainForm
Create the employee MainForm JFrame with fixed navy sidebar and white header. Sidebar routes: Tổng quan, Nhân viên, Sản phẩm, Danh mục & thương hiệu, Xây dựng PC, Bán hàng, Đơn hàng, Kho hàng, Lịch sử nhập/xuất, Nhà cung cấp & nhập hàng, Khuyến mãi & voucher, Bảo hành & đổi trả, Báo cáo. Header shows page title, current employee, role, account menu and Đăng xuất. Keep a central CardLayout workspace. Do not add a Khách hàng route or a second customer shell.

### DashboardPanel
Create a dashboard workspace with KPI cards for doanh thu, số đơn, giá trị đơn trung bình, sản phẩm sắp hết; include sales trend chart, order summary and low-stock table. Make all figures clearly labeled and consistent with available SQL data.

### EmployeeManagementPanel
Create a staff management workspace with title Quản lý nhân viên, search by name/username/employee code, role and status filters, a JTable with employee code, full name, role, store, phone, email, status and actions. Include primary button Thêm nhân viên.

### EmployeeFormDialog
Create a modal dialog for adding/editing an employee. Fields: Mã nhân viên, Họ tên, Username, Email, Điện thoại, Vai trò (ADMIN/SALES/WAREHOUSE/AFTERSALES), Cửa hàng, Trạng thái. Keep password entry out of the ordinary edit form unless an explicit account-reset flow is added.

### AccountInfoDialog
Create a compact modal read-only employee account dialog with full name, username, role, employee code, store, email and phone.

### ChangePasswordDialog
Create a modal dialog with Mật khẩu hiện tại, Mật khẩu mới, Xác nhận mật khẩu mới, visibility toggle and clear validation feedback.

### StoreInfoDialog
Create a modal dialog for store name, code, address, phone and store policy notes. Use only fields present in the schema or clearly mark non-persisted policy notes.

## 3. M2 – Sản phẩm, danh mục và Build PC

### ProductManagementPanel
Create a product management workspace with search by SKU/name, category/brand/status/price filters, product table, thumbnail, sale price, cost price, stock status and Thêm sản phẩm action. Include edit/detail actions.

### CatalogManagementPanel
Create a tabbed workspace for Danh mục and Thương hiệu with searchable tables and add/edit/deactivate actions. Do not invent product-category applicability rules beyond foreign keys.

### ProductFormDialog
Create a modal add/edit product form: SKU, product name, category, brand, unit, cost price, sale price, warranty months, image path, description, technical specs and status. Validate sale price is not lower than cost price.

### ProductDetailDialog
Create a read-only product detail dialog grouped into basic info, pricing, warranty and technical specs. Use the product fields from the schema.

### PCBuilderPanel
Create an employee PC configuration workspace. Show component slots CPU, Mainboard, RAM, SSD, VGA, PSU, Case and Monitor; allow product search and selection. Show selected part, quantity, unit price, total, purpose and budget. Include compatibility note but do not claim complete electrical/socket compatibility unless implemented.

### ComponentPickerDialog
Create a modal component picker with category filter, SKU/name search, product table, stock availability and select action. No parent sidebar/header.

### PCBuildSaveDialog
Create a modal Save PC configuration dialog with build name, purpose (GAMING/OFFICE/GRAPHICS/AI), optional budget, read-only total and compatibility note. Show employee creator. Do not create a customer-owned build flow.

## 4. M3 – POS, thanh toán và đơn hàng

### SalesPanel
Create a two-column employee POS workspace. Left column: product search, category filter, product list with SKU, current sale price and stock. Right column: optional buyer/contact reference, selected product cart, quantity controls, remove item, voucher field, subtotal, discount, total and payment method. Main action Thanh toán. Do not add online order, shipping address or customer account login.

### CheckoutDialog
Create a modal checkout confirmation for a POS order: items, quantities, subtotal, validated discount, total, payment method (Tiền mặt/Chuyển khoản mô phỏng), optional buyer name/phone summary, store and employee processing order. Primary action Xác nhận thanh toán.

### InvoiceDialog
Create a printable invoice dialog generated from a saved POS order. Show store, order code/date, cashier, optional buyer name/phone, line items, subtotal, discount, total and payment method. Do not show VAT/e-invoice claims.

### OrderManagementPanel
Create an order management workspace with filters by order code, date range, payment status and order status. Table columns: mã đơn, ngày, nhân viên, người mua (nếu có), tổng tiền, thanh toán, trạng thái and detail action.

### OrderDetailDialog
Create a modal order detail with item rows, totals, payment, order status, employee, store and optional buyer contact. Keep order changes within allowed status transitions.

## 5. M4 – Kho, nhà cung cấp và nhập hàng

### InventoryPanel
Create an inventory workspace with store selector, product search, category filter, quantity, warning threshold, stock status and adjustment action. Make stock values prominent.

### StockHistoryPanel
Create a stock history workspace with filters by store, date, product and movement type. Distinguish stock-in from sales stock-out. Do not imply a stock_transactions table exists if data is derived from receipts and sales.

### StockAdjustmentDialog
Create a confirmation dialog for stock adjustment with product, store, current quantity, adjustment direction, quantity, reason and resulting quantity preview. Require a clear confirmation.

### SupplierImportPanel
Create tabs Nhà cung cấp and Phiếu nhập. Supplier table includes code, name, phone, email and status. Receipt table includes code, date, supplier, store, employee and status.

### SupplierFormDialog
Create a modal add/edit supplier dialog with code, name, phone, email, address and status.

### ImportReceiptDialog
Create a modal receipt editor with supplier, store, employee, receipt date, item rows, quantity, unit cost, subtotal and status. Clearly distinguish draft and confirmed states.

## 6. M5 – Khuyến mãi, hậu mãi và báo cáo

### PromotionManagementPanel
Create tabs Chương trình khuyến mãi and Voucher, with code/name/type/value/minimum order/dates/status and search filters. Voucher is a filtered promotion view, not a separate table.

### PromotionFormDialog
Create a modal promotion editor with optional promotion code, name, discount type PERCENT/FIXED, value, minimum order, maximum discount, start/end date, note and status. Validate percent <= 100 and end date >= start date.

### WarrantyReturnPanel
Create a staff after-sales workspace with tabs Tra cứu bảo hành and Yêu cầu đổi trả. Search by warranty code, serial or optional buyer phone. Show linked order/product and customer contact when available. Include status and action columns.

### WarrantyDetailDialog
Create a modal warranty detail/edit form with warranty code, serial number, linked order item, product, dates, status and note. Use only warranty_cards and sales_order_items fields.

### ReturnRequestDialog
Create a modal for recording an order-level return request. Select an existing order, show linked buyer if present, date, required reason, note and initial status. There is no persisted return_items table.

### ReturnDetailDialog
Create a modal for reviewing a return request: return code, order, buyer if available, date, reason, status and note. Actions must respect PENDING, RECEIVED, APPROVED, REJECTED and COMPLETED.

### ReportsPanel
Create report workspace with date range, store filter and report tabs for revenue, inventory and best-selling products. Show totals and simple charts; include CSV export. Do not show unsupported metrics.

## 7. Kết thúc thiết kế

Keep all Form screens consistent with the shared design system. Do not generate a screen for customers or online shoppers. Export screenshot references into Resources/Stitch/M1–M5 and implement approved layouts in the corresponding NetBeans .java + .form pair.
