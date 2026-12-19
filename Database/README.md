# Database – PC STORE MANAGEMENT

CSDL sử dụng Microsoft SQL Server. Phiên bản đang triển khai là schema nền **17 bảng**, không yêu cầu migration cửa hàng trực tuyến.

## Thứ tự khởi tạo

1. `pc_store_management_sqlserver.sql` – tạo database và 17 bảng.
2. `pc_store_management_hacom_seed_sqlserver.sql` – nạp dữ liệu mẫu.
3. `03_verify_seed.sql` – xác nhận bảng, cột, constraint và dữ liệu nền.

**Lưu ý:** file schema nền có lệnh DROP database cùng tên trước khi tạo mới. Chỉ chạy trên database thử nghiệm mới hoặc sau khi sao lưu; không dùng để sửa lỗi kết nối trên CSDL đang vận hành.

## Dữ liệu khách hàng

Bảng `customers` vẫn được giữ trong schema để:

- Liên kết tùy chọn một khách mua hàng với đơn POS qua `sales_orders.customer_id`.
- Hiển thị thông tin liên hệ trên màn hình đơn hàng, bảo hành và đổi trả của nhân viên.
- Lưu tham chiếu khách trên các bản ghi PC build nếu nghiệp vụ nội bộ cần.

Không còn bảng `customer_accounts`, đăng ký/đăng nhập khách hàng, đơn hàng online hoặc migration storefront. `sales_orders.employee_id` và `pc_builds.employee_id` luôn NOT NULL theo schema nền.
