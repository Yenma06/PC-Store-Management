package com.pcstore.ui.sales.dialog;

import com.pcstore.config.AppSession;
import com.pcstore.model.CartItem;
import com.pcstore.model.OrderDraft;
import com.pcstore.service.SalesService;
import com.pcstore.ui.sales.SalesUi;
import com.pcstore.ui.theme.UITheme;
import java.awt.Color;
import java.awt.Window;
import java.sql.SQLException;
import java.util.List;
import javax.swing.ButtonGroup;

/** Thanh toán đơn hàng - design this dialog in NetBeans GUI Builder. */
public class CheckoutDialog extends javax.swing.JDialog {
    private final SalesService salesService = new SalesService();
    private final List<CartItem> cart;
    private final String voucher;
    private final Long customerId;
    /** One code per dialog: retrying after a lost connection can never save a second order. */
    private final String orderCode = SalesService.newOrderCode();

    private SalesService.OrderPreview preview;
    private boolean saving;
    private Long savedOrderId;

    public CheckoutDialog() {
        this((Window) null);
    }

    public CheckoutDialog(Window owner) {
        this(owner, List.of(), null, null, "Khách lẻ", false);
    }

    public CheckoutDialog(Window owner, List<CartItem> cart, String voucher,
                          Long customerId, String buyerName, boolean transfer) {
        super(owner, "Thanh toán đơn hàng", ModalityType.APPLICATION_MODAL);
        this.cart = List.copyOf(cart);
        this.voucher = voucher;
        this.customerId = customerId;
        initComponents();
        SalesUi.dialog(this, pnlHeader, btnClose, owner, 820, 640);
        SalesUi.button(btnCancel);
        SalesUi.button(btnConfirm);
        SalesUi.table(tblItems);
        ButtonGroup methods = new ButtonGroup();
        methods.add(rdoCash);
        methods.add(rdoTransfer);
        rdoTransfer.setSelected(transfer);

        lblEmployee.setText(AppSession.getFullName());
        lblBuyer.setText(buyerName);
        lblVoucher.setText(voucher == null ? "Không dùng" : voucher);
        btnClose.addActionListener(e -> close());
        btnCancel.addActionListener(e -> close());
        btnConfirm.addActionListener(e -> confirm());
        getRootPane().setDefaultButton(btnConfirm);
        btnConfirm.setEnabled(false);
        OrderItemsTable.show(tblItems, List.of());
        if (!this.cart.isEmpty()) loadPrices(null);
    }

    /** Id of the order that was saved, or null when the cashier went back. */
    public Long getSavedOrderId() {
        return savedOrderId;
    }

    /** Reads current prices so that the confirmed total is the one that gets saved. */
    private void loadPrices(String notice) {
        btnConfirm.setEnabled(false);
        message(notice == null ? "Đang tính lại giá..." : notice, UITheme.MUTED);
        record Loaded(SalesService.OrderPreview preview, String store) { }
        SalesUi.run(() -> new Loaded(salesService.previewOrder(cart, voucher),
                salesService.currentStoreName()), loaded -> {
            preview = loaded.preview();
            lblStore.setText(loaded.store());
            OrderItemsTable.show(tblItems, preview.items().stream()
                    .map(i -> new Object[]{i.sku(), i.productName(), i.quantity(), i.unitPrice(), i.lineTotal()})
                    .toList());
            lblSubtotal.setText(SalesUi.money(preview.subtotal()));
            lblDiscount.setText(SalesUi.money(preview.discount()));
            lblTotal.setText(SalesUi.money(preview.total()));
            btnConfirm.setEnabled(true);
            boolean changed = !preview.items().equals(cart);
            if (notice != null) message(notice, UITheme.WARNING);
            else if (changed) message("Giá bán đã thay đổi so với giỏ hàng. Vui lòng kiểm tra lại tổng tiền.",
                    UITheme.WARNING);
            else message("Kiểm tra thông tin rồi bấm Xác nhận thanh toán.", UITheme.MUTED);
        }, this::showError);
    }

    private void confirm() {
        if (saving || preview == null) return;
        saving = true;
        btnConfirm.setEnabled(false);
        btnCancel.setEnabled(false);
        rdoCash.setEnabled(false);
        rdoTransfer.setEnabled(false);
        message("Đang lưu đơn hàng...", UITheme.MUTED);
        OrderDraft draft = new OrderDraft(customerId, AppSession.getEmployeeId(), AppSession.getStoreId(),
                orderCode, voucher, rdoCash.isSelected() ? "CASH" : "TRANSFER", "PAID", "COMPLETED", cart);
        SalesUi.run(() -> salesService.createPaidOrder(draft, preview.total()), orderId -> {
            savedOrderId = orderId;
            dispose();
        }, error -> {
            saving = false;
            btnCancel.setEnabled(true);
            rdoCash.setEnabled(true);
            rdoTransfer.setEnabled(true);
            if (error instanceof SalesService.PriceChangedException) loadPrices(SalesUi.message(error));
            else {
                btnConfirm.setEnabled(true);
                showError(error);
            }
        });
    }

    private void showError(Throwable error) {
        // 2601/2627: the unique order code exists, so an earlier attempt did reach the database.
        boolean alreadySaved = error instanceof SQLException sql
                && (sql.getErrorCode() == 2601 || sql.getErrorCode() == 2627);
        if (alreadySaved) btnConfirm.setEnabled(false);
        message(alreadySaved
                ? "Đơn " + orderCode + " đã được lưu trước đó. Kiểm tra trong Quản lý đơn hàng."
                : withProductNames(SalesUi.message(error), cart), new Color(185, 55, 55));
    }

    /** InventoryService and ProductService report product ids; the cashier needs the names. */
    public static String withProductNames(String message, List<CartItem> items) {
        String result = message;
        for (CartItem item : items) {
            result = result.replaceAll("product_id=" + item.productId() + "(?!\\d)",
                    java.util.regex.Matcher.quoteReplacement(item.productName()));
        }
        return result;
    }

    private void message(String text, Color color) {
        lblMessage.setText(text);
        lblMessage.setToolTipText(text);
        lblMessage.setForeground(color);
    }

    /** Leaving while the order is being saved would hide its result. */
    private void close() {
        if (!saving) dispose();
    }

    @Override protected void processWindowEvent(java.awt.event.WindowEvent e) {
        if (e.getID() == java.awt.event.WindowEvent.WINDOW_CLOSING && saving) return;
        super.processWindowEvent(e);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnClose = new javax.swing.JButton();
        pnlBody = new javax.swing.JPanel();
        pnlInfo = new javax.swing.JPanel();
        pnlStore = new javax.swing.JPanel();
        lblStoreCaption = new javax.swing.JLabel();
        lblStore = new javax.swing.JLabel();
        pnlEmployee = new javax.swing.JPanel();
        lblEmployeeCaption = new javax.swing.JLabel();
        lblEmployee = new javax.swing.JLabel();
        pnlBuyer = new javax.swing.JPanel();
        lblBuyerCaption = new javax.swing.JLabel();
        lblBuyer = new javax.swing.JLabel();
        pnlVoucher = new javax.swing.JPanel();
        lblVoucherCaption = new javax.swing.JLabel();
        lblVoucher = new javax.swing.JLabel();
        scrollItems = new javax.swing.JScrollPane();
        tblItems = new javax.swing.JTable();
        pnlPayment = new javax.swing.JPanel();
        pnlMethod = new javax.swing.JPanel();
        lblMethod = new javax.swing.JLabel();
        rdoCash = new javax.swing.JRadioButton();
        rdoTransfer = new javax.swing.JRadioButton();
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
        btnCancel = new javax.swing.JButton();
        btnConfirm = new javax.swing.JButton();

        setTitle("Thanh toán đơn hàng");
        setModal(true);
        setUndecorated(true);
        getContentPane().setLayout(new java.awt.BorderLayout(0, 0));

        pnlHeader.setBackground(new java.awt.Color(10, 33, 86));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 0));
        pnlHeader.setPreferredSize(new java.awt.Dimension(740, 48));
        pnlHeader.setLayout(new java.awt.BorderLayout(0, 0));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Xác nhận thanh toán");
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
        pnlInfo.setLayout(new java.awt.GridLayout(2, 2, 32, 6));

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
        lblBuyer.setText("Khách lẻ");
        lblBuyer.setHorizontalAlignment(4);
        pnlBuyer.add(lblBuyer, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlBuyer);

        pnlVoucher.setBackground(new java.awt.Color(255, 255, 255));
        pnlVoucher.setLayout(new java.awt.BorderLayout(0, 0));

        lblVoucherCaption.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblVoucherCaption.setForeground(new java.awt.Color(111, 125, 144));
        lblVoucherCaption.setText("Voucher");
        pnlVoucher.add(lblVoucherCaption, java.awt.BorderLayout.WEST);

        lblVoucher.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblVoucher.setForeground(new java.awt.Color(35, 47, 62));
        lblVoucher.setText("Không dùng");
        lblVoucher.setHorizontalAlignment(4);
        pnlVoucher.add(lblVoucher, java.awt.BorderLayout.EAST);

        pnlInfo.add(pnlVoucher);

        pnlBody.add(pnlInfo, java.awt.BorderLayout.NORTH);

        scrollItems.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblItems.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        tblItems.setRowHeight(36);
        scrollItems.setViewportView(tblItems);

        pnlBody.add(scrollItems, java.awt.BorderLayout.CENTER);

        pnlPayment.setBackground(new java.awt.Color(255, 255, 255));
        pnlPayment.setLayout(new javax.swing.BoxLayout(pnlPayment, javax.swing.BoxLayout.Y_AXIS));

        pnlMethod.setBackground(new java.awt.Color(255, 255, 255));
        pnlMethod.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        lblMethod.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMethod.setForeground(new java.awt.Color(35, 47, 62));
        lblMethod.setText("Hình thức thanh toán");
        pnlMethod.add(lblMethod);

        rdoCash.setBackground(new java.awt.Color(255, 255, 255));
        rdoCash.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        rdoCash.setText("Tiền mặt");
        rdoCash.setSelected(true);
        pnlMethod.add(rdoCash);

        rdoTransfer.setBackground(new java.awt.Color(255, 255, 255));
        rdoTransfer.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        rdoTransfer.setText("Chuyển khoản (mô phỏng)");
        pnlMethod.add(rdoTransfer);

        pnlPayment.add(pnlMethod);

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

        pnlPayment.add(pnlTotals);

        pnlMessage.setBackground(new java.awt.Color(255, 255, 255));
        pnlMessage.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 0, 0));
        pnlMessage.setLayout(new java.awt.BorderLayout(0, 0));

        lblMessage.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblMessage.setForeground(new java.awt.Color(111, 125, 144));
        lblMessage.setText("Đang tính lại giá...");
        pnlMessage.add(lblMessage, java.awt.BorderLayout.CENTER);

        pnlPayment.add(pnlMessage);

        pnlBody.add(pnlPayment, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlBody, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnCancel.setBackground(new java.awt.Color(255, 255, 255));
        btnCancel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(35, 47, 62));
        btnCancel.setText("Quay lại");
        btnCancel.setPreferredSize(new java.awt.Dimension(100, 36));
        pnlFooter.add(btnCancel);

        btnConfirm.setBackground(new java.awt.Color(37, 99, 235));
        btnConfirm.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnConfirm.setForeground(new java.awt.Color(255, 255, 255));
        btnConfirm.setText("Xác nhận thanh toán");
        btnConfirm.setPreferredSize(new java.awt.Dimension(180, 36));
        pnlFooter.add(btnConfirm);

        getContentPane().add(pnlFooter, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnConfirm;
    private javax.swing.JLabel lblBuyer;
    private javax.swing.JLabel lblBuyerCaption;
    private javax.swing.JLabel lblDiscount;
    private javax.swing.JLabel lblDiscountCaption;
    private javax.swing.JLabel lblEmployee;
    private javax.swing.JLabel lblEmployeeCaption;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel lblMethod;
    private javax.swing.JLabel lblStore;
    private javax.swing.JLabel lblStoreCaption;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblSubtotalCaption;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalCaption;
    private javax.swing.JLabel lblVoucher;
    private javax.swing.JLabel lblVoucherCaption;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlBuyer;
    private javax.swing.JPanel pnlDiscount;
    private javax.swing.JPanel pnlEmployee;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlInfo;
    private javax.swing.JPanel pnlMessage;
    private javax.swing.JPanel pnlMethod;
    private javax.swing.JPanel pnlPayment;
    private javax.swing.JPanel pnlStore;
    private javax.swing.JPanel pnlSubtotal;
    private javax.swing.JPanel pnlTotal;
    private javax.swing.JPanel pnlTotals;
    private javax.swing.JPanel pnlVoucher;
    private javax.swing.JRadioButton rdoCash;
    private javax.swing.JRadioButton rdoTransfer;
    private javax.swing.JScrollPane scrollItems;
    private javax.swing.JTable tblItems;
    // End of variables declaration//GEN-END:variables
}
