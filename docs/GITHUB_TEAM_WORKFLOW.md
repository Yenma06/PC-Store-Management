# GitHub workflow chuẩn cho 5 thành viên

## 1. Quy tắc nhánh

- `main`: bản ổn định.
- `develop`: nhánh tích hợp chính thức; cả 5 thành viên đều lấy code từ đây để bắt đầu.
- `fix/pre-handoff-integration`: nhánh bảo trì nền do M1 quản lý; không dùng làm branch làm việc hàng ngày của M2–M5.
- Mỗi thành viên tạo một branch feature riêng. Không push trực tiếp vào main hoặc develop.

## 2. Lấy code và tạo branch

Lần đầu trên máy:

```bash
git clone https://github.com/Yenma06/PC-Store-Management.git
cd PC-Store-Management
git switch develop
git pull origin develop
```

Những lần tiếp theo:

```bash
git fetch origin
git switch develop
git pull origin develop
```

Tên branch đề xuất:

- M1: `feature/member1-auth-shell`
- M2: `feature/member2-products-storefront`
- M3: `feature/member3-customer-sales`
- M4: `feature/member4-inventory`
- M5: `feature/member5-promotion-aftersales`

Tạo branch cá nhân từ develop:

```bash
git switch -c feature/memberX-module
```

Nếu branch đã được tạo trước đó thì chỉ checkout branch của mình; không tạo branch trùng tên.

## 3. Quy tắc file và tích hợp

- Chỉ sửa file được giao trong `docs/README_MEMBER_GUIDE.md`.
- M1 giữ auth, AppSession, MainForm, CustomerMainForm, StoreHomePanel và CustomerProfilePanel.
- M2 sở hữu ProductDAO/ProductService; M1 gọi `ProductService.featuredProducts(limit)`, M3 đọc giá qua ProductService.
- M3 sở hữu SalesService và SalesOrderDAO; thao tác ghi kho phải gọi M4 InventoryService, không tự viết SQL inventory.
- M4 là owner duy nhất của inventory writes; giữ ổn định method signatures trong `docs/INTEGRATION_CONTRACT.md`.
- M5 sở hữu voucher validation; M3 gọi service của M5.
- GUI Builder commit đủ cặp .java + .form.
- Không commit `Properties/db.properties`, password, key hoặc dữ liệu cá nhân.
- Không sửa schema gốc hoặc pom.xml khi chưa được M1 thống nhất.

## 4. Commit và tạo Pull Request

Trước khi commit:

```bash
git status
```

Stage đúng file thuộc module mình, ví dụ:

```bash
# Ví dụ M2 stage package UI product của mình; member khác thay bằng package được giao.
git add src/main/java/com/pcstore/ui/product/
# Chỉ stage DAO/Service nếu file đó thuộc ownership của bạn.
git add src/main/java/com/pcstore/dao/ProductDAO.java
git add src/main/java/com/pcstore/service/ProductService.java
git commit -m "feat(Mx): implement assigned module"
git push -u origin feature/memberX-module
```

Không dùng `git add .` một cách máy móc nếu thư mục có cấu hình local hoặc file của thành viên khác.

Sau khi push:
1. Mở repository trên GitHub.
2. Chọn **Pull requests → New pull request**.
3. Chọn **base: develop** và **compare: branch cá nhân của bạn**.
4. Tạo PR, ghi Form/chức năng đã làm, API module khác đã gọi, SQL/migration liên quan và cách kiểm thử.
5. Chờ review; xử lý feedback trên branch cá nhân.

PR của member hướng vào develop, không vào main. M1 review hợp đồng tích hợp; owner các module review nghiệp vụ có liên quan.

## 5. Kiểm tra trước khi gửi PR

Chạy tại thư mục chứa pom.xml:

```bash
mvn --batch-mode clean verify
```

Đồng thời:
- Mở tab Design của các Form đã sửa trên NetBeans.
- Kiểm tra ứng dụng không lỗi compile.
- Kiểm tra không sửa nhầm file owner khác.
- Với GUI Builder, xác nhận đã commit cả .java và .form.

Nếu thiếu API hoặc cần thay đổi hợp đồng tích hợp, báo M1 để điều phối PR sửa nền riêng; không tự sửa shared DAO/Service của thành viên khác.
