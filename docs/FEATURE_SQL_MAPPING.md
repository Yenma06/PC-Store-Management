# Feature-to-SQL mapping – 47 chức năng đã lập kế hoạch

**Lưu ý:** Đây là kiểm tra khả năng hỗ trợ của schema chính thức hiện tại, không khẳng định chức năng đã được lập trình. “Đủ” nghĩa là dữ liệu có cấu trúc chính để triển khai; vẫn cần viết Java/DAO/SQL transaction và kiểm thử. “Một phần” nghĩa là thiếu trường/bảng để lưu toàn bộ yêu cầu ban đầu.

| ID | Chức năng | Bảng/cột SQL Server | Mức hỗ trợ | Ghi chú/giới hạn |
|---|---|---|---|---|
| F01 | Đăng nhập | employees | Một phần | 8 dòng seed đều có password_hash = NULL; cần tạo hash trước khi login hoạt động. |
| F02 | Đăng xuất | Không cần bảng riêng | Đủ ở tầng giao diện | Xóa trạng thái người dùng đang đăng nhập ở Java. |
| F03 | Phân quyền | employees.role | Đủ cho 4 vai trò | ADMIN, SALES, WAREHOUSE, AFTERSALES. |
| F04 | Quản lý nhân viên | employees, stores | Đủ cơ bản | Tài khoản, thông tin, role, trạng thái, cửa hàng. |
| F05 | Dashboard | sales_orders, products, inventory, stores | Đủ cơ bản | Tổng hợp từ đơn, sản phẩm và tồn kho. |
| F06 | Menu/chuyển màn hình | Không cần bảng riêng | Đủ ở tầng giao diện | MainForm/CardLayout. |
| F07 | Thông tin tài khoản | employees | Đủ | Đọc nhân viên đang đăng nhập. |
| F08 | Đổi mật khẩu | employees.password_hash | Một phần | Cột lưu hash có sẵn nhưng seed chưa có hash; cần chức năng hash an toàn. |
| F09 | CRUD sản phẩm | products | Đủ | Bảng có SKU, tên, giá vốn/bán, thông số, trạng thái. |
| F10 | Quản lý danh mục | categories | Đủ cơ bản | Schema không có danh mục cha. |
| F11 | Quản lý thương hiệu | brands | Đủ | Có trạng thái active. |
| F12 | Quản lý ảnh | products.image_path | Đủ theo đường dẫn | Lưu path/URL ảnh; ảnh cần được tải hoặc truy cập riêng. |
| F13 | Tìm kiếm mã/tên | products | Đủ | Tìm theo SKU/tên. |
| F14 | Lọc danh mục/thương hiệu/giá | products, categories, brands | Đủ | Join theo category_id/brand_id và lọc sale_price. |
| F15 | Sắp xếp | products | Đủ | Sắp theo tên, giá, trạng thái. |
| F16 | Chi tiết/thông số | products | Đủ | technical_specs, description, warranty_months. |
| F17 | Chọn linh kiện Build PC | pc_builds, pc_build_items, products | Đủ cơ bản | component_type giới hạn theo CHECK trong schema. |
| F18 | Tính giá/tương thích | pc_builds, pc_build_items, products.technical_specs | Một phần | Có component_type và technical_specs dạng text; chưa có cột socket/chuẩn RAM cấu trúc. |
| F19 | CRUD khách hàng | customers | Đủ | Khách cá nhân/doanh nghiệp. |
| F20 | Lịch sử mua | sales_orders, sales_order_items, customers | Đủ | Truy vấn theo customer_id. |
| F21 | Giỏ hàng | Java memory/UI | Không cần bảng riêng | Lưu tạm trên ứng dụng, ghi DB khi tạo đơn. |
| F22 | Tạo đơn hàng | sales_orders, sales_order_items, inventory | Đủ cơ bản | Cần transaction SQL để lưu đơn và trừ tồn nguyên tử. |
| F23 | Trạng thái đơn | sales_orders.order_status | Đủ | PENDING, DELIVERING, COMPLETED, CANCELLED. |
| F24 | Thanh toán mô phỏng | sales_orders.payment_method, payment_status | Một phần | Có phương thức và trạng thái trên đơn; không có bảng lịch sử nhiều lần thanh toán. |
| F25 | Xem/in hóa đơn | sales_orders, sales_order_items, customers | Đủ dạng hóa đơn bán hàng | Không có bảng invoice riêng; dựng/in từ đơn và chi tiết. |
| F26 | Áp mã giảm giá | promotions, sales_orders.promotion_id | Đủ cơ bản | Có code, kiểu/giá trị giảm, đơn tối thiểu, giảm tối đa, thời hạn. |
| F27 | Tra cứu đơn | sales_orders, customers | Đủ | Tra theo order_code và thông tin khách hàng. |
| F28 | Xem sản phẩm khuyến mãi | promotions, products | Một phần | Không có bảng liên kết promotion với product/category; không thể phân loại chính xác sản phẩm áp dụng. |
| F29 | CRUD nhà cung cấp | suppliers | Đủ | Có trạng thái và thông tin liên hệ. |
| F30 | Tạo phiếu nhập nháp | purchase_receipts, purchase_receipt_items | Đủ | Phiếu DRAFT và dòng hàng. |
| F31 | Xác nhận nhập kho | purchase_receipts, purchase_receipt_items, inventory | Đủ cập nhật tồn; thiếu ledger | Cập nhật receipt status và inventory; không lưu dòng lịch sử kho độc lập. |
| F32 | Tồn kho theo cửa hàng | inventory, stores, products | Đủ | Unique theo store_id + product_id. |
| F33 | Điều chỉnh tồn kho | inventory | Một phần | Có thể cập nhật quantity nhưng không có cột lý do/người điều chỉnh hoặc bảng audit. |
| F34 | Lịch sử nhập/xuất | purchase_receipts, purchase_receipt_items, sales_orders, sales_order_items | Một phần | Có thể truy xuất nhập và bán; không có bảng stock_transactions cho điều chỉnh hoặc ledger tổng hợp. |
| F35 | Cảnh báo tồn thấp | inventory.warning_threshold | Đủ | So sánh quantity với warning_threshold. |
| F36 | Kiểm tra tồn khi bán | inventory, sales_orders, sales_order_items | Đủ ở nghiệp vụ | Cần transaction và khóa phù hợp khi trừ tồn; không có stock_transactions. |
| F37 | Tạo bảo hành | warranty_cards, sales_order_items | Đủ cơ bản | Thẻ bảo hành liên kết order_item_id. |
| F38 | Tra cứu/cập nhật bảo hành | warranty_cards | Đủ | Theo warranty_code hoặc serial_number. |
| F39 | Tạo yêu cầu đổi trả | return_requests, sales_orders, customers | Một phần | Có liên kết đơn và khách; không xác định được dòng sản phẩm trả vì thiếu return_items/order_item_id. |
| F40 | Duyệt/từ chối đổi trả | return_requests, inventory | Một phần | Có status; thiếu chi tiết sản phẩm trả để hoàn kho chính xác. |
| F41 | Ticket hỗ trợ/khiếu nại | Chưa có bảng phù hợp | Chưa hỗ trợ lưu DB | Schema không có service_tickets/support_tickets. |
| F42 | Báo cáo doanh thu | sales_orders, sales_order_items | Đủ cơ bản | Lọc trạng thái và thời gian. |
| F43 | Báo cáo tồn/bán chạy | inventory, sales_order_items, products | Đủ | Tổng hợp từ tồn và dòng đơn bán. |
| F44 | Xuất CSV | Kết quả truy vấn | Không cần bảng riêng | Xuất kết quả báo cáo ra CSV UTF-8. |
| F45 | Thông tin cửa hàng/chính sách | stores + Resources/static content | Một phần | stores có địa chỉ/điện thoại; không có bảng nội dung chính sách. |
| F46 | Quản lý chương trình khuyến mãi | promotions | Đủ | Liệt kê/tìm/lọc/tạo/sửa/bật tắt chương trình. |
| F47 | Quản lý mã voucher | promotions, UX_promotions_promotion_code | Đủ cơ bản | promotion_code có filtered unique index; chưa có giới hạn số lượt dùng hoặc lịch sử sử dụng. |

## Các khoảng trống quan trọng của schema
- **Lịch sử kho:** không có `stock_transactions`; có thể cập nhật `inventory`, đọc phiếu nhập và đơn bán, nhưng không có audit đầy đủ cho từng lần điều chỉnh tồn.
- **Đổi trả:** `return_requests` chỉ lưu yêu cầu ở cấp đơn; không có `return_items` hoặc `order_item_id`, nên không xác định được chính xác sản phẩm/dòng hàng trả.
- **Hỗ trợ:** không có bảng `service_tickets`/`support_tickets`.
- **Khuyến mãi theo sản phẩm:** `promotions` không có bảng nối sản phẩm/danh mục áp dụng.
- **Thanh toán:** `payment_method` và `payment_status` nằm trực tiếp trên `sales_orders`; không có lịch sử payment tách biệt.
- **Đăng nhập:** 8 nhân viên seed đều có `password_hash = NULL`; không có mật khẩu demo hợp lệ trong SQL.
- **Build PC:** thông số tương thích như socket/mainboard/RAM chưa được cấu trúc thành cột riêng, nên chỉ kiểm tra cơ bản dựa vào `technical_specs` hoặc quy tắc do nhóm viết.

## Khuyến nghị phạm vi mà không sửa schema chính thức
1. F33: cho phép sửa tồn nhưng thông báo rõ không lưu lịch sử lý do trong phiên bản hiện tại; hoặc bỏ phần lịch sử khỏi tiêu chí nghiệm thu.
2. F34: báo cáo lịch sử nhập từ `purchase_receipts` và bán từ `sales_orders`, ghi rõ chưa bao gồm điều chỉnh thủ công.
3. F39–F40: tiếp nhận/duyệt yêu cầu theo đơn hàng, không mô phỏng hoàn kho theo từng sản phẩm khi chưa có bảng chi tiết trả hàng.
4. F41: làm trang liên hệ/biểu mẫu phản hồi dạng tĩnh hoặc không lưu ticket; muốn lưu ticket cần được nhóm cho phép mở rộng schema.
5. F28: hiển thị danh sách khuyến mãi toàn cửa hàng, không gắn tùy tiện vào SKU khi chưa có rule áp dụng sản phẩm.
