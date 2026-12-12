# Navigation – hai shell

## Staff MainForm

Giữ sidebar trái/header/cardlayout hiện tại; route: dashboard, employees, products, catalog, pcbuilder, customers, sales, orders, inventory, stockHistory, supplierImport, promotion, warrantyReturns, reports. Chỉ M1 sửa.

## CustomerMainForm

JFrame source-managed, không có sidebar nhân viên. Header có PC STORE, tìm kiếm, tài khoản/giỏ hàng; nav ngang cho Trang chủ, Sản phẩm, Build PC, Khuyến mãi, Bảo hành, Đơn hàng.

| Key | Panel | Owner |
|---|---|---|
| home | StoreHomePanel | M2 |
| catalog | StoreCatalogPanel | M2 |
| pcbuilder | CustomerPCBuilderPanel | M2 |
| promotions | CustomerPromotionPanel | M5 |
| cart | CustomerCartPanel | M3 |
| orders | CustomerOrderHistoryPanel | M3 |
| warranty | CustomerWarrantyPanel | M5 |
| profile | CustomerProfilePanel | M3 |

M1 chỉ đăng ký panel và cung cấp `showPage(String key)`. Màn hình dialog mở bởi panel owner. LoginForm chuyển đến shell tương ứng theo AccountType. Logout clear AppSession rồi quay về LoginForm.
