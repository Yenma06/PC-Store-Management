# MainForm Navigation

MainForm đã dựng bằng source code để bảo vệ phần khung dùng chung. M1 chỉ sửa file này và `UITheme.java`.

## Vùng giao diện

- Sidebar: WEST, rộng 238 px, không thay đổi khi chuyển trang.
- Header: NORTH, chứa tiêu đề, tên nhân viên, vai trò, tài khoản và đăng xuất.
- Workspace: CENTER, dùng `CardLayout`.

## Trang đang đăng ký

| Sidebar | CardLayout key | Class |
|---|---|---|
| Tổng quan | `dashboard` | DashboardPanel |
| Nhân viên | `employees` | EmployeeManagementPanel |
| Sản phẩm | `products` | ProductManagementPanel |
| Danh mục & thương hiệu | `catalog` | CatalogManagementPanel |
| Xây dựng PC | `pcbuilder` | PCBuilderPanel |
| Khách hàng | `customers` | CustomerManagementPanel |
| Bán hàng | `sales` | SalesPanel |
| Đơn hàng | `orders` | OrderManagementPanel |
| Kho hàng | `inventory` | InventoryPanel |
| Lịch sử nhập/xuất | `stockHistory` | StockHistoryPanel |
| Nhà cung cấp & nhập hàng | `supplierImport` | SupplierImportPanel |
| Khuyến mãi & voucher | `promotion` | PromotionManagementPanel |
| Bảo hành & đổi trả | `warrantyReturns` | WarrantyReturnPanel |
| Báo cáo | `reports` | ReportsPanel |

## Chuyển trang

Nút menu gọi `showPage(key)`. `CardLayout` chuyển card trong cùng Workspace; không tạo JFrame mới.

## Thêm trang mới

Chỉ M1 thực hiện: tạo JPanel Form, thêm import, tạo instance trong `registerPages()`, thêm `addPage(key, title, panel, owner, sourcePath)`, sau đó thêm nút vào Sidebar.

## Trạng thái đăng nhập

Starter khởi động trong chế độ thiết kế (`AppSession.startDesignSession()`). Đăng nhập chưa được tích hợp vì password_hash ở dữ liệu seed đang NULL. M1 phải hoàn thiện LoginForm/password hashing rồi cập nhật `Main.main()` để mở LoginForm trước MainForm.
