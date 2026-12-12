# Feature matrix – 47 chức năng nội bộ

Chức năng khách hàng C01–C14 được mô tả riêng trong CUSTOMER_FEATURE_MATRIX.md.

| ID | Chức năng | Ưu tiên | Owner | Ghi chú nghiệm thu |
|---|---|---|---|---|
| F01 | Đăng nhập | P0 | M1 | Employee/customer theo loại tài khoản |
| F02 | Đăng xuất | P0 | M1 | Clear session |
| F03 | Phân quyền | P0 | M1 | Khách không vào MainForm |
| F04 | Quản lý nhân viên | P1 | M1 | Thêm/sửa/khóa/mở |
| F05 | Dashboard | P1 | M1 | Đọc DB |
| F06 | Menu nhân viên | P0 | M1 | MainForm/CardLayout |
| F07 | Thông tin tài khoản nhân viên | P2 | M1 | Theo session |
| F08 | Đổi mật khẩu nhân viên | P2 | M1 | Verify và hash |
| F09 | CRUD sản phẩm | P0 | M2 | Lưu DB |
| F10 | Danh mục | P1 | M2 | Theo schema |
| F11 | Thương hiệu | P1 | M2 | CRUD |
| F12 | Ảnh sản phẩm | P2 | M2 | Lưu đường dẫn |
| F13 | Tìm kiếm mã/tên | P0 | M2 | SKU/tên |
| F14 | Lọc danh mục/brand/giá | P1 | M2 | Nhiều điều kiện |
| F15 | Sắp xếp | P2 | M2 | Tên/giá/trạng thái |
| F16 | Chi tiết/thông số | P1 | M2 | Đúng sản phẩm |
| F17 | Chọn linh kiện PC | P1 | M2 | Component types hợp lệ |
| F18 | Giá/tương thích cơ bản | P1 | M2 | Theo technical_specs |
| F19 | CRUD khách nội bộ | P0 | M3 | Thêm/sửa/tìm |
| F20 | Lịch sử mua | P1 | M3 | Theo customer_id |
| F21 | Giỏ hàng POS | P0 | M3 | In-memory |
| F22 | Tạo đơn POS | P0 | M3 | sales_orders + items |
| F23 | Trạng thái đơn | P1 | M3 | Luồng hợp lệ |
| F24 | Thanh toán mô phỏng | P0 | M3 | CASH/TRANSFER |
| F25 | Hóa đơn | P1 | M3 | Dựng từ order |
| F26 | Áp voucher tại checkout | P1 | M3 (checkout) + M5 (validation) | M5 kiểm tra, M3 tích hợp |
| F27 | Tra cứu đơn | P2 | M3 | Kiểm tra khách |
| F28 | Hiển thị khuyến mãi | P2 | M5 | Chương trình toàn cửa hàng |
| F29 | CRUD nhà cung cấp | P1 | M4 | CRUD |
| F30 | Phiếu nhập nháp | P0 | M4 | Receipt + items |
| F31 | Xác nhận nhập kho | P0 | M4 | Cộng tồn một lần |
| F32 | Tồn theo cửa hàng | P0 | M4 | inventory |
| F33 | Điều chỉnh tồn | P1 | M4 | Ghi rõ giới hạn audit |
| F34 | Lịch sử nhập/xuất | P1 | M4 | Receipt + sales; không có stock_transactions |
| F35 | Cảnh báo tồn thấp | P1 | M4 | quantity/reorder threshold |
| F36 | Kiểm tra tồn khi bán | P0 | M4 (service) + M3 (caller) | Transaction bán hàng |
| F37 | Tạo thẻ bảo hành | P1 | M5 | order_item |
| F38 | Tra cứu/cập nhật bảo hành | P1 | M5 | code/serial |
| F39 | Yêu cầu đổi trả | P2 | M5 | Cấp đơn |
| F40 | Duyệt/từ chối đổi trả | P2 | M5 | Không hoàn kho theo item |
| F41 | Phản hồi/khiếu nại | P2 | M5 | Không có ticket table; không giả vờ persist |
| F42 | Báo cáo doanh thu | P1 | M5 | Theo thời gian, bỏ đơn hủy |
| F43 | Báo cáo tồn/bán chạy | P1 | M4 | Theo phân công; M5 không sở hữu F43 |
| F44 | Xuất CSV | P2 | M5 | UTF-8 |
| F45 | Thông tin cửa hàng/chính sách | P2 | M1 | StoreInfoDialog |
| F46 | Quản lý chương trình | P1 | M5 | promotions |
| F47 | Quản lý voucher | P1 | M5 | promotion_code |

## Ranh giới giao tiếp

M3 không sửa PromotionService hoặc InventoryService; chỉ gọi API của M5/M4. M2 chỉ đọc tồn qua API M4. M4 là owner duy nhất của inventory mutations. M1 là owner duy nhất hai shell.
