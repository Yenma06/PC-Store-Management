# Database – SQL Server chính thức

Nguồn chính thức là hai file `.sql` trong thư mục này:

1. `pc_store_management_sqlserver.sql` – tạo database và schema. **Có DROP DATABASE `pc_store_management` nếu đã tồn tại; sao lưu trước.**
2. `pc_store_management_hacom_seed_sqlserver.sql` – nạp dữ liệu mẫu.
3. `03_verify_seed.sql` – thống kê kiểm tra dữ liệu đã nạp.

Không tự đổi tên bảng/cột hoặc thêm bảng mới khi chưa được cả nhóm thống nhất. Xem `../docs/SQL_DATABASE_AUDIT.md` và `../docs/FEATURE_SQL_MAPPING.md`.
