package com.pcstore.ui.product;

import java.awt.*;
import javax.swing.*;
import static com.pcstore.ui.m2.Stitch.*;

/** Product-specific toolbar and pagination styles. */
final class ProductStyle {
    private ProductStyle() {}

    static void toolbarButton(JButton b, boolean primary, String iconName) {
        button(b, primary);
        b.setForeground(primary ? Color.WHITE : PRIMARY);
        b.setIcon(icon(iconName, 15, b.getForeground()));
    }

    /** Wrap the price pair and action buttons as units, as in the HTML flex row. */
    static final class ToolbarLayout extends FlowLayout {
        @Override public void layoutContainer(Container p) {
            int left = 17, right = p.getWidth()-17, x = left, y = 17;
            boolean single = right-left >= 1164;
            for (Component c : p.getComponents()) {
                Dimension d = c.getPreferredSize();
                if ("actions".equals(c.getName())) {
                    c.setBounds(single ? right-d.width+8 : left-8, single ? 17 : y+44, d.width, d.height);
                } else {
                    if (x+d.width > right && x != left) { x = left; y += 44; }
                    c.setBounds(x, y+(single ? 1 : 0), d.width, d.height);
                    x += d.width+8;
                }
            }
        }
    }
}
