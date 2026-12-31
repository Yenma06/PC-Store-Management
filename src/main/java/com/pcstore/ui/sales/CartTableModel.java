package com.pcstore.ui.sales;

import com.pcstore.model.CartItem;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.table.AbstractTableModel;

/** In-memory cart of the POS. One line per product; quantities never exceed the known stock. */
final class CartTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"Sản phẩm", "Đơn giá", "SL", "Thành tiền"};

    private record Line(CartItem item, int stock) { }

    private final List<Line> lines = new ArrayList<>();
    private final Consumer<String> warning;

    CartTableModel(Consumer<String> warning) {
        this.warning = warning;
    }

    @Override public int getRowCount() { return lines.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int column) { return COLUMNS[column]; }
    @Override public boolean isCellEditable(int row, int column) { return column == 2; }

    @Override public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 1, 3 -> BigDecimal.class;
            case 2 -> Integer.class;
            default -> String.class;
        };
    }

    @Override public Object getValueAt(int row, int column) {
        CartItem item = lines.get(row).item();
        return switch (column) {
            case 0 -> item.productName();
            case 1 -> item.unitPrice();
            case 2 -> item.quantity();
            default -> item.lineTotal();
        };
    }

    @Override public void setValueAt(Object value, int row, int column) {
        if (column == 2 && value instanceof Integer quantity) setQuantity(row, quantity);
    }

    /** Adds one unit, or raises the quantity when the product is already in the cart. Returns its row. */
    int add(long productId, String sku, String name, BigDecimal price, int stock) {
        for (int row = 0; row < lines.size(); row++) {
            if (lines.get(row).item().productId() == productId) {
                setQuantity(row, lines.get(row).item().quantity() + 1);
                return row;
            }
        }
        if (stock <= 0) {
            warning.accept("Sản phẩm này đã hết hàng tại cửa hàng.");
            return -1;
        }
        lines.add(new Line(new CartItem(productId, sku, name, 1, price), stock));
        fireTableDataChanged();
        return lines.size() - 1;
    }

    void changeQuantity(int row, int delta) {
        setQuantity(row, lines.get(row).item().quantity() + delta);
    }

    private void setQuantity(int row, int quantity) {
        Line line = lines.get(row);
        if (quantity <= 0) {
            warning.accept("Số lượng phải lớn hơn 0. Dùng nút Xóa dòng để bỏ sản phẩm.");
            return;
        }
        if (quantity > line.stock() && quantity > line.item().quantity()) {
            warning.accept("Cửa hàng chỉ còn " + line.stock() + " sản phẩm này.");
            return;
        }
        CartItem i = line.item();
        lines.set(row, new Line(
                new CartItem(i.productId(), i.sku(), i.productName(), quantity, i.unitPrice()), line.stock()));
        fireTableDataChanged();
    }

    void remove(int row) {
        lines.remove(row);
        fireTableDataChanged();
    }

    void clear() {
        lines.clear();
        fireTableDataChanged();
    }

    /** Applies freshly loaded prices and stock; products no longer sold count as out of stock. */
    void refresh(Map<Long, Map<String, Object>> products) {
        boolean changed = false;
        for (int row = 0; row < lines.size(); row++) {
            Line old = lines.get(row);
            CartItem i = old.item();
            Map<String, Object> product = products.get(i.productId());
            Line current = product == null ? new Line(i, 0) : new Line(
                    new CartItem(i.productId(), i.sku(), i.productName(), i.quantity(),
                            (BigDecimal) product.get("sale_price")),
                    ((Number) product.get("quantity")).intValue());
            changed |= !current.equals(old);
            lines.set(row, current);
        }
        if (changed) fireTableDataChanged();
    }

    /** First line that asks for more than the known stock, as a message; null when all fit. */
    String stockProblem() {
        for (Line line : lines) {
            if (line.item().quantity() > line.stock()) {
                return line.item().productName() + ": cần " + line.item().quantity()
                        + ", cửa hàng còn " + line.stock() + ".";
            }
        }
        return null;
    }

    List<CartItem> items() {
        return lines.stream().map(Line::item).toList();
    }

    BigDecimal subtotal() {
        return lines.stream().map(line -> line.item().lineTotal()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
