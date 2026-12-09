# Starter v3 – những gì đã bổ sung

- Maven project `pom.xml` (Java 17, Microsoft JDBC Driver 13.6.2.jre11).
- MainForm với Sidebar/Header cố định, CardLayout và 14 route.
- AppSession chế độ thiết kế; không giả lập đăng nhập thành công.
- 1 LoginForm placeholder.
- 14 JPanel Forms có `.form` để mở NetBeans Design.
- 19 JDialog Forms có `.form` để mở NetBeans Design.
- DAO đọc dữ liệu khởi đầu cho products, customers, employees, inventory, suppliers, promotions, sales orders, purchase receipts, PC builds, warranty/returns, stock history và reports.
- Model cơ bản (Product, Customer, CartItem, InvoiceData, OrderDraft) và service (SalesService, PromotionService, InventoryService, PurchaseReceiptService, ProductService, PasswordService).
- `SalesService` có transaction mẫu lưu order, order items và trừ tồn kho trên cùng connection; cần chạy thử trên database local trước khi demo.
- JdbcExecutor để query/update có PreparedStatement.
- DatabaseConnection và DatabaseConnectionTest.
- README cho cả 5 thành viên, Form Directory Map, Integration Contract, MainForm Navigation và GitHub workflow.
- Root module folders theo phong cách repository C# tham chiếu; các file Java vẫn ở Maven source tree.

## Chưa làm trong Starter v3

- Không có Form nghiệp vụ nào được thiết kế hoàn chỉnh theo Stitch; các JPanel/JDialog đang là canvas trống trong GUI Builder.
- CRUD thực tế và luồng transaction bán hàng/nhập kho chưa hoàn thiện.
- Login chưa hoạt động vì seed password_hash NULL.
- MainForm chạy ở chế độ thiết kế và không bắt buộc kết nối database.
- Không chạy được test kết nối SQL Server trong môi trường tạo Starter vì không có SQL Server server instance; nhóm cần test trên máy local.


## Bản sửa Sidebar icon – 09/12/2026

- Thay các ký tự Unicode giả làm biểu tượng trong menu trái bằng icon vector Java2D.
- Bổ sung `ui/theme/NavIcon.java` với icon riêng cho Tổng quan, Bán hàng, Đơn hàng, Khách hàng, Sản phẩm, Danh mục, Xây dựng PC, Kho, Lịch sử nhập/xuất, Nhà cung cấp, Khuyến mãi (%), Bảo hành/đổi trả, Báo cáo và Nhân viên.
- Cập nhật `UITheme.styleNavButton` để màu icon đi theo màu chữ và trạng thái active.
- Không dùng ảnh ngoài nên icon không bị mất khi clone/pull GitHub.
- Đã biên dịch toàn bộ source bằng `javac --release 17` thành công.
