# Quy tắc NetBeans GUI Builder

1. Form đã chuẩn bị có cặp `.java` và `.form` cùng tên, cùng thư mục.
2. Mở file `.java` trong NetBeans Projects và chuyển tab Design.
3. Thêm component bằng Palette; đổi tên biến tại Properties → Code → Variable Name.
4. Không xóa `.form`. Không đổi tên một file mà quên file còn lại.
5. Không sửa thủ công bên trong `initComponents()` vì GUI Builder có thể tái tạo vùng này.
6. Code nghiệp vụ/DAO đặt ngoài `initComponents()` hoặc trong class Service/DAO riêng.
7. MainForm không phải GUI Builder form; đó là shell code-managed để tránh ghi đè CardLayout. M1 chỉ sửa nó.
8. Dùng JPanel Form cho trang; JDialog Form cho popup nghiệp vụ; tránh tạo JFrame mới cho từng menu.

NetBeans chính thức mô tả mỗi GUI form gồm file `.java` và `.form`; thiếu file `.form` sẽ không còn chỉnh sửa được bằng GUI Builder. Tham khảo: https://netbeans.apache.org/tutorial/main/kb/docs/java/quickstart-gui/


## Trạng thái sửa lỗi GUI Builder – nhánh fix/gui-builder-all-forms

- Các Form GUI Builder cần có đủ hai cặp marker: `GEN-BEGIN:initComponents` / `GEN-END:initComponents` và `GEN-BEGIN:variables` / `GEN-END:variables`.
- Không xóa, đổi tên, di chuyển hoặc tự gõ lại các marker này khi đã bắt đầu thiết kế.
- Đã bổ sung khối biến rỗng cho các Form scaffold chưa có component; khi thêm component qua Design, NetBeans sẽ tự khai báo biến trong vùng variables.
- Các file `.form` phải nằm cùng thư mục và cùng tên gốc với file `.java`.
- MainForm là ngoại lệ, được quản lý bằng source; không tạo MainForm.form.
- Nhánh sửa phải được kiểm tra bằng cách mở thử ít nhất một JFrame, một JPanel và một JDialog trong NetBeans 32 trước khi merge vào main.

Tham khảo: https://docs.oracle.com/netbeans/nb82/netbeans/NBDAG/run_java_guis.htm và https://netbeans.apache.org/tutorial/main/kb/docs/java/quickstart-gui/
