package com.pcstore.ui.sales;

import com.pcstore.config.AppSession;
import com.pcstore.model.CartItem;
import com.pcstore.service.SalesService;
import com.pcstore.ui.sales.dialog.CheckoutDialog;
import com.pcstore.ui.sales.dialog.InvoiceDialog;
import com.pcstore.ui.theme.UITheme;
import java.awt.Color;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Bán hàng POS - M3 owns this form.
 * Design this class in NetBeans GUI Builder. Keep database code in DAO/Service packages.
 */
public class SalesPanel extends javax.swing.JPanel {
    private static final String ALL_CATEGORIES = "Tất cả danh mục";
    private static final Color ERROR = new Color(185, 55, 55);

    private final SalesService salesService = new SalesService();
    private final Map<Long, Map<String, Object>> products = new LinkedHashMap<>();
    private final CartTableModel cart = new CartTableModel(this::warn);
    private final DefaultTableModel productModel = new DefaultTableModel(
            new Object[]{"ID", "SKU", "Tên sản phẩm", "Danh mục", "Giá bán", "Tồn"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 0 -> Long.class;
                case 4 -> BigDecimal.class;
                case 5 -> Integer.class;
                default -> String.class;
            };
        }
    };
    private final TableRowSorter<DefaultTableModel> productSorter = new TableRowSorter<>(productModel);

    private Long customerId;
    private String appliedVoucher;
    /** Identifies the newest price request, so that late answers for an older cart are dropped. */
    private int priceRequest;
    private boolean pricing;
    private boolean loading;

    public SalesPanel() {
        initComponents();
        setName("SalesPanel");
        for (JButton button : new JButton[]{btnRefresh, btnAddToCart, btnClearCart, btnFindBuyer,
            btnClearBuyer, btnDecrease, btnIncrease, btnRemove, btnApplyVoucher, btnCheckout}) {
            SalesUi.button(button);
        }
        SalesUi.field(txtSearch);
        SalesUi.field(txtBuyerPhone);
        SalesUi.field(txtVoucher);

        tblProducts.setModel(productModel);
        tblProducts.setRowSorter(productSorter);
        SalesUi.table(tblProducts);
        tblProducts.removeColumn(tblProducts.getColumnModel().getColumn(0));
        SalesUi.widths(tblProducts, 130, 300, 100, 110, 50);
        tblCart.setModel(cart);
        SalesUi.table(tblCart);
        SalesUi.widths(tblCart, 180, 95, 36, 105);
        // Finish a typed quantity when focus moves to a button instead of dropping it.
        tblCart.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        ButtonGroup methods = new ButtonGroup();
        methods.add(rdoCash);
        methods.add(rdoTransfer);

        installActions();
        cartChanged();
    }

    private void installActions() {
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterProducts(); }
            @Override public void removeUpdate(DocumentEvent e) { filterProducts(); }
            @Override public void changedUpdate(DocumentEvent e) { filterProducts(); }
        });
        cboCategory.addActionListener(e -> filterProducts());
        btnRefresh.addActionListener(e -> refreshData());
        btnAddToCart.addActionListener(e -> addSelectedProduct());
        tblProducts.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)
                        && tblProducts.rowAtPoint(e.getPoint()) >= 0) {
                    addSelectedProduct();
                }
            }
        });
        btnIncrease.addActionListener(e -> withCartRow(row -> cart.changeQuantity(row, 1)));
        btnDecrease.addActionListener(e -> withCartRow(row -> cart.changeQuantity(row, -1)));
        btnRemove.addActionListener(e -> withCartRow(cart::remove));
        btnClearCart.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Xóa toàn bộ sản phẩm trong giỏ?", "Xóa giỏ hàng",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                resetSale();
            }
        });
        cart.addTableModelListener(e -> cartChanged());
        btnFindBuyer.addActionListener(e -> findBuyer());
        txtBuyerPhone.addActionListener(e -> findBuyer());
        btnClearBuyer.addActionListener(e -> selectBuyer(null, null));
        btnApplyVoucher.addActionListener(e -> applyVoucher());
        txtVoucher.addActionListener(e -> applyVoucher());
        btnCheckout.addActionListener(e -> openCheckoutDialog());
        // MainForm switches cards without telling the page, so reload whenever it becomes visible.
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) refreshData();
        });
    }

    /** Reloads prices and stock of the signed-in employee's store; the cart is kept. */
    public void refreshData() {
        if (loading) return;
        if (!AppSession.isAuthenticated()) {
            lblProductStatus.setText("Đăng nhập bằng tài khoản nhân viên để bán hàng.");
            return;
        }
        loading = true;
        btnRefresh.setEnabled(false);
        lblProductStatus.setText("Đang tải sản phẩm...");
        SalesUi.run(salesService::sellableProducts, rows -> {
            loading = false;
            btnRefresh.setEnabled(true);
            showProducts(rows);
        }, error -> {
            loading = false;
            btnRefresh.setEnabled(true);
            lblProductStatus.setText("Không tải được sản phẩm: " + SalesUi.message(error));
        });
    }

    private void showProducts(List<Map<String, Object>> rows) {
        Object category = cboCategory.getSelectedItem();
        products.clear();
        productModel.setRowCount(0);
        TreeSet<String> categories = new TreeSet<>();
        for (Map<String, Object> row : rows) {
            long id = ((Number) row.get("product_id")).longValue();
            products.put(id, row);
            categories.add((String) row.get("category_name"));
            productModel.addRow(new Object[]{id, row.get("sku"), row.get("product_name"),
                row.get("category_name"), row.get("sale_price"), row.get("quantity")});
        }
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement(ALL_CATEGORIES);
        categories.forEach(model::addElement);
        cboCategory.setModel(model);
        cboCategory.setSelectedItem(categories.contains(category) ? category : ALL_CATEGORIES);
        filterProducts();
        cart.refresh(products);
    }

    private void filterProducts() {
        String keyword = txtSearch.getText().trim().toLowerCase(Locale.ROOT);
        Object category = cboCategory.getSelectedItem();
        productSorter.setRowFilter(new RowFilter<>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> row) {
                return (ALL_CATEGORIES.equals(category) || row.getStringValue(3).equals(category))
                        && (row.getStringValue(1).toLowerCase(Locale.ROOT).contains(keyword)
                        || row.getStringValue(2).toLowerCase(Locale.ROOT).contains(keyword));
            }
        });
        lblProductStatus.setText(tblProducts.getRowCount() + " sản phẩm đang bán");
    }

    private void addSelectedProduct() {
        int row = tblProducts.getSelectedRow();
        if (row < 0) {
            warn("Chọn một sản phẩm trong danh sách trước.");
            return;
        }
        long id = (Long) productModel.getValueAt(tblProducts.convertRowIndexToModel(row), 0);
        Map<String, Object> product = products.get(id);
        int cartRow = cart.add(id, (String) product.get("sku"), (String) product.get("product_name"),
                (BigDecimal) product.get("sale_price"), ((Number) product.get("quantity")).intValue());
        if (cartRow >= 0) tblCart.setRowSelectionInterval(cartRow, cartRow);
    }

    private void withCartRow(java.util.function.IntConsumer action) {
        int row = tblCart.getSelectedRow();
        if (row < 0) {
            warn("Chọn một dòng trong giỏ hàng trước.");
            return;
        }
        action.accept(row);
        if (cart.getRowCount() > 0) {
            int next = Math.min(row, cart.getRowCount() - 1);
            tblCart.setRowSelectionInterval(next, next);
        }
    }

    /** Local subtotal at once; the voucher is always re-checked by PromotionService. */
    private void cartChanged() {
        priceRequest++;
        pricing = false;
        BigDecimal subtotal = cart.subtotal();
        showTotals(subtotal, BigDecimal.ZERO, subtotal);
        if (appliedVoucher != null && cart.getRowCount() > 0) checkVoucher(appliedVoucher);
        else if (appliedVoucher == null) voucherStatus(" ", UITheme.MUTED);
        updateButtons();
    }

    private void showTotals(BigDecimal subtotal, BigDecimal discount, BigDecimal total) {
        lblSubtotal.setText(SalesUi.money(subtotal));
        lblDiscount.setText(SalesUi.money(discount));
        lblTotal.setText(SalesUi.money(total));
    }

    private void updateButtons() {
        boolean hasItems = cart.getRowCount() > 0;
        btnCheckout.setEnabled(hasItems && !pricing);
        btnClearCart.setEnabled(hasItems);
        btnDecrease.setEnabled(hasItems);
        btnIncrease.setEnabled(hasItems);
        btnRemove.setEnabled(hasItems);
        btnClearBuyer.setVisible(customerId != null);
    }

    private void applyVoucher() {
        String code = txtVoucher.getText().trim();
        appliedVoucher = null;
        if (code.isEmpty()) {
            cartChanged();
        } else if (cart.getRowCount() == 0) {
            voucherStatus("Thêm sản phẩm vào giỏ trước khi áp dụng voucher.", ERROR);
        } else {
            checkVoucher(code);
        }
    }

    private void checkVoucher(String code) {
        int request = ++priceRequest;
        pricing = true;
        updateButtons();
        voucherStatus("Đang kiểm tra voucher...", UITheme.MUTED);
        List<CartItem> items = cart.items();
        SalesUi.run(() -> salesService.previewOrder(items, code), preview -> {
            if (request != priceRequest) return;
            pricing = false;
            appliedVoucher = code;
            showTotals(preview.subtotal(), preview.discount(), preview.total());
            voucherStatus("Đã áp dụng " + code.toUpperCase(Locale.ROOT) + ".", UITheme.SUCCESS);
            updateButtons();
        }, error -> {
            if (request != priceRequest) return;
            pricing = false;
            appliedVoucher = null;
            BigDecimal subtotal = cart.subtotal();
            showTotals(subtotal, BigDecimal.ZERO, subtotal);
            voucherStatus(productNames(SalesUi.message(error)), ERROR);
            updateButtons();
        });
    }

    private void voucherStatus(String text, Color color) {
        lblVoucherStatus.setText(text);
        lblVoucherStatus.setToolTipText(text.isBlank() ? null : text);
        lblVoucherStatus.setForeground(color);
    }

    private String productNames(String message) {
        return CheckoutDialog.withProductNames(message, cart.items());
    }

    private void findBuyer() {
        String phone = txtBuyerPhone.getText().trim();
        if (phone.length() < 3) {
            warn("Nhập ít nhất 3 chữ số của số điện thoại.");
            return;
        }
        btnFindBuyer.setEnabled(false);
        SalesUi.run(() -> salesService.findCustomersByPhone(phone), rows -> {
            btnFindBuyer.setEnabled(true);
            chooseBuyer(rows);
        }, error -> {
            btnFindBuyer.setEnabled(true);
            warn(SalesUi.message(error));
        });
    }

    private void chooseBuyer(List<Map<String, Object>> rows) {
        if (rows.isEmpty()) {
            warn("Không tìm thấy người mua. Đơn vẫn có thể lưu là khách lẻ.");
            return;
        }
        Object[] options = rows.stream()
                .map(row -> row.get("display_name") + " - " + row.get("phone")
                        + " (" + row.get("customer_code") + ")").toArray();
        Object choice = options.length == 1 ? options[0] : JOptionPane.showInputDialog(this,
                "Có nhiều người mua phù hợp:", "Chọn người mua",
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choice == null) return;
        Map<String, Object> buyer = rows.get(List.of(options).indexOf(choice));
        selectBuyer(((Number) buyer.get("customer_id")).longValue(),
                buyer.get("display_name") + " - " + buyer.get("phone"));
    }

    private void selectBuyer(Long id, String name) {
        customerId = id;
        lblBuyer.setText(id == null ? "Khách lẻ" : name);
        if (id == null) txtBuyerPhone.setText("");
        updateButtons();
    }

    private void resetSale() {
        appliedVoucher = null;
        txtVoucher.setText("");
        selectBuyer(null, null);
        rdoCash.setSelected(true);
        cart.clear();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Bán hàng", JOptionPane.WARNING_MESSAGE);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        pnlProducts = new javax.swing.JPanel();
        pnlProductTop = new javax.swing.JPanel();
        lblProductsTitle = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        pnlProductFilters = new javax.swing.JPanel();
        cboCategory = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        scrollProducts = new javax.swing.JScrollPane();
        tblProducts = new javax.swing.JTable();
        pnlProductBottom = new javax.swing.JPanel();
        lblProductStatus = new javax.swing.JLabel();
        btnAddToCart = new javax.swing.JButton();
        pnlCart = new javax.swing.JPanel();
        pnlBuyer = new javax.swing.JPanel();
        pnlCartHeading = new javax.swing.JPanel();
        lblCartTitle = new javax.swing.JLabel();
        btnClearCart = new javax.swing.JButton();
        pnlBuyerSearch = new javax.swing.JPanel();
        txtBuyerPhone = new javax.swing.JTextField();
        btnFindBuyer = new javax.swing.JButton();
        pnlBuyerInfo = new javax.swing.JPanel();
        lblBuyer = new javax.swing.JLabel();
        btnClearBuyer = new javax.swing.JButton();
        scrollCart = new javax.swing.JScrollPane();
        tblCart = new javax.swing.JTable();
        pnlSummary = new javax.swing.JPanel();
        pnlQuantity = new javax.swing.JPanel();
        btnDecrease = new javax.swing.JButton();
        btnIncrease = new javax.swing.JButton();
        btnRemove = new javax.swing.JButton();
        pnlVoucher = new javax.swing.JPanel();
        txtVoucher = new javax.swing.JTextField();
        btnApplyVoucher = new javax.swing.JButton();
        pnlVoucherInfo = new javax.swing.JPanel();
        lblVoucherStatus = new javax.swing.JLabel();
        pnlSubtotal = new javax.swing.JPanel();
        lblSubtotalCaption = new javax.swing.JLabel();
        lblSubtotal = new javax.swing.JLabel();
        pnlDiscount = new javax.swing.JPanel();
        lblDiscountCaption = new javax.swing.JLabel();
        lblDiscount = new javax.swing.JLabel();
        pnlTotal = new javax.swing.JPanel();
        lblTotalCaption = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        pnlMethod = new javax.swing.JPanel();
        lblMethod = new javax.swing.JLabel();
        rdoCash = new javax.swing.JRadioButton();
        rdoTransfer = new javax.swing.JRadioButton();
        pnlCheckout = new javax.swing.JPanel();
        btnCheckout = new javax.swing.JButton();

        setBackground(new java.awt.Color(246, 248, 251));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 22, 20, 22));
        setPreferredSize(new java.awt.Dimension(1200, 810));
        setLayout(new java.awt.BorderLayout(16, 0));

        pnlProducts.setBackground(new java.awt.Color(255, 255, 255));
        pnlProducts.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        pnlProducts.setLayout(new java.awt.BorderLayout(0, 12));

        pnlProductTop.setBackground(new java.awt.Color(255, 255, 255));
        pnlProductTop.setLayout(new java.awt.BorderLayout(0, 10));

        lblProductsTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblProductsTitle.setForeground(new java.awt.Color(35, 47, 62));
        lblProductsTitle.setText("Sản phẩm");
        pnlProductTop.add(lblProductsTitle, java.awt.BorderLayout.NORTH);

        txtSearch.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtSearch.setToolTipText("Tìm theo SKU hoặc tên sản phẩm");
        txtSearch.setPreferredSize(new java.awt.Dimension(240, 36));
        pnlProductTop.add(txtSearch);

        pnlProductFilters.setBackground(new java.awt.Color(255, 255, 255));
        pnlProductFilters.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        cboCategory.setBackground(new java.awt.Color(255, 255, 255));
        cboCategory.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        cboCategory.setPreferredSize(new java.awt.Dimension(170, 36));
        cboCategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả danh mục" }));
        pnlProductFilters.add(cboCategory);

        btnRefresh.setBackground(new java.awt.Color(255, 255, 255));
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(35, 47, 62));
        btnRefresh.setText("Làm mới");
        btnRefresh.setPreferredSize(new java.awt.Dimension(90, 36));
        pnlProductFilters.add(btnRefresh);

        pnlProductTop.add(pnlProductFilters, java.awt.BorderLayout.EAST);

        pnlProducts.add(pnlProductTop, java.awt.BorderLayout.NORTH);

        scrollProducts.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblProducts.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        tblProducts.setRowHeight(36);
        scrollProducts.setViewportView(tblProducts);

        pnlProducts.add(scrollProducts, java.awt.BorderLayout.CENTER);

        pnlProductBottom.setBackground(new java.awt.Color(255, 255, 255));
        pnlProductBottom.setLayout(new java.awt.BorderLayout(8, 0));

        lblProductStatus.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblProductStatus.setForeground(new java.awt.Color(111, 125, 144));
        lblProductStatus.setText("Chưa tải dữ liệu.");
        pnlProductBottom.add(lblProductStatus, java.awt.BorderLayout.CENTER);

        btnAddToCart.setBackground(new java.awt.Color(37, 99, 235));
        btnAddToCart.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnAddToCart.setForeground(new java.awt.Color(255, 255, 255));
        btnAddToCart.setText("Thêm vào giỏ");
        btnAddToCart.setPreferredSize(new java.awt.Dimension(130, 36));
        pnlProductBottom.add(btnAddToCart, java.awt.BorderLayout.EAST);

        pnlProducts.add(pnlProductBottom, java.awt.BorderLayout.SOUTH);

        add(pnlProducts, java.awt.BorderLayout.CENTER);

        pnlCart.setBackground(new java.awt.Color(255, 255, 255));
        pnlCart.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        pnlCart.setPreferredSize(new java.awt.Dimension(430, 700));
        pnlCart.setLayout(new java.awt.BorderLayout(0, 12));

        pnlBuyer.setBackground(new java.awt.Color(255, 255, 255));
        pnlBuyer.setLayout(new javax.swing.BoxLayout(pnlBuyer, javax.swing.BoxLayout.Y_AXIS));

        pnlCartHeading.setBackground(new java.awt.Color(255, 255, 255));
        pnlCartHeading.setLayout(new java.awt.BorderLayout(0, 0));

        lblCartTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblCartTitle.setForeground(new java.awt.Color(35, 47, 62));
        lblCartTitle.setText("Giỏ hàng");
        pnlCartHeading.add(lblCartTitle, java.awt.BorderLayout.WEST);

        btnClearCart.setBackground(new java.awt.Color(255, 255, 255));
        btnClearCart.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnClearCart.setForeground(new java.awt.Color(35, 47, 62));
        btnClearCart.setText("Xóa giỏ");
        btnClearCart.setPreferredSize(new java.awt.Dimension(80, 28));
        pnlCartHeading.add(btnClearCart, java.awt.BorderLayout.EAST);

        pnlBuyer.add(pnlCartHeading);

        pnlBuyerSearch.setBackground(new java.awt.Color(255, 255, 255));
        pnlBuyerSearch.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pnlBuyerSearch.setLayout(new java.awt.BorderLayout(8, 0));

        txtBuyerPhone.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtBuyerPhone.setToolTipText("SĐT người mua (không bắt buộc)");
        txtBuyerPhone.setPreferredSize(new java.awt.Dimension(200, 36));
        pnlBuyerSearch.add(txtBuyerPhone);

        btnFindBuyer.setBackground(new java.awt.Color(255, 255, 255));
        btnFindBuyer.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnFindBuyer.setForeground(new java.awt.Color(35, 47, 62));
        btnFindBuyer.setText("Tìm người mua");
        btnFindBuyer.setPreferredSize(new java.awt.Dimension(124, 36));
        pnlBuyerSearch.add(btnFindBuyer, java.awt.BorderLayout.EAST);

        pnlBuyer.add(pnlBuyerSearch);

        pnlBuyerInfo.setBackground(new java.awt.Color(255, 255, 255));
        pnlBuyerInfo.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 0, 0));
        pnlBuyerInfo.setLayout(new java.awt.BorderLayout(8, 0));

        lblBuyer.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblBuyer.setForeground(new java.awt.Color(111, 125, 144));
        lblBuyer.setText("Khách lẻ");
        pnlBuyerInfo.add(lblBuyer, java.awt.BorderLayout.CENTER);

        btnClearBuyer.setBackground(new java.awt.Color(255, 255, 255));
        btnClearBuyer.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnClearBuyer.setForeground(new java.awt.Color(35, 47, 62));
        btnClearBuyer.setText("Bỏ chọn");
        btnClearBuyer.setPreferredSize(new java.awt.Dimension(80, 26));
        pnlBuyerInfo.add(btnClearBuyer, java.awt.BorderLayout.EAST);

        pnlBuyer.add(pnlBuyerInfo);

        pnlCart.add(pnlBuyer, java.awt.BorderLayout.NORTH);

        scrollCart.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblCart.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        tblCart.setRowHeight(36);
        scrollCart.setViewportView(tblCart);

        pnlCart.add(scrollCart, java.awt.BorderLayout.CENTER);

        pnlSummary.setBackground(new java.awt.Color(255, 255, 255));
        pnlSummary.setLayout(new javax.swing.BoxLayout(pnlSummary, javax.swing.BoxLayout.Y_AXIS));

        pnlQuantity.setBackground(new java.awt.Color(255, 255, 255));
        pnlQuantity.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));

        btnDecrease.setBackground(new java.awt.Color(255, 255, 255));
        btnDecrease.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnDecrease.setForeground(new java.awt.Color(35, 47, 62));
        btnDecrease.setText("−");
        btnDecrease.setPreferredSize(new java.awt.Dimension(44, 30));
        pnlQuantity.add(btnDecrease);

        btnIncrease.setBackground(new java.awt.Color(255, 255, 255));
        btnIncrease.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnIncrease.setForeground(new java.awt.Color(35, 47, 62));
        btnIncrease.setText("+");
        btnIncrease.setPreferredSize(new java.awt.Dimension(44, 30));
        pnlQuantity.add(btnIncrease);

        btnRemove.setBackground(new java.awt.Color(255, 255, 255));
        btnRemove.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRemove.setForeground(new java.awt.Color(185, 55, 55));
        btnRemove.setText("Xóa dòng");
        btnRemove.setPreferredSize(new java.awt.Dimension(92, 30));
        pnlQuantity.add(btnRemove);

        pnlSummary.add(pnlQuantity);

        pnlVoucher.setBackground(new java.awt.Color(255, 255, 255));
        pnlVoucher.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pnlVoucher.setLayout(new java.awt.BorderLayout(8, 0));

        txtVoucher.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtVoucher.setToolTipText("Mã voucher");
        txtVoucher.setPreferredSize(new java.awt.Dimension(180, 36));
        pnlVoucher.add(txtVoucher);

        btnApplyVoucher.setBackground(new java.awt.Color(255, 255, 255));
        btnApplyVoucher.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnApplyVoucher.setForeground(new java.awt.Color(35, 47, 62));
        btnApplyVoucher.setText("Áp dụng");
        btnApplyVoucher.setPreferredSize(new java.awt.Dimension(92, 36));
        pnlVoucher.add(btnApplyVoucher, java.awt.BorderLayout.EAST);

        pnlSummary.add(pnlVoucher);

        pnlVoucherInfo.setBackground(new java.awt.Color(255, 255, 255));
        pnlVoucherInfo.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        pnlVoucherInfo.setLayout(new java.awt.BorderLayout(0, 0));

        lblVoucherStatus.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblVoucherStatus.setForeground(new java.awt.Color(111, 125, 144));
        lblVoucherStatus.setText(" ");
        pnlVoucherInfo.add(lblVoucherStatus, java.awt.BorderLayout.CENTER);

        pnlSummary.add(pnlVoucherInfo);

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

        pnlSummary.add(pnlSubtotal);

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

        pnlSummary.add(pnlDiscount);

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

        pnlSummary.add(pnlTotal);

        pnlMethod.setBackground(new java.awt.Color(255, 255, 255));
        pnlMethod.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        pnlMethod.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));

        lblMethod.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblMethod.setForeground(new java.awt.Color(111, 125, 144));
        lblMethod.setText("Thanh toán");
        pnlMethod.add(lblMethod);

        rdoCash.setBackground(new java.awt.Color(255, 255, 255));
        rdoCash.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        rdoCash.setText("Tiền mặt");
        rdoCash.setSelected(true);
        pnlMethod.add(rdoCash);

        rdoTransfer.setBackground(new java.awt.Color(255, 255, 255));
        rdoTransfer.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        rdoTransfer.setText("Chuyển khoản");
        pnlMethod.add(rdoTransfer);

        pnlSummary.add(pnlMethod);

        pnlCheckout.setBackground(new java.awt.Color(255, 255, 255));
        pnlCheckout.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pnlCheckout.setLayout(new java.awt.BorderLayout(0, 0));

        btnCheckout.setBackground(new java.awt.Color(37, 99, 235));
        btnCheckout.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCheckout.setForeground(new java.awt.Color(255, 255, 255));
        btnCheckout.setText("Thanh toán");
        btnCheckout.setPreferredSize(new java.awt.Dimension(200, 42));
        pnlCheckout.add(btnCheckout, java.awt.BorderLayout.CENTER);

        pnlSummary.add(pnlCheckout);

        pnlCart.add(pnlSummary, java.awt.BorderLayout.SOUTH);

        add(pnlCart, java.awt.BorderLayout.EAST);
    }// </editor-fold>//GEN-END:initComponents

    public void openCheckoutDialog() {
        if (cart.getRowCount() == 0 || pricing) return;
        String problem = cart.stockProblem();
        if (problem != null) {
            warn("Không đủ hàng. " + problem);
            return;
        }
        String typed = txtVoucher.getText().trim();
        if (!typed.equals(appliedVoucher == null ? "" : appliedVoucher)) {
            warn("Mã voucher chưa được áp dụng. Bấm Áp dụng, hoặc xóa mã để tiếp tục.");
            return;
        }
        CheckoutDialog dialog = new CheckoutDialog(SwingUtilities.getWindowAncestor(this),
                cart.items(), appliedVoucher, customerId, lblBuyer.getText(),
                rdoTransfer.isSelected());
        dialog.setVisible(true);
        if (dialog.getSavedOrderId() != null) {
            resetSale();
            openInvoiceDialog(dialog.getSavedOrderId());
        }
        refreshData();
    }

    public void openInvoiceDialog(long orderId) {
        new InvoiceDialog(SwingUtilities.getWindowAncestor(this), orderId).setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddToCart;
    private javax.swing.JButton btnApplyVoucher;
    private javax.swing.JButton btnCheckout;
    private javax.swing.JButton btnClearBuyer;
    private javax.swing.JButton btnClearCart;
    private javax.swing.JButton btnDecrease;
    private javax.swing.JButton btnFindBuyer;
    private javax.swing.JButton btnIncrease;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRemove;
    private javax.swing.JComboBox<String> cboCategory;
    private javax.swing.JLabel lblBuyer;
    private javax.swing.JLabel lblCartTitle;
    private javax.swing.JLabel lblDiscount;
    private javax.swing.JLabel lblDiscountCaption;
    private javax.swing.JLabel lblMethod;
    private javax.swing.JLabel lblProductStatus;
    private javax.swing.JLabel lblProductsTitle;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblSubtotalCaption;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalCaption;
    private javax.swing.JLabel lblVoucherStatus;
    private javax.swing.JPanel pnlBuyer;
    private javax.swing.JPanel pnlBuyerInfo;
    private javax.swing.JPanel pnlBuyerSearch;
    private javax.swing.JPanel pnlCart;
    private javax.swing.JPanel pnlCartHeading;
    private javax.swing.JPanel pnlCheckout;
    private javax.swing.JPanel pnlDiscount;
    private javax.swing.JPanel pnlMethod;
    private javax.swing.JPanel pnlProductBottom;
    private javax.swing.JPanel pnlProductFilters;
    private javax.swing.JPanel pnlProductTop;
    private javax.swing.JPanel pnlProducts;
    private javax.swing.JPanel pnlQuantity;
    private javax.swing.JPanel pnlSubtotal;
    private javax.swing.JPanel pnlSummary;
    private javax.swing.JPanel pnlTotal;
    private javax.swing.JPanel pnlVoucher;
    private javax.swing.JPanel pnlVoucherInfo;
    private javax.swing.JRadioButton rdoCash;
    private javax.swing.JRadioButton rdoTransfer;
    private javax.swing.JScrollPane scrollCart;
    private javax.swing.JScrollPane scrollProducts;
    private javax.swing.JTable tblCart;
    private javax.swing.JTable tblProducts;
    private javax.swing.JTextField txtBuyerPhone;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtVoucher;
    // End of variables declaration//GEN-END:variables
}
