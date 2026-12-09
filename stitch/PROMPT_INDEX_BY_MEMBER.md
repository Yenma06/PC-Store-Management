# Mục lục prompt Stitch theo thành viên

Dùng cùng một project Stitch đã tạo MainForm. Không tạo project riêng cho từng thành viên.

| Thành viên | Prompt | Trang / cửa sổ cần thiết kế | Loại Java Form |
|---|---|---|---|
| M1 | 1, 12 | MainForm/Dashboard, Login | JFrame |
| M1 | 14 | Quản lý nhân viên | JPanel |
| M1 | 15 | Thêm/Sửa nhân viên | JDialog |
| M1 | 16 | Thông tin tài khoản/Đổi mật khẩu | JDialog |
| M2 | 3 | Quản lý sản phẩm | JPanel |
| M2 | 17 | Danh mục và thương hiệu | JPanel + JTabbedPane |
| M2 | 18 | Thêm/Sửa sản phẩm | JDialog |
| M2 | 19 | Chi tiết sản phẩm | JDialog |
| M2 | 4 | Xây dựng cấu hình PC | JPanel |
| M2 | 20 | Chọn linh kiện | JDialog |
| M2 | 21 | Lưu cấu hình PC | JDialog |
| M3 | 5 | Quản lý khách hàng | JPanel |
| M3 | 22 | Thêm/Sửa khách hàng | JDialog |
| M3 | 23 | Lịch sử mua hàng | JDialog |
| M3 | 6 | Bán hàng POS | JPanel |
| M3 | 24 | Checkout/Thanh toán | JDialog |
| M3 | 25 | Hóa đơn/Print preview | JDialog |
| M3 | 26 | Quản lý đơn hàng | JPanel + OrderDetailDialog |
| M4 | 7 | Quản lý kho | JPanel |
| M4 | 8 | Nhà cung cấp và nhập hàng | JPanel + tabs |
| M4 | 27 | Thêm/Sửa nhà cung cấp | JDialog |
| M4 | 28 | Phiếu nhập hàng | JDialog |
| M4 | 29 | Điều chỉnh tồn kho | JDialog |
| M4 | 30 | Lịch sử nhập/xuất | JPanel + tabs |
| M5 | 9 | Quản lý khuyến mãi/voucher | JPanel + tabs |
| M5 | 31 | Thêm/Sửa khuyến mãi | JDialog |
| M5 | 10 | Bảo hành và đổi trả | JPanel + tabs |
| M5 | 32 | Chi tiết/Đăng ký bảo hành | JDialog |
| M5 | 33 | Tạo yêu cầu đổi trả | JDialog |
| M5 | 34 | Chi tiết/xử lý đổi trả | JDialog |
| M5 | 11 | Báo cáo và thống kê | JPanel |
| Tất cả | 13, 35 | Chỉnh sửa màn hình và chuẩn hóa JDialog | Theo loại Form |

## Nguyên tắc dùng prompt

- Prompt 2 chỉ dùng cho trang JPanel nằm trong workspace; không dùng cho cửa sổ JDialog.
- Mọi JDialog phải giữ chung bộ màu, font, nút và cách bố trí của project, nhưng không có sidebar/header.
- Hãy giữ nguyên app shell sau khi M1 đã chốt MainForm.
- Thiết kế phải bám đúng các trường SQL trong prompt. Không tự thêm fields không tồn tại trong schema chính thức.
- Sau khi tạo hình, lưu ảnh tham chiếu trong `Resources/Stitch/<member>/` và ghi rõ tên class Java tương ứng.
