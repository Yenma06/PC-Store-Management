# PC Store Management – Java Swing / NetBeans / SQL Server

## Định hướng sản phẩm

PC STORE là ứng dụng desktop Java Swing mô phỏng một cửa hàng máy tính với hai khu vực:

- **Khách hàng:** đăng ký/đăng nhập, xem sản phẩm, tìm kiếm/lọc, Build PC, giỏ hàng, đặt mua, xem đơn, hồ sơ, tra cứu bảo hành và gửi yêu cầu đổi trả.
- **Nhân viên:** quản lý sản phẩm/khách hàng, bán hàng POS, quản lý đơn, kho, nhà cung cấp, nhập hàng, khuyến mãi, hậu mãi và báo cáo.

Đây là ứng dụng desktop Swing, không phải website chạy trong trình duyệt.

## Kiến trúc giao diện

Một cửa sổ xác thực chung điều hướng đến hai JFrame độc lập:

1. `LoginForm` – chọn loại tài khoản Nhân viên/Khách hàng; đăng nhập; đăng ký chỉ dành cho khách.
2. `MainForm` – giao diện quản lý nhân viên, giữ sidebar và header.
3. `CustomerMainForm` – giao diện cửa hàng khách hàng, có tìm kiếm, điều hướng danh mục, tài khoản, giỏ hàng và workspace.

**Không gộp hai giao diện vào một MainForm.** M1 sở hữu hai JFrame shell và route registration. M2–M5 chỉ tạo JPanel/JDialog của module mình.

## Công nghệ

Java 17 · Apache NetBeans Swing GUI Builder · Maven · Microsoft SQL Server 2019+ · Microsoft JDBC Driver `13.6.2.jre11` · GitHub · Google Stitch làm hình tham chiếu.

## Mở project

1. NetBeans → File → Open Project → chọn thư mục có `pom.xml`.
2. Resolve/Reload Maven dependencies nếu được hỏi.
3. Chạy `com.pcstore.Main` để mở LoginForm. Sau xác thực, chuyển đến MainForm hoặc CustomerMainForm.

## Database

Chạy theo thứ tự:

1. `Database/pc_store_management_sqlserver.sql` – schema gốc (17 bảng).
2. `Database/pc_store_management_hacom_seed_sqlserver.sql` – dữ liệu mẫu.
3. `Database/02_customer_storefront_migration.sql` – credential khách và đơn online (sau migration có 18 bảng).
4. `Database/03_verify_seed.sql` – kiểm tra schema/seed/migration.

**Cảnh báo:** schema gốc DROP database cùng tên trước khi tạo lại. Chỉ chạy trên DB mới hoặc sau khi backup. Migration số 02 không DROP database nhưng vẫn phải kiểm tra trên SQL Server test trước khi dùng dữ liệu thật.

Xem `docs/SQL_DATABASE_AUDIT.md` và `docs/CUSTOMER_STOREFRONT_ARCHITECTURE.md`.

## Cấu trúc source

`src/main/java/com/pcstore/` có config, dao, model, service và ui. UI gồm `main`, `auth`, `storefront` cùng các module dashboard, employee, product, pcbuilder, customer, sales, inventory, supplier, promotion, aftersales và report.

GUI Builder Form có cặp `.java` + `.form`. MainForm và CustomerMainForm là source-managed, không mở Design.

## Phân công

| Thành viên | Phạm vi |
|---|---|
| M1 – L | Login/đăng ký, session, hai shell, trang chủ và hồ sơ khách, Dashboard, nhân viên (11 mục) |
| M2 – Hoàn | Sản phẩm, danh mục, Build PC; catalog/chi tiết phía khách (10 mục) |
| M3 – Trang | Khách hàng nội bộ, POS, đơn hàng; giỏ hàng/checkout/lịch sử đơn khách (12 mục) |
| M4 – Hải | Kho, nhà cung cấp, nhập hàng và toàn bộ xử lý tồn kho (6 mục) |
| M5 – Phước | Khuyến mãi/voucher, bảo hành, đổi trả, báo cáo; màn hình khách liên quan (10 mục) |

Mục tiêu: **49 màn hình/cửa sổ = 47 GUI Builder Forms + 2 JFrame source-managed**. Chi tiết ở `docs/README_MEMBER_GUIDE.md`.

## Hợp đồng tích hợp nền

Nhánh sửa tiền bàn giao chuẩn hóa sẵn:
- M1 gọi M2 qua `ProductService.featuredProducts(limit)`; M3 đọc lại giá qua `ProductService.sellingPriceForOrder(connection, productId)`.
- M2/M3 đọc tồn theo chi nhánh qua `InventoryService.availableQuantity(storeId, productId)`.
- M3 ghi đơn qua SalesService; gọi M5 `PromotionService.validateForCheckout(connection, promotionCode, subtotal)` và M4 `decrementForSale(connection, storeId, productId, quantity)` trong cùng transaction. Server tự tính lại tiền, không tin tổng do giao diện gửi lên.
- POS có employeeId; đơn CUSTOMER có employeeId=null, customerId và recipient fields bắt buộc.
- SalesOrderDAO không loại đơn online do employee null.

Đọc `docs/INTEGRATION_CONTRACT.md` trước khi code.

## Stitch

Cùng một project Stitch, desktop 1440×900. Giữ riêng app shell nhân viên và storefront khách hàng. Stitch chỉ làm mẫu tham chiếu; không đưa HTML/React xuất ra vào source Java. Xem `stitch/STITCH_PROMPTS.md` và `stitch/PROMPT_INDEX_BY_MEMBER.md`.

## Quy tắc làm việc

- Mỗi member chỉ sửa file được giao; không sửa MainForm/CustomerMainForm ngoài M1.
- Không sửa `pom.xml` hoặc schema gốc nếu chưa thống nhất.
- Commit cả .java và .form.
- Tạo branch riêng từ develop và PR vào develop; không push thẳng main/develop.
- M4 là owner duy nhất của inventory writes; M5 là owner duy nhất của voucher validation; M3 gọi API của hai module đó.
- Chạy `mvn --batch-mode clean verify` trước PR.
