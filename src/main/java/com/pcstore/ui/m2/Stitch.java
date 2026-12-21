package com.pcstore.ui.m2;

import java.awt.*;
import java.io.InputStream;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicTextFieldUI;

/** Colors, locally bundled fonts and control styles used by M2 panels and dialogs. */
public final class Stitch {
    private Stitch() {}
    public static final Color SURFACE = new Color(0xf8f9ff), PRIMARY = new Color(0x00236f),
            BLUE = new Color(0x0051d5), INK = new Color(0x0b1c30), MUTED = new Color(0x444651),
            OUTLINE = new Color(0xc5c5d3), LOW = new Color(0xeff4ff), RED = new Color(0xba1a1a),
            SUCCESS = new Color(0x15803d);
    public static final Font BODY = font("Body", 12), LABEL = font("Label", 12).deriveFont(java.util.Map.of(java.awt.font.TextAttribute.TRACKING, 0.014f)),
            MONO = font("Mono", 12), ICON = font("Icons", 15), TITLE = font("Title", 20);

    private static Font font(String name, int size) {
        try (InputStream in = Stitch.class.getResourceAsStream("/com/pcstore/ui/product/fonts/" + name + ".ttf")) {
            if (in != null) return Font.createFont(Font.TRUETYPE_FONT, in).deriveFont((float) size);
        } catch (java.io.IOException | FontFormatException ignored) {
            // NetBeans may preview the form before Maven copies its resources.
        }
        return new Font(name.equals("Mono") ? Font.MONOSPACED : "Segoe UI", Font.PLAIN, size);
    }

    public static Graphics2D graphics(Graphics source) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g;
    }

    public static void box(Graphics2D g, int x, int y, int w, int h, Color fill, Color stroke) {
        g.setColor(fill);
        g.fillRoundRect(x, y, w, h, 16, 16);
        if (stroke != null) {
            g.setColor(stroke);
            g.drawRoundRect(x, y, w-1, h-1, 15, 15);
        }
    }

    public static void symbol(Graphics2D g, String code, int x, int y, int size, Color color) {
        Font face = ICON.deriveFont((float)size);
        var glyph = face.createGlyphVector(g.getFontRenderContext(), code);
        var bounds = glyph.getVisualBounds();
        g.setColor(color);
        g.drawGlyphVector(glyph, (float)(x - bounds.getCenterX()), (float)(y - bounds.getCenterY()));
    }

    private static String code(String name) {
        return switch (name) {
            case "download" -> "\uf090";
            case "add_box" -> "\ue146";
            case "add_shopping_cart" -> "\ue854";
            case "bolt" -> "\uea0b";
            case "build" -> "\uf8cd";
            case "check_circle" -> "\uf0be";
            case "close" -> "\ue5cd";
            case "computer" -> "\ue31e";
            case "developer_board" -> "\ue30d";
            case "fact_check" -> "\uf0c5";
            case "info" -> "\ue88e";
            case "memory" -> "\ue322";
            case "monitor" -> "\uef5b";
            case "sd_card" -> "\ue623";
            case "search" -> "\uef7a";
            case "storage" -> "\ue1db";
            case "videocam" -> "\ue04b";
            case "videogame_asset" -> "\ue338";
            case "warning" -> "\uf083";
            default -> throw new IllegalArgumentException("Unknown material icon: " + name);
        };
    }

    public static Icon icon(String name, int size, Color color) {
        String glyph = code(name);
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics source, int x, int y) {
                Graphics2D g = graphics(source);
                symbol(g, glyph, x+size/2, y+size/2, size, color);
                g.dispose();
            }
        };
    }

    public static void dialog(JDialog dialog, Window owner, int width, int height) {
        if (!dialog.isUndecorated()) dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getRootPane().setBorder(null);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        dialog.setSize(Math.min(width, screen.width), Math.min(height, screen.height));
        dialog.setLocationRelativeTo(owner);
        var device = dialog.getGraphicsConfiguration().getDevice();
        if (device.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSPARENT)) {
            dialog.setShape(new java.awt.geom.RoundRectangle2D.Float(0, 0, dialog.getWidth(), dialog.getHeight(), 24, 24));
        }
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    public static void field(JTextField field, String placeholder) {
        boolean search = placeholder != null && placeholder.startsWith("Tìm");
        field.setOpaque(false);
        field.setFont(BODY);
        field.setBackground(SURFACE);
        field.setForeground(INK);
        field.setBorder(BorderFactory.createEmptyBorder(0, search ? 37 : 9, 0, 9));
        if (placeholder != null) field.getAccessibleContext().setAccessibleName(placeholder);
        field.setUI(new BasicTextFieldUI() {
            @Override protected void paintSafely(Graphics source) {
                Graphics2D g = graphics(source);
                int mid = field.getHeight()/2;
                box(g, 0, 0, field.getWidth(), field.getHeight(), field.getBackground(),
                        field.hasFocus() ? BLUE : OUTLINE);
                if (search) symbol(g, "\uef7a", 20, mid, 15, MUTED);
                if (placeholder != null && field.getDocument().getLength() == 0) {
                    g.setColor(new Color(0x6b7280));
                    g.setFont(field.getFont());
                    g.drawString(placeholder, field.getInsets().left, mid+4);
                }
                super.paintSafely(g);
                g.dispose();
            }
        });
    }

    public static void combo(JComboBox<String> combo) {
        combo.setFont(BODY);
        combo.setBackground(SURFACE);
        combo.setForeground(INK);
        combo.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton arrow = new JButton();
                arrow.setOpaque(false);
                arrow.setContentAreaFilled(false);
                arrow.setBorder(null);
                return arrow;
            }
            @Override public void paint(Graphics source, JComponent c) {
                Graphics2D g = graphics(source);
                int w = c.getWidth(), y = c.getHeight()/2;
                box(g, 0, 0, w, c.getHeight(), combo.getBackground(), c.hasFocus() ? BLUE : OUTLINE);
                g.setFont(combo.getFont());
                g.setColor(combo.getForeground());
                String text = java.util.Objects.toString(combo.getSelectedItem(), "");
                boolean compact = g.getFontMetrics().stringWidth(text) + 36 > w;
                g.drawString(text, compact ? 6 : 9, y+4);
                g.setColor(MUTED);
                int x = w-(compact ? 6 : 17), r = compact ? 2 : 4;
                g.drawLine(x-r,y-r/2,x,y+r/2);
                g.drawLine(x,y+r/2,x+r,y-r/2);
                g.dispose();
            }
        });
        combo.setBorder(null);
        combo.setOpaque(false);
    }

    public static void button(JButton b, boolean primary) {
        b.setUI(new BasicButtonUI() {
            @Override public void paint(Graphics source, JComponent c) {
                Graphics2D g = graphics(source);
                int w = b.getWidth(), h = b.getHeight();
                boolean hover = b.getModel().isRollover();
                Color bg = b.getBackground();
                if (hover) {
                    if (primary) bg = BLUE.equals(bg) ? PRIMARY : new Color(0x1e3a8a);
                    else bg = RED.equals(b.getForeground()) ? new Color(0xffdad6) : LOW;
                }
                box(g, 0, 0, w, h, bg, primary ? null : b.hasFocus() ? BLUE : OUTLINE);
                g.setFont(b.getFont());
                g.setColor(b.getForeground());
                String text = java.util.Objects.toString(b.getText(), "");
                Icon icon = b.getIcon();
                int offset = icon == null ? 0 : icon.getIconWidth() + (text.isEmpty() ? 0 : b.getIconTextGap());
                float tw = (float)g.getFontMetrics().getStringBounds(text,g).getWidth();
                float x = (w-tw-offset)/2;
                if (icon != null) icon.paintIcon(c, g, Math.round(x), (h-icon.getIconHeight())/2);
                g.drawString(text, x+offset, h/2+Math.round(b.getFont().getSize2D()*.35f));
                g.dispose();
            }
        });
        b.setFont(LABEL.deriveFont(14f));
        b.setBackground(primary ? PRIMARY : Color.WHITE);
        b.setForeground(primary ? Color.WHITE : MUTED);
        b.setBorder(null);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
