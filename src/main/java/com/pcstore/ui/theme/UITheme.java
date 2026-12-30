package com.pcstore.ui.theme;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.border.Border;

public final class UITheme {
    public static final Color NAVY = new Color(9, 43, 112);
    public static final Color NAVY_HOVER = new Color(17, 65, 145);
    public static final Color NAVY_ACTIVE = new Color(33, 101, 218);
    public static final Color BLUE = new Color(37, 99, 235);
    public static final Color WORKSPACE = new Color(246, 248, 251);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(35, 47, 62);
    public static final Color MUTED = new Color(111, 125, 144);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color SUCCESS = new Color(22, 132, 78);
    public static final Color WARNING = new Color(183, 112, 24);
    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Border CARD_BORDER = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(12, 14, 12, 14));

    private UITheme() { }

    public static void styleNavButton(JButton button, boolean active) {
        button.setFont(FONT_BOLD);
        button.setForeground(active ? WHITE : new Color(220, 231, 247));
        button.setBackground(active ? NAVY_ACTIVE : NAVY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 12));
        button.setIconTextGap(10);
        button.setRolloverEnabled(true);
        button.setOpaque(true);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }
}
