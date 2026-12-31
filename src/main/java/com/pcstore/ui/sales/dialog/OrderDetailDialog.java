package com.pcstore.ui.sales.dialog;

import com.pcstore.model.InvoiceData;
import com.pcstore.service.SalesService;
import com.pcstore.ui.sales.SalesUi;
import com.pcstore.ui.theme.UITheme;
import java.awt.Color;
import java.awt.Window;
import java.util.List;
import java.util.concurrent.Callable;
import javax.swing.JButton;
import javax.swing.JOptionPane;

/** Chi tiết đơn hàng - design this dialog in NetBeans GUI Builder. */
public class OrderDetailDialog extends javax.swing.JDialog {
    private final SalesService salesService = new SalesService();
    private long orderId;
    private SalesService.OrderDetail order;
    private boolean changed;

    public OrderDetailDialog() {
        this((Window) null);
    }

    public OrderDetailDialog(Window owner) {
        super(owner, "Chi tiết đơn hàng", ModalityType.APPLICATION_MODAL);
        initComponents();
        SalesUi.dialog(this, pnlHeader, btnClose, owner, 860, 680);
        for (JButton button : new JButton[]{btnCancelOrder, btnMarkPaid, btnAdvance, btnInvoice}) {
            SalesUi.button(button);
        }
        SalesUi.table(tblItems);
        OrderItemsTable.show(tblItems, List.of());
        btnCancelOrder.setVisible(false);
        btnCancelOrder.addActionListener(e -> {
            String current = order.orderStatus();
            change("Hủy đơn này và hoàn hàng về kho? Không thể hoàn tác.", () -> {
                salesService.cancelOrder(orderId, current);
                return null;
            });
        });
        btnClose.addActionListener(e -> dispose());
        btnInvoice.addActionListener(e -> new InvoiceDialog(this, orderId).setVisible(true));
        btnMarkPaid.addActionListener(e -> change(
                "Ghi nhận đơn này đã thanh toán đủ " + lblTotal.getText() + "?", () -> {
                    salesService.markPaid(orderId);
                    return null;
                }));
        btnAdvance.addActionListener(e -> {
            String current = order.orderStatus();
            change("Chuyển đơn sang trạng thái \""
                    + SalesUi.orderStatus(SalesService.nextStatus(current)) + "\"?", () -> {
                        salesService.advanceOrder(orderId, current);
                        return null;
                    });
        });
        setActionsEnabled(false);
    }

    public OrderDetailDialog(Window owner, long orderId) {
        this(owner);
        this.orderId = orderId;
        load(" ");
    }

    /** True when this dialog changed the order, so the caller should reload its list. */
    public boolean isChanged() {
        return changed;
    }

    private void load(String notice) {
        SalesUi.run(() -> salesService.loadOrder(orderId), loaded -> {
            order = loaded;
            showOrder();
            setActionsEnabled(true);
            message(notice, UITheme.SUCCESS);
        }, this::showError);
    }

    private void showOrder() {
        InvoiceData d = order.invoice();
        lblOrderCode.setText(d.orderCode());
        lblOrderDate.setText(SalesUi.dateTime(d.orderDate()));
        lblStore.setText(d.storeName());
        lblEmployee.setText(d.employeeName());
        lblBuyer.setText(d.customerName().isBlank() ? "Khách lẻ" : d.customerName());
        lblBuyerPhone.setText(d.customerPhone().isBlank() ? "—" : d.customerPhone());
        lblPayment.setText(SalesUi.paymentStatus(d.paymentStatus())
                + " (" + SalesUi.paymentMethod(d.paymentMethod()) + ")");
        lblOrderStatus.setText(SalesUi.orderStatus(order.orderStatus()));
        lblSubtotal.setText(SalesUi.money(d.subtotal()));
        lblDiscount.setText(SalesUi.money(d.discountAmount()));
        lblDiscountCaption.setText(order.promotionCode().isBlank()
                ? "Giảm giá" : "Giảm giá (" + order.promotionCode() + ")");
        lblTotal.setText(SalesUi.money(d.totalAmount()));
        OrderItemsTable.show(tblItems, d.lines().stream().map(line -> new Object[]{line.sku(),
            line.productName(), line.quantity(), line.unitPrice(), line.lineTotal()}).toList());

        String next = SalesService.nextStatus(order.orderStatus());
        btnAdvance.setVisible(next != null);
        if (next != null) btnAdvance.setText("Chuyển: " + SalesUi.orderStatus(next));
        btnCancelOrder.setVisible(SalesService.canCancel(order.orderStatus()));
        btnMarkPaid.setVisible("UNPAID".equals(d.paymentStatus()) && !"CANCELLED".equals(order.orderStatus()));
    }

    /** Asks first, runs the change, then reloads so the dialog shows what was really saved. */
    private void change(String question, Callable<Void> action) {
        if (JOptionPane.showConfirmDialog(this, question, "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        setActionsEnabled(false);
        message("Đang cập nhật...", UITheme.MUTED);
        SalesUi.run(action, done -> {
            changed = true;
            load("Đã cập nhật đơn hàng.");
        }, error -> {
            setActionsEnabled(true);
            showError(error);
        });
    }

    private void setActionsEnabled(boolean enabled) {
        btnCancelOrder.setEnabled(enabled);
        btnMarkPaid.setEnabled(enabled);
        btnAdvance.setEnabled(enabled);
        btnInvoice.setEnabled(enabled);
    }

    private void showError(Throwable error) {
        message(SalesUi.message(error), new Color(185, 55, 55));
    }

    private void message(String text, Color color) {
        lblMessage.setText(text);
        lblMessage.setForeground(color);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnClose = new javax.swing.JButton();
        pnlBody = new javax.swing.JPanel();
        pnlInfo = new javax.swing.JPanel();
        pnlOrderCode = new javax.swing.JPanel();
        lblOrderCodeCaption = new javax.swing.JLabel();
        lblOrderCode = new javax.swing.JLabel();
        pnlOrderDate = new javax.swing.JPanel();
        lblOrderDateCaption = new javax.swing.JLabel();
        lblOrderDate = new javax.swing.JLabel();
        pnlStore = new javax.swing.JPanel();
        lblStoreCaption = new javax.swing.JLabel();
        lblStore = new javax.swing.JLabel();
        pnlEmployee = new javax.swing.JPanel();
        lblEmployeeCaption = new javax.swing.JLabel();
        lblEmployee = new javax.swing.JLabel();
        pnlBuyer = new javax.swing.JPanel();
        lblBuyerCaption = new javax.swing.JLabel();
        lblBuyer = new javax.swing.JLabel();
        pnlBuyerPhone = new javax.swing.JPanel();
        lblBuyerPhoneCaption = new javax.swing.JLabel();
        lblBuyerPhone = new javax.swing.JLabel();
        pnlPayment = new javax.swing.JPanel();
        lblPaymentCaption = new javax.swing.JLabel();
        lblPayment = new javax.swing.JLabel();
        pnlOrderStatus = new javax.swing.JPanel();
        lblOrderStatusCaption = new javax.swing.JLabel();
        lblOrderStatus = new javax.swing.JLabel();
        scrollItems = new javax.swing.JScrollPane();
        tblItems = new javax.swing.JTable();
        pnlTotals = new javax.swing.JPanel();
        pnlSubtotal = new javax.swing.JPanel();
        lblSubtotalCaption = new javax.swing.JLabel();
        lblSubtotal = new javax.swing.JLabel();
        pnlDiscount = new javax.swing.JPanel();
        lblDiscountCaption = new javax.swing.JLabel();
        lblDiscount = new javax.swing.JLabel();
        pnlTotal = new javax.swing.JPanel();
        lblTotalCaption = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        pnlMessage = new javax.swing.JPanel();
        lblMessage = new javax.swing.JLabel();
        pnlFooter = new javax.swing.JPanel();
        btnCancelOrder = new javax.swing.JButton();
        btnMarkPaid = new javax.swing.JButton();
        btnAdvance = new javax.swing.JButton();
        btnInvoice = new javax.swing.JButton();

        setTitle("Chi tiết đơn hàng");
        setModal(true);
        setUndecorated(true);
        getContentPane().setLayout(new java.awt.BorderLayout(0, 0));

        pnlHeader.setBackground(new java.awt.Color(10, 33, 86));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 0));
        pnlHeader.setPreferredSize(new java.awt.Dimension(740, 48));
        pnlHeader.setLayout(new java.awt.BorderLayout(0, 0));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Chi tiết đơn hàng");
        pnlHeader.add(lblTitle, java.awt.BorderLayout.CENTER);

        btnClose.setBackground(new java.awt.Color(10, 33, 86));
        btnClose.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnClose.setForeground(new java.awt.Color(255, 255, 255));
        btnClose.setText("×");
        btnClose.setPreferredSize(new java.awt.Dimension(48, 48));
        pnlHeader.add(btnClose, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlBody.setBackground(new java.awt.Color(255, 255, 255));
        pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 12, 20));
        pnlBody.setLayout(new java.awt.BorderLayout(0, 12));

        pnlInfo.setBackground(new java.awt.Color(255, 255, 255));
        pnlInfo.setLayout(new java.awt.GridLayout(4, 2, 32, 6));

        pnlOrderCode.setBackground(new java.awt.Color(255, 255, 255));
        pnlOrderCode.setLayout(new java.awt.BorderLayout(0, 0));

        lblOrderCodeCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblOrderCodeCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblOrderCodeCaption.setText("Mã đơn");
        pnlOrderCode.add(lblOrderCodeCaption, java.awt.BorderLayout.WEST);

        lblOrderCode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblOrderCode.setForeground(new java.awt.Color(35, 47, 62));
        lblOrderCode.setText("—");
        lblOrderCode.setHorizontalAlignment(4);
        pnlOrderCode.add(lblOrderCode, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlOrderCode);

        pnlOrderDate.setBackground(new java.awt.Color(255, 255, 255));
        pnlOrderDate.setLayout(new java.awt.BorderLayout(0, 0));

        lblOrderDateCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblOrderDateCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblOrderDateCaption.setText("Ngày tạo");
        pnlOrderDate.add(lblOrderDateCaption, java.awt.BorderLayout.WEST);

        lblOrderDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblOrderDate.setForeground(new java.awt.Color(35, 47, 62));
        lblOrderDate.setText("—");
        lblOrderDate.setHorizontalAlignment(4);
        pnlOrderDate.add(lblOrderDate, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlOrderDate);

        pnlStore.setBackground(new java.awt.Color(255, 255, 255));
        pnlStore.setLayout(new java.awt.BorderLayout(0, 0));

        lblStoreCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStoreCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblStoreCaption.setText("Cửa hàng");
        pnlStore.add(lblStoreCaption, java.awt.BorderLayout.WEST);

        lblStore.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStore.setForeground(new java.awt.Color(35, 47, 62));
        lblStore.setText("—");
        lblStore.setHorizontalAlignment(4);
        pnlStore.add(lblStore, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlStore);

        pnlEmployee.setBackground(new java.awt.Color(255, 255, 255));
        pnlEmployee.setLayout(new java.awt.BorderLayout(0, 0));

        lblEmployeeCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEmployeeCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblEmployeeCaption.setText("Nhân viên");
        pnlEmployee.add(lblEmployeeCaption, java.awt.BorderLayout.WEST);

        lblEmployee.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblEmployee.setForeground(new java.awt.Color(35, 47, 62));
        lblEmployee.setText("—");
        lblEmployee.setHorizontalAlignment(4);
        pnlEmployee.add(lblEmployee, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlEmployee);

        pnlBuyer.setBackground(new java.awt.Color(255, 255, 255));
        pnlBuyer.setLayout(new java.awt.BorderLayout(0, 0));

        lblBuyerCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblBuyerCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblBuyerCaption.setText("Người mua");
        pnlBuyer.add(lblBuyerCaption, java.awt.BorderLayout.WEST);

        lblBuyer.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBuyer.setForeground(new java.awt.Color(35, 47, 62));
        lblBuyer.setText("—");
        lblBuyer.setHorizontalAlignment(4);
        pnlBuyer.add(lblBuyer, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlBuyer);

        pnlBuyerPhone.setBackground(new java.awt.Color(255, 255, 255));
        pnlBuyerPhone.setLayout(new java.awt.BorderLayout(0, 0));

        lblBuyerPhoneCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblBuyerPhoneCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblBuyerPhoneCaption.setText("Điện thoại");
        pnlBuyerPhone.add(lblBuyerPhoneCaption, java.awt.BorderLayout.WEST);

        lblBuyerPhone.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBuyerPhone.setForeground(new java.awt.Color(35, 47, 62));
        lblBuyerPhone.setText("—");
        lblBuyerPhone.setHorizontalAlignment(4);
        pnlBuyerPhone.add(lblBuyerPhone, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlBuyerPhone);

        pnlPayment.setBackground(new java.awt.Color(255, 255, 255));
        pnlPayment.setLayout(new java.awt.BorderLayout(0, 0));

        lblPaymentCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblPaymentCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblPaymentCaption.setText("Thanh toán");
        pnlPayment.add(lblPaymentCaption, java.awt.BorderLayout.WEST);

        lblPayment.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPayment.setForeground(new java.awt.Color(35, 47, 62));
        lblPayment.setText("—");
        lblPayment.setHorizontalAlignment(4);
        pnlPayment.add(lblPayment, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlPayment);

        pnlOrderStatus.setBackground(new java.awt.Color(255, 255, 255));
        pnlOrderStatus.setLayout(new java.awt.BorderLayout(0, 0));

        lblOrderStatusCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblOrderStatusCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblOrderStatusCaption.setText("Trạng thái");
        pnlOrderStatus.add(lblOrderStatusCaption, java.awt.BorderLayout.WEST);

        lblOrderStatus.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblOrderStatus.setForeground(new java.awt.Color(35, 47, 62));
        lblOrderStatus.setText("—");
        lblOrderStatus.setHorizontalAlignment(4);
        pnlOrderStatus.add(lblOrderStatus, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlOrderStatus);

        pnlBody.add(pnlInfo, java.awt.BorderLayout.NORTH);

        scrollItems.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblItems.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        tblItems.setRowHeight(36);
        scrollItems.setViewportView(tblItems);

        pnlBody.add(scrollItems, java.awt.BorderLayout.CENTER);

        pnlTotals.setBackground(new java.awt.Color(255, 255, 255));
        pnlTotals.setLayout(new javax.swing.BoxLayout(pnlTotals, javax.swing.BoxLayout.Y_AXIS));

        pnlSubtotal.setBackground(new java.awt.Color(255, 255, 255));
        pnlSubtotal.setLayout(new java.awt.BorderLayout(0, 0));

        lblSubtotalCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblSubtotalCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblSubtotalCaption.setText("Tạm tính");
        pnlSubtotal.add(lblSubtotalCaption, java.awt.BorderLayout.WEST);

        lblSubtotal.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtotal.setForeground(new java.awt.Color(35, 47, 62));
        lblSubtotal.setText("0 ₫");
        lblSubtotal.setHorizontalAlignment(4);
        pnlSubtotal.add(lblSubtotal, java.awt.BorderLayout.EAST);

        pnlTotals.add(pnlSubtotal);

        pnlDiscount.setBackground(new java.awt.Color(255, 255, 255));
        pnlDiscount.setLayout(new java.awt.BorderLayout(0, 0));

        lblDiscountCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblDiscountCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblDiscountCaption.setText("Giảm giá");
        pnlDiscount.add(lblDiscountCaption, java.awt.BorderLayout.WEST);

        lblDiscount.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDiscount.setForeground(new java.awt.Color(35, 47, 62));
        lblDiscount.setText("0 ₫");
        lblDiscount.setHorizontalAlignment(4);
        pnlDiscount.add(lblDiscount, java.awt.BorderLayout.EAST);

        pnlTotals.add(pnlDiscount);

        pnlTotal.setBackground(new java.awt.Color(255, 255, 255));
        pnlTotal.setLayout(new java.awt.BorderLayout(0, 0));

        lblTotalCaption.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotalCaption.setForeground(new java.awt.Color(35, 47, 62));
        lblTotalCaption.setText("Tổng tiền");
        pnlTotal.add(lblTotalCaption, java.awt.BorderLayout.WEST);

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(37, 99, 235));
        lblTotal.setText("0 ₫");
        lblTotal.setHorizontalAlignment(4);
        pnlTotal.add(lblTotal, java.awt.BorderLayout.EAST);

        pnlTotals.add(pnlTotal);

        pnlMessage.setBackground(new java.awt.Color(255, 255, 255));
        pnlMessage.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 0, 0));
        pnlMessage.setLayout(new java.awt.BorderLayout(0, 0));

        lblMessage.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblMessage.setForeground(new java.awt.Color(111, 125, 144));
        lblMessage.setText(" ");
        pnlMessage.add(lblMessage, java.awt.BorderLayout.CENTER);

        pnlTotals.add(pnlMessage);

        pnlBody.add(pnlTotals, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlBody, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnCancelOrder.setBackground(new java.awt.Color(255, 255, 255));
        btnCancelOrder.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancelOrder.setForeground(new java.awt.Color(185, 55, 55));
        btnCancelOrder.setText("Hủy đơn");
        btnCancelOrder.setPreferredSize(new java.awt.Dimension(90, 36));
        pnlFooter.add(btnCancelOrder);

        btnMarkPaid.setBackground(new java.awt.Color(255, 255, 255));
        btnMarkPaid.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnMarkPaid.setForeground(new java.awt.Color(35, 47, 62));
        btnMarkPaid.setText("Ghi nhận đã thanh toán");
        btnMarkPaid.setPreferredSize(new java.awt.Dimension(180, 36));
        pnlFooter.add(btnMarkPaid);

        btnAdvance.setBackground(new java.awt.Color(255, 255, 255));
        btnAdvance.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnAdvance.setForeground(new java.awt.Color(35, 47, 62));
        btnAdvance.setText("Chuyển trạng thái");
        btnAdvance.setPreferredSize(new java.awt.Dimension(180, 36));
        pnlFooter.add(btnAdvance);

        btnInvoice.setBackground(new java.awt.Color(37, 99, 235));
        btnInvoice.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnInvoice.setForeground(new java.awt.Color(255, 255, 255));
        btnInvoice.setText("Xem hóa đơn");
        btnInvoice.setPreferredSize(new java.awt.Dimension(120, 36));
        pnlFooter.add(btnInvoice);

        getContentPane().add(pnlFooter, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdvance;
    private javax.swing.JButton btnCancelOrder;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnInvoice;
    private javax.swing.JButton btnMarkPaid;
    private javax.swing.JLabel lblBuyer;
    private javax.swing.JLabel lblBuyerCaption;
    private javax.swing.JLabel lblBuyerPhone;
    private javax.swing.JLabel lblBuyerPhoneCaption;
    private javax.swing.JLabel lblDiscount;
    private javax.swing.JLabel lblDiscountCaption;
    private javax.swing.JLabel lblEmployee;
    private javax.swing.JLabel lblEmployeeCaption;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel lblOrderCode;
    private javax.swing.JLabel lblOrderCodeCaption;
    private javax.swing.JLabel lblOrderDate;
    private javax.swing.JLabel lblOrderDateCaption;
    private javax.swing.JLabel lblOrderStatus;
    private javax.swing.JLabel lblOrderStatusCaption;
    private javax.swing.JLabel lblPayment;
    private javax.swing.JLabel lblPaymentCaption;
    private javax.swing.JLabel lblStore;
    private javax.swing.JLabel lblStoreCaption;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblSubtotalCaption;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalCaption;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlBuyer;
    private javax.swing.JPanel pnlBuyerPhone;
    private javax.swing.JPanel pnlDiscount;
    private javax.swing.JPanel pnlEmployee;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlInfo;
    private javax.swing.JPanel pnlMessage;
    private javax.swing.JPanel pnlOrderCode;
    private javax.swing.JPanel pnlOrderDate;
    private javax.swing.JPanel pnlOrderStatus;
    private javax.swing.JPanel pnlPayment;
    private javax.swing.JPanel pnlStore;
    private javax.swing.JPanel pnlSubtotal;
    private javax.swing.JPanel pnlTotal;
    private javax.swing.JPanel pnlTotals;
    private javax.swing.JScrollPane scrollItems;
    private javax.swing.JTable tblItems;
    // End of variables declaration//GEN-END:variables
}
