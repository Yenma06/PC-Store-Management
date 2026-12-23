# Stitch Prompt Index – PC STORE MANAGEMENT (33 Form)

Bản Stitch của nhánh này chỉ thiết kế các màn hình **quản lý nội bộ**. Không tạo CustomerMainForm, storefront, trang mua sắm, đăng ký khách, hồ sơ khách, giỏ hàng/checkout online hoặc màn hình CRM khách hàng.

| Member | Số Form | Phạm vi |
|---|---:|---|
| M1 | 8 | Login, MainForm, Dashboard, Nhân viên, Tài khoản |
| M2 | 7 | Sản phẩm, Danh mục, Build PC |
| M3 | 5 | POS, Thanh toán, Hóa đơn, Đơn hàng |
| M4 | 6 | Kho, Lịch sử, Nhà cung cấp, Nhập hàng |
| M5 | 7 | Khuyến mãi, Bảo hành, Đổi trả, Báo cáo |
| **Tổng** | **33** | |

## M1 – L (8)

1. LoginForm – JFrame đăng nhập nhân viên.
2. MainForm – JFrame shell với sidebar trái, header và CardLayout.
3. DashboardPanel – tổng quan doanh thu, đơn và tồn.
4. EmployeeManagementPanel – danh sách nhân viên, tìm kiếm/lọc.
5. EmployeeFormDialog – thêm/sửa nhân viên.
6. AccountInfoDialog – thông tin tài khoản đăng nhập.
7. ChangePasswordDialog – đổi mật khẩu.
8. StoreInfoDialog – thông tin cửa hàng/chính sách.

## M2 – Hoàn (7)

1. ProductManagementPanel – quản lý sản phẩm.
2. CatalogManagementPanel – danh mục và thương hiệu.
3. ProductFormDialog – thêm/sửa sản phẩm.
4. ProductDetailDialog – chi tiết/thông số.
5. PCBuilderPanel – cấu hình PC nội bộ.
6. ComponentPickerDialog – chọn linh kiện.
7. PCBuildSaveDialog – lưu cấu hình gắn với nhân viên tạo.

## M3 – Trang (5)

1. SalesPanel – POS với tìm sản phẩm, giỏ hàng tại quầy.
2. CheckoutDialog – kiểm tra thông tin đơn và xác nhận thanh toán.
3. InvoiceDialog – hóa đơn từ đơn POS.
4. OrderManagementPanel – tra cứu đơn.
5. OrderDetailDialog – chi tiết và trạng thái đơn.

Trong POS có thể có thông tin người mua tùy chọn; không thiết kế màn hình CRUD khách riêng hoặc luồng khách tự đặt hàng.

## M4 – Hải (6)

1. InventoryPanel – tồn theo cửa hàng.
2. StockHistoryPanel – lịch sử nhập/xuất.
3. StockAdjustmentDialog – điều chỉnh tồn có xác nhận.
4. SupplierImportPanel – nhà cung cấp và danh sách phiếu nhập.
5. SupplierFormDialog – thêm/sửa nhà cung cấp.
6. ImportReceiptDialog – tạo/xác nhận phiếu nhập.

## M5 – Phước (7)

1. PromotionManagementPanel – chương trình khuyến mãi/voucher.
2. PromotionFormDialog – thêm/sửa chương trình.
3. WarrantyReturnPanel – tra cứu bảo hành và yêu cầu đổi trả.
4. WarrantyDetailDialog – chi tiết/cập nhật thẻ bảo hành.
5. ReturnRequestDialog – ghi nhận yêu cầu đổi trả cấp đơn.
6. ReturnDetailDialog – xử lý yêu cầu đổi trả.
7. ReportsPanel – báo cáo doanh thu/tồn/bán chạy.

## Cách tổ chức Stitch

- Tổ chức canvas theo 5 hàng M1–M5; mỗi hàng chỉ chứa màn hình thuộc member đó.
- Giữ một design system PC STORE: navy, blue, white, nền xám sáng, typography Segoe UI.
- Toàn bộ màn hình desktop 1440×900; không tạo mobile/web responsive layouts.
- Không thêm dữ liệu hoặc trường SQL ngoài schema nền 17 bảng.
- Không tạo thêm các màn hình, route hoặc class khách hàng độc lập.
- Stitch chỉ là hình tham chiếu; dựng UI thực tế bằng Java Swing/NetBeans GUI Builder.
