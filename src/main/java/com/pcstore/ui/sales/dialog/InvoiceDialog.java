package com.pcstore.ui.sales.dialog;

import com.pcstore.model.InvoiceData;
import com.pcstore.model.InvoiceLine;
import com.pcstore.service.SalesService;
import com.pcstore.ui.sales.SalesUi;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import javax.swing.JEditorPane;
import javax.swing.JOptionPane;

/** Hóa đơn bán hàng - design this dialog in NetBeans GUI Builder. */
public class InvoiceDialog extends javax.swing.JDialog {
    private final SalesService salesService = new SalesService();

    public InvoiceDialog() {
        this((Window) null);
    }

    public InvoiceDialog(Window owner) {
        super(owner, "Hóa đơn bán hàng", ModalityType.APPLICATION_MODAL);
        initComponents();
        SalesUi.dialog(this, pnlHeader, btnClose, owner, 680, 720);
        SalesUi.button(btnPrint);
        SalesUi.button(btnDone);
        epInvoice.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        btnClose.addActionListener(e -> dispose());
        btnDone.addActionListener(e -> dispose());
        btnPrint.addActionListener(e -> printInvoice());
        btnPrint.setEnabled(false);
    }

    /** Shows the invoice of a saved order, always read back from the database. */
    public InvoiceDialog(Window owner, long orderId) {
        this(owner);
        epInvoice.setText("<p>Đang tải hóa đơn...</p>");
        SalesUi.run(() -> salesService.loadOrder(orderId).invoice(), invoice -> {
            epInvoice.setText(html(invoice));
            epInvoice.setCaretPosition(0);
            btnPrint.setEnabled(true);
        }, error -> epInvoice.setText("<p>Không tải được hóa đơn: "
                + escape(SalesUi.message(error)) + "</p>"));
    }

    private void printInvoice() {
        try {
            epInvoice.print(null, new MessageFormat("Trang {0}"));
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Không in được hóa đơn: " + SalesUi.message(ex),
                    "In hóa đơn", JOptionPane.ERROR_MESSAGE);
        }
    }

    static String html(InvoiceData d) {
        StringBuilder rows = new StringBuilder();
        for (InvoiceLine line : d.lines()) {
            rows.append("<tr><td>").append(escape(line.productName())).append("<br><font color='#6f7d90'>")
                    .append(escape(line.sku())).append("</font></td><td align='right'>").append(line.quantity())
                    .append("</td><td align='right'>").append(SalesUi.money(line.unitPrice()))
                    .append("</td><td align='right'>").append(SalesUi.money(line.lineTotal())).append("</td></tr>");
        }
        String buyer = d.customerName().isBlank() ? "Khách lẻ" : d.customerName()
                + (d.customerPhone().isBlank() ? "" : " - " + d.customerPhone());
        return "<html><body style='font-family:Segoe UI,sans-serif;font-size:11pt;margin:14px'>"
                + "<h2 align='center'>" + escape(d.storeName()) + "</h2>"
                + "<h3 align='center'>HÓA ĐƠN BÁN HÀNG</h3>"
                + "<p>Mã đơn: <b>" + escape(d.orderCode()) + "</b><br>"
                + "Ngày: " + SalesUi.dateTime(d.orderDate()) + "<br>"
                + "Thu ngân: " + escape(d.employeeName()) + "<br>"
                + "Người mua: " + escape(buyer) + "</p>"
                + "<table width='100%' border='0' cellspacing='0' cellpadding='5'>"
                + "<tr bgcolor='#f1f5fb'><th align='left'>Sản phẩm</th><th align='right'>SL</th>"
                + "<th align='right'>Đơn giá</th><th align='right'>Thành tiền</th></tr>" + rows + "</table><hr>"
                + "<table width='100%' border='0' cellspacing='0' cellpadding='3'>"
                + total("Tạm tính", SalesUi.money(d.subtotal()))
                + total("Giảm giá", SalesUi.money(d.discountAmount()))
                + total("<b>Tổng tiền</b>", "<b>" + SalesUi.money(d.totalAmount()) + "</b>")
                + total("Hình thức thanh toán", SalesUi.paymentMethod(d.paymentMethod()))
                + total("Trạng thái", SalesUi.paymentStatus(d.paymentStatus()))
                + "</table><p align='center'>Cảm ơn quý khách!</p></body></html>";
    }

    private static String total(String label, String value) {
        return "<tr><td>" + label + "</td><td align='right'>" + value + "</td></tr>";
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnClose = new javax.swing.JButton();
        pnlBody = new javax.swing.JPanel();
        scrollInvoice = new javax.swing.JScrollPane();
        epInvoice = new javax.swing.JEditorPane();
        pnlFooter = new javax.swing.JPanel();
        btnPrint = new javax.swing.JButton();
        btnDone = new javax.swing.JButton();

        setTitle("Hóa đơn bán hàng");
        setModal(true);
        setUndecorated(true);
        getContentPane().setLayout(new java.awt.BorderLayout(0, 0));

        pnlHeader.setBackground(new java.awt.Color(10, 33, 86));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 0));
        pnlHeader.setPreferredSize(new java.awt.Dimension(740, 48));
        pnlHeader.setLayout(new java.awt.BorderLayout(0, 0));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Hóa đơn bán hàng");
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
        pnlBody.setLayout(new java.awt.BorderLayout(0, 0));

        scrollInvoice.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        epInvoice.setBackground(new java.awt.Color(255, 255, 255));
        epInvoice.setEditable(false);
        epInvoice.setContentType("text/html");
        scrollInvoice.setViewportView(epInvoice);

        pnlBody.add(scrollInvoice, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlBody, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnPrint.setBackground(new java.awt.Color(37, 99, 235));
        btnPrint.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPrint.setForeground(new java.awt.Color(255, 255, 255));
        btnPrint.setText("In hóa đơn");
        btnPrint.setPreferredSize(new java.awt.Dimension(120, 36));
        pnlFooter.add(btnPrint);

        btnDone.setBackground(new java.awt.Color(255, 255, 255));
        btnDone.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnDone.setForeground(new java.awt.Color(35, 47, 62));
        btnDone.setText("Đóng");
        btnDone.setPreferredSize(new java.awt.Dimension(90, 36));
        pnlFooter.add(btnDone);

        getContentPane().add(pnlFooter, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnDone;
    private javax.swing.JButton btnPrint;
    private javax.swing.JEditorPane epInvoice;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JScrollPane scrollInvoice;
    // End of variables declaration//GEN-END:variables
}
