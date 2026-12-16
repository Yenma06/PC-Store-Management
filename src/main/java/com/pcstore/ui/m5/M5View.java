package com.pcstore.ui.m5;

import com.pcstore.ui.theme.UITheme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** Common layout and asynchronous actions for the M5 screens. */
public final class M5View {
    public static final DateTimeFormatter DATE_TIME = new DateTimeFormatterBuilder()
            .appendPattern("uuuu-MM-dd HH:mm").optionalStart().appendPattern(":ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true).optionalEnd().toFormatter()
            .withResolverStyle(ResolverStyle.STRICT);

    private M5View() { }

    public static void styleDesignerPage(JPanel page, JLabel heading) {
        page.setBackground(UITheme.WORKSPACE);
        page.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        heading.setForeground(UITheme.NAVY);
    }

    public static JPanel card(JComponent header, JComponent body, JComponent footer) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.WHITE);
        panel.setBorder(UITheme.CARD_BORDER);
        if (header != null) panel.add(header, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        if (footer != null) panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    public static void stylePrimary(JButton button) {
        button.setFont(UITheme.FONT_BOLD);
        button.setForeground(UITheme.WHITE);
        button.setBackground(UITheme.BLUE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
    }

    public static String dateTime(Object value) {
        if (value instanceof Timestamp timestamp) return DATE_TIME.format(timestamp.toLocalDateTime());
        if (value instanceof LocalDateTime time) return DATE_TIME.format(time);
        return value == null ? "" : value.toString();
    }

    public static String text(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value == null ? "" : value.toString();
    }

    public static void copyVoucher(String code, JLabel status) {
        if (code.isBlank()) {
            status.setText("Chương trình này chưa có mã voucher.");
            return;
        }
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(code), null);
            status.setText("Đã sao chép mã " + code + ".");
        } catch (IllegalStateException | java.awt.HeadlessException ex) {
            status.setText("Không thể sao chép lúc này. Hãy thử lại.");
        }
    }

    public static long id(Map<String, Object> row, String key) {
        return ((Number) row.get(key)).longValue();
    }

    public static void styleTable(JTable table) {
        table.setGridColor(UITheme.BORDER);
        table.setShowVerticalLines(false);
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                                      boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setBackground(UITheme.WORKSPACE);
                setForeground(UITheme.NAVY);
                setFont(UITheme.FONT_BOLD);
                setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
                return this;
            }
        });
        if (SwingUtilities.getAncestorOfClass(JScrollPane.class, table) instanceof JScrollPane scroll) {
            scroll.setColumnHeaderView(table.getTableHeader());
            scroll.getViewport().setBackground(UITheme.WHITE);
        }
    }

    public static String statusText(String value) {
        return switch (value) {
            case "ACTIVE" -> "Đang bảo hành";
            case "REPAIRING" -> "Đang xử lý";
            case "EXPIRED" -> "Hết hạn";
            case "CLOSED", "COMPLETED" -> "Hoàn tất";
            case "PENDING" -> "Chờ duyệt";
            case "RECEIVED" -> "Đã tiếp nhận";
            case "APPROVED" -> "Đã duyệt";
            case "REJECTED" -> "Từ chối";
            default -> value;
        };
    }

    public static void whenShown(JComponent component, Runnable refresh) {
        component.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0
                    && component.isShowing()) refresh.run();
        });
    }

    public static <T> void run(JLabel status, String busy, Callable<T> action,
                               Consumer<T> succeeded, AbstractButton... controls) {
        status.setText(busy);
        for (AbstractButton control : controls) control.setEnabled(false);
        JDialog dialog = SwingUtilities.getWindowAncestor(status) instanceof JDialog owner ? owner : null;
        int closeOperation = dialog == null ? 0 : dialog.getDefaultCloseOperation();
        if (dialog != null) dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return action.call(); }

            @Override protected void done() {
                for (AbstractButton control : controls) control.setEnabled(true);
                if (dialog != null) dialog.setDefaultCloseOperation(closeOperation);
                try {
                    T value = get();
                    status.setText(" ");
                    succeeded.accept(value);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Thao tác bị gián đoạn. Vui lòng thử lại.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    status.setText(cause instanceof IllegalArgumentException || cause instanceof IllegalStateException
                            || cause instanceof SecurityException ? cause.getMessage()
                            : "Không thực hiện được thao tác. Hãy kiểm tra kết nối và thử lại.");
                }
            }
        }.execute();
    }

    public static final class Rows {
        private final JTable table;
        private final AbstractTableModel model;
        private List<Map<String, Object>> records = List.of();

        public Rows(JTable table, String[] headings, String... keys) {
            this.table = table;
            String[] titles = headings.clone();
            String[] columns = keys.clone();
            model = new AbstractTableModel() {
                @Override public int getRowCount() { return records.size(); }
                @Override public int getColumnCount() { return columns.length; }
                @Override public String getColumnName(int column) { return titles[column]; }

                @Override public Class<?> getColumnClass(int column) {
                    return switch (columns[column]) {
                        case "discount_value", "minimum_order_value", "maximum_discount" -> BigDecimal.class;
                        case "quantity" -> Integer.class;
                        default -> Object.class;
                    };
                }

                @Override public Object getValueAt(int row, int column) {
                    String key = columns[column];
                    Object value = records.get(row).get(key);
                    if ("status".equals(key) && value instanceof String state) return statusText(state);
                    if ("promotion_phase".equals(key) && value instanceof String phase) {
                        return "RUNNING".equals(phase) ? "Đang diễn ra" : "Chưa mở";
                    }
                    if ("discount_type".equals(key) && value instanceof String type) {
                        return "PERCENT".equals(type) ? "Phần trăm" : "Số tiền";
                    }
                    return value instanceof Timestamp ? dateTime(value) : value;
                }
            };
            table.setModel(model);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.setRowHeight(29);
            table.setFillsViewportHeight(true);
            table.setFont(UITheme.FONT);
            table.getTableHeader().setFont(UITheme.FONT.deriveFont(Font.BOLD));
            table.getTableHeader().setReorderingAllowed(false);
            table.setAutoCreateRowSorter(true);
            styleTable(table);
        }

        public void showRows(List<Map<String, Object>> rows) {
            table.clearSelection();
            records = List.copyOf(rows);
            model.fireTableDataChanged();
        }

        public Map<String, Object> selected() {
            int viewRow = table.getSelectedRow();
            return viewRow < 0 ? null : records.get(table.convertRowIndexToModel(viewRow));
        }
    }
}
