package com.pcstore.ui.product.dialog;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicLabelUI;
import javax.swing.plaf.basic.BasicPanelUI;
import javax.swing.plaf.basic.BasicTextAreaUI;

import static com.pcstore.ui.m2.Stitch.*;

/** Shared visual details of the two product dialogs. */
final class ProductDialogStyle {
    private ProductDialogStyle() {}

    static void frame(JDialog dialog, JPanel panel, JButton close, JScrollPane scroll, JPanel footer) {
        panel.setBorder(new EmptyBorder(1, 1, 1, 1) {
            @Override public void paintBorder(Component c, Graphics source, int x, int y, int w, int h) {
                Graphics2D g = graphics(source);
                g.setColor(OUTLINE);
                g.drawRoundRect(x, y, w - 1, h - 1, 23, 23);
                g.dispose();
            }
        });
        close.setText(null);
        close.setContentAreaFilled(false);
        close.setBorder(null);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.setIcon(icon("close", 15, Color.WHITE));
        close.getAccessibleContext().setAccessibleName("Đóng");
        close.addActionListener(e -> dialog.dispose());
        scroll.setViewportBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getHorizontalScrollBar().setUnitIncrement(18);
        footer.setBorder(new EmptyBorder(9, 8, 16, 8) {
            @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                g.setColor(OUTLINE);
                g.fillRect(x+16, y, w-32, 1);
            }
        });
    }

    static void card(JPanel c, boolean dashed) {
        c.setOpaque(false);
        c.setUI(new BasicPanelUI() {
            @Override public void paint(Graphics source, JComponent panel) {
                Graphics2D g = graphics(source);
                if (dashed) g.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_ROUND, 1, new float[]{3, 2}, 0));
                box(g, 0, 0, panel.getWidth(), panel.getHeight(), panel.getBackground(), OUTLINE);
                g.dispose();
            }
        });
    }

    static void preview(JPanel panel, JLabel label, boolean video) {
        card(panel, !video);
        label.setIcon(video ? icon("videocam", 24, MUTED) : icon("memory", 18, MUTED));
        label.setVerticalTextPosition(SwingConstants.BOTTOM);
        label.setHorizontalTextPosition(SwingConstants.CENTER);
        label.setIconTextGap(4);
    }

    static void badge(JLabel label) {
        label.setUI(new BasicLabelUI() {
            @Override public void paint(Graphics source, JComponent c) {
                Graphics2D g = graphics(source);
                g.setColor(new Color(0xdcfce7));
                g.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), c.getHeight(), c.getHeight());
                super.paint(g, c);
                g.dispose();
            }
        });
    }

    static void note(JTextArea area) {
        area.setBorder(null);
        area.setOpaque(false);
        area.setFocusable(false);
        area.setUI(new BasicTextAreaUI() {
            @Override protected void paintSafely(Graphics source) {
                Graphics2D g = graphics(source);
                super.paintSafely(g);
                g.dispose();
            }
        });
    }

    static void textArea(JScrollPane scroll, JTextArea area) {
        // Allow for the fractional advance of the monospaced font in Swing views.
        area.setBorder(new EmptyBorder(0, 0, 0, MONO.equals(area.getFont()) ? 14 : 0));
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(SURFACE);
        scroll.setViewportBorder(null);
        scroll.setBorder(new EmptyBorder(9, 9, 9, 9) {
            @Override public void paintBorder(Component c, Graphics source, int x, int y, int w, int h) {
                Graphics2D g = graphics(source);
                box(g, x, y, w, h, SURFACE, area.hasFocus() ? BLUE : OUTLINE);
                g.setColor(MUTED);
                g.drawLine(w-6, h-3, w-3, h-6);
                g.drawLine(w-9, h-3, w-3, h-9);
                g.dispose();
            }
        });
    }

    // The negative threshold and warning are static visual examples from the reference.
    static void errorField(JTextField threshold) {
        threshold.setBorder(new EmptyBorder(0, 9, 0, 24) {
            @Override public void paintBorder(Component c, Graphics source, int x, int y, int w, int h) {
                Graphics2D g = graphics(source);
                g.setColor(RED);
                g.drawRoundRect(x, y, w-1, h-1, 15, 15);
                g.dispose();
            }
        });
    }
}
