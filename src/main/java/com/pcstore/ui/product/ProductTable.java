package com.pcstore.ui.product;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

import static com.pcstore.ui.m2.Stitch.*;

/** Visual presentation only. All sample values belong to the editable JTable model. */
final class ProductTable {
    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);
    // Max-content widths and flex ratios of the eleven columns in the reference table.
    private static final double[] WIDTHS = {52,102.5,336,89.5,92.2,95.3,95.3,63.6,70.2,97.3,116.1};
    private static final double[] SHRINK = {0,.067,.5985,.030,.0545,.0337,.0337,.0565,.0496,.0765,0};
    private static final java.util.Map<String,String> ICONS = java.util.Map.of(
        "memory", "\ue322", "developer_board", "\ue30d", "videogame_asset", "\ue338",
        "sd_card", "\ue623", "storage", "\ue1db", "bolt", "\uea0b", "computer", "\ue31e", "monitor", "\uef5b");
    private final JTable table;
    private final JScrollPane scroll;
    private int hovered = -1;
    private int lastWidth = -1, lastHeight, contentHeight;

    ProductTable(JTable table, JScrollPane scroll) {
        this.table = table;
        this.scroll = scroll;
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setShowGrid(false);
        table.setRowSelectionAllowed(false);
        table.setBackground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new Cell());
        table.setDefaultRenderer(String.class, new Cell());
        table.setDefaultRenderer(Object.class, new Cell());
        scroll.setBorder(null);
        scroll.setViewportBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setColumnHeaderView(table.getTableHeader());
        table.getModel().addTableModelListener(e -> { lastWidth = -1; table.revalidate(); });
        MouseAdapter hover = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { setRow(table.rowAtPoint(e.getPoint())); }
            @Override public void mouseExited(MouseEvent e) { setRow(-1); }
            private void setRow(int row) {
                if (row == hovered) return;
                hovered = row;
                table.repaint();
            }
        };
        table.addMouseMotionListener(hover);
        table.addMouseListener(hover);
    }

    int fit(int width, int height) {
        if (lastWidth == width && lastHeight == height) return contentHeight;
        lastWidth = width;
        lastHeight = height;
        contentHeight = sizeColumns(Math.max(850, width));
        // When only the last few pixels would scroll, share the shortage between rows.
        int shortage = contentHeight - height;
        if (shortage > 0 && shortage <= table.getRowCount() * 4) {
            for (int r = 0; r < table.getRowCount(); r++) {
                int take = shortage / (table.getRowCount() - r);
                table.setRowHeight(r, table.getRowHeight(r) - take);
                shortage -= take;
            }
            contentHeight = height;
        } else if (contentHeight > height) {
            int scrollbar = scroll.getVerticalScrollBar().getPreferredSize().width;
            contentHeight = sizeColumns(Math.max(850, width - scrollbar));
        }
        return contentHeight;
    }

    private int sizeColumns(int width) {
        double edge = 0;
        int start = 0;
        for (int c = 0; c < WIDTHS.length; c++) {
            edge += width >= 1210 ? WIDTHS[c]*width/1210 : WIDTHS[c] - SHRINK[c]*(1210-width);
            int end = c == WIDTHS.length-1 ? width : (int)Math.round(edge);
            var column = table.getColumnModel().getColumn(c);
            column.setPreferredWidth(end-start);
            column.setWidth(end-start);
            start = end;
        }
        int header = width >= 1210 ? 41 : 65;
        table.getTableHeader().setPreferredSize(new Dimension(width, header));
        int total = header;
        for (int r = 0; r < table.getRowCount(); r++) {
            int lines = width >= 1210 ? 1 : 2;
            for (int c = 1; c <= 4; c++) {
                int space = table.getColumnModel().getColumn(c).getWidth() - 16;
                lines = Math.max(lines, wrap(table.getValueAt(r,c).toString(), font(c), space).size());
            }
            int h = Math.max(53, 17 + lines*24);
            if (r == table.getRowCount() - 1) h--; // footer supplies the last rule
            table.setRowHeight(r, h);
            total += h;
        }
        return total;
    }

    private static Font font(int c) {
        return switch (c) {
            case 1,5,6,7 -> MONO;
            case 9,10 -> LABEL;
            default -> BODY;
        };
    }

    private static float width(Font f, String value) {
        return (float)f.getStringBounds(value, FRC).getWidth();
    }

    private static List<String> wrap(String value, Font font, int space) {
        if (width(font, value) <= space + 0.5f) return List.of(value);
        List<String> result = new ArrayList<>();
        String line = "";
        for (String token : value.split("(?<= )|(?<=-)")) {
            if (!line.isEmpty() && width(font, (line+token).stripTrailing()) > space + 0.5f) {
                result.add(line.stripTrailing());
                line = "";
            }
            line += token;
        }
        result.add(line.stripTrailing());
        return result;
    }

    private final class Cell extends JComponent implements TableCellRenderer {
        private String value;
        private int row, column;

        @Override public Component getTableCellRendererComponent(JTable t, Object item,
                boolean selected, boolean focus, int r, int c) {
            row = r;
            column = c;
            value = item == null ? "" : item.toString();
            return this;
        }

        @Override protected void paintComponent(Graphics source) {
            Graphics2D g = graphics(source);
            int w = getWidth(), h = getHeight();
            boolean header = row < 0;
            g.setColor(header || row == hovered ? LOW : Color.WHITE);
            g.fillRect(0, 0, w, h);
            if (row < table.getRowCount()-1) {
                g.setColor(OUTLINE);
                g.fillRect(0, h-1, w, 1);
            }
            if (header) {
                int x = column == 6 ? w-15 : 8+Math.round(width(LABEL, value))+12;
                if (column == 2 || column == 6)
                    symbol(g, column == 2 ? "\ue5d8" : "\ue8d5", x, h/2+1, 14, MUTED);
                text(g, LABEL, MUTED, column == 6 ? 18 : 0);
            } else if (column == 0) {
                box(g, 8, (h-36)/2, 36, 36, LOW, OUTLINE);
                symbol(g, ICONS.getOrDefault(value, "\ue322"), 26, h/2, 15, PRIMARY);
            } else if (column == 7 && List.of("1","2","3","4").contains(value)) {
                boolean warning = value.equals("4");
                badge(g, warning ? 0xfef3c7 : 0xffdad6, warning ? 0x78350f : 0x93000a);
            } else if (column == 9) {
                boolean active = value.equals("Đang bán");
                badge(g, active ? 0xdcfce7 : 0xe1e1ef, active ? 0x14532d : 0x444651);
            } else if (column == 10) {
                String action = value.substring(value.indexOf(' ')+1);
                float x = w-8-width(LABEL, action);
                g.setFont(LABEL);
                g.setColor(BLUE);
                g.drawString("Sửa", x-11-width(LABEL,"Sửa"), h/2+5);
                g.setColor(action.equals("Mở bán") ? SUCCESS : RED);
                g.drawString(action, x, h/2+5);
            } else {
                Color color = column == 1 ? PRIMARY : column == 5 || column == 8 ? MUTED : INK;
                text(g, font(column), color, 0);
            }
            g.dispose();
        }

        private void text(Graphics2D g, Font font, Color color, int iconSpace) {
            int w = getWidth();
            boolean right = column >= 5 && column <= 7 || column == 10;
            var lines = wrap(value, font, w-16-iconSpace);
            int y = getHeight()/2+5-(lines.size()-1)*12;
            g.setColor(color);
            g.setFont(font);
            for (String line : lines) {
                g.drawString(line, right ? w-8-iconSpace-width(font, line) : 8, y);
                y += 24;
            }
        }

        private void badge(Graphics2D g, int bg, int fg) {
            boolean split = width(LABEL,value)+32 > getWidth()+0.5 && column == 9;
            String[] parts = split ? value.split(" ", 2) : new String[]{value};
            int y = getHeight()/2+1-(parts.length-1)*12;
            g.setFont(LABEL);
            for (int i=0; i<parts.length; i++) {
                int w = Math.round(width(LABEL,parts[i])) + (split ? 8 : 16);
                int x = column == 7 ? getWidth()-8-w : 8;
                g.setColor(new Color(bg));
                g.fillRoundRect(x,y-11,w,23,23,23);
                if (split) g.fillRect(i==0 ? x+w-12 : x, y-11, 12, 23);
                g.setColor(new Color(fg));
                g.drawString(parts[i], x+(i==0 ? 8 : 0), y+4);
                y += 24;
            }
        }
    }
}
