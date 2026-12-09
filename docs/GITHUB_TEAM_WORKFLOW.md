# GitHub workflow cho 5 thành viên

## Nhánh

- `main`: bản nộp ổn định.
- `develop`: bản tích hợp.
- M1: `feature/member1-main-shell`.
- M2: `feature/member2-products`.
- M3: `feature/member3-sales`.
- M4: `feature/member4-inventory`.
- M5: `feature/member5-aftersales`.

## Clone và tạo nhánh

```bash
git clone https://github.com/Yenma06/PC-Store-Management.git
cd PC-Store-Management
git switch develop
git pull origin develop
git switch -c feature/memberX-module
```

Thay `memberX-module` bằng nhánh đã được giao. Nếu nhánh đã tồn tại trên remote thì dùng `git switch --track origin/feature/memberX-module`.

## Commit

```bash
git add src/main/java/com/pcstore/ui/<module>
git add <Form-ThuMuc>/
git commit -m "feat(module): create module forms"
git push -u origin feature/memberX-module
```

Tạo Pull Request từ nhánh riêng vào `develop`. M1 review rồi merge. Không push trực tiếp vào `main`.

## Không xung đột

- M1 sở hữu MainForm/UITheme/Main/AppSession.
- M2-M5 không sửa MainForm.
- Mỗi người chỉ sửa package của mình.
- Khi mở Form bằng GUI Builder, commit cả `.java` và `.form`.
- Trước khi mở Form, pull `develop`; không mở cùng một `.form` đồng thời trên nhiều máy.
