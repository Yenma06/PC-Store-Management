# Sửa biểu tượng menu Sidebar

## Vấn đề

Các biểu tượng menu trước đây được nhập bằng ký tự Unicode (ví dụ `▦`, `♙`, `◇`). Trên một số máy/phiên bản font, ký tự có thể hiển thị thành ô vuông, dấu hỏi hoặc ký hiệu không đúng.

## Cách sửa

Các nút menu hiện sử dụng `com.pcstore.ui.theme.NavIcon`, một lớp implement `javax.swing.Icon` và tự vẽ vector bằng Java2D. Icon không phụ thuộc font ký tự, ảnh PNG/SVG hoặc đường dẫn tài nguyên bên ngoài.

## Icon tương ứng

| Khóa menu | Biểu tượng |
|---|---|
| `dashboard` | Lưới tổng quan |
| `sales` | Giỏ hàng |
| `orders` | Hóa đơn/tài liệu |
| `customers` | Nhóm khách hàng |
| `products` | Hộp sản phẩm |
| `catalog` | Lưới danh mục |
| `pcbuilder` | Màn hình máy tính |
| `inventory` | Kệ kho |
| `stockHistory` | Mũi tên nhập/xuất |
| `supplierImport` | Xe giao hàng |
| `promotion` | Dấu phần trăm `%` |
| `warrantyReturns` | Khiên bảo hành |
| `reports` | Biểu đồ cột |
| `employees` | Nhân viên |

## Nếu thêm menu mới

1. Thêm khóa menu vào `MainForm.java`.
2. Thêm một `case` tương ứng trong `NavIcon.java`.
3. Viết hàm vẽ bằng các hình Java2D (`Line2D`, `Rectangle2D`, `Ellipse2D`, `Path2D`, ...).
4. Biên dịch lại project bằng Java 17.

Không cần thêm file ảnh vào `Resources`.
