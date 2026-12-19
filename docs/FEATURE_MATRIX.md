# Feature matrix – nghiệp vụ nhân viên

Phạm vi: ứng dụng quản lý cửa hàng trên desktop. Không bao gồm tài khoản khách, storefront, giỏ hàng online, customer profile hoặc customer CRM.

| Nhóm | Chức năng | Owner | Điều kiện nghiệm thu |
|---|---|---|---|
| Xác thực | Đăng nhập/đăng xuất nhân viên | M1 | employees, trạng thái ACTIVE, password hash |
| Xác thực | Phân quyền theo role | M1 | ADMIN/SALES/WAREHOUSE/AFTERSALES |
| Quản trị | Dashboard | M1 | Số liệu lấy từ SQL |
| Quản trị | CRUD nhân viên | M1 | Thêm/sửa/khóa/mở; username duy nhất |
| Quản trị | Thông tin tài khoản, đổi mật khẩu | M1 | Theo employee session |
| Quản trị | Thông tin cửa hàng/chính sách | M1 | Dữ liệu cửa hàng |
| Sản phẩm | CRUD sản phẩm, ảnh và thông số | M2 | Lưu DB, giá hợp lệ |
| Sản phẩm | CRUD danh mục/thương hiệu | M2 | Không tạo dữ liệu ngoài schema |
| Sản phẩm | Tìm kiếm/lọc/sắp xếp | M2 | SKU, tên, danh mục, brand, giá, trạng thái |
| Build PC | Chọn linh kiện và tính tổng | M2 | Theo component_type hợp lệ |
| Build PC | Lưu cấu hình nhân viên | M2 | pc_builds + pc_build_items; employee_id bắt buộc |
| POS | Tìm/chọn sản phẩm, giỏ hàng tại quầy | M3 | In-memory; kiểm tra giá và tồn |
| POS | Gắn hồ sơ người mua tùy chọn | M3 | customer_id nullable, không có CRUD khách riêng |
| POS | Tạo đơn và thanh toán mô phỏng | M3 | sales_orders + items trong transaction |
| POS | Áp voucher | M3 + M5 | M5 validate; M3 tích hợp |
| Đơn hàng | Tra cứu danh sách và chi tiết | M3 | Lọc theo store_id |
| Đơn hàng | Hóa đơn | M3 | Dựng từ order và order items |
| Kho | Xem tồn theo cửa hàng | M4 | inventory |
| Kho | Điều chỉnh tồn | M4 | Validate số lượng và ghi nhận theo giới hạn audit |
| Kho | Cảnh báo tồn thấp | M4 | quantity và warning_threshold |
| Kho | Lịch sử nhập/xuất | M4 | Theo receipt và sales; schema chưa có stock_transactions |
| Nhà cung cấp | CRUD nhà cung cấp | M4 | suppliers |
| Nhập hàng | Phiếu nhập nháp | M4 | purchase_receipts + items |
| Nhập hàng | Xác nhận nhập kho | M4 | Cộng tồn một lần, transaction |
| Hậu mãi | Tạo/tra cứu/cập nhật bảo hành | M5 | warranty_cards + sales_order_items |
| Hậu mãi | Tiếp nhận và xử lý đổi trả | M5 | return_requests cấp đơn hàng |
| Khuyến mãi | Quản lý chương trình | M5 | promotions |
| Khuyến mãi | Quản lý voucher | M5 | promotion_code; validation tập trung |
| Báo cáo | Doanh thu, tồn và sản phẩm bán chạy | M4/M5 | Đúng khoảng thời gian, loại đơn hủy phù hợp |
| Báo cáo | Xuất CSV | M5 | UTF-8 |

## Ranh giới giao tiếp

M3 không tự cập nhật inventory hoặc tự tính voucher. M4 là owner duy nhất của inventory mutations. M5 là owner duy nhất của voucher validation. M1 là owner duy nhất của xác thực nhân viên và MainForm.
