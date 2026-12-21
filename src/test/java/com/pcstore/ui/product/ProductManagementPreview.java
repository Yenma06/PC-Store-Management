package com.pcstore.ui.product;

import java.awt.*;
import javax.swing.*;
import static com.pcstore.ui.m2.Stitch.*;

/**
 * Standalone design preview with the Stitch example navigation and account.
 * The application continues to use its own shared MainForm and signed-in user.
 */
public final class ProductManagementPreview extends JPanel {
    private static final String[] MENU = {"Tổng quan", "Sản phẩm", "Xây dựng PC", "Bán hàng",
        "Đơn hàng", "Khách hàng", "Kho hàng", "Nhà cung cấp", "Khuyến mãi", "Bảo hành",
        "Đổi trả", "Báo cáo", "Nhân viên"};
    private static final String[] GLYPHS = {"\ue871", "\ue322", "\uf8cd", "\uf17e", "\uef6e",
        "\uea21", "\ue1a1", "\ue558", "\uf05b", "\uf013", "\ue860", "\ue26b", "\uea67"};

    enum Page { PRODUCTS, CATALOG, BUILDER }

    private final Page page;

    public ProductManagementPreview() {
        this(Page.PRODUCTS);
    }

    ProductManagementPreview(Page page) {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(64,240,0,0));
        setPreferredSize(new Dimension(1440,1024));
        this.page = page;
        JPanel content = switch (page) {
            case PRODUCTS -> new ProductManagementPanel();
            case CATALOG -> new CatalogManagementPanel();
            case BUILDER -> new com.pcstore.ui.pcbuilder.PCBuilderPanel();
        };
        add(content, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Quản lý sản phẩm — Bản xem trước Stitch");
            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            frame.setContentPane(new ProductManagementPreview());
            frame.pack();
            Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            frame.setSize(Math.min(screen.width,1440), Math.min(screen.height,1024));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    @Override protected void paintComponent(Graphics source) {
        super.paintComponent(source);
        Graphics2D g = graphics(source);
        int w=getWidth(), h=getHeight();
        g.setColor(PRIMARY);
        g.fillRect(0,0,240,h);
        g.setColor(new Color(0x1e3a8a));
        g.fillRect(239,0,1,h);
        g.fillRect(0,63,239,1);
        g.fillRect(0,h-53,239,1);
        box(g,16,14,36,36,BLUE,null);
        symbol(g,"\ue30c",34,32,18,Color.WHITE);
        g.setColor(Color.WHITE);
        g.setFont(TITLE.deriveFont(14f));
        g.drawString("PC STORE",60,29);
        g.setColor(new Color(0x90a8ff));
        g.setFont(LABEL);
        g.drawString("MANAGEMENT",60,46);
        int selected = page == Page.BUILDER ? 2 : 1;
        int step = Math.min(40, (h-128)/MENU.length);
        for(int i=0; i<MENU.length; i++) {
            int y=90+i*step+(i==6 ? 2 : i>6 ? 4 : 0);
            if(i==selected) box(g,8,y-18,223,36,BLUE,null);
            symbol(g,GLYPHS[i],32,y,15,Color.WHITE);
            g.setFont((i==selected ? LABEL : BODY).deriveFont(14f));
            g.setColor(Color.WHITE);
            g.drawString(MENU[i],47,y+5);
            if(i==6) {
                g.setColor(RED);
                g.fillOval(191,y-12,24,24);
                g.setColor(Color.WHITE);
                g.setFont(LABEL);
                g.drawString("12",196,y+4);
            }
        }
        symbol(g,"\ue9ba",32,h-26,15,Color.WHITE);
        g.setFont(BODY.deriveFont(14f));
        g.drawString("Đăng xuất",47,h-21);
        g.setColor(Color.WHITE);
        g.fillRect(240,0,w-240,64);
        g.setColor(OUTLINE);
        g.fillRect(240,63,w-240,1);
        int divider = switch (page) { case PRODUCTS -> 444; case CATALOG -> 519; case BUILDER -> 484; };
        g.fillRect(divider,22,1,20);
        if (page == Page.PRODUCTS) g.fillRect(w-235,20,1,24);
        g.setColor(INK);
        g.setFont(TITLE);
        g.drawString(switch (page) {
            case PRODUCTS -> "Quản lý sản phẩm";
            case CATALOG -> "Danh mục và thương hiệu";
            case BUILDER -> "Xây dựng cấu hình PC";
        },264,39);
        g.setFont(BODY);
        g.setColor(MUTED);
        if(w>=1080) g.drawString(switch (page) {
            case PRODUCTS -> "1.284 mặt hàng đang kinh doanh";
            case CATALOG -> "Phân loại phẳng (categories) và hãng sản xuất (brands)";
            case BUILDER -> "Chọn linh kiện & kiểm tra tương thích phần cứng";
        }, divider+17,36);
        if(page == Page.PRODUCTS && w>=1080) {
            int x = Math.max(664,w-591);
            box(g,x,14,w-303-x,36,SURFACE,OUTLINE);
            symbol(g,"\uef7a",x+20,32,15,MUTED);
            g.setFont(BODY.deriveFont(14f));
            if(w>=1200) g.drawString("Tìm mã đơn, SKU, khách hàng...",x+37,37);
            box(g,w-287,14,36,36,Color.WHITE,OUTLINE);
            symbol(g,"\ue7f5",w-269,32,18,MUTED);
            g.setColor(RED);
            g.fillOval(w-256,11,8,8);
        }
        if (page==Page.CATALOG) g.translate(26,0);
        g.setColor(PRIMARY);
        g.fillOval(w-218,14,36,36);
        g.setFont(LABEL);
        g.setColor(Color.WHITE);
        g.drawString("ĐA",w-209,36);
        g.fillOval(w-192,40,10,10);
        g.setColor(SUCCESS);
        g.fillOval(w-191,41,8,8);
        g.setFont(LABEL.deriveFont(14f));
        g.setColor(INK);
        g.drawString("Trần Đức Anh",w-174,29);
        g.setFont(BODY);
        g.setColor(MUTED);
        g.drawString(page==Page.CATALOG ? "Quản trị viên • NV-001" : "Quản lý cửa hàng • NV-001",w-174,46);
        g.dispose();
    }
}
