# Hướng dẫn 5 thành viên – phân công PC STORE (khách hàng + nhân viên)

## Nguyên tắc bắt buộc

1. Dự án dùng Java 17, Swing, NetBeans GUI Builder và SQL Server; không chuyển sang web.
2. Một Form có đúng một owner. Không sửa file .java/.form do thành viên khác sở hữu.
3. M1 duy nhất sửa LoginForm, AppSession, Main.java, MainForm, CustomerMainForm, StoreHomePanel và CustomerProfilePanel.
4. MainForm dành cho nhân viên; CustomerMainForm dành cho khách hàng. Không thay sidebar MainForm theo role.
5. Chỉ M1 đăng ký route trong hai shell. M2–M5 tạo JPanel/JDialog theo danh sách được giao.
6. Mọi Form gồm cả hai shell JFrame đều phải commit cặp .java + .form. M1 dùng Design để chỉnh bố cục shell; logic route/handler vẫn viết trong Source.
7. Không đặt Java source thứ hai vào các thư mục Form-* tại root.
8. Chạy schema gốc, seed, rồi migration 02; chạy 03_verify_seed sau migration trước khi kết nối app.

## Trạng thái nền dùng chung đã được chuẩn bị

Các mục sau đã được xử lý trong nhánh fix/pre-handoff-integration và là hợp đồng chung để thành viên dùng, không tự viết lại:

- M1 shell logout: clear session và quay về LoginForm.
- M1 StoreHomePanel gọi `ProductService.featuredProducts(4)` của M2; không gọi ProductDAO trực tiếp và không tải toàn bộ catalog về trang chủ.
- M2 ProductService có read API lấy sản phẩm nổi bật và `sellingPriceForOrder(connection, productId)` để M3 đọc lại giá hiện tại; tồn tại chi nhánh phải lấy qua InventoryService M4.
- M4 InventoryService có `availableQuantity(storeId, productId)` để đọc tồn và `decrementForSale(connection, storeId, productId, quantity)` để khóa/kiểm tra/trừ tồn trong transaction.
- M5 PromotionService có `validateForCheckout(connection, promotionCode, subtotal)` để M3 xác thực voucher và nhận promotionId/discountAmount.
- M3 SalesService gọi M2/M4/M5 bằng cùng JDBC Connection; server tự tính lại giá/chiết khấu/tổng tiền, kiểm tra chủ đơn với AppSession và không được viết SQL UPDATE inventory.
- OrderDraft hỗ trợ STORE/CUSTOMER, employeeId nullable đúng cho đơn khách và yêu cầu storeId/thông tin người nhận.
- SalesOrderDAO dùng LEFT JOIN employees nên không bỏ đơn online.
- PCBuildDAO có `findByCustomer(customerId)`.
- CustomerProfilePanel có owner thống nhất là M1.

## Tổng quan phân công

| Thành viên | Mục tiêu | GUI Builder | Source-managed |
|---|---:|---:|---:|
| M1 – L | 11 | 11 | 0 |
| M2 – Hoàn | 10 | 10 | 0 |
| M3 – Trang | 12 | 12 | 0 |
| M4 – Hải | 6 | 6 | 0 |
| M5 – Phước | 10 | 10 | 0 |
| **Tổng** | **49** | **49** | **0** |

---

## M1 – L: Xác thực, hai shell, trang chủ và hồ sơ khách

**Sở hữu 11 mục tiêu, đều có cặp .java + .form. MainForm và CustomerMainForm đã chuyển sang GUI Builder; StoreHomePanel vẫn tạo nội dung trang chủ trong Source.**

| Form/tác vụ | File |
|---|---|
| Đăng nhập/đăng ký – chọn Nhân viên/Khách hàng | `src/main/java/com/pcstore/ui/auth/LoginForm.java` + `LoginForm.form` |
| MainForm – JFrame nhân viên, GUI Builder | `src/main/java/com/pcstore/ui/main/MainForm.java` + `.form` |
| CustomerMainForm – JFrame khách hàng, GUI Builder | `src/main/java/com/pcstore/ui/main/CustomerMainForm.java` + `.form` |
| Dashboard nhân viên | `src/main/java/com/pcstore/ui/dashboard/DashboardPanel.java` |
| Quản lý nhân viên | `src/main/java/com/pcstore/ui/employee/EmployeeManagementPanel.java` |
| Thêm/sửa nhân viên | `src/main/java/com/pcstore/ui/employee/dialog/EmployeeFormDialog.java` |
| Thông tin tài khoản nhân viên | `src/main/java/com/pcstore/ui/dialog/AccountInfoDialog.java` |
| Đổi mật khẩu nhân viên | `src/main/java/com/pcstore/ui/dialog/ChangePasswordDialog.java` |
| Thông tin cửa hàng | `src/main/java/com/pcstore/ui/dialog/StoreInfoDialog.java` |
| Trang chủ cửa hàng khách | `src/main/java/com/pcstore/ui/storefront/StoreHomePanel.java` |
| Hồ sơ tài khoản khách | `src/main/java/com/pcstore/ui/storefront/CustomerProfilePanel.java` |

**Chức năng:** F01–F08, F45, C01, C02, C10.

**Ranh giới:** M1 sở hữu xác thực và hồ sơ của chính khách đang đăng nhập (CustomerAccountService/CustomerProfileDAO), không sở hữu chức năng quản lý danh sách khách của nhân viên. M1 sở hữu bố cục trang chủ, dùng `ProductService.featuredProducts(4)` của M2 để đọc sản phẩm. M1 không sửa ProductDAO/PromotionDAO.

---

## M2 – Hoàn: Sản phẩm, catalog và Build PC

**Sở hữu 10 GUI Builder Forms.**

| Form | File mở bằng Design |
|---|---|
| Quản lý sản phẩm nhân viên | `ui/product/ProductManagementPanel.java` |
| Quản lý danh mục & thương hiệu | `ui/product/CatalogManagementPanel.java` |
| Thêm/sửa sản phẩm | `ui/product/dialog/ProductFormDialog.java` |
| Chi tiết sản phẩm quản trị | `ui/product/dialog/ProductDetailDialog.java` |
| Build PC nhân viên | `ui/pcbuilder/PCBuilderPanel.java` |
| Chọn linh kiện | `ui/pcbuilder/dialog/ComponentPickerDialog.java` |
| Lưu cấu hình | `ui/pcbuilder/dialog/PCBuildSaveDialog.java` |
| Catalog cửa hàng khách | `ui/storefront/StoreCatalogPanel.java` |
| Chi tiết sản phẩm khách | `ui/storefront/StoreProductDetailDialog.java` |
| Build PC khách | `ui/storefront/CustomerPCBuilderPanel.java` |

**Chức năng:** F09–F18, C03–C05.

**Ranh giới:** M2 sở hữu ProductDAO/ProductService, category/brand queries, giá và thông số sản phẩm. M2 không UPDATE inventory. Khi cần tồn tại chi nhánh, gọi `InventoryService.availableQuantity(storeId, productId)` của M4. Khi cần sản phẩm trang chủ, M1 gọi `ProductService.featuredProducts(limit)`; M2 không sửa StoreHomePanel, CustomerProfilePanel, CustomerMainForm hoặc SalesService.

---

## M3 – Trang: Khách hàng nội bộ, POS và đơn hàng

**Sở hữu 12 GUI Builder Forms.**

| Form | File mở bằng Design |
|---|---|
| Quản lý danh sách khách (nhân viên) | `ui/customer/CustomerManagementPanel.java` |
| Thêm/sửa hồ sơ khách nội bộ | `ui/customer/dialog/CustomerFormDialog.java` |
| Lịch sử mua nội bộ | `ui/customer/dialog/CustomerHistoryDialog.java` |
| Bán hàng tại quầy POS | `ui/sales/SalesPanel.java` |
| Checkout tại quầy | `ui/sales/dialog/CheckoutDialog.java` |
| Hóa đơn | `ui/sales/dialog/InvoiceDialog.java` |
| Quản lý đơn nội bộ | `ui/sales/OrderManagementPanel.java` |
| Chi tiết đơn nội bộ | `ui/sales/dialog/OrderDetailDialog.java` |
| Giỏ hàng khách | `ui/storefront/CustomerCartPanel.java` |
| Checkout online | `ui/storefront/CustomerCheckoutDialog.java` |
| Lịch sử đơn khách | `ui/storefront/CustomerOrderHistoryPanel.java` |
| Chi tiết đơn khách | `ui/storefront/CustomerOrderDetailDialog.java` |

**Chức năng:** F19–F27, C06–C09.

**Ranh giới:** M3 sở hữu CustomerDAO cho quản lý khách nội bộ, SalesOrderDAO và SalesService/transaction tạo đơn. M3 không sửa CustomerProfilePanel/CustomerProfileDAO của M1. M3 gọi M4 `InventoryService.decrementForSale(connection, storeId, productId, quantity)` trên cùng connection transaction; không tự viết SQL inventory. M3 gọi PromotionService M5 để kiểm tra voucher. Đơn CUSTOMER dùng OrderDraft employeeId=null, customerId từ AppSession và recipient fields hợp lệ.

---

## M4 – Hải: Kho và nhà cung cấp

**Sở hữu 6 GUI Builder Forms.**

| Form | File mở bằng Design |
|---|---|
| Quản lý kho | `ui/inventory/InventoryPanel.java` |
| Lịch sử nhập/xuất | `ui/inventory/StockHistoryPanel.java` |
| Điều chỉnh tồn | `ui/inventory/dialog/StockAdjustmentDialog.java` |
| Nhà cung cấp & nhập hàng | `ui/supplier/SupplierImportPanel.java` |
| Thêm/sửa nhà cung cấp | `ui/supplier/dialog/SupplierFormDialog.java` |
| Lập phiếu nhập | `ui/supplier/dialog/ImportReceiptDialog.java` |

**Chức năng:** F29–F36, F43, C14 (data/query contract).

**Ranh giới:** M4 sở hữu InventoryDAO/InventoryService, SupplierDAO, PurchaseReceiptDAO và tất cả truy vấn/cập nhật inventory. M2/M3 chỉ gọi public methods: listByStore, lowStock, availableQuantity, lockAndReadQuantity và decrementForSale. M4 phải giữ các method này ổn định; mọi stock update từ bán hàng phải thực hiện trên connection transaction do M3 chuyển vào.

---

## M5 – Phước: Khuyến mãi, hậu mãi và báo cáo

**Sở hữu 10 GUI Builder Forms.**

| Form | File mở bằng Design |
|---|---|
| Quản lý khuyến mãi/voucher | `ui/promotion/PromotionManagementPanel.java` |
| Thêm/sửa khuyến mãi | `ui/promotion/dialog/PromotionFormDialog.java` |
| Bảo hành/đổi trả nhân viên | `ui/aftersales/WarrantyReturnPanel.java` |
| Chi tiết bảo hành | `ui/aftersales/dialog/WarrantyDetailDialog.java` |
| Tạo yêu cầu đổi trả nội bộ | `ui/aftersales/dialog/ReturnRequestDialog.java` |
| Chi tiết yêu cầu đổi trả | `ui/aftersales/dialog/ReturnDetailDialog.java` |
| Báo cáo doanh thu | `ui/report/ReportsPanel.java` |
| Ưu đãi phía khách | `ui/storefront/CustomerPromotionPanel.java` |
| Tra cứu bảo hành khách | `ui/storefront/CustomerWarrantyPanel.java` |
| Gửi yêu cầu đổi trả khách | `ui/storefront/CustomerReturnRequestDialog.java` |

**Chức năng:** F28, F37–F42, F44, F46–F47, C11–C13.

**Ranh giới:** M5 sở hữu PromotionDAO/PromotionService và after-sales/report DAO. M3 chỉ gọi service voucher; không sửa form hoặc service của M5.

---

## Hướng dẫn thao tác NetBeans – bấm vào đâu để thiết kế

### A. Mở đúng project

1. Mở Apache NetBeans.
2. Chọn **File → Open Project...**.
3. Chọn thư mục gốc **PC-Store-Management** có file **pom.xml**.
4. Chọn **Open Project** và chờ NetBeans tải Maven dependencies.
5. Trong cửa sổ **Projects**, mở **Source Packages**.

Không mở riêng thư mục src như một project. Cần mở project từ pom.xml để NetBeans nhận đúng Maven và thư viện Swing/SQL Server.

### B. Mở Form được giao

Tất cả 47 Form GUI Builder đã có sẵn cặp file **.java + .form**. Không tạo Form khác trùng tên.

Ví dụ M2 mở ProductManagementPanel:

1. Trong Projects, bấm mũi tên cạnh **Source Packages**.
2. Bấm mũi tên cạnh package **com.pcstore**.
3. Mở package **ui**.
4. Mở package **product**.
5. Nhấn đúp **ProductManagementPanel.java**.
6. Trên vùng editor, chọn tab **Design** (bên cạnh tab **Source**).
7. Nếu không thấy Palette, chọn **Window → IDE Tools → Palette**; nếu không thấy Properties, chọn **Window → Properties**.
8. Kéo component từ **Palette** vào form. Chọn component rồi chỉnh **Variable Name**, text, font, màu, kích thước trong **Properties**.
9. Nhấn **Ctrl + S** để lưu.

Đối với các thành viên khác, thao tác tương tự nhưng mở package/file được liệt kê trong bảng nhiệm vụ ở phía trên tài liệu này. Đường dẫn tương đối trong bảng tính từ:
**src/main/java/com/pcstore/**.

### C. Chọn đúng loại form

- **JPanel Form:** dùng cho màn hình nội dung nằm bên trong CardLayout của MainForm hoặc CustomerMainForm. Chỉ thiết kế nội dung workspace; không tạo JFrame mới và không vẽ lại sidebar/header.
- **JDialog Form:** dùng cho cửa sổ con như Thêm/Sửa/Chi tiết/Thanh toán. Không vẽ sidebar/header của cửa sổ cha.
- **JFrame GUI Builder:** MainForm và CustomerMainForm có cặp `.java` + `.form`; mở tab Design để chỉnh các panel, nhãn, nút và layout. Phần đăng ký route, CardLayout và xử lý sự kiện tiếp tục nằm trong Source.

### D. Lưu đúng file

Với Form GUI Builder, sau khi thiết kế phải lưu/commit cả hai file cùng tên:
- **TênForm.java**
- **TênForm.form**

Không xóa hoặc sửa tùy tiện vùng code được NetBeans quản lý có marker GEN-BEGIN / GEN-END. Không đổi package/class name nếu chưa thống nhất với M1 vì shell đang đăng ký route theo class cụ thể.

### E. Ngoại lệ riêng của M1

- **MainForm.java** và **CustomerMainForm.java**: mở tab **Design** để chỉnh bố cục shell; dùng **Source** cho logic điều hướng, đăng ký màn hình và sự kiện.
- **StoreHomePanel.java**: phần nội dung trang chủ hiện được dựng bằng Java code qua các hàm buildHomeContent(), buildHero(), buildCategorySection()... File .form chỉ mô tả JPanel gốc. M1 chỉnh bố cục/nội dung trang chủ ở tab **Source**; không kéo thả ở Design rồi nghĩ rằng banner/sản phẩm sẽ thay đổi.
- Các Form M1 còn lại có thể mở file .java và chọn **Design** như hướng dẫn B.

### F. Chỉ tạo Form mới khi thực sự thiếu

Hiện repository có đủ 47 cặp GUI Builder. Chỉ tạo Form mới nếu M1 xác nhận một class bị thiếu:

1. Chuột phải package đúng trong **Source Packages → com.pcstore → ui**.
2. Chọn **New → Other...**.
3. Mở nhóm **Swing GUI Forms**.
4. Chọn **JPanel Form** hoặc **JDialog Form**.
5. Nhập đúng package và tên class theo docs/FORM_DIRECTORY_MAP.md.
6. Kiểm tra repository chưa có class cùng tên rồi mới nhấn **Finish**.

Không tự tạo thêm JFrame cho module M2–M5. Không tạo file Java trong các thư mục Form-* ở root; các thư mục đó chỉ để lưu README/ảnh tham chiếu.

## Công cụ và tài liệu mỗi người cần mở

- Thiết kế mẫu: stitch/PROMPT_INDEX_BY_MEMBER.md để tìm khu vực M1–M5 và stitch/STITCH_PROMPTS.md để lấy prompt.
- Ảnh Stitch: Resources/Stitch/M1, M2, M3, M4, M5.
- Đường dẫn Form: docs/FORM_DIRECTORY_MAP.md.
- Hợp đồng API: docs/INTEGRATION_CONTRACT.md.
- Cấu hình SQL Server: Properties/README.md.
- Quy trình Git: docs/GITHUB_TEAM_WORKFLOW.md.

## Bàn giao và tránh xung đột

- M1 duy nhất sửa LoginForm, Main.java, AppSession, MainForm, CustomerMainForm, StoreHomePanel và CustomerProfilePanel.
- M2 không sửa các Form của M1/M3/M4/M5.
- M3 không sửa CustomerProfilePanel/CustomerProfileDAO; CustomerProfilePanel do M1 sở hữu.
- M4 là người duy nhất cập nhật inventory.
- M5 là người duy nhất triển khai kiểm tra voucher.
- Trước khi làm, pull develop và làm trên branch riêng theo GitHub_TEAM_WORKFLOW.md.
- PR vào develop; ghi rõ file ownership, API được gọi và migration cần chạy.
- Chạy `mvn --batch-mode clean verify`; mở Design các form thay đổi trên NetBeans trước khi merge.
