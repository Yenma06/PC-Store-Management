# PC Store Management – Java Swing / NetBeans / SQL Server

## Định hướng sản phẩm

PC STORE là ứng dụng desktop Java Swing mô phỏng một cửa hàng máy tính trực tuyến với hai khu vực:

- **Khách hàng:** đăng ký/đăng nhập, xem sản phẩm, tìm kiếm/lọc, Build PC, giỏ hàng, đặt mua, xem đơn, hồ sơ, tra cứu bảo hành và gửi yêu cầu đổi trả.
- **Nhân viên:** quản lý sản phẩm/khách hàng, bán hàng POS, quản lý đơn, kho, nhà cung cấp, nhập hàng, khuyến mãi, hậu mãi và báo cáo.

Đây là ứng dụng desktop Swing, không phải website chạy trong trình duyệt. Giao diện khách hàng có trải nghiệm cửa hàng thương mại điện tử theo cảm hứng chung từ HACOM nhưng dùng thương hiệu PC STORE riêng.

## Kiến trúc giao diện

Một cửa sổ xác thực chung điều hướng đến hai JFrame độc lập:

1. `LoginForm` – chọn loại tài khoản Nhân viên/Khách hàng; đăng nhập; đăng ký chỉ dành cho khách.
2. `MainForm` – giao diện quản lý nhân viên hiện tại, giữ sidebar và header.
3. `CustomerMainForm` – giao diện cửa hàng khách hàng, có tìm kiếm, điều hướng danh mục, tài khoản, giỏ hàng và workspace.

**Không gộp hai giao diện vào một MainForm.** M1 sở hữu hai JFrame shell và route registration. M2–M5 chỉ tạo JPanel/JDialog của module mình.

## Công nghệ

Java 17 · Apache NetBeans Swing GUI Builder · Maven · Microsoft SQL Server 2019+ · Microsoft JDBC Driver `13.6.2.jre11` · GitHub · Google Stitch làm hình tham chiếu.

## Mở project

1. NetBeans → File → Open Project → chọn thư mục có `pom.xml`.
2. Resolve/Reload Maven dependencies nếu được hỏi.
3. Chạy `com.pcstore.Main` để mở `LoginForm`. Sau xác thực, chuyển đến MainForm hoặc CustomerMainForm.

## Database

Schema gốc có 17 bảng. Để hỗ trợ tài khoản khách và đơn online, chạy theo thứ tự:

1. `Database/pc_store_management_sqlserver.sql`
2. `Database/pc_store_management_hacom_seed_sqlserver.sql`
3. `Database/02_customer_storefront_migration.sql`

**Cảnh báo:** schema gốc DROP database cùng tên trước khi tạo lại. Chỉ chạy trên DB mới hoặc sau khi backup. Migration số 02 là additive, không DROP database; nó thêm `customer_accounts` và trường phục vụ đơn online/cấu hình PC của khách.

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

Mục tiêu mới: **49 màn hình/cửa sổ = 47 GUI Builder Forms + 2 JFrame source-managed**. Phân bổ: M1 11, M2 10, M3 12, M4 6, M5 10. Chi tiết: `docs/README_MEMBER_GUIDE.md`.

## Stitch

Cùng một project Stitch, desktop 1440×900. Giữ riêng app shell nhân viên và storefront khách hàng. Stitch chỉ làm mẫu tham chiếu; không đưa HTML/React xuất ra vào source Java. Xem `stitch/STITCH_PROMPTS.md` và `stitch/PROMPT_INDEX_BY_MEMBER.md`.

## Quy tắc làm việc

- Mỗi member chỉ sửa file được giao; không sửa MainForm/CustomerMainForm ngoài M1.
- Không sửa `pom.xml` hoặc schema gốc nếu chưa thống nhất.
- Commit cả .java và .form.
- Tạo branch riêng và PR vào develop.
- M4 là owner duy nhất của UPDATE inventory; M5 là owner duy nhất của voucher validation; M3 gọi API của hai module đó.
- Chạy `mvn --batch-mode clean verify` trước PR.
