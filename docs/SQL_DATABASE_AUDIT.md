# Kiểm kê CSDL chính thức (đọc từ hai file SQL được gửi ngày 09/12/2026)

## Kết quả schema

| Chỉ tiêu | Kết quả |
|---|---:|
| DBMS | Microsoft SQL Server 2019+ (theo comment trong schema) |
| Database | `pc_store_management` |
| Số bảng | **17** |
| Tổng số cột | **133** |
| Khóa ngoại | **23** |
| Filtered unique index | **1** (`UX_promotions_promotion_code`) |
| Trigger | **1** (`TR_inventory_updated_at`) |

## Số dòng seed theo bảng

| Bảng | Dòng seed |
|---|---:|
| categories | 20 |
| brands | 62 |
| products | 188 |
| stores | 3 |
| employees | 8 |
| customers | 20 |
| suppliers | 12 |
| inventory | 564 |
| promotions | 5 |
| purchase_receipts | 6 |
| purchase_receipt_items | 21 |
| sales_orders | 20 |
| sales_order_items | 41 |
| pc_builds | 10 |
| pc_build_items | 68 |
| warranty_cards | 11 |
| return_requests | 3 |
| **Tổng** | **1.062** |

Seed có 188 sản phẩm; 23 SKU không mang tiền tố `DEMO-`, 165 SKU mang tiền tố `DEMO-`. Có 20 danh mục, 62 thương hiệu, 3 cửa hàng, 8 nhân viên, 20 khách hàng, 12 nhà cung cấp và 5 chương trình khuyến mãi.

## Phụ thuộc và kiểm tra tĩnh

- Đã trích xuất 23 khai báo khóa ngoại từ schema.
- Đã đọc các dòng INSERT và kiểm tra giá trị khóa ngoại seed tham chiếu tới các ID có tồn tại trong bảng cha: **0 tham chiếu thiếu** ở 23 quan hệ được kiểm tra.
- Các số đếm là kiểm tra tĩnh từ nội dung SQL; chưa chạy import thực tế trên một SQL Server instance trong môi trường kiểm tra này.

## 17 bảng và vai trò

| Bảng | Chức năng |
|---|---|
| stores | Cửa hàng/điểm bán |
| employees | Nhân viên, username, password_hash, role, trạng thái |
| customers | Khách hàng cá nhân/doanh nghiệp |
| categories | Danh mục sản phẩm |
| brands | Thương hiệu |
| products | SKU, tên, giá vốn/bán, bảo hành, ảnh, mô tả, thông số |
| inventory | Tồn theo cửa hàng và sản phẩm, ngưỡng cảnh báo |
| suppliers | Nhà cung cấp |
| purchase_receipts | Phiếu nhập |
| purchase_receipt_items | Chi tiết phiếu nhập |
| promotions | Chương trình/mã khuyến mãi |
| sales_orders | Đơn bán, thanh toán và trạng thái |
| sales_order_items | Chi tiết đơn bán |
| pc_builds | Cấu hình PC |
| pc_build_items | Linh kiện trong cấu hình |
| warranty_cards | Thẻ bảo hành |
| return_requests | Yêu cầu đổi trả |

## Các điều cần xử lý trước khi demo

1. Schema script tự DROP rồi CREATE database `pc_store_management` nếu database đã tồn tại. Sao lưu trước khi chạy; không chạy lại để nạp seed.
2. Seed không xóa database nhưng được thiết kế để chạy trên database mới, không chạy lặp vì khóa chính đã cố định bằng `IDENTITY_INSERT`.
3. Toàn bộ 8 nhân viên seed có `password_hash = NULL`; login chưa thể hoạt động nếu không bổ sung hash.
4. Schema không có `stock_transactions`, `service_tickets`, `return_items`, `payments`, hoặc bảng nối promotions với products/categories. Xem `FEATURE_SQL_MAPPING.md` để biết chức năng bị giới hạn.
5. `sales_orders` chứa `payment_method` và `payment_status`, do đó có thể mô phỏng thanh toán một trạng thái trên đơn, nhưng không lưu nhiều lần thanh toán/hoàn tiền riêng.
