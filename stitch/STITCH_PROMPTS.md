# Bộ prompt Google Stitch mở rộng – PC STORE MANAGEMENT

> Phiên bản mở rộng dựa trên `STITCH_PROMPTS.md` hiện có (Prompt 1–13), giữ nguyên nhận diện giao diện đã chốt cho project: desktop 1440×900, sidebar trái cố định, header trên cố định, chỉ vùng nội dung trung tâm thay đổi. Bộ prompt này bổ sung trang module và các cửa sổ nghiệp vụ riêng để M1–M5 thiết kế thống nhất.

## Quy tắc sử dụng bắt buộc

1. Mở **cùng project Stitch** đã tạo MainForm/Dashboard. Không tạo một project mới cho từng thành viên.
2. Prompt 1 là nguồn chuẩn của app shell. Prompt 2 là phần mở đầu dùng để tạo trang mới trong workspace.
3. Với **JPanel page**: giữ sidebar và header nguyên trạng; chỉ thiết kế nội dung trung tâm.
4. Với **JDialog**: thiết kế cửa sổ modal riêng, không vẽ lại sidebar/header. Giữ màu sắc, font, nút, bảng và khoảng cách theo app shell.
5. Dùng dữ liệu mẫu hư cấu, không dùng thông tin cá nhân thật. Nhãn giao diện phải bằng tiếng Việt.
6. Thiết kế cần làm lại được bằng Swing/NetBeans GUI Builder: JPanel, JLabel, JButton, JTextField, JComboBox, JTable, JScrollPane, JTabbedPane, JDialog. Tránh hiệu ứng web, animation, menu nổi phức tạp.
7. Stitch chỉ tạo bản tham chiếu thiết kế/prototype. Thành viên dựng lại bằng NetBeans; không đưa HTML/React vào source Java Swing.
8. Những prompt có ghi chú SQL phải tuân theo schema chính thức 17 bảng. Không tự thêm trường nghiệp vụ hoặc hiển thị dữ liệu mà database không lưu.

---

# A. Prompt gốc hiện có (1–13)

## Prompt 1 – MainForm: khung ứng dụng cố định

Dán prompt này đầu tiên trong một project Stitch mới:

```text
Design a professional desktop administration application called PC STORE MANAGEMENT, inspired by the workflow of a Vietnamese computer hardware retailer. Do not copy HACOM's logo, brand identity, or exact page layout.

IMPORTANT APP SHELL: Create ONE persistent desktop application shell. The left sidebar stays fixed and visible on every screen. The top header stays fixed and shows the current employee name, role, avatar, notification icon and logout action. Only the central workspace changes when the user selects a menu item. Never duplicate the sidebar or header inside an individual page.

Desktop canvas: 1440 x 900. Desktop-first application, not a mobile website.

LEFT SIDEBAR: fixed width around 230 px, dark navy. Brand title PC STORE. Navigation in Vietnamese: Tổng quan, Sản phẩm, Xây dựng PC, Bán hàng, Đơn hàng, Khách hàng, Kho hàng, Nhà cung cấp, Nhập hàng, Khuyến mãi, Bảo hành, Đổi trả, Báo cáo, Nhân viên, Đăng xuất. Use simple line icons and clear active-menu state.

TOP HEADER: white, fixed height around 64 px. Left side shows breadcrumb/page title. Right side shows notification icon, avatar, employee name Nguyễn Văn A, role Quản trị viên and a profile/dropdown area.

CENTRAL WORKSPACE: light neutral background, takes the remaining width and height. Create the first screen as a dashboard with four KPI cards (Doanh thu hôm nay, Đơn hàng hôm nay, Sản phẩm đang bán, Sắp hết hàng), revenue chart, recent orders table and low-stock table.

STYLE: professional desktop ERP/POS software, dark navy sidebar, blue accent, white cards, subtle borders, readable Vietnamese typography, consistent spacing. Keep components practical to recreate with Java Swing: JPanel, JLabel, JButton, JTextField, JComboBox, JTable, JScroll pane and JTabbedPane.

This is a visual design reference for a Java Swing application. The project now has separate employee and customer JFrame shells. Do not generate mobile layouts.
```

## Prompt 2 – tạo các trang module mà không thay app shell

Dùng prompt này sau khi đã có màn hình MainForm/Dashboard. Thay `[PAGE NAME]` và bổ sung nội dung chức năng:

```text
Continue the existing PC STORE MANAGEMENT design. Keep the left sidebar and top header exactly unchanged in position, dimensions, style and content. Do not recreate, redesign or duplicate the app shell. Only replace the central workspace with the [PAGE NAME] page.

The page must fit inside the existing workspace area. Use the same color tokens, typography, button styles, table styles, spacing and page title conventions as the dashboard. Desktop 1440x900. Use natural Vietnamese labels and believable fictional sample data. Design the page so it can be recreated in Java Swing GUI Builder using standard Swing components. Do not make a responsive mobile web page.
```

## Prompt 3 – Quản lý sản phẩm (M2)

```text
[Use Prompt 2, PAGE NAME = Quản lý sản phẩm]
Add search by SKU/name, category and brand filters, stock status filter, price range, button + Thêm sản phẩm, button Xuất CSV. JTable columns: Ảnh, Mã SP, Tên sản phẩm, Danh mục, Thương hiệu, Giá bán, Tồn kho, Bảo hành, Trạng thái, Thao tác. Include pagination and create/edit product dialog.
```

## Prompt 4 – Xây dựng PC (M2)

```text
[Use Prompt 2, PAGE NAME = Xây dựng cấu hình PC]
Show component slots CPU, Mainboard, RAM, SSD, VGA, Nguồn, Vỏ case, Màn hình. Each slot has product, key specification, price and Chọn linh kiện action. Summary area shows budget, selected items, total cost and compatibility status. Buttons Kiểm tra tương thích, Lưu cấu hình, Thêm vào đơn hàng, Làm mới.
```

## Prompt 5 – Khách hàng (M3)

```text
[Use Prompt 2, PAGE NAME = Quản lý khách hàng]
Add search by customer code/name/phone, customer type filter, + Thêm khách hàng. JTable columns Mã KH, Họ tên/Doanh nghiệp, Điện thoại, Email, Địa chỉ, Loại khách, Ngày tạo, Thao tác. Include a create/edit dialog and order history detail.
```

## Prompt 6 – Bán hàng POS (M3)

```text
[Use Prompt 2, PAGE NAME = Bán hàng]
Two-column POS layout. Left: product search, category filter, product list with stock, price and Thêm. Right: selected customer, cart JTable, quantity controls, remove item, voucher field, subtotal, discount, total and payment method Tiền mặt/Chuyển khoản (mô phỏng). Main action Thanh toán và tạo hóa đơn.
```

## Prompt 7 – Kho hàng (M4)

```text
[Use Prompt 2, PAGE NAME = Quản lý kho]
KPI cards Tổng mặt hàng, Tổng số lượng tồn, Sắp hết hàng, Hết hàng. Search and filters by category/store/status. Table columns Mã SP, Tên sản phẩm, Danh mục, Tồn hiện tại, Ngưỡng cảnh báo, Cập nhật gần nhất, Trạng thái. Actions Nhập kho, Điều chỉnh tồn, Lịch sử.
```

## Prompt 8 – Nhà cung cấp và nhập hàng (M4)

```text
[Use Prompt 2, PAGE NAME = Nhà cung cấp và nhập hàng]
Add tabs Nhà cung cấp and Phiếu nhập hàng. Supplier table: Mã NCC, Tên nhà cung cấp, Điện thoại, Email, Địa chỉ, Trạng thái. Import table: Mã phiếu, Nhà cung cấp, Ngày nhập, Nhân viên, Tổng tiền, Trạng thái. Include tạo/sửa nhà cung cấp and lập phiếu nhập dialogs.
```

## Prompt 9 – Khuyến mãi (M5)

```text
[Use Prompt 2, PAGE NAME = Quản lý khuyến mãi]
Summary cards Tổng chương trình, Đang diễn ra, Sắp diễn ra, Đã kết thúc. Tabs Chương trình and Mã voucher. Toolbar with search, status filter, discount type filter and button + Tạo khuyến mãi. Table columns Mã KM, Tên chương trình, Loại giảm, Giá trị giảm, Đơn tối thiểu, Giảm tối đa, Bắt đầu, Kết thúc, Trạng thái, Thao tác. Include create/edit dialog. Voucher tab is a filtered view of promotions whose promotion_code is not empty; do not create a duplicate voucher database table.
```

## Prompt 10 – Bảo hành và đổi trả (M5)

```text
[Use Prompt 2, PAGE NAME = Bảo hành và đổi trả]
Create tabs Tra cứu bảo hành, Phiếu bảo hành, Yêu cầu đổi trả. Search by warranty code, serial or customer phone. Warranty table includes product, customer, start/end date and status. Return table includes return code, order code, customer, request date, reason and status. Actions Tiếp nhận, Duyệt, Từ chối, Hoàn tất.
```

## Prompt 11 – Báo cáo (M5)

```text
[Use Prompt 2, PAGE NAME = Báo cáo và thống kê]
Filters date range, store, report type. KPI cards Doanh thu, Đơn hoàn thành, Giá trị trung bình, Sản phẩm bán chạy. Show revenue chart, best-selling product table and stock summary. Buttons Xem báo cáo, Xuất CSV, In báo cáo.
```

## Prompt 12 – Login (M1)

```text
Create a separate sign-in screen for PC STORE MANAGEMENT. Keep the same navy/blue design identity. Center a clean login card with logo, title Đăng nhập hệ thống, fields Tên đăng nhập and Mật khẩu, checkbox Hiện mật khẩu, button Đăng nhập, small helper text and validation/error state. Desktop 1440x900. This screen appears before the MainForm shell and must not contain the main sidebar.
```

## Prompt 13 – chỉnh sửa từng phần

```text
Keep the existing PC STORE MANAGEMENT design system and the app shell exactly unchanged. Do not redesign the whole screen. Apply only these changes: [describe exact changes]. Keep Vietnamese labels and the 1440x900 desktop layout. The output will be recreated with Java Swing GUI Builder.
```

---

# B. Prompt mở rộng theo thành viên (14–35)

## M1 – Hệ thống, nhân viên và tài khoản

### Prompt 14 – Quản lý nhân viên (JPanel page)

Dùng Prompt 2, PAGE NAME = `Quản lý nhân viên`.

```text
Create an employee administration page inside the existing central workspace. Include a compact summary row for Tổng nhân viên, Đang hoạt động, Đang khóa. Toolbar: search by employee code/name/username/phone, filter by role, filter by store, filter by status, button + Thêm nhân viên. JTable columns: Mã NV, Họ tên, Tên đăng nhập, Vai trò, Cửa hàng, Số điện thoại, Email, Trạng thái, Thao tác. Row actions: Xem, Sửa, Khóa/Mở khóa. Use role labels Quản trị viên, Bán hàng, Kho, Hậu mãi. Do not show password_hash or any password value in the table. SQL source: employees and stores. Keep the existing sidebar and header unchanged.
```

### Prompt 15 – Thêm/Sửa nhân viên (JDialog)

```text
Create a focused modal JDialog design named EmployeeFormDialog for PC STORE MANAGEMENT. Do not draw the app sidebar or top header. Use the existing navy/blue design system. Title: Thêm nhân viên or Cập nhật nhân viên. Form fields: Mã nhân viên, Họ và tên, Tên đăng nhập, Email, Số điện thoại, Vai trò (ADMIN/SALES/WAREHOUSE/AFTERSALES shown with Vietnamese labels), Cửa hàng (dropdown), Trạng thái (Đang hoạt động/Đang khóa). For a new account only, show fields Mật khẩu ban đầu and Xác nhận mật khẩu; never display or edit the stored password hash. Footer buttons Hủy and Lưu nhân viên. Show inline required-field validation. Map only to employees and stores columns. Desktop modal, suitable for Java Swing JDialog.
```

### Prompt 16 – Thông tin tài khoản và đổi mật khẩu (hai trạng thái JDialog)

```text
Create a modal account dialog set for PC STORE MANAGEMENT, without sidebar or main header. Keep the same navy/blue UI. Design two compact states in one consistent dialog family:
1) Thông tin tài khoản: avatar placeholder, employee code, full name, username, role, store, phone, email, status, button Đổi mật khẩu.
2) Đổi mật khẩu: Mật khẩu hiện tại, Mật khẩu mới, Xác nhận mật khẩu mới, show/hide password controls, validation messages, buttons Hủy and Cập nhật mật khẩu.
Do not show password_hash. The database stores a password hash in employees.password_hash; the UI must only accept plain password input temporarily and never display the hash. Desktop Java Swing JDialog reference.
```

## M2 – Sản phẩm và cấu hình PC

### Prompt 17 – Danh mục và thương hiệu (JPanel page with tabs)

Dùng Prompt 2, PAGE NAME = `Danh mục và thương hiệu`.

```text
Create one central-workspace page with two JTabbedPane tabs: Danh mục sản phẩm and Thương hiệu. Each tab has search, button + Thêm, JTable and row actions Sửa and Ngừng hoạt động/Kích hoạt. Category table columns: Mã danh mục, Tên danh mục, Trạng thái. Brand table columns: Mã thương hiệu, Tên thương hiệu, Trạng thái. Use a flat category list; do not show parent category or nested category because the official SQL schema has no parent-category column. Use only categories and brands tables. Keep sidebar and header unchanged.
```

### Prompt 18 – Thêm/Sửa sản phẩm (JDialog)

```text
Create a modal ProductFormDialog for adding or editing a computer hardware product. Do not include the app shell. Use a two-column form with fields: SKU, Tên sản phẩm, Danh mục (dropdown), Thương hiệu (dropdown), Đơn vị tính, Giá vốn, Giá bán, Thời hạn bảo hành (tháng), Đường dẫn ảnh, Mô tả, Thông số kỹ thuật, Trạng thái (Đang kinh doanh/Ngừng kinh doanh). Include a small image preview placeholder using the image path, not an image-upload backend claim. Validation: SKU required, product name required, sale price must be greater than or equal to cost price, warranty months cannot be negative. Buttons Hủy and Lưu sản phẩm. Map only to products, categories and brands fields in the official SQL Server schema.
```

### Prompt 19 – Chi tiết sản phẩm (JDialog)

```text
Create a read-only ProductDetailDialog for a selected computer product. No sidebar or main header. Show a large product image placeholder, SKU, product name, category, brand, sale price, cost price only if the viewer is authorized, warranty months, status, description and technical_specs. Add buttons Đóng and Sửa thông tin. Include a small stock availability summary by store only if supplied by the parent page; the product detail itself reads products and may join inventory/stores. Do not invent technical compatibility fields that are not stored. Use Vietnamese labels and a clear specification layout suitable for Java Swing JDialog.
```

### Prompt 20 – Chọn linh kiện (JDialog dùng trong Build PC)

```text
Create a modal ComponentPickerDialog for PC STORE MANAGEMENT. It opens after the user clicks Chọn linh kiện for a component slot. No sidebar/header. Top area shows the selected component type as one of CPU, MAINBOARD, RAM, SSD, VGA, PSU, CASE, MONITOR or OTHER. Add search by SKU/product name, filters by brand and price range, and a JTable with product name, brand, key technical_specs excerpt, sale price, stock status and button Chọn. Use only active/selling products and show stock as informative data if passed by the parent. Footer buttons Hủy and Xác nhận lựa chọn. Do not promise automatic hardware compatibility beyond simple rules implemented by the project. Java Swing JDialog reference.
```

### Prompt 21 – Lưu cấu hình PC (JDialog)

```text
Create a modal SavePCBuildDialog for saving a selected PC configuration. No sidebar/header. Fields: Tên cấu hình, Khách hàng (optional dropdown), Mục đích sử dụng (GAMING, OFFICE, GRAPHICS, AI displayed as Vietnamese labels), Ngân sách (optional), Tổng giá trị (read-only), Ghi chú tương thích (read-only or editable note). Show a compact summary of selected components and total price. Buttons Hủy and Lưu cấu hình. Map to pc_builds and pc_build_items. Do not add fields such as motherboard socket, RAM generation or wattage as database columns; if shown, they must be display-only excerpts from products.technical_specs.
```

## M3 – Khách hàng, đơn hàng, thanh toán và hóa đơn

### Prompt 22 – Thêm/Sửa khách hàng (JDialog)

```text
Create a modal CustomerFormDialog for a retail computer store. No sidebar/header. Fields: Loại khách hàng (Cá nhân/Doanh nghiệp), Tên khách hàng hoặc tên doanh nghiệp, Số điện thoại, Email, Địa chỉ, Mã số thuế (visible for business customers). Customer code is generated by the application and shown as read-only when editing. Buttons Hủy and Lưu khách hàng. Include clear validation for customer name and optional contact details. Map to customers columns customer_type, display_name, phone, email, address and tax_code. Use Java Swing JDialog layout.
```

### Prompt 23 – Lịch sử mua hàng của khách (JDialog)

```text
Create a CustomerHistoryDialog that opens from a selected customer row. No sidebar/header. Header shows customer code, display name and phone. Main area is a table of orders with columns Mã đơn, Ngày tạo, Tạm tính, Giảm giá, Tổng tiền, Phương thức thanh toán, Trạng thái thanh toán, Trạng thái đơn. Add actions Xem đơn hàng and Đóng. Data comes from customers joined to sales_orders; order line details can be opened from the selected order. Do not show fake loyalty points because the official database has no loyalty-points field. Desktop modal suitable for JTable.
```

### Prompt 24 – Checkout / xác nhận thanh toán (JDialog)

```text
Create a professional modal CheckoutDialog for PC STORE MANAGEMENT. It opens when the cashier clicks Thanh toán from SalesPanel. Do not include or redesign the parent sidebar/header. Desktop 1100x720. Sections:
- Customer information: customer code, display name and phone; allow a walk-in/no-selected-customer state because sales_orders.customer_id can be NULL.
- Order items JTable: SKU, product name, quantity, unit price, line total.
- Promotion area: promo code input, button Kiểm tra mã; show promotion name and discount result only after validation.
- Payment summary: Tạm tính, Giảm giá, Tổng thanh toán.
- Payment method: Tiền mặt or Chuyển khoản (mô phỏng).
- For cash only, show Tiền khách đưa and Tiền thừa as temporary UI calculations; do not present these as stored database fields.
- Footer buttons Quay lại and Xác nhận thanh toán.
Use SQL-backed information from customers, products, inventory and promotions. The order is ultimately saved to sales_orders and sales_order_items; payment_method/payment_status are stored on sales_orders. Do not include an actual bank gateway or claim a real transfer has been verified. Use Vietnamese labels and a clean modal layout recreatable with Swing JDialog/JTable/JTextField/JRadioButton.
```

### Prompt 25 – Hóa đơn bán hàng (JDialog / print preview)

```text
Create an InvoiceDialog print preview for a completed PC STORE MANAGEMENT sale. Do not include sidebar or main application header. White A4-style invoice sheet centered in a 1000x760 desktop dialog. Include store name/address/phone, title HÓA ĐƠN BÁN HÀNG, order code, order date/time, cashier name, customer name and phone, item table with SKU, product name, quantity, unit price and line total, subtotal, discount amount, promotion code/name when applied, final total, payment method and payment status. Add a thank-you message. Buttons: In hóa đơn, Xuất PDF only if implemented by the team, and Đóng. Data is derived from stores, employees, customers, sales_orders, sales_order_items and promotions. Do not invent VAT/tax values, invoice serial numbers, e-invoice provider data or a separate invoice table. The official schema does not contain those fields. Java Swing print-preview reference.
```

### Prompt 26 – Quản lý đơn hàng và chi tiết đơn (JPanel + JDialog)

Dùng Prompt 2, PAGE NAME = `Quản lý đơn hàng`.

```text
Create an order management page with search by order code/customer phone, date range filter, order status filter and payment status filter. Summary cards: Tổng đơn, Chờ xử lý, Đang giao, Hoàn thành. JTable columns: Mã đơn, Ngày tạo, Khách hàng, Nhân viên, Tổng tiền, Thanh toán, Trạng thái đơn, Thao tác. Row actions Xem chi tiết and Cập nhật trạng thái. Use statuses PENDING, DELIVERING, COMPLETED, CANCELLED and payment statuses UNPAID, PAID, REFUNDED with Vietnamese labels. Data maps to sales_orders, customers, employees and stores. Keep the app shell unchanged.
```

Dialog bổ sung cho chi tiết đơn:

```text
Create an OrderDetailDialog opened from a selected order. No sidebar/header. Show order code, date, customer, cashier, store, order status, payment method/status, promotion if applied, subtotal, discount, total and a JTable of order items (SKU, product name, quantity, unit price, line total). Include buttons In hóa đơn, Đóng and a separate action Cập nhật trạng thái only if permitted. Use sales_orders, sales_order_items, customers, employees, stores, products and promotions. Do not show shipping carrier/tracking fields because the official schema does not store them.
```

## M4 – Nhà cung cấp, nhập hàng và kho

### Prompt 27 – Thêm/Sửa nhà cung cấp (JDialog)

```text
Create a modal SupplierFormDialog without sidebar/header. Fields: Mã nhà cung cấp, Tên nhà cung cấp, Số điện thoại, Email, Địa chỉ, Trạng thái (Đang hoạt động/Ngừng hoạt động). Include validation for required supplier code and supplier name. Buttons Hủy and Lưu nhà cung cấp. Map to suppliers.supplier_code, supplier_name, phone, email, address and status. Use the existing PC STORE navy/blue design and Java Swing JDialog components.
```

### Prompt 28 – Lập phiếu nhập hàng (JDialog lớn)

```text
Create a modal ImportReceiptDialog for entering a supplier delivery. No sidebar/header. Header fields: Mã phiếu nhập, Nhà cung cấp, Cửa hàng nhận, Nhân viên lập, Ngày nhập, Trạng thái. Main JTable: SKU, Tên sản phẩm, Số lượng nhập, Đơn giá nhập, Thành tiền. Provide actions Thêm sản phẩm, Sửa dòng, Xóa dòng. Footer shows Tổng tiền dự kiến, Ghi chú, buttons Lưu phiếu nháp, Xác nhận nhập and Hủy. Status values are DRAFT, CONFIRMED and CANCELLED. Map to purchase_receipts and purchase_receipt_items; store, employee and supplier are foreign-key selections. Confirming receipt updates inventory in a SQL transaction. Do not add tax, freight or payment fields not present in the schema. Java Swing JDialog reference.
```

### Prompt 29 – Điều chỉnh tồn kho (JDialog)

```text
Create a modal StockAdjustmentDialog without sidebar/header. Show selected store and product, SKU, product name, current quantity, warning threshold, input New quantity and optional threshold adjustment. Display a strong warning: database version currently stores the resulting quantity and warning threshold but does not have a stock-adjustment audit table. Do not claim that adjustment reason/history will be persistently recorded. Buttons Hủy and Lưu điều chỉnh. Map only to inventory and its store/product relationships. Use a clear confirmation step before saving.
```

### Prompt 30 – Lịch sử nhập/xuất (JPanel tab)

Dùng Prompt 2, PAGE NAME = `Lịch sử nhập và xuất kho`.

```text
Create an inventory history page with tabs Nhập hàng and Xuất bán. Filters: store, product/SKU, date range. Inbound table columns: Mã phiếu nhập, Ngày nhập, Nhà cung cấp, Nhân viên, Sản phẩm/dòng hàng, Số lượng, Đơn giá nhập, Trạng thái. Outbound table columns: Mã đơn, Ngày bán, Khách hàng, SKU, Sản phẩm, Số lượng bán, Trạng thái đơn. Data is summarized from purchase_receipts/purchase_receipt_items and sales_orders/sales_order_items. Clearly label this as history derived from import receipts and sales orders; the official database does not contain stock_transactions and cannot show a complete audit trail for manual stock adjustments. Keep app shell unchanged.
```

## M5 – Khuyến mãi, bảo hành, đổi trả và báo cáo

### Prompt 31 – Thêm/Sửa chương trình khuyến mãi hoặc voucher (JDialog)

```text
Create a modal PromotionFormDialog without sidebar/header. Fields: Mã voucher (optional; blank for a general campaign), Tên chương trình, Loại giảm (PERCENT or FIXED with Vietnamese labels), Giá trị giảm, Giá trị đơn hàng tối thiểu, Mức giảm tối đa (optional), Thời điểm bắt đầu, Thời điểm kết thúc, Ghi chú, Trạng thái (ACTIVE/INACTIVE). For PERCENT, show that discount value is a percentage and cannot exceed 100. Validate end time is not before start time. Buttons Hủy and Lưu khuyến mãi. Map exactly to promotions columns. Do not add usage limits, per-customer usage counts or product/category applicability because the official schema has no such fields/tables. Voucher management is a filtered view of rows with a non-empty promotion_code; do not create a separate voucher entity/table.
```

### Prompt 32 – Chi tiết/thẻ bảo hành (JDialog)

```text
Create a WarrantyDetailDialog for an existing warranty card. No sidebar/header. Show warranty code, serial number, linked order item, product name, order code/customer if provided by the parent query, start date, end date, status and note. Add status actions ACTIVE, REPAIRING, EXPIRED and CLOSED displayed in Vietnamese, plus button Cập nhật and Đóng. Create a compact registration state for new warranty card with order item selection, serial number, start date, end date and note. Map to warranty_cards and sales_order_items. Do not invent repair technician, repair parts, repair costs or service ticket fields not present in the official database.
```

### Prompt 33 – Tạo yêu cầu đổi trả (JDialog)

```text
Create a modal ReturnRequestDialog without sidebar/header. Fields: Mã yêu cầu (generated/read-only), Mã đơn hàng (search/select existing order), Khách hàng linked to the order, Ngày yêu cầu, Lý do đổi trả (required multiline text), Ghi chú and initial status PENDING. Show an order summary for reference, but do not provide a persisted per-item return quantity editor because the official SQL schema has no return_items table or order_item_id on return_requests. Add a visible note: “Phiên bản hiện tại ghi nhận yêu cầu ở cấp đơn hàng, chưa quản lý chi tiết từng sản phẩm trả.” Buttons Hủy and Gửi yêu cầu. Map to return_requests, sales_orders and customers.
```

### Prompt 34 – Chi tiết và xử lý yêu cầu đổi trả (JDialog)

```text
Create a ReturnDetailDialog for an existing return request. No sidebar/header. Display return code, linked order code, customer, request date, reason, current status and note. Provide permitted status actions: PENDING, RECEIVED, APPROVED, REJECTED, COMPLETED shown in Vietnamese. Add an internal processing note field only if the team maps it to return_requests.note. Show a clear limitation label: “Không có chi tiết dòng sản phẩm trả trong schema hiện tại.” Do not claim automatic item-level restocking. Buttons Lưu trạng thái and Đóng. Map only to return_requests, sales_orders and customers.
```

### Prompt 35 – Bộ quy chuẩn chung cho mọi JDialog

Dùng prompt này sau khi tạo dialog đầu tiên nếu Stitch bắt đầu thay đổi phong cách giữa các cửa sổ:

```text
Use the existing PC STORE MANAGEMENT visual design system exactly. This is a modal dialog belonging to the same desktop Java Swing application. Do not draw or duplicate the left sidebar or top header. Keep a consistent dialog title bar, white/light neutral surface, navy title text, blue primary button, neutral secondary button, consistent field labels, input heights, validation messages, table row heights and spacing. Use a compact desktop dialog with clear visual grouping and a visible footer. All visible labels must be Vietnamese. Use only standard Java Swing-friendly UI patterns. Do not introduce web-only controls, animation, floating panels or responsive mobile layouts. Do not add database fields that are not specified in the prompt for this dialog.
```

---

# C. Bản đồ prompt theo thành viên

| Thành viên | Prompt cần dùng | Kết quả chính |
|---|---|---|
| M1 | 1, 12, 14, 15, 16 | MainForm, Login, nhân viên, tài khoản, đổi mật khẩu |
| M2 | 2, 3, 4, 17, 18, 19, 20, 21 | Sản phẩm, danh mục, thương hiệu, Build PC, chọn linh kiện, lưu cấu hình |
| M3 | 2, 5, 6, 22, 23, 24, 25, 26 | Khách hàng, bán hàng, lịch sử mua, checkout, hóa đơn, đơn hàng |
| M4 | 2, 7, 8, 27, 28, 29, 30 | Kho, nhà cung cấp, nhập hàng, điều chỉnh tồn, lịch sử nhập/xuất |
| M5 | 2, 9, 10, 11, 31, 32, 33, 34 | Khuyến mãi, voucher, bảo hành, đổi trả, báo cáo |
| Tất cả | 13, 35 | Chỉnh sửa trang/dialog và giữ design system đồng nhất |

# D. Cách tạo trang tiếp theo trong Stitch

1. Mở đúng project Stitch đã có MainForm/Dashboard.
2. Chọn màn hình Dashboard hoặc màn hình cùng loại làm thiết kế tham chiếu.
3. Dán Prompt 2 trước, sau đó dán prompt module tương ứng (ví dụ Prompt 26 cho Quản lý đơn hàng).
4. Khi tạo JDialog, dán prompt dialog tương ứng, không dán Prompt 2 vì dialog không có sidebar/header.
5. Nếu Stitch thay đổi sidebar/header, dùng Prompt 13 và nói rõ chỉ sửa workspace.
6. Sau khi duyệt thiết kế, lưu ảnh vào `Resources/Stitch/<member>/<form-name>.png` và cập nhật tên Form trong README của module.
7. Thành viên dựng lại bằng NetBeans: New → JPanel Form cho trang trong workspace; New → JDialog Form cho cửa sổ nghiệp vụ.
8. Commit cả `.java` và `.form` cùng ảnh tham chiếu nếu nhóm muốn lưu ảnh trong Git.

## Những giới hạn SQL cần nhớ khi thiết kế

- Không hiển thị `password_hash` cho người dùng.
- Hóa đơn được dựng từ đơn hàng và chi tiết đơn; schema không có bảng invoices riêng, không có trường VAT/e-invoice.
- Thanh toán chỉ lưu `payment_method` và `payment_status` trên `sales_orders`; không có bảng nhiều lần thanh toán hoặc kết nối ngân hàng.
- Tồn kho có `quantity`, `warning_threshold`, `updated_at`; không có bảng nhật ký `stock_transactions`.
- Đổi trả ở mức `return_requests`; không có `return_items` hoặc liên kết trực tiếp đến từng dòng sản phẩm trả.
- Khuyến mãi lưu trong `promotions`; không có giới hạn lượt sử dụng hay bảng gắn promotion vào từng SKU/category.
- Build PC lưu các loại CPU, MAINBOARD, RAM, SSD, VGA, PSU, CASE, MONITOR, OTHER; thông số tương thích là text trong `products.technical_specs`, không phải cột chuẩn hóa riêng.


---

# B. Sắp xếp lại Stitch theo bảng phân công JAVA chính thức

Phần này **được ưu tiên hơn mọi cách phân công cũ** nếu có nội dung khác nhau. Nguồn chuẩn là `Bảng phân công JAVA.docx`.

## Cơ cấu 5 thành viên – 36 Form

| Thành viên | Form | Chức năng |
|---|---:|---|
| L – M1 Hệ thống | 8 | F01–F08, F45 |
| Hoàn – M2 Sản phẩm & Build PC | 7 | F09–F18 |
| Trang – M3 Khách hàng & Bán hàng | 8 | F19–F27 |
| Hải – M4 Kho & Nhà cung cấp | 6 | F29–F36, F43 |
| Phước – M5 Khuyến mãi & Hậu mãi | 7 | F28, F37–F42, F44, F46–F47 |
| **Tổng** | **36** | **47 chức năng** |

MainForm là một JFrame source-managed thuộc M1; không tạo Form Builder cho MainForm. Các Form còn lại gồm 1 LoginForm, 14 JPanel và 20 JDialog, có cặp `.java` + `.form`.

## Master Prompt – Tổ chức lại canvas theo 5 thành viên

Dán prompt dưới đây vào **project Stitch hiện tại**. Yêu cầu Stitch ưu tiên nhóm/sắp xếp các màn hình đã có, không tạo bản sao màn hình.

```text
You are organizing the existing PC STORE MANAGEMENT Stitch project for a five-member Java Swing team.

Use the official assignment below as the single source of truth. Organize the existing canvas into exactly five clearly separated member areas. Do not invent owners, forms, screens or features. Do not change the approved MainForm design system.

Create these five labeled canvas areas:

01_M1_SYSTEM — Owner: L
Forms (8):
- MainForm (JFrame, source-managed reference only; not a NetBeans GUI Builder form)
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

CANVAS ORGANIZATION:
- Group the existing designs into these five owner areas.
- Prefix screen titles with member and Java class, for example M3_CheckoutDialog.
- Show the Java class name, Swing type and F-code beside each screen.
- If a screen already exists, group it instead of creating a duplicate.
- Create a missing reference design only for StoreInfoDialog.
- Create a small overview board linking the five member areas.
- Do not generate all detailed screens again.

SHARED DESIGN SYSTEM:
- Preserve the approved MainForm visual identity: dark navy sidebar, white header, blue accent, light workspace, same typography and spacing.
- Every JPanel design represents only the central workspace. Do not redraw the sidebar/header inside a JPanel.
- Every JDialog is a modal child window and must not contain the parent sidebar/header.
- Use Vietnamese interface labels and desktop 1440x900 references.
- Use Swing-friendly controls: JPanel, JLabel, JButton, JTextField, JComboBox, JTable, JScrollPane, JTabbedPane and JDialog.
- Do not create mobile layouts or web React pages.

DATABASE BOUNDARY:
- Follow the existing official SQL Server schema. Do not invent unsupported stored fields or tables.
- Do not show a separate payment table, invoice table, voucher table, stock movement ledger, return item table or support ticket table as if they exist.
- Do not invent VAT/e-invoice data or real bank gateway confirmation.
- Preserve the functional owner assignments above even where modules interact.

The final canvas must show exactly five owner areas and these form counts: 8, 7, 8, 6, 7 (36 total including source-managed MainForm).
```

## Prompt bổ sung – StoreInfoDialog (M1/F45)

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

## Quy tắc thực hiện cho thành viên

1. Chỉ thiết kế màn hình thuộc khu vực được giao.
2. Không tạo lại MainForm, Sidebar, Header hoặc icon toàn cục nếu không phải M1.
3. JPanel chỉ thiết kế phần nội dung trung tâm.
4. JDialog không chứa Sidebar/Header.
5. Tạo một màn hình mỗi lần; duyệt màn hình đó trước khi tiếp tục.
6. Lưu ảnh tại `Resources/Stitch/M1` đến `Resources/Stitch/M5`, dùng đúng tên class Java.
7. Sau khi duyệt thiết kế, dựng lại bằng NetBeans GUI Builder; commit cả `.java` và `.form`.



# C. CUSTOMER STOREFRONT PROMPTS – 36–47

Use the separate CustomerMainForm look and feel: ecommerce desktop header with PC STORE brand, prominent search, account/cart actions, horizontal categories. These are JPanel/JDialog contents only. Do not draw the parent header again.

## Prompt 36 – Trang chủ cửa hàng (M1 / StoreHomePanel)

```text
Create a polished CUSTOMER STOREFRONT HOME PAGE for PC STORE. This screen is StoreHomePanel, the first page rendered inside the existing CustomerMainForm workspace. Design the workspace content only: DO NOT draw the CustomerMainForm top header, logo bar, search bar or horizontal navigation again. DO NOT show a blank CardLayout placeholder, component-name chips, developer annotations or the text "Vùng nội dung trung tâm".

Desktop Java Swing target, 1440x760 workspace, scrollable vertically. Use a clean premium computer-retail style: white/light gray background, deep navy and vivid blue accents, rounded white cards, subtle borders, consistent spacing, readable Vietnamese typography.

Layout from top to bottom:
1. Wide hero banner with navy-to-blue gradient. Left: small PC STORE eyebrow, large headline "Nâng cấp góc máy. Bứt phá trải nghiệm.", short supporting copy about choosing components and building a PC, primary button "Khám phá sản phẩm", secondary button "Tự xây dựng PC". Right: two compact visual cards for "Chọn linh kiện" and "Cân đối cấu hình"; use a tasteful PC hardware illustration or product collage, not an empty box.
2. Four compact benefit cards: "Lựa chọn đa dạng", "Hỗ trợ chọn cấu hình", "Theo dõi đơn hàng", "Thông tin bảo hành". Use simple line icons and one-line explanations.
3. "Mua sắm theo danh mục" section with six equal clickable tiles: Laptop, PC Gaming, Bộ xử lý, Card đồ họa, Bộ nhớ, Gaming Gear. Use recognizable hardware imagery/icons.
4. "Gợi ý sản phẩm" section with four product cards in one row. Each card has a real-looking product image area, category, product name, brand, sale-price area and a button "Xem trong cửa hàng". Treat product content as database-driven; use neutral placeholders only, do not invent ratings, review counts, fake discount percentages or stock values. Add "Xem tất cả sản phẩm" at the section header.
5. Full-width pale-blue PC Builder callout: "Tự tay xây dựng bộ PC của riêng bạn", short copy, button "Bắt đầu Build PC".
6. Full-width navy promotion callout: "Khuyến mãi & ưu đãi", concise copy and button "Xem khuyến mãi". Do not show a fabricated coupon code or discount.
7. Minimal footer label "PC STORE • Linh kiện và máy tính".

Buttons must look clickable and align with these routes: product/category actions -> catalog; Build PC -> PC Builder; promotion -> customer promotions. All labels Vietnamese with correct accents. Show a complete, content-rich homepage immediately; the hero and sections must occupy the workspace rather than leaving a large empty central canvas.

Implementation guidance: compose with JPanel, JScrollPane, BorderLayout, BoxLayout/GridLayout and reusable product/category cards. Do not add a new JFrame or duplicate parent navigation. Do not invent data absent from the database (reviews, wishlist, discounts, stock counts).
```

## Prompt 37 – Catalog khách (M2 / StoreCatalogPanel)

```text
Create StoreCatalogPanel. Workspace only. Include breadcrumb, page title, result count, sort dropdown, left filters for category/brand/price/availability, search results and a product-card grid. Cards show image, SKU, name, sale price, warranty and availability by store. Actions Chi tiết and Thêm vào giỏ. Use actual product and inventory fields; no reviews or wishlist. Provide pagination and empty state.
```

## Prompt 38 – Chi tiết sản phẩm (M2 / StoreProductDetailDialog)

```text
Create a modal StoreProductDetailDialog, no parent shell. Desktop 1050x720. Left product image placeholder and thumbnails; right product name, SKU, category/brand, sale price, warranty, status and description. Tabs for technical specifications and stock by store. Quantity selector and buttons Thêm vào giỏ, Mua ngay, Đóng. Only SELLING products can be bought. Do not invent ratings/reviews or discounts tied to SKU.
```

## Prompt 39 – Build PC khách (M2 / CustomerPCBuilderPanel)

```text
Create CustomerPCBuilderPanel. Workspace only. Component groups CPU, Mainboard, RAM, SSD, VGA, PSU, Case, Monitor, with selected product, key technical_specs, price and Chọn linh kiện. Summary area with budget, total and basic compatibility note. Actions Kiểm tra tương thích, Lưu cấu hình, Thêm cấu hình vào giỏ, Làm mới. Save customer build with customer_id and employee_id NULL. Do not claim full hardware compatibility or invent normalized spec columns.
```

## Prompt 40 – Giỏ hàng (M3 / CustomerCartPanel)

```text
Create CustomerCartPanel for signed-in customer. Show product rows/table with image placeholder, SKU, name, unit price, quantity, line total and remove action. Show selected store/availability, subtotal, voucher area, discount and total. Buttons Tiếp tục mua sắm and Tiến hành thanh toán. Cart is in-memory for this version; do not suggest SQL persistence. Recalculate totals at checkout.
```

## Prompt 41 – Checkout online (M3 / CustomerCheckoutDialog)

```text
Create CustomerCheckoutDialog, modal, no parent shell. Sections: customer contact, recipient name, recipient phone, shipping address, customer note, fulfillment store, order lines, voucher and totals. Payment only Tiền mặt or Chuyển khoản (mô phỏng). Buttons Quay lại and Đặt hàng. Persist order_channel=CUSTOMER, customer_id from session, employee_id=NULL, store_id, recipient fields and sales_order_items. No bank gateway or shipper tracking.
```

## Prompt 42 – Đơn hàng của tôi (M3 / CustomerOrderHistoryPanel)

```text
Create CustomerOrderHistoryPanel. Filters for order code, date and status. Table: Mã đơn, Ngày đặt, Số sản phẩm, Tổng tiền, Thanh toán, Trạng thái, Thao tác. Open CustomerOrderDetailDialog. Query only the signed-in customer's records; do not allow arbitrary customer_id from UI. Empty state suggests browsing the catalog.
```

## Prompt 43 – Chi tiết đơn khách (M3 / CustomerOrderDetailDialog)

```text
Create CustomerOrderDetailDialog. Display order code/date, status, payment, items, subtotal, discount, total, recipient name/phone/address and note. Optional Yêu cầu đổi trả action for eligible order. Query with order ID and current customer ID. Do not display VAT/e-invoice fields.
```

## Prompt 44 – Hồ sơ khách (M1 / CustomerProfilePanel)

```text
Create CustomerProfilePanel. Show customer code, display name, username read-only, type, phone, email, address and tax code for business. Allow edits to profile fields; no password hash. Password changes go through separate auth flow owned by M1. Do not include staff role/store controls.
```

## Prompt 45 – Khuyến mãi khách (M5 / CustomerPromotionPanel)

```text
Create CustomerPromotionPanel. Show active promotions with name, promo code if available, discount type/value, minimum order, maximum discount and start/end. Button Mua sắm ngay. Data from promotions. Do not claim a promotion applies to a selected SKU/category; validation occurs at checkout via PromotionService.
```

## Prompt 46 – Tra cứu bảo hành (M5 / CustomerWarrantyPanel)

```text
Create CustomerWarrantyPanel. Search warranty code or serial; show warranty code, product, dates and status. Query warranty_cards joined to order items/products/orders and restrict results to the signed-in customer. No repair timeline, repair technician, parts or costs unless supported by a future schema.
```

## Prompt 47 – Gửi yêu cầu đổi trả khách (M5 / CustomerReturnRequestDialog)

```text
Create CustomerReturnRequestDialog, modal, no parent shell. Select one eligible order owned by current customer, enter required reason and optional note. Show order summary. Save order-level request to return_requests with customer_id from session. State clearly that item-level return selection is unavailable in current schema. Do not allow submitting another customer's order.
```

## Prompt 48 – Khung cửa hàng khách (M1 / CustomerMainForm)

```text
EDIT THE EXISTING screen named M1_CustomerMainForm (JFrame). Preserve the approved PC STORE dark-blue brand header, search bar, account/cart actions and horizontal customer navigation. Do not redesign or remove these parent-shell elements.

The current center is incorrectly shown as a mostly empty white CardLayout area containing developer text "Vùng nội dung trung tâm (CardLayout)" and small chips named StoreHomePanel, StoreCatalogPanel, CustomerPCBuilderPanel, CustomerCartPanel, CustomerPromotionPanel and CustomerWarrantyPanel. REMOVE that placeholder heading, explanatory text and all component-name chips. They are developer annotations, not customer UI.

Show the actual StoreHomePanel as the default content inside the center workspace. Fill the entire available center area with the home page described in Prompt 36: large blue hero, quick benefits, category tiles, product recommendation cards, PC Builder callout, promotion callout and footer. It must look like a real computer e-commerce storefront, not a wireframe or empty container. Use vertical scrolling if needed.

Keep the other pages (catalog, PC Builder, cart, promotions, warranty, orders and profile) as routes of the same CustomerMainForm CardLayout; do not display their class names on the home screen. Do not create another JFrame or duplicate the header/navigation. The screenshot should show the initial signed-in customer experience with Trang chủ selected and substantive home content visible immediately.
```

## Customer storefront design rules

- One shared customer shell (CustomerMainForm), not duplicated in individual JPanel.
- Use desktop 1440x900; Vietnamese labels; Swing-friendly components.
- Do not create web/mobile HTML/React.
- No wishlist/reviews/chat/payment gateway/e-invoice/shipping tracking/return_items unless schema is later expanded.
- Keep every screen assigned to exactly one member.


## Phân công prompt sau khi cân bằng thành viên

- Prompt 36 – StoreHomePanel: **M1** (bố cục trang chủ; dùng read API của M2/M5).
- Prompt 44 – CustomerProfilePanel: **M1** (hồ sơ tài khoản khách).
- Các form catalog/chi tiết/Build PC: M2.
- Các form cart/checkout/order: M3.
- Tồn kho: M4, không tạo Form khách độc lập.
- Khuyến mãi/bảo hành/đổi trả phía khách: M5.

Bố cục board Stitch bắt buộc: khách hàng ở cột trái, nhân viên ở cột phải; năm hàng từ trên xuống M1, M2, M3, M4, M5. Dùng prompt trong `PROMPT_INDEX_BY_MEMBER.md`.
