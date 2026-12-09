# Quy tắc tích hợp MainForm và các module

## MainForm sở hữu

- `MainForm.java` là nơi tạo Sidebar, Header, CardLayout và đăng ký các trang.
- Key route đã đăng ký: `dashboard`, `employees`, `products`, `catalog`, `pcbuilder`, `customers`, `sales`, `orders`, `inventory`, `supplierImport`, `promotion`, `warrantyReturns`, `reports`.
- Không tạo JFrame riêng cho các trang trong Sidebar.

## Module sở hữu

Mỗi trang nghiệp vụ phải là JPanel Form nằm trong package được giao. Dialog là JDialog Form. Không đặt JFrame cho page nghiệp vụ.

## Mở dialog

JPanel dùng `SwingUtilities.getWindowAncestor(this)` để lấy owner. Ví dụ helper đã đặt trong `SalesPanel`:

```java
public void openCheckoutDialog() {
    new CheckoutDialog(SwingUtilities.getWindowAncestor(this)).setVisible(true);
}
```

## Nạp dữ liệu

Dùng DAO trong `com.pcstore.dao`. Không viết SQL nối chuỗi từ nội dung JTextField. Dùng `JdbcExecutor.query(sql, params...)` và `JdbcExecutor.update(sql, params...)`.

## Transaction bán hàng

Khi M3/M4 hoàn thiện luồng bán:

1. Mở `Connection` một lần.
2. `setAutoCommit(false)`.
3. Kiểm tra inventory theo store/product và khóa hàng phù hợp (`UPDLOCK, ROWLOCK`) nếu triển khai cạnh tranh dữ liệu.
4. Insert `sales_orders`.
5. Insert tất cả `sales_order_items`.
6. Trừ `inventory.quantity`, đảm bảo quantity không âm.
7. `commit`; nếu lỗi thì `rollback`.

Không dùng các hàm update mở connection riêng cho từng bước trong một transaction, vì chúng không bảo đảm atomic.

## Transaction nhập hàng

1. Tạo/đọc phiếu nhập và các dòng hàng.
2. Khi xác nhận, cập nhật trạng thái receipt.
3. Cộng `inventory.quantity` trong cùng connection/transaction.
4. Commit hoặc rollback toàn bộ.

## Những phần không có trong schema

- Không có `payments` tách biệt; phương thức/trạng thái lưu trong `sales_orders`.
- Không có `stock_transactions`; không lưu lịch sử điều chỉnh riêng.
- Không có `return_items`; không lưu từng dòng hàng trả.
- Không có ticket table; không thể lưu phiếu hỗ trợ dài hạn.
- Không có bảng link promotions-products; không tự gán voucher vào SKU cụ thể.
