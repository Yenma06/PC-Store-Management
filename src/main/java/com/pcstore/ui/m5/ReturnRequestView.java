package com.pcstore.ui.m5;

import com.pcstore.service.AfterSalesService;
import javax.swing.*;

/** Order-level return request shared by the employee and customer dialogs. */
public final class ReturnRequestView {
    private final AfterSalesService service = new AfterSalesService();
    private String submittedCode;

    public ReturnRequestView(JDialog owner, boolean customer, JTextField order, JComboBox<String> requestType,
                             JTextArea reason, JTextArea description,
                             JLabel status, JButton cancel, JButton send, JButton find, JLabel customerName) {
        owner.getRootPane().setDefaultButton(send);
        cancel.addActionListener(event -> owner.dispose());
        if (find != null) {
            find.addActionListener(event -> {
                String code = order.getText();
                customerName.setText(" ");
                M5View.run(status, "Đang tìm đơn hàng…", () -> service.returnOrder(code), result -> {
                    if (!code.equals(order.getText())) return;
                    if (result.isEmpty()) {
                        status.setText("Không tìm thấy đơn đã thanh toán tại cửa hàng.");
                    } else {
                        String name = M5View.text(result.get(0), "customer_name");
                        customerName.setText(name.isBlank() ? "Khách lẻ" : name);
                    }
                }, find, send);
            });
        }
        JButton[] actions = find == null ? new JButton[]{send, cancel} : new JButton[]{find, send, cancel};
        send.addActionListener(event -> {
            String code = order.getText();
            if (requestType.getSelectedIndex() <= 0 || reason.getText().isBlank()) {
                status.setText("Hãy chọn loại yêu cầu và nhập lý do đổi trả.");
                return;
            }
            String message = requestMessage((String) requestType.getSelectedItem(), reason.getText(),
                    description.getText());
            M5View.run(status, "Đang gửi yêu cầu…", () -> customer
                    ? service.createCustomerReturn(code, message) : service.createStoreReturn(code, message), saved -> {
                        submittedCode = saved;
                        JOptionPane.showMessageDialog(owner, "Mã yêu cầu đổi trả: " + saved);
                        owner.dispose();
                    }, actions);
        });
    }

    private static String requestMessage(String type, String reason, String description) {
        String message = "Loại yêu cầu: " + type + "\nLý do: " + reason.strip();
        return description.isBlank() ? message : message + "\nMô tả thêm: " + description.strip();
    }

    public boolean wasSubmitted() {
        return submittedCode != null;
    }
}
