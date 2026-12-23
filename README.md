# PC STORE MANAGEMENT

Ứng dụng desktop quản lý cửa hàng máy tính, xây dựng bằng **Java 17, Swing, NetBeans GUI Builder, Maven và Microsoft SQL Server**. Phạm vi hiện tại tập trung vào nghiệp vụ nội bộ dành cho quản trị viên và nhân viên cửa hàng.

> Phiên bản này không triển khai cửa hàng trực tuyến, tài khoản khách hàng, đăng ký khách, giỏ hàng online hoặc màn hình quản lý khách hàng độc lập. Dữ liệu khách hàng cơ bản vẫn được giữ trong CSDL để gắn tùy chọn vào hóa đơn POS và hỗ trợ tra cứu bảo hành/đổi trả.

## 1. Công cụ

- JDK 17.
- Apache NetBeans có Java Swing GUI Builder.
- Git.
- Microsoft SQL Server 2019+ và SQL Server Management Studio.
- Maven (NetBeans có thể tích hợp sẵn).

## 2. Lấy mã nguồn

Nhóm phát triển trên branch tích hợp theo hướng dẫn của người điều phối. Branch dọn module khách hàng hiện tại là `cleanup/remove-customer-module`, được tạo trực tiếp từ `main`.

```bash
git clone https://github.com/Yenma06/PC-Store-Management.git
cd PC-Store-Management
git switch cleanup/remove-customer-module
git pull origin cleanup/remove-customer-module
```

## 3. Khởi tạo SQL Server

Mở SSMS và chạy theo thứ tự:

| Thứ tự | File | Mục đích |
|---|---|---|
| 1 | `Database/pc_store_management_sqlserver.sql` | Tạo CSDL nền gồm 17 bảng |
| 2 | `Database/pc_store_management_hacom_seed_sqlserver.sql` | Nạp dữ liệu mẫu |
| 3 | `Database/03_verify_seed.sql` | Kiểm tra schema và dữ liệu nền |

**Cảnh báo:** schema nền có lệnh DROP rồi tạo lại database `pc_store_management`. Chỉ chạy trên CSDL thử nghiệm mới hoặc sau khi đã sao lưu dữ liệu cần giữ. Không chạy lại file này trên CSDL đang sử dụng.

Bảng `customers` vẫn thuộc schema nền. Đây là dữ liệu liên hệ được tham chiếu tùy chọn từ hóa đơn và hồ sơ hậu mãi; không có tài khoản đăng nhập khách hàng hay giao diện CRUD khách riêng trong phạm vi hiện tại.

## 4. Cấu hình kết nối

1. Sao chép `Properties/db.properties.example` thành `Properties/db.properties`.
2. Điền thông tin SQL Server của máy:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=pc_store_management;encrypt=true;trustServerCertificate=true;loginTimeout=10
db.user=sa
db.password=MAT_KHAU_SQL_SERVER_CUA_BAN
```

3. Nếu dùng SQL Server Express named instance, tham khảo mẫu trong file example.
4. Không commit `Properties/db.properties`; file này đã được gitignore.

Lớp kết nối trung tâm: `src/main/java/com/pcstore/config/DatabaseConnection.java`.

## 5. Chạy ứng dụng

Trong NetBeans: mở thư mục gốc chứa `pom.xml`, chọn **Clean and Build**, sau đó **Run**. Entry point là `com.pcstore.Main`, ứng dụng mở `LoginForm` và xác thực tài khoản nhân viên trong bảng `employees`.

Terminal:

```bash
mvn --batch-mode clean verify
mvn exec:java
```

Nhân viên phải có `password_hash` hợp lệ, trạng thái ACTIVE và được gán `store_id`. Tài khoản seed có thể chưa có hash mật khẩu; cần thiết lập theo quy trình bảo mật trước khi đăng nhập.

## 6. Thiết kế Form trong NetBeans

- Mỗi màn hình Swing được quản lý bằng cặp `.java` + `.form`.
- Mở file `.java`, chọn tab **Design** để chỉnh bố cục.
- Không sửa thủ công vùng `GEN-BEGIN` / `GEN-END` trong Source nếu không cần thiết.
- `MainForm` là JFrame của nhân viên; các JPanel nghiệp vụ được nạp vào `workspacePanel` bằng CardLayout.
- Các lớp kết thúc bằng `Panel` là JPanel; lớp kết thúc bằng `Dialog` là JDialog.
- Không tạo Form trùng tên với Form đã có.
- DashboardPanel được thiết kế bằng NetBeans GUI Builder: mở DashboardPanel.java → Design để kéo thả/chỉnh các thẻ KPI, tiêu đề, nút, panel biểu đồ và vùng bảng. Source chỉ nạp dữ liệu, xử lý sự kiện và vẽ biểu đồ động trong các panel host.

## 7. Phạm vi và phân công

Hiện có **33 Form mục tiêu**, toàn bộ thuộc quy trình nhân viên:

| Thành viên | Số Form | Phạm vi |
|---|---:|---|
| M1 | 8 | Đăng nhập, khung MainForm, Dashboard, quản lý nhân viên, tài khoản |
| M2 | 7 | Sản phẩm, danh mục, Build PC |
| M3 | 5 | POS, thanh toán, hóa đơn, quản lý đơn hàng |
| M4 | 6 | Kho, lịch sử, nhà cung cấp, nhập hàng |
| M5 | 7 | Khuyến mãi, hậu mãi, bảo hành/đổi trả, báo cáo |
| **Tổng** | **33** | |

Chi tiết từng file: [docs/README_MEMBER_GUIDE.md](docs/README_MEMBER_GUIDE.md) và [docs/FORM_DIRECTORY_MAP.md](docs/FORM_DIRECTORY_MAP.md).

## 8. Quy tắc tích hợp

- Mỗi Form chỉ có một owner. Không sửa file do thành viên khác phụ trách khi chưa thống nhất.
- Giữ nguyên API public đã thống nhất trong Service.
- M2 không tự cập nhật tồn kho; M3 gọi `InventoryService` của M4.
- M3 không tự tính voucher; gọi `PromotionService` của M5.
- Tạo đơn POS trong một transaction; giá và tồn kho phải được đọc/kiểm tra lại từ CSDL.
- `customer_id` trên hóa đơn POS là tùy chọn; `employee_id` và `store_id` luôn bắt buộc.
- Không thêm cột/bảng ngoài schema đã thống nhất nếu chưa cập nhật tài liệu và migration.

## 9. Git và kiểm thử

Trước khi tạo Pull Request:

```bash
git status
mvn --batch-mode clean verify
```

Kiểm tra cả file `.java` và `.form` khi thay đổi GUI Builder. PR cần ghi rõ Form, Service/DAO đã sửa, SQL liên quan và cách kiểm thử. Không push thẳng vào `main`.
