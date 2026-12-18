# PC STORE MANAGEMENT

Ứng dụng quản lý cửa hàng máy tính xây dựng bằng **Java 17 + Swing + NetBeans GUI Builder + Maven + Microsoft SQL Server**. Giao diện có hai khu vực độc lập: khách hàng mua sắm và nhân viên quản trị cửa hàng.

> Đây là ứng dụng desktop Java Swing, không phải website React chạy trên trình duyệt. Google Stitch chỉ dùng để tham khảo thiết kế; giao diện thực tế được dựng bằng Java Swing trong NetBeans.

---

## 1. Bắt đầu nhanh

### 1.1. Công cụ cần cài

- JDK 17.
- Apache NetBeans có hỗ trợ Java và Swing GUI Builder.
- Git.
- Microsoft SQL Server 2019+ và SQL Server Management Studio (SSMS).
- Maven (NetBeans có thể sử dụng Maven đi kèm/cấu hình sẵn).

### 1.2. Lấy đúng mã nguồn mới nhất

Mọi thành viên làm trên nhánh tích hợp **develop**, không làm trực tiếp trên **main**.

Nếu chưa có project trên máy:

~~~bash
git clone https://github.com/Yenma06/PC-Store-Management.git
cd PC-Store-Management
git switch develop
git pull origin develop
~~~

Nếu đã clone trước đó:

~~~bash
git fetch origin
git switch develop
git pull origin develop
~~~

Mỗi người tạo branch cá nhân từ develop theo tên trong mục [Phân công M1–M5](#7-phân-công-và-file-của-từng-thành-viên).

### 1.3. Mở project trong NetBeans

1. Mở **Apache NetBeans**.
2. Chọn **File → Open Project...**.
3. Chọn thư mục PC-Store-Management (thư mục chứa file pom.xml).
4. Chọn **Open Project**.
5. Nếu NetBeans hỏi tải thư viện, chọn **Resolve/Reload** hoặc **Reload Project** để Maven tải dependencies.
6. Đợi project hết trạng thái đang tải; kiểm tra mục **Projects** đã hiện project PC Store Management.

Không mở riêng từng file Java làm project. Phải mở thư mục gốc có pom.xml.

---

## 2. Cấu hình và kiểm tra SQL Server

### 2.1. Tạo database theo đúng thứ tự

Mở SSMS, kết nối SQL Server, chọn **File → Open → File** hoặc kéo thả các file SQL vào SSMS. Chạy lần lượt:

| Thứ tự | File | Tác dụng |
|---|---|---|
| 1 | Database/pc_store_management_sqlserver.sql | Tạo database và 17 bảng nền |
| 2 | Database/pc_store_management_hacom_seed_sqlserver.sql | Nạp dữ liệu mẫu |
| 3 | Database/02_customer_storefront_migration.sql | Thêm tài khoản khách và dữ liệu đơn online; sau migration có 18 bảng |
| 4 | Database/03_verify_seed.sql | Kiểm tra seed, migration, cột và constraint |

**Cảnh báo:** file schema ở bước 1 có thao tác DROP database cùng tên trước khi tạo lại. Chỉ chạy trên database mới hoặc sau khi đã backup dữ liệu. Không chạy lại bước 1 trên CSDL đang sử dụng chỉ để sửa lỗi kết nối.

### 2.2. Cấu hình tài khoản kết nối

1. Mở thư mục Properties ở gốc project.
2. Nếu chưa có Properties/db.properties, ứng dụng tự sao chép db.properties.example thành db.properties.
3. Mặc định file mẫu dùng **Windows Authentication**. Giữ `db.authentication=windows` và cấu hình JDBC URL đúng với máy SQL Server.
4. Maven tải DLL xác thực tương ứng JDK x64/x86 và chép vào `target/native` trong bước `process-resources`. Có thể chạy riêng:

~~~bash
mvn process-resources
~~~

Nếu SQL Server của bạn dùng **SQL Server Authentication**, đổi cấu hình local như sau:

~~~properties
db.authentication=sql
db.url=jdbc:sqlserver://localhost:1433;databaseName=pc_store_management;encrypt=true;trustServerCertificate=true;loginTimeout=10
db.user=TEN_DANG_NHAP_SQL
db.password=MAT_KHAU_SQL
~~~

Chế độ SQL Authentication yêu cầu SQL Server đã bật Mixed Mode và tài khoản có quyền vào database. Nếu dùng Windows Authentication, không cần điền `db.user`/`db.password`.

- Nếu dùng SQL Server Express named instance, xem mẫu URL đã comment trong file db.properties.example.
- Không commit hoặc gửi file Properties/db.properties lên GitHub. File này đã được .gitignore loại trừ.
- Lớp kết nối trung tâm: src/main/java/com/pcstore/config/DatabaseConnection.java.

### 2.3. Kiểm tra kết nối

Trong NetBeans:

1. Mở **Projects → Source Packages → com.pcstore → config**.
2. Mở file DatabaseConnectionTest.java.
3. Nhấn chuột phải file → **Run File** (hoặc mở file rồi nhấn biểu tượng Run File).
4. Xem cửa sổ **Output**. Kết nối thành công sẽ in tên database và số bảng/số sản phẩm/số nhân viên.

Nếu báo thiếu Properties/db.properties, kiểm tra lại bước 2.2. Nếu lỗi login/port/instance, kiểm tra SQL Server service, TCP/IP, tên instance, port, username và password.

---

## 3. Chạy ứng dụng

### Cách 1 – NetBeans

1. Trong cửa sổ **Projects**, chọn project PC Store Management.
2. Nhấn chuột phải tên project.
3. Chọn **Clean and Build**.
4. Nếu Build thành công, nhấn chuột phải project → **Run**.
5. Ứng dụng chạy từ com.pcstore.Main và mở LoginForm.

### Cách 2 – Terminal tại thư mục có pom.xml

~~~bash
mvn --batch-mode clean verify
mvn process-resources exec:java
~~~

Lệnh đầu kiểm tra biên dịch/test Maven. Lệnh thứ hai chạy ứng dụng desktop.

**Lưu ý trạng thái hiện tại:** LoginForm và các Form nghiệp vụ là khung để các thành viên hoàn thiện theo phân công. Không xem việc cửa sổ mở được là bằng chứng các luồng đăng nhập/CRUD/checkout đã hoàn tất.

---

## 4. Cách mở và thiết kế Form trong NetBeans GUI Builder

Tất cả các Form nghiệp vụ đã có sẵn class và đường dẫn. Thành viên **mở Form được giao**, không tạo thêm Form trùng tên.

### 4.1. Mở Form có sẵn để thiết kế

Ví dụ muốn mở ProductManagementPanel của M2:

1. Trong **Projects**, mở lần lượt:
   - **Source Packages**
   - com.pcstore
   - ui
   - product
2. Tìm ProductManagementPanel.java.
3. Nhấn đúp file ProductManagementPanel.java.
4. Ở phía trên vùng soạn thảo, chọn tab **Design** (tab còn lại là **Source**).
5. Khi ở Design, mở cửa sổ **Palette** nếu chưa thấy bằng **Window → IDE Tools → Palette** (tên menu có thể khác nhẹ theo phiên bản NetBeans).
6. Kéo component từ Palette vào form: **Panel, Label, Button, Text Field, Combo Box, Table, Scroll Pane, Tabbed Pane**.
7. Chọn component rồi chỉnh tên/thuộc tính trong cửa sổ **Properties**.
8. Nhấn **Ctrl + S** để lưu.

Nếu double-click không mở được Design, mở file .java trước rồi chọn tab **Design**. Không xóa hoặc viết đè vùng có chú thích GEN-BEGIN / GEN-END bằng cách sửa Source thủ công.

### 4.2. Thiết kế JPanel hay JDialog?

- File kết thúc bằng Panel.java là **JPanel Form**: nội dung nằm trong vùng trung tâm của MainForm hoặc CustomerMainForm. Không tự tạo sidebar/header lần nữa.
- File kết thúc bằng Dialog.java là **JDialog Form**: cửa sổ con bật lên khi người dùng bấm Thêm, Sửa, Chi tiết, Thanh toán... Không vẽ sidebar/header của cửa sổ chính vào dialog.
- MainForm.java và CustomerMainForm.java hiện là **JFrame GUI Builder**: mở file .java rồi chọn tab Design để chỉnh sidebar/header/navigation và các panel khung. Phần điều hướng, đăng ký route, CardLayout nạp trang và xử lý sự kiện vẫn nằm trong Source; không sửa thủ công vùng initComponents/GEN-BEGIN/GEN-END.

**Ngoại lệ cần biết cho M1:** StoreHomePanel.java hiện dựng nội dung trang chủ bằng Java code trong các hàm buildHomeContent(), buildHero(), buildCategorySection()... File .form của nó chỉ chứa JPanel gốc. Muốn thay đổi nội dung trang chủ hiện tại, mở **Source** và sửa phần code do M1 sở hữu; không kéo thả trong tab Design rồi kỳ vọng thay đổi banner/danh mục/sản phẩm.

### 4.3. Khi nào mới tạo Form mới?

Hiện tại repository đã có đủ 47 cặp .java + .form; không tạo Form mới chỉ vì chưa có giao diện.

Chỉ khi M1 xác nhận một Form thật sự bị thiếu:
1. Chuột phải đúng package trong **Source Packages**.
2. Chọn **New → Other...**.
3. Chọn **Swing GUI Forms**.
4. Chọn **JPanel Form** hoặc **JDialog Form** theo loại màn hình.
5. Đặt đúng class name và package theo docs/FORM_DIRECTORY_MAP.md.
6. Kiểm tra không có class cùng tên trước khi nhấn **Finish**.

---

## 5. Cấu trúc thư mục cần biết

~~~text
PC-Store-Management/
├── Database/                 # SQL schema, seed, migration, verify
├── Properties/               # db.properties.example; local db.properties không commit
├── Resources/Stitch/         # ảnh tham chiếu giao diện theo M1–M5
├── docs/                     # phân công, kiến trúc, SQL mapping, API contract
├── stitch/                   # prompt Stitch và sơ đồ phân bổ màn hình
├── src/main/java/com/pcstore/
│   ├── config/               # AppSession, DatabaseConnection
│   ├── dao/                  # truy vấn dữ liệu SQL
│   ├── model/                # DTO/model dùng chung
│   ├── service/               # nghiệp vụ và API giữa các module
│   └── ui/
│       ├── auth/             # LoginForm
│       ├── main/             # MainForm, CustomerMainForm
│       ├── dashboard/
│       ├── employee/
│       ├── dialog/
│       ├── product/
│       ├── pcbuilder/
│       ├── customer/
│       ├── sales/
│       ├── inventory/
│       ├── supplier/
│       ├── promotion/
│       ├── aftersales/
│       ├── report/
│       └── storefront/       # các Form phía khách hàng
└── pom.xml
~~~

Bản đồ class và đường dẫn đầy đủ: [docs/FORM_DIRECTORY_MAP.md](docs/FORM_DIRECTORY_MAP.md).

---

## 6. Quy tắc thiết kế giao diện

- Thiết kế theo PC desktop, tham chiếu 1440×900; dùng tiếng Việt có dấu.
- Giữ PC STORE navy/blue/white design system.
- JPanel chỉ thiết kế workspace; không vẽ lại sidebar/header của MainForm hoặc header/navigation của CustomerMainForm.
- JDialog không chứa shell của cửa sổ cha.
- Nhân viên dùng MainForm với sidebar trái; khách hàng dùng CustomerMainForm với header cửa hàng và navigation ngang.
- Dùng Stitch làm ảnh tham chiếu. Không đưa HTML/React do Stitch sinh ra vào project Java.
- Sau khi dựng Form bằng NetBeans, lưu ảnh tham chiếu vào Resources/Stitch/M1 đến M5 tương ứng nếu nhóm cần lưu ảnh.
- Không tự thêm các field/table SQL không có trong schema.

Prompt Stitch theo từng màn hình: [stitch/STITCH_PROMPTS.md](stitch/STITCH_PROMPTS.md).
Sơ đồ 2 cột khách/nhân viên, 5 hàng M1–M5: [stitch/PROMPT_INDEX_BY_MEMBER.md](stitch/PROMPT_INDEX_BY_MEMBER.md).

---

## 7. Phân công và file của từng thành viên

Tổng cộng **49 mục tiêu = 49 cặp .java + .form**. MainForm và CustomerMainForm đã được chuyển thành JFrame GUI Builder; StoreHomePanel vẫn dựng nội dung các section bằng Java Source. Mỗi Form chỉ có một owner. Mỗi thành viên chỉ thiết kế và triển khai file được giao.

| Thành viên | Số mục tiêu | Branch gợi ý | Phạm vi |
|---|---:|---|---|
| M1 – L | 11 | feature/member1-auth-shell | Đăng nhập, session, hai shell, trang chủ/hồ sơ khách, Dashboard, nhân viên |
| M2 – Hoàn | 10 | feature/member2-products-storefront | Sản phẩm, catalog, Build PC, catalog/chi tiết khách |
| M3 – Trang | 12 | feature/member3-customer-sales | Khách nội bộ, POS, đơn hàng, giỏ hàng/checkout/lịch sử đơn khách |
| M4 – Hải | 6 | feature/member4-inventory | Kho, tồn kho, lịch sử, nhà cung cấp, nhập hàng |
| M5 – Phước | 10 | feature/member5-promotion-aftersales | Khuyến mãi/voucher, bảo hành/đổi trả, báo cáo |

### M1 – L: xác thực, hai giao diện và quản trị nhân viên (11)

Trong NetBeans mở **Source Packages → com.pcstore → ui**, sau đó:

| Class cần làm | Package trong NetBeans | File cần mở |
|---|---|---|
| LoginForm | auth | auth/LoginForm.java + LoginForm.form |
| MainForm (GUI Builder JFrame) | main | main/MainForm.java + main/MainForm.form |
| CustomerMainForm (GUI Builder JFrame) | main | main/CustomerMainForm.java + main/CustomerMainForm.form |
| DashboardPanel | dashboard | dashboard/DashboardPanel.java |
| EmployeeManagementPanel | employee | employee/EmployeeManagementPanel.java |
| EmployeeFormDialog | employee → dialog | employee/dialog/EmployeeFormDialog.java |
| AccountInfoDialog | dialog | dialog/AccountInfoDialog.java |
| ChangePasswordDialog | dialog | dialog/ChangePasswordDialog.java |
| StoreInfoDialog | dialog | dialog/StoreInfoDialog.java |
| StoreHomePanel | storefront | storefront/StoreHomePanel.java |
| CustomerProfilePanel | storefront | storefront/CustomerProfilePanel.java |

**M1 bấm ở đâu:** LoginForm, MainForm, CustomerMainForm, DashboardPanel, EmployeeManagementPanel, EmployeeFormDialog, AccountInfoDialog, ChangePasswordDialog, StoreInfoDialog và CustomerProfilePanel: mở file .java → tab **Design**. Với MainForm/CustomerMainForm, dùng Design để chỉnh bố cục tĩnh; dùng Source để chỉnh route, CardLayout, dữ liệu tài khoản và sự kiện. StoreHomePanel: phần nội dung hiện dựng bằng code, làm ở tab **Source** như lưu ý mục 4.2.

### M2 – Hoàn: sản phẩm, catalog, Build PC (10)

Trong **Source Packages → com.pcstore → ui**:

| Class cần làm | Package | File cần mở |
|---|---|---|
| ProductManagementPanel | product | product/ProductManagementPanel.java |
| CatalogManagementPanel | product | product/CatalogManagementPanel.java |
| ProductFormDialog | product → dialog | product/dialog/ProductFormDialog.java |
| ProductDetailDialog | product → dialog | product/dialog/ProductDetailDialog.java |
| PCBuilderPanel | pcbuilder | pcbuilder/PCBuilderPanel.java |
| ComponentPickerDialog | pcbuilder → dialog | pcbuilder/dialog/ComponentPickerDialog.java |
| PCBuildSaveDialog | pcbuilder → dialog | pcbuilder/dialog/PCBuildSaveDialog.java |
| StoreCatalogPanel | storefront | storefront/StoreCatalogPanel.java |
| StoreProductDetailDialog | storefront | storefront/StoreProductDetailDialog.java |
| CustomerPCBuilderPanel | storefront | storefront/CustomerPCBuilderPanel.java |

Mở từng .java rồi chọn tab **Design**. Không tạo thêm StoreHomePanel; trang chủ thuộc M1. M2 sở hữu ProductDAO/ProductService, không cập nhật tồn kho trực tiếp.

### M3 – Trang: khách hàng nội bộ, POS và đơn online (12)

Trong **Source Packages → com.pcstore → ui**:

| Class cần làm | Package | File cần mở |
|---|---|---|
| CustomerManagementPanel | customer | customer/CustomerManagementPanel.java |
| CustomerFormDialog | customer → dialog | customer/dialog/CustomerFormDialog.java |
| CustomerHistoryDialog | customer → dialog | customer/dialog/CustomerHistoryDialog.java |
| SalesPanel | sales | sales/SalesPanel.java |
| CheckoutDialog | sales → dialog | sales/dialog/CheckoutDialog.java |
| InvoiceDialog | sales → dialog | sales/dialog/InvoiceDialog.java |
| OrderManagementPanel | sales | sales/OrderManagementPanel.java |
| OrderDetailDialog | sales → dialog | sales/dialog/OrderDetailDialog.java |
| CustomerCartPanel | storefront | storefront/CustomerCartPanel.java |
| CustomerCheckoutDialog | storefront | storefront/CustomerCheckoutDialog.java |
| CustomerOrderHistoryPanel | storefront | storefront/CustomerOrderHistoryPanel.java |
| CustomerOrderDetailDialog | storefront | storefront/CustomerOrderDetailDialog.java |

Mở từng .java rồi chọn tab **Design**. CustomerProfilePanel thuộc M1, không phải M3. Khi checkout, dùng SalesService/OrderDraft đã có; không tự UPDATE inventory hoặc tự tính voucher.

### M4 – Hải: kho, nhà cung cấp và nhập hàng (6)

Trong **Source Packages → com.pcstore → ui**:

| Class cần làm | Package | File cần mở |
|---|---|---|
| InventoryPanel | inventory | inventory/InventoryPanel.java |
| StockHistoryPanel | inventory | inventory/StockHistoryPanel.java |
| StockAdjustmentDialog | inventory → dialog | inventory/dialog/StockAdjustmentDialog.java |
| SupplierImportPanel | supplier | supplier/SupplierImportPanel.java |
| SupplierFormDialog | supplier → dialog | supplier/dialog/SupplierFormDialog.java |
| ImportReceiptDialog | supplier → dialog | supplier/dialog/ImportReceiptDialog.java |

Mở từng .java rồi chọn tab **Design**. M4 là owner duy nhất của mọi lệnh ghi vào bảng inventory; giữ nguyên API InventoryService để M2/M3 gọi.

### M5 – Phước: khuyến mãi, hậu mãi và báo cáo (10)

Trong **Source Packages → com.pcstore → ui**:

| Class cần làm | Package | File cần mở |
|---|---|---|
| PromotionManagementPanel | promotion | promotion/PromotionManagementPanel.java |
| PromotionFormDialog | promotion → dialog | promotion/dialog/PromotionFormDialog.java |
| WarrantyReturnPanel | aftersales | aftersales/WarrantyReturnPanel.java |
| WarrantyDetailDialog | aftersales → dialog | aftersales/dialog/WarrantyDetailDialog.java |
| ReturnRequestDialog | aftersales → dialog | aftersales/dialog/ReturnRequestDialog.java |
| ReturnDetailDialog | aftersales → dialog | aftersales/dialog/ReturnDetailDialog.java |
| ReportsPanel | report | report/ReportsPanel.java |
| CustomerPromotionPanel | storefront | storefront/CustomerPromotionPanel.java |
| CustomerWarrantyPanel | storefront | storefront/CustomerWarrantyPanel.java |
| CustomerReturnRequestDialog | storefront | storefront/CustomerReturnRequestDialog.java |

Mở từng .java rồi chọn tab **Design**. M5 sở hữu logic voucher và cung cấp PromotionService.validateForCheckout(...) cho M3.

---

## 8. Git: lưu bài và gửi cho M1 review

Sau khi thiết kế/xử lý chức năng:

1. Trong NetBeans, nhấn **Ctrl + S**.
2. Mở tab **Files** hoặc File Explorer để kiểm tra file thay đổi.
3. Với GUI Builder, phải có cả:
   - TênForm.java
   - TênForm.form
4. Commit ảnh Stitch nếu có vào Resources/Stitch/Mx/.
5. Push branch cá nhân lên GitHub.
6. Tạo Pull Request (PR) từ branch cá nhân vào **develop**, không vào main.
7. Ghi trong PR: Form đã làm, chức năng/API đã dùng, SQL/migration liên quan, cách kiểm thử.

Lệnh Git mẫu:

~~~bash
git status
# Ví dụ M2 stage package UI product của mình; thành viên khác thay bằng package được giao.
git add src/main/java/com/pcstore/ui/product/
# Chỉ stage DAO/Service nếu file đó thuộc ownership của bạn.
git add src/main/java/com/pcstore/dao/ProductDAO.java
git add src/main/java/com/pcstore/service/ProductService.java
git commit -m "feat(Mx): implement assigned module"
git push -u origin feature/memberX-module
~~~

Không dùng git add . nếu đang có file cấu hình SQL Server cá nhân hoặc file của thành viên khác.

Trước khi tạo PR, chạy:

~~~bash
mvn --batch-mode clean verify
~~~

Không push thẳng vào main hoặc develop. Không sửa file của owner khác. Nếu thiếu API hoặc cần sửa hợp đồng tích hợp, báo M1 để điều phối PR riêng.

---

## 9. Tài liệu tham chiếu

| Tài liệu | Dùng để |
|---|---|
| [docs/README_MEMBER_GUIDE.md](docs/README_MEMBER_GUIDE.md) | Nhiệm vụ và đường dẫn từng thành viên |
| [docs/FORM_DIRECTORY_MAP.md](docs/FORM_DIRECTORY_MAP.md) | Bản đồ 49 Form/class và loại Swing |
| [docs/INTEGRATION_CONTRACT.md](docs/INTEGRATION_CONTRACT.md) | API và ranh giới M1–M5 |
| [docs/FEATURE_SQL_MAPPING.md](docs/FEATURE_SQL_MAPPING.md) | Chức năng tương ứng bảng SQL |
| [docs/SQL_DATABASE_AUDIT.md](docs/SQL_DATABASE_AUDIT.md) | Thứ tự và giới hạn database |
| [docs/GITHUB_TEAM_WORKFLOW.md](docs/GITHUB_TEAM_WORKFLOW.md) | Branch, commit, PR |
| [stitch/PROMPT_INDEX_BY_MEMBER.md](stitch/PROMPT_INDEX_BY_MEMBER.md) | Canvas 2 cột khách/nhân viên, 5 hàng M1–M5 |
| [stitch/STITCH_PROMPTS.md](stitch/STITCH_PROMPTS.md) | Prompt thiết kế từng màn hình |
| [Properties/README.md](Properties/README.md) | Cấu hình kết nối SQL Server |
