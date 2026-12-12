package com.pcstore.ui.storefront;

import com.pcstore.dao.ProductDAO;
import com.pcstore.ui.main.CustomerMainForm;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.net.URLConnection;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

/**
 * Trang chủ mua sắm dành cho khách hàng.
 * M1 sở hữu bố cục trang chủ; dữ liệu sản phẩm đọc qua ProductDAO của M2.
 */
public class StoreHomePanel extends JPanel {
    private static final Color NAVY = new Color(13, 35, 76);
    private static final Color BLUE = new Color(31, 105, 205);
    private static final Color TEXT = new Color(29, 42, 61);
    private static final Color MUTED = new Color(105, 119, 139);
    private static final Color WORKSPACE = new Color(246, 248, 252);
    private static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private final JPanel productGrid = new JPanel(new GridLayout(1, 4, 16, 0));
    private final JLabel productStatus = new JLabel("Đang tải sản phẩm...");
    
    public StoreHomePanel() {
        initComponents();
        setName("StoreHomePanel");
        buildHomeContent();
        loadFeaturedProducts();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables

    private void buildHomeContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(WORKSPACE);
        content.setBorder(new EmptyBorder(24, 30, 36, 30));

        content.add(buildHero());
        content.add(Box.createVerticalStrut(26));
        content.add(buildBenefits());
        content.add(Box.createVerticalStrut(30));
        content.add(buildCategorySection());
        content.add(Box.createVerticalStrut(30));
        content.add(buildProductSection());
        content.add(Box.createVerticalStrut(30));
        content.add(buildBuildPcBanner());
        content.add(Box.createVerticalStrut(24));
        content.add(buildPromotionBanner());
        content.add(Box.createVerticalStrut(28));
        content.add(buildFooter());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().setBackground(WORKSPACE);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildHero() {
        GradientPanel hero = new GradientPanel();
        hero.setLayout(new GridLayout(1, 2, 24, 0));
        hero.setBorder(new EmptyBorder(30, 34, 30, 34));
        hero.setPreferredSize(new Dimension(1000, 270));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("PC STORE  /  GÓC CÔNG NGHỆ CỦA BẠN");
        eyebrow.setForeground(new Color(178, 211, 255));
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel("<html>Nâng cấp góc máy.<br/>Bứt phá trải nghiệm.</html>");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 31));
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel description = new JLabel("<html>Chọn linh kiện, tìm sản phẩm phù hợp và xây dựng<br/>cấu hình PC theo nhu cầu của bạn.</html>");
        description.setForeground(new Color(220, 231, 247));
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setAlignmentX(LEFT_ALIGNMENT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(LEFT_ALIGNMENT);
        JButton browse = primaryButton("Khám phá sản phẩm");
        browse.addActionListener(e -> openPage("catalog"));
        JButton build = lightButton("Tự xây dựng PC");
        build.addActionListener(e -> openPage("pcbuilder"));
        actions.add(browse);
        actions.add(build);

        copy.add(eyebrow);
        copy.add(Box.createVerticalStrut(15));
        copy.add(title);
        copy.add(Box.createVerticalStrut(12));
        copy.add(description);
        copy.add(Box.createVerticalStrut(20));
        copy.add(actions);

        JPanel visual = new JPanel(new BorderLayout(0, 12));
        visual.setOpaque(false);
        visual.setBorder(new EmptyBorder(8, 12, 8, 4));

        JLabel visualTitle = new JLabel("YOUR NEXT SETUP STARTS HERE");
        visualTitle.setForeground(new Color(191, 216, 248));
        visualTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));

        JPanel showcase = new JPanel(new GridLayout(1, 2, 10, 0));
        showcase.setOpaque(false);
        showcase.add(makeHeroTile("01", "Chọn linh kiện", "CPU  •  VGA  •  RAM"));
        showcase.add(makeHeroTile("02", "Cân đối cấu hình", "Hiệu năng  •  Ngân sách"));
        visual.add(visualTitle, BorderLayout.NORTH);
        visual.add(showcase, BorderLayout.CENTER);

        hero.add(copy);
        hero.add(visual);
        return hero;
    }

    private JPanel makeHeroTile(String number, String title, String detail) {
        JPanel tile = new JPanel();
        tile.setOpaque(true);
        tile.setBackground(new Color(255, 255, 255, 28));
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(130, 174, 228)),
                new EmptyBorder(18, 15, 18, 15)));
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));

        JLabel index = new JLabel(number);
        index.setForeground(new Color(151, 198, 255));
        index.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel name = new JLabel("<html><b>" + title + "</b></html>");
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel info = new JLabel("<html>" + detail + "</html>");
        info.setForeground(new Color(211, 226, 246));
        info.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tile.add(index);
        tile.add(Box.createVerticalStrut(16));
        tile.add(name);
        tile.add(Box.createVerticalStrut(8));
        tile.add(info);
        return tile;
    }

    private JPanel buildBenefits() {
        JPanel row = new JPanel(new GridLayout(1, 4, 14, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        row.add(benefit("01", "Lựa chọn đa dạng", "Laptop, PC và linh kiện"));
        row.add(benefit("02", "Hỗ trợ chọn cấu hình", "Tham khảo theo nhu cầu"));
        row.add(benefit("03", "Theo dõi đơn hàng", "Quản lý đơn trong tài khoản"));
        row.add(benefit("04", "Thông tin bảo hành", "Tra cứu ngay trên ứng dụng"));
        return row;
    }

    private JPanel benefit(String code, String title, String detail) {
        JPanel panel = whiteCard(new BorderLayout(10, 0));
        panel.setBorder(new EmptyBorder(12, 14, 12, 14));
        JLabel icon = new JLabel(code, SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(new Color(232, 241, 253));
        icon.setForeground(BLUE);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        icon.setPreferredSize(new Dimension(38, 38));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel sub = new JLabel(detail);
        sub.setForeground(MUTED);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        text.add(heading);
        text.add(Box.createVerticalStrut(5));
        text.add(sub);
        panel.add(icon, BorderLayout.WEST);
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCategorySection() {
        JPanel section = new JPanel();
        section.setOpaque(false);
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.add(sectionHeader("Mua sắm theo danh mục", "Tìm nhanh nhóm sản phẩm bạn đang quan tâm", "Xem tat ca", "catalog"));
        section.add(Box.createVerticalStrut(14));

        JPanel categories = new JPanel(new GridLayout(1, 6, 12, 0));
        categories.setOpaque(false);
        categories.add(categoryCard("LT", "Laptop", "Học tập, làm việc"));
        categories.add(categoryCard("PC", "PC Gaming", "Máy tính lắp ráp"));
        categories.add(categoryCard("CPU", "Bộ xử lý", "Intel và AMD"));
        categories.add(categoryCard("GPU", "Card đồ họa", "VGA và gaming"));
        categories.add(categoryCard("RAM", "Bộ nhớ", "RAM và lưu trữ"));
        categories.add(categoryCard("GEAR", "Gaming Gear", "Màn hình, bàn phím"));
        section.add(categories);
        return section;
    }

    private JPanel categoryCard(String symbol, String title, String detail) {
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(15, 12, 15, 12));
        card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(new Color(235, 243, 254));
        icon.setForeground(BLUE);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 15));
        icon.setPreferredSize(new Dimension(52, 45));
        icon.setMaximumSize(new Dimension(52, 45));
        icon.setAlignmentX(CENTER_ALIGNMENT);
        JLabel name = new JLabel(title);
        name.setForeground(TEXT);
        name.setFont(new Font("Segoe UI", Font.BOLD, 12));
        name.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub = new JLabel(detail);
        sub.setForeground(MUTED);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        sub.setAlignmentX(CENTER_ALIGNMENT);
        card.add(icon);
        card.add(Box.createVerticalStrut(11));
        card.add(name);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        MouseAdapter openCatalog = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { openPage("catalog"); }
        };
        card.addMouseListener(openCatalog);
        icon.addMouseListener(openCatalog);
        name.addMouseListener(openCatalog);
        sub.addMouseListener(openCatalog);
        return card;
    }

    private JPanel buildProductSection() {
        JPanel section = new JPanel();
        section.setOpaque(false);
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.add(sectionHeader("Gợi ý sản phẩm", "Dữ liệu được đọc trực tiếp từ danh mục sản phẩm trong CSDL", "Xem tất cả sản phẩm", "catalog"));
        section.add(Box.createVerticalStrut(14));
        productGrid.setOpaque(false);
        productStatus.setForeground(MUTED);
        productStatus.setFont(FONT);
        productStatus.setBorder(new EmptyBorder(16, 4, 16, 4));
        section.add(productStatus);
        section.add(productGrid);
        return section;
    }

    private JPanel buildBuildPcBanner() {
        JPanel banner = new JPanel(new BorderLayout(24, 0));
        banner.setBackground(new Color(231, 240, 253));
        banner.setBorder(new EmptyBorder(24, 28, 24, 28));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Tự tay xây dựng bộ PC của riêng bạn");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(NAVY);
        JLabel desc = new JLabel("Lựa chọn linh kiện theo nhu cầu học tập, làm việc, gaming hoặc đồ họa.");
        desc.setFont(FONT);
        desc.setForeground(MUTED);
        text.add(title);
        text.add(Box.createVerticalStrut(8));
        text.add(desc);

        JButton action = primaryButton("Bắt đầu Build PC");
        action.addActionListener(e -> openPage("pcbuilder"));
        banner.add(text, BorderLayout.CENTER);
        banner.add(action, BorderLayout.EAST);
        return banner;
    }

    private JPanel buildPromotionBanner() {
        JPanel banner = new JPanel(new BorderLayout(20, 0));
        banner.setBackground(NAVY);
        banner.setBorder(new EmptyBorder(20, 26, 20, 26));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("KHUYẾN MÃI & ƯU ĐÃI");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel desc = new JLabel("Kiểm tra các chương trình ưu đãi đang được áp dụng cho khách hàng.");
        desc.setForeground(new Color(210, 224, 244));
        desc.setFont(FONT);
        text.add(title);
        text.add(Box.createVerticalStrut(6));
        text.add(desc);

        JButton action = lightButton("Xem khuyến mãi");
        action.addActionListener(e -> openPage("promotions"));
        banner.add(text, BorderLayout.CENTER);
        banner.add(action, BorderLayout.EAST);
        return banner;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(6, 2, 0, 2));
        JLabel brand = new JLabel("PC STORE  •  Linh kiện và máy tính");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 13));
        brand.setForeground(NAVY);
        JLabel note = new JLabel("Chọn sản phẩm | Xây dựng PC | Quản lý đơn hàng");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(MUTED);
        footer.add(brand, BorderLayout.WEST);
        footer.add(note, BorderLayout.EAST);
        return footer;
    }

    private JPanel sectionHeader(String title, String subtitle, String actionText, String route) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JLabel detail = new JLabel(subtitle);
        detail.setForeground(MUTED);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labels.add(heading);
        labels.add(Box.createVerticalStrut(4));
        labels.add(detail);
        JButton action = textButton(actionText + "  >");
        action.addActionListener(e -> openPage(route));
        row.add(labels, BorderLayout.WEST);
        row.add(action, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        return row;
    }

    private JPanel whiteCard(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 241)),
                new EmptyBorder(10, 10, 10, 10)));
        return panel;
    }

    private JPanel whiteCard() {
        return whiteCard(new BorderLayout());
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 17, 11, 17));
        return button;
    }

    private JButton lightButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(NAVY);
        button.setBackground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 17, 11, 17));
        return button;
    }

    private JButton textButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(BLUE);
        button.setBackground(WORKSPACE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(6, 10, 6, 3));
        return button;
    }

    private void loadFeaturedProducts() {
        productStatus.setText("Đang tải sản phẩm từ cơ sở dữ liệu...");
        productGrid.removeAll();
        productGrid.setVisible(false);
        productStatus.setVisible(true);

        new SwingWorker<List<Map<String, Object>>, Void>() {
            @Override
            protected List<Map<String, Object>> doInBackground() throws Exception {
                List<Map<String, Object>> all = new ProductDAO().search("", null, null);
                List<Map<String, Object>> available = new ArrayList<>();
                List<Map<String, Object>> selling = new ArrayList<>();
                for (Map<String, Object> row : all) {
                    if (!"SELLING".equalsIgnoreCase(String.valueOf(row.get("status")))) continue;
                    selling.add(row);
                    Object stock = row.get("total_stock");
                    if (stock instanceof Number && ((Number) stock).intValue() > 0) available.add(row);
                }
                List<Map<String, Object>> source = available.isEmpty() ? selling : available;
                return new ArrayList<>(source.subList(0, Math.min(4, source.size())));
            }

            @Override
            protected void done() {
                try {
                    List<Map<String, Object>> products = get();
                    productGrid.removeAll();
                    if (products.isEmpty()) {
                        productStatus.setText("Chưa có sản phẩm đang kinh doanh để hiển thị.");
                        productGrid.setVisible(false);
                    } else {
                        productStatus.setVisible(false);
                        for (Map<String, Object> product : products) productGrid.add(createProductCard(product));
                        productGrid.setVisible(true);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showProductError("Không thể tải danh sách sản phẩm.");
                } catch (ExecutionException ex) {
                    String message = ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage();
                    showProductError("Chưa tải được sản phẩm. Hãy kiểm tra kết nối SQL Server và Properties/db.properties. " + safeMessage(message));
                }
                productGrid.revalidate();
                productGrid.repaint();
                productGrid.getParent().revalidate();
                productGrid.getParent().repaint();
            }
        }.execute();
    }

    private void showProductError(String message) {
        productGrid.removeAll();
        productGrid.setVisible(false);
        productStatus.setVisible(true);
        productStatus.setText("<html>" + message + "</html>");
    }

    private JPanel createProductCard(Map<String, Object> product) {
        JPanel card = whiteCard(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 241)),
                new EmptyBorder(12, 12, 12, 12)));
        card.setPreferredSize(new Dimension(220, 300));

        JLabel image = new JLabel("PC STORE", SwingConstants.CENTER);
        image.setOpaque(true);
        image.setBackground(new Color(246, 248, 252));
        image.setForeground(new Color(145, 159, 179));
        image.setFont(new Font("Segoe UI", Font.BOLD, 13));
        image.setPreferredSize(new Dimension(190, 132));
        loadProductImage(String.valueOf(product.get("image_path")), image);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        String name = String.valueOf(product.getOrDefault("product_name", "Sản phẩm"));
        JLabel category = new JLabel(String.valueOf(product.getOrDefault("category_name", "Linh kiện")));
        category.setForeground(BLUE);
        category.setFont(new Font("Segoe UI", Font.BOLD, 10));

        JLabel productName = new JLabel("<html><div style='width:180px'><b>" + escapeHtml(name) + "</b></div></html>");
        productName.setForeground(TEXT);
        productName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        productName.setPreferredSize(new Dimension(190, 46));
        productName.setMinimumSize(new Dimension(190, 46));

        JLabel brand = new JLabel("Thương hiệu: " + escapeHtml(String.valueOf(product.getOrDefault("brand_name", "—"))));
        brand.setForeground(MUTED);
        brand.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        JLabel price = new JLabel(formatPrice(product.get("sale_price")));
        price.setForeground(new Color(202, 58, 58));
        price.setFont(new Font("Segoe UI", Font.BOLD, 17));

        details.add(category);
        details.add(Box.createVerticalStrut(7));
        details.add(productName);
        details.add(Box.createVerticalStrut(5));
        details.add(brand);
        details.add(Box.createVerticalStrut(10));
        details.add(price);

        JButton view = primaryButton("Xem trong cửa hàng");
        view.setAlignmentX(LEFT_ALIGNMENT);
        view.addActionListener(e -> openPage("catalog"));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(view, BorderLayout.CENTER);

        card.add(image, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void loadProductImage(String path, JLabel target) {
        if (path == null || path.isBlank() || "null".equalsIgnoreCase(path)
                || !(path.startsWith("https://") || path.startsWith("http://"))) return;
        new SwingWorker<BufferedImage, Void>() {
            @Override
            protected BufferedImage doInBackground() throws Exception {
                URL url = new URL(path);
                URLConnection connection = url.openConnection();
                connection.setConnectTimeout(2500);
                connection.setReadTimeout(3500);
                try (var input = connection.getInputStream()) {
                    return ImageIO.read(input);
                }
            }

            @Override
            protected void done() {
                try {
                    BufferedImage original = get();
                    if (original == null) return;
                    int width = 190;
                    int height = 132;
                    Image scaled = original.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    target.setText("");
                    target.setIcon(new javax.swing.ImageIcon(scaled));
                } catch (Exception ignored) {
                    target.setText("PC STORE");
                }
            }
        }.execute();
    }

    private void openPage(String route) {
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (window instanceof CustomerMainForm mainForm) mainForm.showPage(route);
    }

    private static String formatPrice(Object value) {
        if (!(value instanceof Number number)) return "Lien he";
        NumberFormat format = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        format.setMaximumFractionDigits(0);
        return format.format(number.doubleValue()) + " đ";
    }

    private static String safeMessage(String message) {
        if (message == null || message.isBlank()) return "";
        String shortMessage = message.length() > 120 ? message.substring(0, 120) + "..." : message;
        return escapeHtml(shortMessage);
    }

    private static String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static final class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(9, 30, 67),
                    getWidth(), getHeight(), new Color(27, 99, 190)));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            g.dispose();
        }
    }
}
