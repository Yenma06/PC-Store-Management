# PC Store Management – Java Swing / NetBeans / SQL Server

## Trạng thái

- Đã có Maven project và điểm chạy `com.pcstore.Main`.
- Đã có `MainForm` hoạt động với Sidebar cố định, Header cố định và CardLayout chuyển 14 trang.
- 35 Form GUI Builder gồm 1 LoginForm (JFrame), 14 JPanel và 20 JDialog; cộng MainForm source-managed là 36 Form mục tiêu theo bảng phân công.
- Đã có kết nối SQL Server qua JDBC, file cấu hình mẫu, class kiểm tra kết nối, DAO đọc dữ liệu, model cơ bản và service khởi đầu (bao gồm transaction tạo đơn bán).

## Công nghệ

- Java 17
- Apache NetBeans + Swing GUI Builder
- Maven
- Microsoft SQL Server 2019+
- Microsoft JDBC Driver `13.6.2.jre11`
- GitHub
- Google Stitch để tạo hình tham chiếu giao diện

Microsoft JDBC Driver `13.6.2.jre11` là artifact cho Java 11 trở lên theo tài liệu Microsoft: https://learn.microsoft.com/en-us/sql/connect/jdbc/using-the-jdbc-driver

## Mở project

1. Giải nén project hoặc clone repository.
2. Mở NetBeans → File → Open Project → chọn thư mục chứa `pom.xml`.
3. Nếu NetBeans hỏi tải Maven dependencies, chọn Resolve/Reload Project.
4. Chạy `com.pcstore.Main` để mở MainForm. MainForm chạy ở chế độ thiết kế, không yêu cầu SQL Server để mở khung UI.

## Kết nối SQL Server

1. Chạy `Database/pc_store_management_sqlserver.sql` trên môi trường mới hoặc database đã sao lưu. **Script này DROP rồi tạo lại database cùng tên.**
2. Chạy `Database/pc_store_management_hacom_seed_sqlserver.sql`.
3. Copy `Properties/db.properties.example` thành `Properties/db.properties`.
4. Sửa `db.url`, `db.user`, `db.password` theo SQL Server cục bộ.
5. Trong NetBeans, Run File class `com.pcstore.config.DatabaseConnectionTest`.

Không commit `Properties/db.properties` hoặc mật khẩu thật.

## Cấu trúc mã nguồn

```text
src/main/java/com/pcstore/
├── Main.java
├── config/             # DBConnection, AppSession, DB test
├── dao/                # JdbcExecutor và DAO truy vấn SQL
├── model/              # Product, Customer, CartItem, InvoiceData...
├── service/            # Luật nghiệp vụ, transaction, voucher, password hash
└── ui/
    ├── main/           # MainForm – chỉ M1 sửa
    ├── auth/            # LoginForm – M1
    ├── dashboard/       # DashboardPanel – M1
    ├── employee/        # EmployeeManagementPanel – M1
    ├── product/         # ProductManagementPanel, CatalogManagementPanel – M2
    ├── pcbuilder/       # PCBuilderPanel – M2
    ├── customer/        # CustomerManagementPanel – M3
    ├── sales/           # SalesPanel, OrderManagementPanel – M3
    ├── inventory/       # InventoryPanel – M4
    ├── supplier/        # SupplierImportPanel – M4
    ├── promotion/       # PromotionManagementPanel – M5
    ├── aftersales/      # WarrantyReturnPanel – M5
    └── report/          # ReportsPanel – M5
```

Mỗi JPanel/JDialog thiết kế trong NetBeans có hai file cùng tên: `.java` và `.form`. Luôn commit cả hai.

## Tìm đúng tệp cần thiết kế

Mở `docs/README_MEMBER_GUIDE.md` hoặc `docs/FORM_DIRECTORY_MAP.md`. Từng thành viên có danh sách chính xác tên class, package và đường dẫn file. Các thư mục `Form-*` ở cấp root chỉ để đọc hướng dẫn và lưu ảnh Stitch; file Java thật luôn ở `src/main/java`.

## Phân chia quyền sở hữu

- M1: `ui/main`, `ui/auth`, `ui/dashboard`, `ui/employee`, `config/AppSession`, `ui/theme`.
- M2: `ui/product`, `ui/pcbuilder`, DAO liên quan sản phẩm và cấu hình PC.
- M3: `ui/customer`, `ui/sales`, DAO khách hàng/đơn hàng.
- M4: `ui/inventory`, `ui/supplier`, DAO kho/nhập hàng.
- M5: `ui/promotion`, `ui/aftersales`, `ui/report`, DAO hậu mãi/báo cáo.

Không sửa `MainForm.java` nếu không phải M1. M2–M5 không tạo JFrame mới cho mỗi trang; chỉ thiết kế JPanel/JDialog trong package được giao.

## Chuyển trang và mở dialog

- Sidebar gọi `MainForm.showPage("products")` hoặc các key tương ứng.
- Module pages được chứa trong `CardLayout`; Sidebar/Header không bị tạo lại khi chuyển trang.
- Một JDialog được mở từ JPanel bằng: `new CheckoutDialog(SwingUtilities.getWindowAncestor(this)).setVisible(true);`.
- Các JPanel đã có helper mở dialog ví dụ như `openCheckoutDialog()` hoặc `openProductForm()`; thêm nút trong Design rồi gắn sự kiện gọi helper đó.

## Quy tắc NetBeans GUI Builder

- Mở Java Form từ Projects/Source Packages và chọn tab Design.
- Không xóa file `.form`.
- Không sửa thủ công code trong `initComponents()`.
- Không sửa MainForm bằng GUI Builder; MainForm được quản lý bằng source để giữ ổn định CardLayout và route menu.
- Khi thêm component vào JPanel/JDialog, NetBeans tự cập nhật cả `.java` và `.form`.

## Kiểm thử biên dịch

Từ terminal tại thư mục có `pom.xml`:

```bash
mvn clean compile
mvn exec:java
```

Kiểm tra DB trong NetBeans bằng Run File `DatabaseConnectionTest.java`.

