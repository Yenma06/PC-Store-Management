# Quy tắc NetBeans GUI Builder

1. Form đã chuẩn bị có cặp `.java` và `.form` cùng tên, cùng thư mục.
2. Mở file `.java` trong NetBeans Projects và chuyển tab Design.
3. Thêm component bằng Palette; đổi tên biến tại Properties → Code → Variable Name.
4. Không xóa `.form`. Không đổi tên một file mà quên file còn lại.
5. Không sửa thủ công bên trong `initComponents()` vì GUI Builder có thể tái tạo vùng này.
6. Code nghiệp vụ/DAO đặt ngoài `initComponents()` hoặc trong class Service/DAO riêng.
7. `MainForm` và `CustomerMainForm` đều là JFrame GUI Builder, có đủ cặp `.java` + `.form`. Dùng tab Design để chỉnh bố cục; giữ route, CardLayout và xử lý sự kiện trong Java Source.
8. Dùng JPanel Form cho trang; JDialog Form cho popup nghiệp vụ; tránh tạo JFrame mới cho từng menu.

NetBeans chính thức mô tả mỗi GUI form gồm file `.java` và `.form`; thiếu file `.form` sẽ không còn chỉnh sửa được bằng GUI Builder. Tham khảo: https://netbeans.apache.org/tutorial/main/kb/docs/java/quickstart-gui/


## Trạng thái sửa lỗi GUI Builder – nhánh fix/gui-builder-all-forms

- Các Form GUI Builder cần có đủ hai cặp marker: `GEN-BEGIN:initComponents` / `GEN-END:initComponents` và `GEN-BEGIN:variables` / `GEN-END:variables`.
- Không xóa, đổi tên, di chuyển hoặc tự gõ lại các marker này khi đã bắt đầu thiết kế.
- Đã bổ sung khối biến rỗng cho các Form scaffold chưa có component; khi thêm component qua Design, NetBeans sẽ tự khai báo biến trong vùng variables.
- Các file `.form` phải nằm cùng thư mục và cùng tên gốc với file `.java`.
- `MainForm` và `CustomerMainForm` không phải ngoại lệ source-managed: cả hai đều có `.form` và phải giữ cặp `.java` + `.form`. Chỉ phần route, CardLayout, đăng ký trang và sự kiện được quản lý trong Java Source.
- Nhánh sửa phải được kiểm tra bằng cách mở thử ít nhất một JFrame, một JPanel và một JDialog trong NetBeans 32 trước khi merge vào main.

Tham khảo: https://docs.oracle.com/netbeans/nb82/netbeans/NBDAG/run_java_guis.htm và https://netbeans.apache.org/tutorial/main/kb/docs/java/quickstart-gui/


### Mẫu cấu trúc marker chuẩn cần giữ

Đối với mỗi JPanel/JDialog/JFrame do GUI Builder quản lý, vùng init phải có dạng:

```java
// <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
@SuppressWarnings("unchecked")
private void initComponents() {
    // Các lệnh khởi tạo component do NetBeans sinh ra
}// </editor-fold>//GEN-END:initComponents

// Variables declaration - do not modify//GEN-BEGIN:variables
// Các biến component do NetBeans sinh ra sẽ nằm ở đây.
// End of variables declaration//GEN-END:variables
```

Không đặt `GEN-END:initComponents` trước dấu đóng `}` của phương thức. Không bỏ khối variables ngay cả khi Form chưa có component; để khối rỗng cho GUI Builder tự bổ sung biến sau này.

Lỗi cũ trong Starter xuất phát từ việc marker init nằm bên trong thân phương thức và khối variables không có. Nhánh sửa đã chuẩn hóa hai phần này cho 35 Form GUI Builder.


## Lưu ý bắt buộc về thuộc tính màu RGB

- Trong XML `.form`, các giá trị `red`, `green`, `blue` của `ColorEditor` phải được lưu ở hệ thập lục phân (hex), gồm hai ký tự, ví dụ màu trắng là `<Color red="ff" green="ff" blue="ff" type="rgb"/>`.
- Không ghi RGB thập phân như `red="255"`; NetBeans đọc thuộc tính này bằng `Integer.parseInt(value, 16)`, dễ gây lỗi `Cannot read the property value` khi mở tab Design.
- Ưu tiên thay đổi màu trong NetBeans Properties. Không tự tạo/sửa tay các node `Color` nếu không cần thiết; khi phải sửa XML, giữ đúng định dạng hex.
- Sau khi sửa `.form`, mở lại file `.java` → Design để xác nhận form tải không có cảnh báo trước khi tiếp tục chỉnh hoặc lưu.
