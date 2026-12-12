# Ma trận chức năng khách hàng C01–C14

Đây là phạm vi mới của cửa hàng trực tuyến, tách biệt với 47 chức năng quản trị F01–F47.

| ID | Chức năng | Owner | Form |
|---|---|---|---|
| C01 | Chọn tài khoản, đăng nhập/đăng ký khách hàng | M1 | LoginForm |
| C02 | Trang chủ, nhóm danh mục, sản phẩm nổi bật | M1 (giao diện), M2/M5 (dữ liệu đọc) | StoreHomePanel |
| C03 | Catalog, tìm kiếm và lọc | M2 | StoreCatalogPanel |
| C04 | Chi tiết sản phẩm | M2 | StoreProductDetailDialog |
| C05 | Xây dựng và lưu cấu hình PC | M2 | CustomerPCBuilderPanel |
| C06 | Giỏ hàng | M3 | CustomerCartPanel |
| C07 | Checkout và đặt đơn online | M3 | CustomerCheckoutDialog |
| C08 | Lịch sử đơn | M3 | CustomerOrderHistoryPanel |
| C09 | Chi tiết đơn | M3 | CustomerOrderDetailDialog |
| C10 | Hồ sơ khách hàng | M1 | CustomerProfilePanel |
| C11 | Xem ưu đãi và chương trình khuyến mãi | M5 | CustomerPromotionPanel |
| C12 | Tra cứu thẻ bảo hành | M5 | CustomerWarrantyPanel |
| C13 | Gửi yêu cầu đổi trả | M5 | CustomerReturnRequestDialog |
| C14 | Dữ liệu tồn theo cửa hàng để hiển thị | M4 (data contract), M2/M3 (UI) | Product/catalog/cart |

## Bảo mật

- Khách không mở được MainForm và không nhìn thấy menu nội bộ.
- Mọi đơn, bảo hành, đổi trả, hồ sơ chỉ truy vấn theo customer_id trong AppSession/service.
- Không nhận employee_id từ giao diện khách; đơn online có employee_id=NULL.
- Checkout đọc lại giá, giảm giá, tồn từ DB; không tin total do client gửi.
- Public registration chỉ tạo CUSTOMER.
- Không log hoặc hiển thị password/hash.
