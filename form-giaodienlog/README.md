# form-giaodienlog – Đăng nhập

- Phụ trách: M1.
- File Java/Form thực tế trong Maven: `src/main/java/com/pcstore/ui/auth/LoginForm.java` và `src/main/java/com/pcstore/ui/auth/LoginForm.form`.
- Mở file `.java` trong NetBeans và chọn Design. Luôn giữ cặp `.java` + `.form`.
- Dùng prompt tương ứng trong `stitch/STITCH_PROMPTS.md`.
- Thư mục root này dùng để tổ chức theo kiểu repository nghiệp vụ, không đặt bản Java thứ hai vào đây.
- Khi tạo hoặc chỉnh màu trong metadata XML, dùng RGB hex hai ký tự cho mỗi kênh (ví dụ `ff`, không ghi `255`). Không sửa tay node màu nếu có thể đặt trong NetBeans Properties.

## Khi đăng ký báo lỗi kết nối SQL Server

- Nếu chưa có `Properties/db.properties`, ứng dụng tự tạo file này từ `Properties/db.properties.example` và cho phép mở file để cấu hình.
- Nhập đúng `db.user` và `db.password`, thay `CHANGE_ME`, lưu lại rồi quay lại form đăng ký và bấm đăng ký lần nữa.
- Đăng ký vẫn cần SQL Server đang chạy, database `pc_store_management` tồn tại và đã chạy migration `02_customer_storefront_migration.sql`.
- Không gửi hoặc commit `Properties/db.properties`; file này được `.gitignore` loại trừ.
