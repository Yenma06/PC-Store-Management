package com.pcstore.ui.pcbuilder.dialog;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import static com.pcstore.ui.m2.Stitch.*;

/** Presentation shared by the two PC builder dialogs. */
final class BuildDialogStyle {
    private BuildDialogStyle() {}

    static void decorate(JDialog window, JPanel surface, JLabel title, JButton close,
            JScrollPane body, JPanel footer, JButton cancel) {
        surface.setBorder(new RoundedBorder(1, 12, null, OUTLINE));
        title.setFont(TITLE.deriveFont(15.2f));
        JPanel header = (JPanel)title.getParent();
        header.setOpaque(false);
        header.setUI(new javax.swing.plaf.basic.BasicPanelUI() {
            @Override public void paint(Graphics source, JComponent c) {
                Graphics2D g = graphics(source);
                g.setColor(c.getBackground());
                g.fillRoundRect(0, 0, c.getWidth(), c.getHeight()+12, 22, 22);
                g.dispose();
            }
        });
        close.setText("");
        close.setBorder(null);
        close.setIcon(icon("close", 15, Color.WHITE));
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(event -> window.dispose());
        body.setViewportBorder(null);
        body.getVerticalScrollBar().setUnitIncrement(16);
        body.getHorizontalScrollBar().setUnitIncrement(16);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, OUTLINE),
                BorderFactory.createEmptyBorder(8, 0, 0, 0)));
        button(cancel, false);
        cancel.setForeground(PRIMARY);
        cancel.addActionListener(event -> window.dispose());
    }

    static final class RoundedBorder extends AbstractBorder {
        private final int padding, radius;
        private final Color fill, stroke;

        RoundedBorder(int padding, int radius, Color fill, Color stroke) {
            this.padding = padding;
            this.radius = radius;
            this.fill = fill;
            this.stroke = stroke;
        }

        @Override public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(padding, padding, padding, padding);
            return insets;
        }

        @Override public void paintBorder(Component c, Graphics source, int x, int y, int w, int h) {
            Graphics2D g = graphics(source);
            if (fill != null) {
                g.setColor(fill);
                g.fillRoundRect(x, y, w, h, radius*2, radius*2);
            }
            if (stroke != null) {
                g.setColor(stroke);
                g.drawRoundRect(x, y, w-1, h-1, radius*2-1, radius*2-1);
            }
            g.dispose();
        }
    }
}
