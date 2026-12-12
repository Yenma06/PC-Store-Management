# Navigation – hai shell

## Staff MainForm

Giữ sidebar trái/header/CardLayout hiện tại. Routes: dashboard, employees, products, catalog, pcbuilder, customers, sales, orders, inventory, stockHistory, supplierImport, promotion, warrantyReturns, reports. Chỉ M1 sửa MainForm.

## CustomerMainForm

JFrame source-managed, không có sidebar quản trị. Header có PC STORE, tìm kiếm, tài khoản và giỏ hàng; thanh ngang cho Trang chủ, Sản phẩm, Xây dựng PC, Khuyến mãi, Bảo hành, Đơn hàng.

| Key | Panel | Owner |
|---|---|---|
| home | StoreHomePanel | M1 |
| catalog | StoreCatalogPanel | M2 |
| pcbuilder | CustomerPCBuilderPanel | M2 |
| promotions | CustomerPromotionPanel | M5 |
| cart | CustomerCartPanel | M3 |
| orders | CustomerOrderHistoryPanel | M3 |
| warranty | CustomerWarrantyPanel | M5 |
| profile | CustomerProfilePanel | M1 |

M1 đăng ký các JPanel và cung cấp `showPage(String key)`. Nội dung từng JPanel/Dialog thuộc owner trong bảng. Logout clear AppSession và quay về LoginForm.
