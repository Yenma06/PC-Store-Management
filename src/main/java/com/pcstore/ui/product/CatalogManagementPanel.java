package com.pcstore.ui.product;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.TableCellRenderer;
import static com.pcstore.ui.m2.Stitch.*;

/** Two independent views of the static catalog supplied in the Stitch mockup. */
public class CatalogManagementPanel extends JPanel {
    public CatalogManagementPanel() {
        initComponents();
        setName("CatalogManagementPanel");
        tabs.setUI(new CatalogTabs());
        field(txtCategories, txtCategories.getToolTipText());
        field(txtBrands, txtBrands.getToolTipText());
        button(btnAddCategories, true);
        button(btnAddBrands, true);
        configureTable(tblCategories, scrollCategories);
        configureTable(tblBrands, scrollBrands);
    }

    private void configureTable(JTable table, JScrollPane scroll) {
        scroll.setViewportBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setColumnHeaderView(table.getTableHeader());
        table.setIntercellSpacing(new Dimension(0,0));
        table.setShowGrid(false);
        table.setRowSelectionAllowed(false);
        table.setRowHeight(table.getRowCount()-1, 32);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getTableHeader().setPreferredSize(new Dimension(0,41));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);
        CatalogCell renderer = new CatalogCell(table);
        table.getTableHeader().setDefaultRenderer(renderer);
        table.setDefaultRenderer(String.class, renderer);
        table.setDefaultRenderer(Object.class, renderer);
    }

    // The reference gives more space to category names than to brand names.
    @Override public void doLayout() {
        super.doLayout();
        if (tabs == null) return;
        int width = Math.max(650, tabs.getWidth()-2);
        sizeColumns(tblCategories, width, 208.1, 343.6, 284.4);
        sizeColumns(tblBrands, width, 256.1, 264.8, 289.2);
    }

    private void sizeColumns(JTable table, int width, double... ref) {
        int from = 0;
        double x = 0;
        for (int i=0; i<table.getColumnCount(); i++) {
            if (i < ref.length) x += ref[i] * width / 1150;
            int to = i < ref.length ? (int)Math.round(x) : width;
            var column = table.getColumnModel().getColumn(i);
            column.setPreferredWidth(to - from);
            column.setWidth(to - from);
            from = to;
        }
    }

    @Override protected void paintComponent(Graphics g) {
        g.setColor(SURFACE);
        g.fillRect(0,0,getWidth(),getHeight());
    }

    @Override protected void paintChildren(Graphics source) {
        Graphics2D g = graphics(source);
        super.paintChildren(g);
        boolean categories = tabs.getSelectedIndex() == 0;
        outline(g, categories ? toolsCategories : toolsBrands);
        outline(g, categories ? scrollCategories : scrollBrands);
        g.dispose();
    }

    private void outline(Graphics2D g, JComponent card) {
        Rectangle r = SwingUtilities.convertRectangle(card.getParent(), card.getBounds(), this);
        var mask = new java.awt.geom.Area(r);
        mask.subtract(new java.awt.geom.Area(new java.awt.geom.RoundRectangle2D.Float(
                r.x,r.y,r.width,r.height,24,24)));
        g.setColor(SURFACE);
        g.fill(mask);
        g.setColor(new Color(0,0,0,10));
        g.drawRoundRect(r.x,r.y+1,r.width-1,r.height-1,23,23);
        g.setColor(OUTLINE);
        g.drawRoundRect(r.x,r.y,r.width-1,r.height-1,23,23);
    }

    private static final class CatalogTabs extends BasicTabbedPaneUI {
        @Override protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets = new Insets(0,0,1,0);
            contentBorderInsets = selectedTabPadInsets = tabInsets = new Insets(0,0,0,0);
        }
        @Override protected int calculateTabHeight(int placement, int i, int fontHeight) {
            return 38;
        }
        @Override protected int calculateTabWidth(int placement, int i, FontMetrics metrics) {
            if (i == 0) return tabPane.getSelectedIndex() == 0 ? 176 : 172;
            return tabPane.getSelectedIndex() == 1 ? 119 : 116;
        }
        @Override protected void paintContentBorder(Graphics g, int placement, int index) {
            g.setColor(OUTLINE);
            g.fillRect(0,38,tabPane.getWidth(),1);
        }
        @Override protected void paintTab(Graphics g, int placement, Rectangle[] bounds, int i,
                                          Rectangle iconRect, Rectangle textRect) {
            Rectangle r = bounds[i];
            boolean selected = tabPane.getSelectedIndex() == i;
            g.setColor(selected || getRolloverTab()==i ? PRIMARY : MUTED);
            g.setFont((selected ? LABEL : BODY).deriveFont(14f));
            g.drawString(tabPane.getTitleAt(i), r.x+16, selected ? 23 : 24);
            if (selected) g.fillRect(r.x,36,r.width-(i==0 ? 8 : 0),2);
        }
    }

    private static final class CatalogCell extends JComponent implements TableCellRenderer {
        private final JTable table;
        private int row, column, hover = -1;
        private String text;

        CatalogCell(JTable table) {
            this.table = table;
            MouseAdapter listener = new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    setHover(table.rowAtPoint(e.getPoint()));
                }
                @Override public void mouseExited(MouseEvent e) { setHover(-1); }
                private void setHover(int index) {
                    if (hover == index) return;
                    hover = index;
                    table.repaint();
                }
            };
            table.addMouseListener(listener);
            table.addMouseMotionListener(listener);
        }

        @Override public Component getTableCellRendererComponent(JTable owner, Object value,
                boolean selected, boolean focus, int r, int c) {
            row = r;
            column = c;
            text = java.util.Objects.toString(value, "");
            return this;
        }

        @Override protected void paintComponent(Graphics source) {
            Graphics2D g = graphics(source);
            int w = getWidth(), h = getHeight(), y = h/2 + 4;
            g.setColor(row < 0 || hover == row ? LOW : Color.WHITE);
            g.fillRect(0,0,w,h);
            if (row < table.getRowCount()-1) {
                g.setColor(OUTLINE);
                g.fillRect(0,h-1,w,1);
            }
            g.setFont(LABEL);
            g.setColor(INK);
            if (row < 0) {
                g.drawString(text, column==3 ? w-16-g.getFontMetrics().stringWidth(text) : 16, y+1);
            } else if (column == 2) {
                boolean active = text.equals("Đang hoạt động");
                g.setColor(new Color(active ? 0xdcfce7 : 0xe1e1ef));
                g.fillRoundRect(16, h/2-11, g.getFontMetrics().stringWidth(text)+16, 23, 23, 23);
                g.setColor(active ? new Color(0x14532d) : MUTED);
                g.drawString(text,24,y);
            } else if (column == 3) {
                String action = text.substring(text.indexOf(' ')+1).strip();
                int x = w-16-g.getFontMetrics().stringWidth(action);
                g.setColor(action.equals("Kích hoạt") ? SUCCESS : RED);
                g.drawString(action,x,y);
                g.setColor(BLUE);
                g.drawString("Sửa",x-8-g.getFontMetrics().stringWidth("Sửa"),y);
            } else {
                g.setFont(column == 0 ? MONO : BODY);
                g.setColor(column == 0 ? PRIMARY : INK);
                g.drawString(text,16,y);
            }
            g.dispose();
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        tabs = new javax.swing.JTabbedPane();
        pnlCategories = new javax.swing.JPanel();
        bodyCategories = new javax.swing.JPanel();
        toolsCategories = new javax.swing.JPanel();
        txtCategories = new javax.swing.JTextField();
        btnAddCategories = new javax.swing.JButton();
        scrollCategories = new javax.swing.JScrollPane();
        tblCategories = new javax.swing.JTable();
        pnlBrands = new javax.swing.JPanel();
        bodyBrands = new javax.swing.JPanel();
        toolsBrands = new javax.swing.JPanel();
        txtBrands = new javax.swing.JTextField();
        btnAddBrands = new javax.swing.JButton();
        scrollBrands = new javax.swing.JScrollPane();
        tblBrands = new javax.swing.JTable();

        setBackground(new java.awt.Color(0xf8f9ff));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setPreferredSize(new java.awt.Dimension(1200, 720));
        setLayout(new java.awt.BorderLayout(0, 0));

        tabs.setBackground(new java.awt.Color(0xf8f9ff));

        pnlCategories.setBackground(new java.awt.Color(0xf8f9ff));
        pnlCategories.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        pnlCategories.setLayout(new java.awt.BorderLayout(0, 0));

        bodyCategories.setBackground(new java.awt.Color(0xf8f9ff));
        bodyCategories.setLayout(new java.awt.BorderLayout(0, 16));

        toolsCategories.setBackground(new java.awt.Color(0xffffff));
        toolsCategories.setBorder(javax.swing.BorderFactory.createEmptyBorder(17, 17, 17, 17));
        toolsCategories.setLayout(new java.awt.BorderLayout(0, 0));

        txtCategories.setToolTipText("Tìm mã hoặc tên danh mục...");
        txtCategories.setPreferredSize(new java.awt.Dimension(288, 36));
        toolsCategories.add(txtCategories, java.awt.BorderLayout.WEST);

        btnAddCategories.setText("+ Thêm");
        btnAddCategories.setPreferredSize(new java.awt.Dimension(82, 36));
        toolsCategories.add(btnAddCategories, java.awt.BorderLayout.EAST);
        bodyCategories.add(toolsCategories, java.awt.BorderLayout.NORTH);

        scrollCategories.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        scrollCategories.setPreferredSize(new java.awt.Dimension(700, 174));

        tblCategories.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                { "CAT-CPU", "Bộ vi xử lý (CPU)", "Đang hoạt động", "Sửa  Ngừng hoạt động" },
                { "CAT-MB", "Bo mạch chủ (Mainboard)", "Đang hoạt động", "Sửa  Ngừng hoạt động" },
                { "CAT-VGA", "Card đồ họa (VGA)", "Đang hoạt động", "Sửa  Ngừng hoạt động" },
                { "CAT-ODD", "Ổ đĩa quang (DVD/Blu-ray)", "Ngừng hoạt động", "Sửa  Kích hoạt" },
            },
            new String [] { "Mã danh mục", "Tên danh mục", "Trạng thái", "Thao tác" }
        ) {
            public Class<?> getColumnClass(int column) { return String.class; }
            public boolean isCellEditable(int row, int column) { return false; }
        });
        tblCategories.setRowHeight(33);
        scrollCategories.setViewportView(tblCategories);
        bodyCategories.add(scrollCategories, java.awt.BorderLayout.CENTER);
        pnlCategories.add(bodyCategories, java.awt.BorderLayout.NORTH);
        tabs.addTab("Danh mục sản phẩm", pnlCategories);

        pnlBrands.setBackground(new java.awt.Color(0xf8f9ff));
        pnlBrands.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        pnlBrands.setLayout(new java.awt.BorderLayout(0, 0));

        bodyBrands.setBackground(new java.awt.Color(0xf8f9ff));
        bodyBrands.setLayout(new java.awt.BorderLayout(0, 16));

        toolsBrands.setBackground(new java.awt.Color(0xffffff));
        toolsBrands.setBorder(javax.swing.BorderFactory.createEmptyBorder(17, 17, 17, 17));
        toolsBrands.setLayout(new java.awt.BorderLayout(0, 0));

        txtBrands.setToolTipText("Tìm mã hoặc tên thương hiệu...");
        txtBrands.setPreferredSize(new java.awt.Dimension(288, 36));
        toolsBrands.add(txtBrands, java.awt.BorderLayout.WEST);

        btnAddBrands.setText("+ Thêm");
        btnAddBrands.setPreferredSize(new java.awt.Dimension(82, 36));
        toolsBrands.add(btnAddBrands, java.awt.BorderLayout.EAST);
        bodyBrands.add(toolsBrands, java.awt.BorderLayout.NORTH);

        scrollBrands.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        scrollBrands.setPreferredSize(new java.awt.Dimension(700, 108));

        tblBrands.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                { "BRD-ASUS", "ASUS", "Đang hoạt động", "Sửa  Ngừng hoạt động" },
                { "BRD-INTEL", "Intel", "Đang hoạt động", "Sửa  Ngừng hoạt động" },
            },
            new String [] { "Mã thương hiệu", "Tên thương hiệu", "Trạng thái", "Thao tác" }
        ) {
            public Class<?> getColumnClass(int column) { return String.class; }
            public boolean isCellEditable(int row, int column) { return false; }
        });
        tblBrands.setRowHeight(33);
        scrollBrands.setViewportView(tblBrands);
        bodyBrands.add(scrollBrands, java.awt.BorderLayout.CENTER);
        pnlBrands.add(bodyBrands, java.awt.BorderLayout.NORTH);
        tabs.addTab("Thương hiệu", pnlBrands);
        add(tabs, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddBrands;
    private javax.swing.JButton btnAddCategories;
    private javax.swing.JPanel bodyBrands;
    private javax.swing.JPanel bodyCategories;
    private javax.swing.JPanel pnlBrands;
    private javax.swing.JPanel pnlCategories;
    private javax.swing.JPanel toolsBrands;
    private javax.swing.JPanel toolsCategories;
    private javax.swing.JScrollPane scrollBrands;
    private javax.swing.JScrollPane scrollCategories;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblBrands;
    private javax.swing.JTable tblCategories;
    private javax.swing.JTextField txtBrands;
    private javax.swing.JTextField txtCategories;
    // End of variables declaration//GEN-END:variables
}
