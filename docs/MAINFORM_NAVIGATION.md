# Employee MainForm navigation

`MainForm` là JFrame duy nhất sau đăng nhập. Sidebar trái và header trên dùng chung; các màn hình nghiệp vụ được nạp vào `workspacePanel` bằng CardLayout.

| Key | Trang | Owner |
|---|---|---|
| dashboard | Tổng quan | M1 |
| employees | Quản lý nhân viên | M1 |
| products | Quản lý sản phẩm | M2 |
| catalog | Danh mục và thương hiệu | M2 |
| pcbuilder | Xây dựng cấu hình PC | M2 |
| sales | Bán hàng POS | M3 |
| orders | Quản lý đơn hàng | M3 |
| inventory | Quản lý kho | M4 |
| stockHistory | Lịch sử nhập/xuất | M4 |
| supplierImport | Nhà cung cấp và nhập hàng | M4 |
| promotion | Khuyến mãi và voucher | M5 |
| warrantyReturns | Bảo hành và đổi trả | M5 |
| reports | Báo cáo và thống kê | M5 |

Không còn CustomerMainForm, storefront hoặc route quản lý khách hàng độc lập. Không thêm key route mới nếu chưa cập nhật MainForm, bản đồ Form và owner liên quan.


## Dashboard và thao tác nhanh

DashboardPanel dùng callback điều hướng từ MainForm.showPage(String key). Các thao tác nhanh dùng route đã đăng ký:
- Tạo đơn hàng → sales
- Thêm sản phẩm → products
- Nhập kho → supplierImport
- Xem tất cả đơn hàng → orders

Khi mở lại route dashboard, MainForm gọi DashboardPanel.refreshData() để cập nhật số liệu cho store_id trong AppSession.
