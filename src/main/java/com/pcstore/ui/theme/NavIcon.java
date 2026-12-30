package com.pcstore.ui.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Small vector icons used by the fixed MainForm sidebar.
 * Icons are drawn with Java2D, so no external PNG/SVG/font asset is required.
 * Keep icon keys in sync with the navigation keys in MainForm.
 */
public final class NavIcon implements Icon {
    private static final int SIZE = 19;
    private final String key;

    public NavIcon(String key) {
        this.key = key == null ? "" : key;
    }

    @Override
    public int getIconWidth() {
        return SIZE;
    }

    @Override
    public int getIconHeight() {
        return SIZE;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.translate(x, y);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            Color iconColor = component == null ? Color.WHITE : component.getForeground();
            g.setColor(iconColor);
            g.setStroke(new BasicStroke(1.55f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (key) {
                case "dashboard" -> drawDashboard(g);
                case "sales" -> drawCart(g);
                case "orders" -> drawDocument(g);
                case "products" -> drawBox(g);
                case "catalog" -> drawCatalog(g);
                case "pcbuilder" -> drawMonitor(g);
                case "inventory" -> drawWarehouse(g);
                case "stockHistory" -> drawHistory(g);
                case "supplierImport" -> drawTruck(g);
                case "promotion" -> drawPercent(g);
                case "warrantyReturns" -> drawShield(g);
                case "reports" -> drawChart(g);
                case "employees", "account" -> drawEmployee(g);
                case "brand" -> drawBrand(g);
                case "logout" -> drawLogout(g);
                case "refresh" -> drawRefresh(g);
                case "add" -> drawAdd(g);
                case "eye" -> drawEye(g);
                case "edit" -> drawEdit(g);
                case "lock" -> drawLock(g);
                case "unlock" -> drawUnlock(g);
                case "save" -> drawSave(g);
                case "close" -> drawClose(g);
                case "money" -> drawMoney(g);
                default -> drawDefault(g);
            }
        } finally {
            g.dispose();
        }
    }

    private static void drawDashboard(Graphics2D g) {
        g.draw(new Rectangle2D.Float(2.5f, 2.5f, 6.0f, 6.0f));
        g.draw(new Rectangle2D.Float(11.0f, 2.5f, 6.0f, 6.0f));
        g.draw(new Rectangle2D.Float(2.5f, 11.0f, 6.0f, 6.0f));
        g.draw(new Rectangle2D.Float(11.0f, 11.0f, 6.0f, 6.0f));
    }

    private static void drawCart(Graphics2D g) {
        g.draw(new Line2D.Float(2, 3, 4.5f, 3));
        g.draw(new Line2D.Float(4.5f, 3, 6.2f, 12.2f));
        g.draw(new Line2D.Float(6.2f, 12.2f, 16.3f, 12.2f));
        g.draw(new Line2D.Float(6.0f, 7.0f, 17.0f, 7.0f));
        g.draw(new Line2D.Float(6.5f, 10.0f, 16.0f, 10.0f));
        g.draw(new Line2D.Float(17.0f, 7.0f, 15.7f, 13.8f));
        g.draw(new Ellipse2D.Float(7.0f, 15.0f, 2.4f, 2.4f));
        g.draw(new Ellipse2D.Float(14.0f, 15.0f, 2.4f, 2.4f));
    }

    private static void drawDocument(Graphics2D g) {
        Path2D p = new Path2D.Float();
        p.moveTo(5, 2.0); p.lineTo(12.4, 2.0); p.lineTo(16, 5.6);
        p.lineTo(16, 17); p.lineTo(5, 17); p.closePath();
        g.draw(p);
        g.draw(new Line2D.Float(12.2f, 2.3f, 12.2f, 5.9f));
        g.draw(new Line2D.Float(12.2f, 5.9f, 15.6f, 5.9f));
        g.draw(new Line2D.Float(7.5f, 9, 13.5f, 9));
        g.draw(new Line2D.Float(7.5f, 12, 13.5f, 12));
        g.draw(new Line2D.Float(7.5f, 15, 11.5f, 15));
    }

    private static void drawBox(Graphics2D g) {
        Path2D p = new Path2D.Float();
        p.moveTo(2.0, 6.0); p.lineTo(9.5, 2.0); p.lineTo(17.0, 6.0);
        p.lineTo(17.0, 14.0); p.lineTo(9.5, 18.0); p.lineTo(2.0, 14.0); p.closePath();
        g.draw(p);
        g.draw(new Line2D.Float(2.2f, 6.1f, 9.5f, 10.0f));
        g.draw(new Line2D.Float(16.8f, 6.1f, 9.5f, 10.0f));
        g.draw(new Line2D.Float(9.5f, 10.0f, 9.5f, 17.5f));
    }

    private static void drawCatalog(Graphics2D g) {
        g.drawRoundRect(2, 2, 6, 6, 1, 1);
        g.drawRoundRect(11, 2, 6, 6, 1, 1);
        g.drawRoundRect(2, 11, 6, 6, 1, 1);
        g.drawRoundRect(11, 11, 6, 6, 1, 1);
    }

    private static void drawMonitor(Graphics2D g) {
        g.draw(new RoundRectangle2D.Float(1.8f, 2.3f, 15.4f, 11.0f, 1.8f, 1.8f));
        g.draw(new Line2D.Float(9.5f, 13.5f, 9.5f, 16.2f));
        g.draw(new Line2D.Float(6.0f, 17.0f, 13.0f, 17.0f));
    }

    private static void drawWarehouse(Graphics2D g) {
        g.draw(new Line2D.Float(2, 3, 17, 3));
        g.draw(new Line2D.Float(2, 9.5f, 17, 9.5f));
        g.draw(new Line2D.Float(2, 16, 17, 16));
        g.draw(new Line2D.Float(3, 3, 3, 17));
        g.draw(new Line2D.Float(16, 3, 16, 17));
        g.draw(new RoundRectangle2D.Float(5, 4.5f, 4, 3.2f, 1, 1));
        g.draw(new RoundRectangle2D.Float(10.5f, 11, 4, 3.2f, 1, 1));
    }

    private static void drawHistory(Graphics2D g) {
        g.draw(new Line2D.Float(6, 3, 6, 16));
        g.draw(new Line2D.Float(3.2f, 5.8f, 6, 3));
        g.draw(new Line2D.Float(8.8f, 5.8f, 6, 3));
        g.draw(new Line2D.Float(13, 16, 13, 3));
        g.draw(new Line2D.Float(10.2f, 13.2f, 13, 16));
        g.draw(new Line2D.Float(15.8f, 13.2f, 13, 16));
    }

    private static void drawTruck(Graphics2D g) {
        g.draw(new RoundRectangle2D.Float(1.5f, 5.0f, 10.5f, 8.5f, 1.2f, 1.2f));
        Path2D cab = new Path2D.Float();
        cab.moveTo(12, 8); cab.lineTo(15.2f, 8); cab.lineTo(17.5f, 11); cab.lineTo(17.5f, 13.5f); cab.lineTo(12, 13.5f);
        g.draw(cab);
        g.draw(new Ellipse2D.Float(4, 12, 3.3f, 3.3f));
        g.draw(new Ellipse2D.Float(13, 12, 3.3f, 3.3f));
    }

    private static void drawPercent(Graphics2D g) {
        g.draw(new Ellipse2D.Float(2.4f, 2.2f, 4.6f, 4.6f));
        g.draw(new Ellipse2D.Float(12.0f, 12.2f, 4.6f, 4.6f));
        g.draw(new Line2D.Float(4.0f, 16.0f, 15.2f, 3.0f));
    }

    private static void drawShield(Graphics2D g) {
        Path2D shield = new Path2D.Float();
        shield.moveTo(9.5, 1.8); shield.lineTo(16.4, 4.5); shield.lineTo(15.7, 11.4);
        shield.curveTo(15.2, 14.4, 12.8, 16.6, 9.5, 18.0);
        shield.curveTo(6.2, 16.6, 3.8, 14.4, 3.3, 11.4); shield.lineTo(2.6, 4.5); shield.closePath();
        g.draw(shield);
        g.draw(new Line2D.Float(6.2f, 9.8f, 8.5f, 12.1f));
        g.draw(new Line2D.Float(8.5f, 12.1f, 13.2f, 7.2f));
    }

    private static void drawChart(Graphics2D g) {
        g.draw(new Line2D.Float(2.5f, 2.0f, 2.5f, 17.0f));
        g.draw(new Line2D.Float(2.5f, 17.0f, 17.5f, 17.0f));
        g.draw(new RoundRectangle2D.Float(5, 10, 2.5f, 6.5f, 1, 1));
        g.draw(new RoundRectangle2D.Float(9.0f, 6.5f, 2.5f, 10.0f, 1, 1));
        g.draw(new RoundRectangle2D.Float(13.0f, 3.0f, 2.5f, 13.5f, 1, 1));
    }

    private static void drawEmployee(Graphics2D g) {
        g.draw(new Ellipse2D.Float(6.2f, 2.0f, 6.2f, 6.2f));
        g.draw(new Arc2D.Float(3.0f, 8.3f, 12.8f, 9.8f, 0, 180, Arc2D.OPEN));
    }


private static void drawBrand(Graphics2D g) {
    g.drawRoundRect(2, 2, 15, 15, 3, 3);
    g.draw(new Line2D.Float(9.5f, 3, 9.5f, 16));
    g.draw(new Line2D.Float(3, 9.5f, 16, 9.5f));
}

private static void drawLogout(Graphics2D g) {
    g.draw(new RoundRectangle2D.Float(
            2.5f, 2.5f, 8.5f, 14, 1.5f, 1.5f
    ));
    g.draw(new Line2D.Float(8, 9.5f, 17, 9.5f));
    g.draw(new Line2D.Float(13.5f, 6, 17, 9.5f));
    g.draw(new Line2D.Float(13.5f, 13, 17, 9.5f));
}

private static void drawRefresh(Graphics2D g) {
    g.draw(new Arc2D.Float(3, 3, 13, 13, 40, 285, Arc2D.OPEN));
    g.draw(new Line2D.Float(13.5f, 2.5f, 17, 3.5f));
    g.draw(new Line2D.Float(17, 3.5f, 16, 7));
}

    private static void drawAdd(Graphics2D g) {
        g.draw(new Ellipse2D.Float(2.5f, 2.5f, 14, 14));
        g.draw(new Line2D.Float(9.5f, 5.5f, 9.5f, 13.5f));
        g.draw(new Line2D.Float(5.5f, 9.5f, 13.5f, 9.5f));
    }

    private static void drawEye(Graphics2D g) {
        g.draw(new Arc2D.Float(1.5f, 4, 16, 11, 0, 180, Arc2D.OPEN));
        g.draw(new Arc2D.Float(1.5f, 4, 16, 11, 180, 180, Arc2D.OPEN));
        g.draw(new Ellipse2D.Float(7, 7, 5, 5));
    }

    private static void drawEdit(Graphics2D g) {
        g.draw(new Line2D.Float(4, 15, 14.5f, 4.5f));
        g.draw(new Line2D.Float(12.8f, 3, 16, 6.2f));
        g.draw(new Line2D.Float(3, 16, 7, 15));
        g.draw(new Line2D.Float(3, 16, 4, 12));
    }

    private static void drawLock(Graphics2D g) {
        g.drawRoundRect(3, 8, 13, 9, 2, 2);
        g.draw(new Arc2D.Float(5, 2, 9, 12, 0, 180, Arc2D.OPEN));
        g.draw(new Line2D.Float(9.5f, 11, 9.5f, 14));
    }

    private static void drawUnlock(Graphics2D g) {
        g.drawRoundRect(3, 8, 13, 9, 2, 2);
        g.draw(new Arc2D.Float(5, 2, 9, 12, 30, 150, Arc2D.OPEN));
        g.draw(new Line2D.Float(9.5f, 11, 9.5f, 14));
    }

    private static void drawSave(Graphics2D g) {
         g.draw(new RoundRectangle2D.Float(
            2.5f, 2.5f, 15f, 15f, 1.5f, 1.5f
            ));

          g.draw(new Rectangle2D.Float(6f, 3.5f, 8f, 5f));
          g.draw(new Rectangle2D.Float(5.5f, 11f, 8f, 6f));
          g.draw(new Line2D.Float(8f, 13f, 11f, 13f));
}

    private static void drawClose(Graphics2D g) {
        g.draw(new Ellipse2D.Float(2.5f, 2.5f, 14, 14));
        g.draw(new Line2D.Float(6.5f, 6.5f, 12.5f, 12.5f));
        g.draw(new Line2D.Float(12.5f, 6.5f, 6.5f, 12.5f));
    }

    private static void drawMoney(Graphics2D g) {
        g.drawRoundRect(2, 4, 15, 11, 2, 2);
        g.draw(new Ellipse2D.Float(7, 6, 5, 7));
        g.drawLine(4, 7, 5, 7);
        g.drawLine(14, 12, 15, 12);
    }

    private static void drawDefault(Graphics2D g) {
        g.draw(new Ellipse2D.Float(3, 3, 13, 13));
        g.draw(new Line2D.Float(6, 9.5f, 13, 9.5f));
    }
}
