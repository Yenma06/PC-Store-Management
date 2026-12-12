# GitHub workflow chuẩn cho 5 thành viên

## Nhánh

- `main`: bản ổn định.
- `develop`: nhánh tích hợp chính thức; mọi thành viên bắt đầu từ đây.
- `fix/pre-handoff-integration`: nhánh sửa nền do M1 duy trì; sau khi merge sẽ được đồng bộ vào develop trước khi chia việc.
- Các thành viên không push thẳng vào main/develop.

## Bắt đầu một nhiệm vụ

```bash
git clone https://github.com/Yenma06/PC-Store-Management.git
cd PC-Store-Management
git switch develop
git pull origin develop
git switch -c feature/memberX-module
```

Tên branch:
- M1: `feature/member1-auth-shell`
- M2: `feature/member2-products-storefront`
- M3: `feature/member3-customer-sales`
- M4: `feature/member4-inventory`
- M5: `feature/member5-promotion-aftersales`

## Quy tắc file và tích hợp

- Chỉ sửa file được giao trong docs/README_MEMBER_GUIDE.md.
- M1 giữ auth, AppSession, MainForm, CustomerMainForm, StoreHomePanel và CustomerProfilePanel.
- M2 sở hữu ProductDAO/ProductService; M1 gọi `ProductService.featuredProducts(limit)`.
- M3 sở hữu SalesService; thao tác ghi kho phải gọi M4 InventoryService, không tự viết SQL inventory.
- M4 là owner duy nhất của inventory writes; giữ ổn định method signatures trong INTEGRATION_CONTRACT.md.
- M5 sở hữu voucher validation; M3 gọi service của M5.
- GUI Builder commit đủ cặp .java + .form; không tạo bản Java thứ hai trong thư mục Form-* root.

## Pull request

- PR của member hướng vào `develop), không vào `main`.
- Mỗi PR phải mô tả file ownership, API module khác được gọi, migration SQL cần chạy và cách kiểm thử.
- Chạy `mvn --batch-mode clean verify` trước khi tạo PR.
- M1 review xung đột/hợp đồng; owner khác review nghiệp vụ của module.
- Không sửa trực tiếp shared DAO/Service của module khác; yêu cầu owner sửa hoặc mở PR contract.
