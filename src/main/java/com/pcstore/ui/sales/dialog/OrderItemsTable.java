package com.pcstore.ui.sales.dialog;

import com.pcstore.ui.sales.SalesUi;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Read-only item table shared by CheckoutDialog and OrderDetailDialog. */
final class OrderItemsTable {
    private OrderItemsTable() { }

    /** Each row is SKU, product name, quantity, unit price, line total. */
    static void show(JTable table, List<Object[]> rows) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"SKU", "Sản phẩm", "SL", "Đơn giá", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                return column == 2 ? Integer.class : column > 2 ? BigDecimal.class : String.class;
            }
        };
        rows.forEach(model::addRow);
        table.setModel(model);
        SalesUi.widths(table, 140, 330, 40, 110, 120);
    }
}
