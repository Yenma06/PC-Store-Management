package com.pcstore.ui.m5;

import com.pcstore.ui.theme.UITheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** Common layout and asynchronous actions for the M5 screens. */
public final class M5View {
    public static final Color NAVY = new Color(0x00236F);
    public static final Color ACCENT = new Color(0x0051D5);
    private static final Color INPUT = new Color(0xF8FAFF);
    private static final Color TABLE_HEADER = new Color(0xEFF3FA);
    private static final Color TABLE_ALTERNATE = new Color(0xF8FAFD);
    private static final Color SELECTED = new Color(0xDFEAFF);
    public static final DateTimeFormatter DATE_TIME = new DateTimeFormatterBuilder()
            .appendPattern("uuuu-MM-dd HH:mm").optionalStart().appendPattern(":ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true).optionalEnd().toFormatter()
            .withResolverStyle(ResolverStyle.STRICT);

    private M5View() { }

    public static void styleDesignerPage(JPanel page, JLabel heading) {
        styleChildren(page);
        page.setOpaque(true);
        page.setBackground(UITheme.WORKSPACE);
        page.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        heading.setFont(UITheme.FONT_BOLD.deriveFont(23f));
        heading.setForeground(NAVY);
    }

    public static void styleDialog(JPanel page, JLabel heading, JPanel content, JPanel actions) {
        styleDesignerPage(page, heading);
        heading.setOpaque(true);
        heading.setBackground(NAVY);
        heading.setForeground(UITheme.WHITE);
        heading.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        styleCard(content);
        actions.setLayout(new FlowLayout(FlowLayout.TRAILING, 8, 5));
    }

    private static void styleChildren(Container container) {
        for (Component child : container.getComponents()) {
            if (child instanceof JPanel panel) {
                panel.setOpaque(false);
                styleChildren(panel);
            } else if (child instanceof JTabbedPane tabs) {
                tabs.setFont(UITheme.FONT_BOLD);
                tabs.setForeground(NAVY);
                styleChildren(tabs);
            } else if (child instanceof JLabel label) {
                label.setFont(UITheme.FONT);
                label.setForeground(UITheme.TEXT);
            } else if (child instanceof JButton button) {
                styleButton(button, false);
            } else if (child instanceof JTextField field) {
                field.setFont(UITheme.FONT);
                field.setBackground(INPUT);
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));
            } else if (child instanceof JComboBox<?> box) {
                box.setFont(UITheme.FONT);
                box.setBackground(INPUT);
                Dimension size = box.getPreferredSize();
                box.setPreferredSize(new Dimension(size.width, Math.max(32, size.height)));
            } else if (child instanceof JScrollPane scroll
                    && scroll.getViewport().getView() instanceof JTextArea area) {
                area.setFont(UITheme.FONT);
                area.setBackground(INPUT);
                area.setMargin(new Insets(7, 8, 7, 8));
                scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
            }
        }
    }

    public static void styleCard(JPanel panel) {
        panel.setOpaque(false);
        panel.setBorder(new CardBorder());
    }

    public static void styleToolbar(JPanel panel) {
        styleCard(panel);
        if (panel.getLayout() instanceof FlowLayout flow) {
            panel.setLayout(new WrappingFlowLayout(flow));
            panel.addComponentListener(new ComponentAdapter() {
                @Override public void componentResized(ComponentEvent event) {
                    panel.revalidate();
                }
            });
        }
    }

    private static final class WrappingFlowLayout extends FlowLayout {
        WrappingFlowLayout(FlowLayout original) {
            super(original.getAlignment(), original.getHgap(), original.getVgap());
            setAlignOnBaseline(original.getAlignOnBaseline());
        }

        @Override public Dimension preferredLayoutSize(Container target) {
            synchronized (target.getTreeLock()) {
                Dimension oneRow = super.preferredLayoutSize(target);
                int width = target.getWidth();
                for (Container ancestor = target.getParent(); width == 0 && ancestor != null;
                        ancestor = ancestor.getParent()) {
                    Insets insets = ancestor.getInsets();
                    width = Math.max(0, ancestor.getWidth() - insets.left - insets.right);
                }
                if (width == 0 || oneRow.width <= width) return oneRow;

                Insets insets = target.getInsets();
                int available = Math.max(1, width - insets.left - insets.right - 2 * getHgap());
                int height = insets.top + insets.bottom + 2 * getVgap();
                int rowWidth = 0;
                int rowHeight = 0;
                for (Component item : target.getComponents()) {
                    if (!item.isVisible()) continue;
                    Dimension size = item.getPreferredSize();
                    if (rowWidth > 0 && rowWidth + size.width > available) {
                        height += rowHeight + getVgap();
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    rowWidth += size.width + (rowWidth == 0 ? 0 : getHgap());
                    rowHeight = Math.max(rowHeight, size.height);
                }
                return new Dimension(width, height + rowHeight);
            }
        }
    }

    public static void sectionTitle(JLabel label) {
        label.setFont(UITheme.FONT_BOLD.deriveFont(15f));
        label.setForeground(NAVY);
    }

    public static JPanel metric(String title, JLabel value, Color emphasis) {
        JLabel label = new JLabel(title);
        label.setFont(UITheme.FONT);
        label.setForeground(UITheme.TEXT);
        value.setFont(UITheme.FONT_BOLD.deriveFont(24f));
        value.setForeground(emphasis);
        return card(label, value, null);
    }

    public static JPanel card(JComponent header, JComponent body, JComponent footer) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        styleCard(panel);
        if (header != null) panel.add(header, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        if (footer != null) panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    public static void stylePrimary(JButton button) {
        styleButton(button, true);
    }

    public static void styleSecondary(JButton button) {
        styleButton(button, false);
    }

    private static void styleButton(JButton button, boolean primary) {
        button.setFont(UITheme.FONT_BOLD);
        button.setForeground(primary ? UITheme.WHITE : NAVY);
        button.setBackground(primary ? ACCENT : UITheme.WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? ACCENT : UITheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
    }

    private static final class CardBorder extends AbstractBorder {
        @Override public Insets getBorderInsets(Component component, Insets insets) {
            insets.set(11, 13, 11, 13);
            return insets;
        }

        @Override public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
            Graphics2D draw = (Graphics2D) graphics.create();
            try {
                draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                draw.setColor(UITheme.WHITE);
                draw.fillRoundRect(x, y, width - 1, height - 1, 12, 12);
                draw.setColor(UITheme.BORDER);
                draw.drawRoundRect(x, y, width - 1, height - 1, 12, 12);
            } finally {
                draw.dispose();
            }
        }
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
        table.setRowHeight(36);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(NAVY);
        table.setGridColor(UITheme.BORDER);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setFillsViewportHeight(true);
        for (int index = 0; index < table.getColumnCount(); index++) {
            boolean state = "Trạng thái".equals(table.getColumnName(index));
            boolean numeric = Number.class.isAssignableFrom(table.getColumnClass(index));
            table.getColumnModel().getColumn(index).setCellRenderer(new BodyCell(state, numeric));
        }
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                                      boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setBackground(TABLE_HEADER);
                setForeground(NAVY);
                setFont(UITheme.FONT_BOLD);
                setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
                setToolTipText(getText());
                return this;
            }
        });
        if (SwingUtilities.getAncestorOfClass(JScrollPane.class, table) instanceof JScrollPane scroll) {
            scroll.setColumnHeaderView(table.getTableHeader());
            scroll.getViewport().setBackground(UITheme.WHITE);
            scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));
        }
    }

    private static final class BodyCell extends DefaultTableCellRenderer {
        private final boolean state;
        private final NumberFormat numbers = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));

        BodyCell(boolean state, boolean numeric) {
            this.state = state;
            setHorizontalAlignment(numeric ? SwingConstants.TRAILING : SwingConstants.LEADING);
        }

        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                  boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            Color rowColor = selected ? table.getSelectionBackground() : row % 2 == 0 ? UITheme.WHITE : TABLE_ALTERNATE;
            setBackground(rowColor);
            setForeground(selected ? table.getSelectionForeground() : UITheme.TEXT);
            if (!focused || state) setBorder(BorderFactory.createEmptyBorder(0, state ? 13 : 9, 0, 9));
            if (value instanceof Number number) setText(numbers.format(number));
            if (state) {
                setOpaque(false);
                setFont(UITheme.FONT_BOLD.deriveFont(12f));
                setForeground(chipInk(getText()));
            }
            return this;
        }

        @Override protected void paintComponent(Graphics graphics) {
            if (state) {
                Graphics2D draw = (Graphics2D) graphics.create();
                try {
                    draw.setColor(getBackground());
                    draw.fillRect(0, 0, getWidth(), getHeight());
                    draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    draw.setColor(chipFill(getForeground()));
                    int width = Math.min(getWidth() - 12, getFontMetrics(getFont()).stringWidth(getText()) + 14);
                    draw.fillRoundRect(6, (getHeight() - 22) / 2, width, 22, 12, 12);
                } finally {
                    draw.dispose();
                }
            }
            super.paintComponent(graphics);
        }
    }

    public static void styleChip(JLabel chip) {
        Color color = chipInk(chip.getText());
        chip.setFont(UITheme.FONT_BOLD.deriveFont(12f));
        chip.setForeground(color);
        chip.setBackground(chipFill(color));
        chip.setBorder(BorderFactory.createEmptyBorder(4, 7, 4, 7));
        chip.setOpaque(true);
    }

    private static Color chipInk(String text) {
        return switch (text) {
            case "Đang diễn ra", "Đang bảo hành", "Đã duyệt", "Hoàn tất" -> new Color(0x17633D);
            case "Sắp diễn ra", "Chưa mở", "Chờ duyệt" -> new Color(0x865411);
            case "Đã tiếp nhận", "Đang xử lý" -> NAVY;
            case "Từ chối" -> new Color(0x9B232A);
            default -> UITheme.TEXT;
        };
    }

    private static Color chipFill(Color color) {
        return new Color((color.getRed() + 7 * 255) / 8,
                (color.getGreen() + 7 * 255) / 8, (color.getBlue() + 7 * 255) / 8);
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
