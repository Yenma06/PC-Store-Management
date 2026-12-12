# GitHub workflow cho 5 thành viên

- main: bản ổn định; develop: tích hợp.
- M1: feature/member1-auth-shell
- M2: feature/member2-products-storefront
- M3: feature/member3-customer-sales
- M4: feature/member4-inventory
- M5: feature/member5-promotion-aftersales

`bash
git clone https://github.com/Yenma06/PC-Store-Management.git
cd PC-Store-Management
git switch develop
git pull origin develop
git switch -c feature/memberX-module
`

Chỉ sửa file do mình sở hữu. M1 giữ hai shell và auth; M2 product; M3 sales; M4 inventory; M5 promotion/aftersales. Mỗi PR phải commit .java + .form, mô tả API gọi từ member khác và migration cần có, chạy `mvn --batch-mode clean verify` và kiểm tra Design trên NetBeans. PR vào develop; M1 review; không push thẳng main.

`bash
git add src/main/java/com/pcstore/ui/<owned-package>
git add docs/<relevant-file>.md
git commit -m "feat(module): implement assigned screens"
git push -u origin feature/memberX-module
`

Schema base không sửa tự phát. Migration 02 thuộc M1. M4 duy nhất ghi inventory, M5 duy nhất sở hữu voucher validation, M3 chỉ gọi service.
