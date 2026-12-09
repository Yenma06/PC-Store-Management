# Feature matrix – 47 chức năng dự kiến

47 mục dưới đây là chức năng nghiệp vụ đã lập kế hoạch và phân công, không phải 47 chức năng đã được lập trình hoàn chỉnh. Đối chiếu khả năng lưu dữ liệu ở `FEATURE_SQL_MAPPING.md`.

| ID | Module | Chức năng | Ưu tiên | Phụ trách | Tiêu chí nghiệm thu |
|---|---|---|---|---|---|
| F01 | Hệ thống | Đăng nhập | P0 | M1 | Đúng/sai mật khẩu; tài khoản khóa bị từ chối |
| F02 | Hệ thống | Đăng xuất | P0 | M1 | Xóa phiên và quay về màn hình đăng nhập |
| F03 | Hệ thống | Phân quyền Admin/Bán hàng/Kho/Hậu mãi | P0 | M1 | Ẩn/chặn chức năng không được phép |
| F04 | Hệ thống | Quản lý nhân viên | P1 | M1 | Thêm, sửa, khóa/mở tài khoản |
| F05 | Tổng quan | Dashboard số liệu | P1 | M1 | Đọc số đơn, doanh thu, sản phẩm, cảnh báo từ DB |
| F06 | Điều hướng | Menu và chuyển màn hình | P0 | M1 | Tất cả module mở từ MainFrame |
| F07 | Hệ thống | Thông tin tài khoản đang đăng nhập | P2 | M1 | Hiển thị đúng nhân viên và vai trò |
| F08 | Hệ thống | Đổi mật khẩu | P2 | M1 | Kiểm tra mật khẩu cũ và lưu hash mới |
| F09 | Sản phẩm | CRUD sản phẩm | P0 | M2 | Thêm/sửa/ẩn sản phẩm, dữ liệu lưu DB |
| F10 | Sản phẩm | Quản lý danh mục | P1 | M2 | CRUD danh mục theo schema hiện tại (không có danh mục cha) |
| F11 | Sản phẩm | Quản lý thương hiệu | P1 | M2 | CRUD thương hiệu |
| F12 | Sản phẩm | Quản lý ảnh sản phẩm | P2 | M2 | Lưu đường dẫn ảnh; ảnh hiển thị được |
| F13 | Sản phẩm | Tìm kiếm theo mã/tên | P0 | M2 | Tìm kiếm không phân biệt hoa thường |
| F14 | Sản phẩm | Lọc theo danh mục/thương hiệu/giá | P1 | M2 | Kết hợp nhiều điều kiện lọc |
| F15 | Sản phẩm | Sắp xếp giá/tên/tình trạng | P2 | M2 | Sắp xếp đúng thứ tự |
| F16 | Sản phẩm | Xem chi tiết và thông số | P1 | M2 | Hiển thị thông số của sản phẩm được chọn |
| F17 | Build PC | Chọn linh kiện theo nhóm | P1 | M2 | CPU, main, RAM, SSD, GPU, PSU, case, monitor |
| F18 | Build PC | Tính giá và kiểm tra tương thích cơ bản | P1 | M2 | Tổng giá đúng; tương thích cơ bản dựa trên technical_specs |
| F19 | Khách hàng | CRUD khách hàng | P0 | M3 | Thêm/sửa/tìm; kiểm tra số điện thoại |
| F20 | Khách hàng | Xem lịch sử mua hàng | P1 | M3 | Hiển thị đơn theo khách hàng |
| F21 | Bán hàng | Giỏ hàng | P0 | M3 | Thêm/xóa/sửa số lượng; tính thành tiền |
| F22 | Bán hàng | Tạo đơn hàng | P0 | M3 | Sinh mã đơn; lưu đơn và chi tiết |
| F23 | Bán hàng | Quản lý trạng thái đơn | P1 | M3 | Chuyển trạng thái theo luồng hợp lệ |
| F24 | Thanh toán | Tiền mặt/chuyển khoản mô phỏng | P0 | M3 | Lưu phương thức và trạng thái trên sales_orders |
| F25 | Hóa đơn | Xem/in hóa đơn | P1 | M3 | Dựng/in từ sales_orders và sales_order_items |
| F26 | Khuyến mãi | Áp dụng mã giảm giá | P1 | M3 + M5 | Kiểm tra hạn, đơn tối thiểu, mức giảm |
| F27 | Tra cứu | Tra cứu đơn bằng mã đơn + số điện thoại | P2 | M3 | Chỉ trả đúng đơn của khách hàng |
| F28 | Bán hàng | Xem chương trình khuyến mãi | P2 | M3 + M5 | Hiển thị chương trình chung; schema chưa gắn promotion theo SKU/category |
| F29 | Nhà cung cấp | CRUD nhà cung cấp | P1 | M4 | Lưu và tìm nhà cung cấp |
| F30 | Nhập kho | Tạo phiếu nhập nháp | P0 | M4 | Chọn NCC, sản phẩm, số lượng, giá nhập |
| F31 | Nhập kho | Xác nhận phiếu nhập | P0 | M4 | Tăng tồn; schema không có ledger giao dịch kho riêng |
| F32 | Kho | Xem tồn kho theo cửa hàng | P0 | M4 | Tồn theo sản phẩm và cửa hàng |
| F33 | Kho | Điều chỉnh tồn kho | P1 | M4 | Schema chỉ lưu quantity; chưa lưu lý do/lịch sử điều chỉnh |
| F34 | Kho | Lịch sử nhập/xuất kho | P1 | M4 | Tổng hợp phiếu nhập và đơn bán; không có stock_transactions |
| F35 | Kho | Cảnh báo tồn thấp | P1 | M4 | So sánh tồn với warning_threshold |
| F36 | Kho | Kiểm tra tồn khi bán | P0 | M3 + M4 | Không bán vượt tồn; cập nhật inventory trong SQL transaction |
| F37 | Bảo hành | Tạo phiếu/đăng ký bảo hành | P1 | M5 | Liên kết sản phẩm bán ra qua order_item_id |
| F38 | Bảo hành | Tra cứu và cập nhật trạng thái | P1 | M5 | Theo mã bảo hành hoặc serial |
| F39 | Đổi trả | Tạo yêu cầu đổi trả | P2 | M5 | Gắn với đơn; chưa lưu chi tiết sản phẩm trả |
| F40 | Đổi trả | Duyệt/từ chối và ghi nhận kết quả | P2 | M5 | Cập nhật trạng thái; hoàn kho theo item chưa đủ dữ liệu |
| F41 | Hỗ trợ | Ghi nhận phản hồi/khiếu nại | P2 | M5 | Schema chưa có bảng ticket; cân nhắc làm mẫu không lưu DB |
| F42 | Báo cáo | Báo cáo doanh thu theo ngày/tháng | P1 | M5 | Tổng hợp theo orders, loại trừ đơn hủy |
| F43 | Báo cáo | Báo cáo tồn kho và hàng bán chạy | P1 | M5 | Lấy từ inventory và sales_order_items |
| F44 | Báo cáo | Xuất CSV | P2 | M5 | Mở bằng Excel và hiện tiếng Việt |
| F45 | Nội dung | Thông tin cửa hàng/chính sách | P2 | M5 | Dùng dữ liệu stores và nội dung tĩnh do nhóm soạn |
| F46 | Khuyến mãi | Quản lý chương trình khuyến mãi | P1 | M5 | Danh sách, tìm kiếm/lọc, tạo, sửa, bật/tắt; lưu vào promotions |
| F47 | Khuyến mãi | Quản lý mã voucher | P1 | M5 | Tạo/sửa/bật-tắt promo_code; kiểm tra duy nhất và thời hạn; dùng chung promotions |

## Ưu tiên
- P0: luồng bắt buộc để demo bán hàng/kho.
- P1: tính năng chính nên hoàn thiện sau P0.
- P2: tính năng nâng cao; giảm phạm vi nếu thiếu thời gian.

## Kiểm kê
- Tổng số mục: **47**.
- P0: **14**; P1: **22**; P2: **11**.
- Không tính riêng nút Thêm/Sửa/Xóa thành chức năng độc lập.
- Có 2 mục khuyến mãi F46–F47; F26 là nghiệp vụ áp voucher tại checkout do M3 tích hợp cùng M5.