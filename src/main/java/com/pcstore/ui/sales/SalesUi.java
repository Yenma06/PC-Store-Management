package com.pcstore.ui.sales;

import com.pcstore.ui.theme.UITheme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.table.DefaultTableCellRenderer;

/** Formatting, labels and styling shared by the five M3 forms. */
public final class SalesUi {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private SalesUi() { }

    public static String money(BigDecimal value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator('.');
        return new DecimalFormat("#,##0", symbols).format(value == null ? BigDecimal.ZERO : value) + " ₫";
    }

    public static String dateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DATE_TIME);
    }

    public static String paymentMethod(String code) {
        return switch (code == null ? "" : code) {
            case "CASH" -> "Tiền mặt";
            case "TRANSFER" -> "Chuyển khoản";
            default -> "Chưa chọn";
        };
    }

    public static String paymentStatus(String code) {
        return switch (code == null ? "" : code) {
            case "UNPAID" -> "Chưa thanh toán";
            case "PAID" -> "Đã thanh toán";
            case "REFUNDED" -> "Đã hoàn tiền";
            default -> code;
        };
    }

    public static String orderStatus(String code) {
        return switch (code == null ? "" : code) {
            case "PENDING" -> "Chờ xử lý";
            case "DELIVERING" -> "Đang giao";
            case "COMPLETED" -> "Hoàn thành";
            case "CANCELLED" -> "Đã hủy";
            default -> code;
        };
    }

    /** Runs database work off the event thread, then reports back on it. */
    public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return work.call(); }

            @Override protected void done() {
                T result;
                try {
                    result = get();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    onError.accept(ex);
                    return;
                } catch (ExecutionException ex) {
                    onError.accept(ex.getCause() == null ? ex : ex.getCause());
                    return;
                }
                onSuccess.accept(result);
            }
        }.execute();
    }

    public static String message(Throwable error) {
        String text = error.getMessage();
        return text == null || text.isBlank() ? "Không xử lý được yêu cầu. Kiểm tra kết nối SQL Server." : text;
    }

    public static void button(JButton button) {
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boolean primary = UITheme.BLUE.equals(button.getBackground());
        button.setBorder(BorderFactory.createLineBorder(primary ? UITheme.BLUE : UITheme.BORDER));
    }

    /** Flat border, plus the tooltip repeated as a hint while the field is empty. */
    public static void field(JTextField field) {
        field.setUI(new BasicTextFieldUI() {
            @Override protected void paintSafely(Graphics g) {
                super.paintSafely(g);
                String hint = field.getToolTipText();
                if (hint == null || field.getDocument().getLength() > 0) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(UITheme.MUTED);
                g2.setFont(field.getFont().deriveFont(12f));
                java.awt.FontMetrics metrics = g2.getFontMetrics();
                g2.drawString(hint, field.getInsets().left,
                        (field.getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
                g2.dispose();
            }
        });
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
    }

    public static void table(JTable table) {
        table.setForeground(UITheme.TEXT);
        table.setSelectionForeground(UITheme.TEXT);
        table.setSelectionBackground(new Color(226, 238, 255));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(232, 237, 244));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setForeground(new Color(72, 86, 105));
        table.getTableHeader().setBackground(new Color(241, 245, 251));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.setDefaultRenderer(String.class, new CellRenderer());
        table.setDefaultRenderer(Integer.class, new CellRenderer());
        table.setDefaultRenderer(BigDecimal.class, new CellRenderer());
        table.setDefaultRenderer(LocalDateTime.class, new CellRenderer());
    }

    public static void widths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** Header drag, close button, Escape key and size common to the undecorated dialogs. */
    public static void dialog(JDialog dialog, JPanel header, JButton close, Window owner, int width, int height) {
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(10, 33, 86)));
        close.setBorderPainted(false);
        close.setFocusPainted(false);
        close.setFocusable(false);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.getAccessibleContext().setAccessibleName("Đóng");
        dialog.getRootPane().registerKeyboardAction(e -> close.doClick(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        MouseAdapter drag = new MouseAdapter() {
            private Point start;
            @Override public void mousePressed(MouseEvent e) { start = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                dialog.setLocation(e.getXOnScreen() - start.x, e.getYOnScreen() - start.y);
            }
        };
        header.addMouseListener(drag);
        header.addMouseMotionListener(drag);
        java.awt.Rectangle screen = java.awt.GraphicsEnvironment
                .getLocalGraphicsEnvironment().getMaximumWindowBounds();
        dialog.setSize(Math.min(width, screen.width), Math.min(height, screen.height));
        dialog.setLocationRelativeTo(owner);
    }

    /** Right-aligns numbers and money, formats dates and colours status text. */
    private static final class CellRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            Object shown = value instanceof BigDecimal amount ? money(amount)
                    : value instanceof LocalDateTime time ? dateTime(time) : value;
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, shown, selected, false, row, column);
            label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            label.setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
            label.setToolTipText(value instanceof String text && !text.isBlank() ? text : null);
            label.setForeground(switch (String.valueOf(value)) {
                case "Hoàn thành", "Đã thanh toán" -> UITheme.SUCCESS;
                case "Chờ xử lý", "Đang giao", "Chưa thanh toán" -> UITheme.WARNING;
                case "Đã hủy", "Đã hoàn tiền" -> new Color(185, 55, 55);
                default -> UITheme.TEXT;
            });
            return label;
        }
    }
}
