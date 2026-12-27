package com.pcstore.ui.pcbuilder;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.plaf.basic.BasicLabelUI;
import javax.swing.plaf.basic.BasicPanelUI;
import static com.pcstore.ui.m2.Stitch.*;

/** Static PC configuration from the M2 design. No stock, price or compatibility logic. */
public class PCBuilderPanel extends JPanel {
    private static final Color AMBER = new Color(0xb45309);
    private static final Color AMBER_TEXT = new Color(0x78350f);
    private static final Color AMBER_BACKGROUND = new Color(0xfef3c7);
    private static final Font COPY = BODY.deriveFont(java.util.Map.of(
            java.awt.font.TextAttribute.TRACKING, 0.0083f));
    private static final Font ITEM = LABEL.deriveFont(15f).deriveFont(java.util.Map.of(
            java.awt.font.TextAttribute.TRACKING, 0f));
    private final Slot[] slots;

    public PCBuilderPanel() {
        initComponents();
        setName("PCBuilderPanel");
        scrollBuilder.setBorder(null);
        scrollBuilder.getVerticalScrollBar().setUnitIncrement(24);
        scrollBuilder.getViewport().setBackground(SURFACE);
        slots = new Slot[] {
            new Slot(pnlCpu, lblCpuIcon, lblCpuType, lblCpuName, lblCpuSpecs, lblCpuPrice, btnPickCpu, btnClearCpu),
            new Slot(pnlMainboard, lblMainboardIcon, lblMainboardType, lblMainboardName, lblMainboardSpecs, lblMainboardPrice, btnPickMainboard, btnClearMainboard),
            new Slot(pnlRam, lblRamIcon, lblRamType, lblRamName, lblRamSpecs, lblRamPrice, btnPickRam, btnClearRam),
            new Slot(pnlSsd, lblSsdIcon, lblSsdType, lblSsdName, lblSsdSpecs, lblSsdPrice, btnPickSsd, btnClearSsd),
            new Slot(pnlVga, lblVgaIcon, lblVgaType, lblVgaName, lblVgaSpecs, lblVgaPrice, btnPickVga, btnClearVga),
            new Slot(pnlPsu, lblPsuIcon, lblPsuType, lblPsuName, lblPsuSpecs, lblPsuPrice, btnPickPsu, btnClearPsu),
            new Slot(pnlCase, lblCaseIcon, lblCaseType, lblCaseName, lblCaseSpecs, lblCasePrice, btnPickCase, btnClearCase),
            new Slot(pnlMonitor, lblMonitorIcon, lblMonitorType, lblMonitorName, null, null, btnPickMonitor, null)
        };
        for (Slot slot : slots) slot.style(slot.card == pnlMainboard);
        styleSummary();
        // The provided picker mockup shows the CPU slot only.
        btnPickCpu.addActionListener(e -> openComponentPicker());
        btnSaveBuild.addActionListener(e -> openSaveBuildDialog());
        pnlWorkspace.setUI(new BasicPanelUI() {
            @Override public void paint(Graphics source, JComponent c) {
                Graphics2D g = graphics(source);
                g.setColor(new Color(0,0,0,9));
                for (Component child : pnlWorkspace.getComponents()) {
                    if (child != pnlMonitor) {
                        g.fillRoundRect(child.getX(), child.getY()+1, child.getWidth(),
                                child.getHeight()+1, 24, 24);
                    }
                }
                g.dispose();
            }
        });
    }

    private void styleSummary() {
        card(pnlSummary, OUTLINE, false);
        card(pnlWarning, AMBER, false);
        card(pnlSuccess, null, false);
        label(lblSummary, TITLE.deriveFont(18f), INK);
        label(lblBuildName, LABEL, INK);
        label(lblPurpose, LABEL, INK);
        label(lblBudget, LABEL, INK);
        field(txtBuildName, null);
        field(txtBudget, null);
        lblBuildName.setLabelFor(txtBuildName);
        lblBudget.setLabelFor(txtBudget);
        lblPurpose.setLabelFor(cboPurpose);
        txtBudget.setFont(MONO);
        combo(cboPurpose);
        label(lblSelected, LABEL, MUTED);
        label(lblTotalCaption, COPY, INK);
        label(lblTotal, TITLE.deriveFont(15f), PRIMARY);
        label(lblRemainingCaption, COPY, MUTED);
        label(lblRemaining, MONO, SUCCESS);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        lblRemaining.setHorizontalAlignment(SwingConstants.RIGHT);
        glyph(lblWarningIcon, AMBER_TEXT, 15);
        glyph(lblSuccessIcon, new Color(0x14532d), 15);
        label(lblWarningTitle, LABEL, AMBER_TEXT);
        label(lblWarningText, COPY, AMBER_TEXT);
        label(lblSuccessText, COPY, new Color(0x14532d));
        action(btnCheck, BLUE, Color.WHITE, "fact_check");
        action(btnAddToOrder, PRIMARY, Color.WHITE, "add_shopping_cart");
        action(btnSaveBuild, Color.WHITE, PRIMARY, null);
        action(btnReset, Color.WHITE, MUTED, null);
    }

    private record Slot(JPanel card, JLabel symbol, JLabel type, JLabel name, JLabel specs,
                        JLabel price, JButton select, JButton clear) {
        void style(boolean warning) {
            boolean empty = specs == null;
            PCBuilderPanel.card(card, warning ? AMBER : OUTLINE, empty);
            glyph(symbol, empty ? MUTED : warning ? AMBER_TEXT : PRIMARY, 18);
            symbol.setUI(new BasicLabelUI() {
                @Override public void paint(Graphics g, JComponent c) {
                    Graphics2D a = graphics(g);
                    box(a, 0, 0, 44, 44, warning ? AMBER_BACKGROUND : LOW, warning ? AMBER : OUTLINE);
                    super.paint(a, c);
                    a.dispose();
                }
            });
            label(type, LABEL, type.getForeground());
            label(name, empty ? BODY.deriveFont(14f) : ITEM, name.getForeground());
            if (empty) {
                action(select, BLUE, Color.WHITE, null);
            } else {
                label(specs, COPY, specs.getForeground());
                label(price, MONO.deriveFont(13f), INK);
                action(select, Color.WHITE, PRIMARY, null);
                action(clear, Color.WHITE, RED, null);
            }
        }

        int arrange(int y, int width) {
            int space = width - (specs == null ? 225 : 411);
            int top = specs == null ? 21 : 17;
            top += place(type,77,top,space,16);
            top += place(name,77,top,space,specs == null ? 20 : 22);
            if (specs != null) top += place(specs,77,top,space,16);
            int height = top + (specs == null ? 21 : 17);
            card.setBounds(24, y, width, height);
            symbol.setBounds(17, height/2-22, 44, 44);
            if (specs == null) {
                select.setBounds(width-132, height/2-12, 115, 24);
            } else {
                price.setBounds(width-318, height/2-9, 88, 18);
                select.setBounds(width-216, height/2-13, 101, 26);
                clear.setBounds(width-111, height/2-13, 94, 26);
            }
            return height;
        }
    }

    /** Match the reference 8:4 grid and wrap the text within each component card. */
    @Override public void doLayout() {
        if (slots == null) { super.doLayout(); return; }
        int width = Math.max(888, getWidth());
        int height = arrange(width);
        if (height > getHeight()) {
            width = Math.max(888, getWidth()-scrollBuilder.getVerticalScrollBar().getPreferredSize().width);
            height = arrange(width);
        }
        Dimension content = new Dimension(width, height);
        if (!content.equals(pnlWorkspace.getPreferredSize())) pnlWorkspace.setPreferredSize(content);
        super.doLayout();
    }

    private int arrange(int width) {
        int summary = Math.round(width/3f) - 32;
        int left = width - 72 - summary;
        int y = 24;
        for (Slot slot : slots) y += slot.arrange(y, left) + 8;
        int w = summary - 34;
        int half = (w-8)/2;
        int second = 17+half+8;
        lblSummary.setBounds(17,17,w,24);
        sepTitle.setBounds(17,49,w,1);
        lblBuildName.setBounds(17,66,w,16);
        txtBuildName.setBounds(17,86,w,36);
        int purpose = place(lblPurpose,17,130,half,16);
        int budget = place(lblBudget,second,130,w-half-8,16);
        cboPurpose.setBounds(17,134+purpose,half,36);
        txtBudget.setBounds(second,134+budget,w-half-8,36);
        int cost = 186+Math.max(budget,purpose);
        sepCostTop.setBounds(17,cost,w,1);
        lblSelected.setBounds(17,cost+9,w,16);
        lblTotalCaption.setBounds(17,cost+29,w-100,16);
        lblTotal.setBounds(17+w-100,cost+29,100,22);
        lblRemainingCaption.setBounds(17,cost+55,w-100,16);
        lblRemaining.setBounds(17+w-100,cost+55,100,16);
        sepCostBottom.setBounds(17,cost+79,w,1);
        int warning = 34+place(lblWarningText,28,25,w-37,16);
        pnlWarning.setBounds(17,cost+96,w,warning);
        lblWarningTitle.setBounds(28,9,w-37,16);
        int ok = 16+place(lblSuccessText,27,8,w-35,16);
        lblSuccessIcon.setBounds(8,ok/2-8,15,15);
        pnlSuccess.setBounds(17,cost+100+warning,w,ok);
        int actions = cost+120+warning+ok;
        btnCheck.setBounds(17,actions,w,40);
        btnAddToOrder.setBounds(17,actions+44,w,40);
        btnSaveBuild.setBounds(17,actions+88,(w-4)/2,36);
        btnReset.setBounds(21+(w-4)/2,actions+88,w-4-(w-4)/2,36);
        pnlSummary.setBounds(left+48,24,summary,actions+141);
        return Math.max(y-8,24+actions+141)+24;
    }

    private static void glyph(JLabel symbol, Color color, int size) {
        symbol.setIcon(icon(symbol.getText(), size, color));
        symbol.setText(null);
        symbol.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private static void action(JButton b, Color fill, Color ink, String code) {
        button(b, !Color.WHITE.equals(fill));
        b.setBackground(fill);
        b.setForeground(ink);
        if (code == null) b.setFont(LABEL);
        else b.setIcon(icon(code, 15, ink));
    }

    private static void card(JPanel panel, Color outline, boolean dashed) {
        panel.setUI(new BasicPanelUI() {
            @Override public void paint(Graphics g, JComponent c) {
                Graphics2D a = graphics(g);
                int arc = Color.WHITE.equals(c.getBackground()) ? 24 : 16;
                a.setColor(c.getBackground());
                a.fillRoundRect(0,0,c.getWidth(),c.getHeight(),arc,arc);
                if (outline != null) {
                    if (dashed) a.setStroke(new BasicStroke(1,BasicStroke.CAP_BUTT,
                            BasicStroke.JOIN_ROUND,1,new float[]{3,3},0));
                    a.setColor(outline);
                    a.drawRoundRect(0,0,c.getWidth()-1,c.getHeight()-1,arc-1,arc-1);
                }
                a.dispose();
            }
        });
        panel.setOpaque(false);
    }

    private static void label(JLabel label, Font font, Color color) {
        label.setForeground(color);
        label.setFont(font);
        label.setUI(new Lines());
    }

    private static int place(JLabel label, int x, int y, int width, int lineHeight) {
        int height = ((Lines)label.getUI()).wrap(label, width, lineHeight);
        label.setBounds(x,y,width,height);
        return height;
    }

    /** Keep plain, editable strings in the form instead of hard-coded HTML line breaks. */
    private static final class Lines extends BasicLabelUI {
        private static final FontRenderContext CONTEXT = new FontRenderContext(null,true,true);
        private final List<String> lines = new ArrayList<>();
        private int step;

        int wrap(JLabel label, int width, int lineHeight) {
            step = lineHeight;
            lines.clear();
            String line = "";
            for (String word : label.getText().split(" ")) {
                String next = line.isEmpty() ? word : line+" "+word;
                if (!line.isEmpty() && label.getFont().getStringBounds(next,CONTEXT).getWidth() > width) {
                    lines.add(line);
                    line = word;
                } else line = next;
            }
            lines.add(line);
            return step * lines.size();
        }

        @Override public void paint(Graphics source, JComponent c) {
            Graphics2D g = graphics(source);
            JLabel label = (JLabel)c;
            g.setColor(c.getForeground());
            g.setFont(c.getFont());
            int h = lines.isEmpty() ? c.getHeight() : step;
            int baseline = h/2+Math.round(c.getFont().getSize2D()*.34f);
            for (String line : lines.isEmpty() ? List.of(label.getText()) : lines) {
                float x = label.getHorizontalAlignment() == SwingConstants.RIGHT
                        ? c.getWidth() - (float)c.getFont().getStringBounds(line,CONTEXT).getWidth() : 0;
                g.drawString(line,x,baseline);
                baseline += h;
            }
            g.dispose();
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
    private void initComponents() {
        scrollBuilder = new javax.swing.JScrollPane();
        pnlWorkspace = new javax.swing.JPanel();
        pnlCpu = new javax.swing.JPanel();
        lblCpuIcon = new javax.swing.JLabel();
        lblCpuType = new javax.swing.JLabel();
        lblCpuName = new javax.swing.JLabel();
        lblCpuSpecs = new javax.swing.JLabel();
        lblCpuPrice = new javax.swing.JLabel();
        btnPickCpu = new javax.swing.JButton();
        btnClearCpu = new javax.swing.JButton();
        pnlMainboard = new javax.swing.JPanel();
        lblMainboardIcon = new javax.swing.JLabel();
        lblMainboardType = new javax.swing.JLabel();
        lblMainboardName = new javax.swing.JLabel();
        lblMainboardSpecs = new javax.swing.JLabel();
        lblMainboardPrice = new javax.swing.JLabel();
        btnPickMainboard = new javax.swing.JButton();
        btnClearMainboard = new javax.swing.JButton();
        pnlRam = new javax.swing.JPanel();
        lblRamIcon = new javax.swing.JLabel();
        lblRamType = new javax.swing.JLabel();
        lblRamName = new javax.swing.JLabel();
        lblRamSpecs = new javax.swing.JLabel();
        lblRamPrice = new javax.swing.JLabel();
        btnPickRam = new javax.swing.JButton();
        btnClearRam = new javax.swing.JButton();
        pnlSsd = new javax.swing.JPanel();
        lblSsdIcon = new javax.swing.JLabel();
        lblSsdType = new javax.swing.JLabel();
        lblSsdName = new javax.swing.JLabel();
        lblSsdSpecs = new javax.swing.JLabel();
        lblSsdPrice = new javax.swing.JLabel();
        btnPickSsd = new javax.swing.JButton();
        btnClearSsd = new javax.swing.JButton();
        pnlVga = new javax.swing.JPanel();
        lblVgaIcon = new javax.swing.JLabel();
        lblVgaType = new javax.swing.JLabel();
        lblVgaName = new javax.swing.JLabel();
        lblVgaSpecs = new javax.swing.JLabel();
        lblVgaPrice = new javax.swing.JLabel();
        btnPickVga = new javax.swing.JButton();
        btnClearVga = new javax.swing.JButton();
        pnlPsu = new javax.swing.JPanel();
        lblPsuIcon = new javax.swing.JLabel();
        lblPsuType = new javax.swing.JLabel();
        lblPsuName = new javax.swing.JLabel();
        lblPsuSpecs = new javax.swing.JLabel();
        lblPsuPrice = new javax.swing.JLabel();
        btnPickPsu = new javax.swing.JButton();
        btnClearPsu = new javax.swing.JButton();
        pnlCase = new javax.swing.JPanel();
        lblCaseIcon = new javax.swing.JLabel();
        lblCaseType = new javax.swing.JLabel();
        lblCaseName = new javax.swing.JLabel();
        lblCaseSpecs = new javax.swing.JLabel();
        lblCasePrice = new javax.swing.JLabel();
        btnPickCase = new javax.swing.JButton();
        btnClearCase = new javax.swing.JButton();
        pnlMonitor = new javax.swing.JPanel();
        lblMonitorIcon = new javax.swing.JLabel();
        lblMonitorType = new javax.swing.JLabel();
        lblMonitorName = new javax.swing.JLabel();
        btnPickMonitor = new javax.swing.JButton();
        pnlSummary = new javax.swing.JPanel();
        lblSummary = new javax.swing.JLabel();
        sepTitle = new javax.swing.JSeparator();
        sepCostTop = new javax.swing.JSeparator();
        sepCostBottom = new javax.swing.JSeparator();
        lblBuildName = new javax.swing.JLabel();
        txtBuildName = new javax.swing.JTextField();
        lblPurpose = new javax.swing.JLabel();
        cboPurpose = new javax.swing.JComboBox<>();
        lblBudget = new javax.swing.JLabel();
        txtBudget = new javax.swing.JTextField();
        lblSelected = new javax.swing.JLabel();
        lblTotalCaption = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        lblRemainingCaption = new javax.swing.JLabel();
        lblRemaining = new javax.swing.JLabel();
        pnlWarning = new javax.swing.JPanel();
        lblWarningIcon = new javax.swing.JLabel();
        lblWarningTitle = new javax.swing.JLabel();
        lblWarningText = new javax.swing.JLabel();
        pnlSuccess = new javax.swing.JPanel();
        lblSuccessIcon = new javax.swing.JLabel();
        lblSuccessText = new javax.swing.JLabel();
        btnCheck = new javax.swing.JButton();
        btnAddToOrder = new javax.swing.JButton();
        btnSaveBuild = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();

        setBackground(new java.awt.Color(0xf8f9ff));
        setPreferredSize(new java.awt.Dimension(1200, 800));
        setLayout(new java.awt.BorderLayout());


        pnlWorkspace.setBackground(new java.awt.Color(0xf8f9ff));
        pnlWorkspace.setPreferredSize(new java.awt.Dimension(1200, 798));
        pnlWorkspace.setLayout(null);

        pnlCpu.setBackground(new java.awt.Color(0xffffff));
        pnlCpu.setLayout(null);

        lblCpuIcon.setText("memory");
        pnlCpu.add(lblCpuIcon);
        lblCpuIcon.setBounds(17, 22, 44, 44);

        lblCpuType.setForeground(new java.awt.Color(0x00236f));
        lblCpuType.setText("CPU");
        pnlCpu.add(lblCpuType);
        lblCpuType.setBounds(77, 17, 349, 16);

        lblCpuName.setForeground(new java.awt.Color(0x0b1c30));
        lblCpuName.setText("Intel Core i5-14600K");
        pnlCpu.add(lblCpuName);
        lblCpuName.setBounds(77, 33, 349, 22);

        lblCpuSpecs.setForeground(new java.awt.Color(0x444651));
        lblCpuSpecs.setText("Socket LGA1700 • 14 Nhân 20 Luồng • 5.3GHz");
        pnlCpu.add(lblCpuSpecs);
        lblCpuSpecs.setBounds(77, 55, 349, 16);

        lblCpuPrice.setForeground(new java.awt.Color(0x0b1c30));
        lblCpuPrice.setText("7.990.000 ₫");
        pnlCpu.add(lblCpuPrice);
        lblCpuPrice.setBounds(442, 35, 88, 18);

        btnPickCpu.setText("Chọn linh kiện");
        pnlCpu.add(btnPickCpu);
        btnPickCpu.setBounds(544, 31, 101, 26);

        btnClearCpu.setText("Xóa lựa chọn");
        pnlCpu.add(btnClearCpu);
        btnClearCpu.setBounds(649, 31, 94, 26);
        pnlWorkspace.add(pnlCpu);
        pnlCpu.setBounds(24, 24, 760, 88);

        pnlMainboard.setBackground(new java.awt.Color(0xffffff));
        pnlMainboard.setLayout(null);

        lblMainboardIcon.setText("developer_board");
        pnlMainboard.add(lblMainboardIcon);
        lblMainboardIcon.setBounds(17, 22, 44, 44);

        lblMainboardType.setForeground(new java.awt.Color(0xb45309));
        lblMainboardType.setText("Mainboard (Cảnh báo Socket)");
        pnlMainboard.add(lblMainboardType);
        lblMainboardType.setBounds(77, 17, 349, 16);

        lblMainboardName.setForeground(new java.awt.Color(0x0b1c30));
        lblMainboardName.setText("MSI MAG B650M MORTAR WIFI");
        pnlMainboard.add(lblMainboardName);
        lblMainboardName.setBounds(77, 33, 349, 22);

        lblMainboardSpecs.setForeground(new java.awt.Color(0xba1a1a));
        lblMainboardSpecs.setText("Socket AM5 không tương thích với CPU LGA1700");
        pnlMainboard.add(lblMainboardSpecs);
        lblMainboardSpecs.setBounds(77, 55, 349, 16);

        lblMainboardPrice.setForeground(new java.awt.Color(0x0b1c30));
        lblMainboardPrice.setText("4.890.000 ₫");
        pnlMainboard.add(lblMainboardPrice);
        lblMainboardPrice.setBounds(442, 35, 88, 18);

        btnPickMainboard.setText("Chọn linh kiện");
        pnlMainboard.add(btnPickMainboard);
        btnPickMainboard.setBounds(544, 31, 101, 26);

        btnClearMainboard.setText("Xóa lựa chọn");
        pnlMainboard.add(btnClearMainboard);
        btnClearMainboard.setBounds(649, 31, 94, 26);
        pnlWorkspace.add(pnlMainboard);
        pnlMainboard.setBounds(24, 120, 760, 88);

        pnlRam.setBackground(new java.awt.Color(0xffffff));
        pnlRam.setLayout(null);

        lblRamIcon.setText("sd_card");
        pnlRam.add(lblRamIcon);
        lblRamIcon.setBounds(17, 22, 44, 44);

        lblRamType.setForeground(new java.awt.Color(0x00236f));
        lblRamType.setText("RAM");
        pnlRam.add(lblRamType);
        lblRamType.setBounds(77, 17, 349, 16);

        lblRamName.setForeground(new java.awt.Color(0x0b1c30));
        lblRamName.setText("Corsair Vengeance 32GB (2x16GB) DDR5");
        pnlRam.add(lblRamName);
        lblRamName.setBounds(77, 33, 349, 22);

        lblRamSpecs.setForeground(new java.awt.Color(0x444651));
        lblRamSpecs.setText("Bus 6000MHz • CL36 • Tản nhiệt nhôm");
        pnlRam.add(lblRamSpecs);
        lblRamSpecs.setBounds(77, 55, 349, 16);

        lblRamPrice.setForeground(new java.awt.Color(0x0b1c30));
        lblRamPrice.setText("3.190.000 ₫");
        pnlRam.add(lblRamPrice);
        lblRamPrice.setBounds(442, 35, 88, 18);

        btnPickRam.setText("Chọn linh kiện");
        pnlRam.add(btnPickRam);
        btnPickRam.setBounds(544, 31, 101, 26);

        btnClearRam.setText("Xóa lựa chọn");
        pnlRam.add(btnClearRam);
        btnClearRam.setBounds(649, 31, 94, 26);
        pnlWorkspace.add(pnlRam);
        pnlRam.setBounds(24, 216, 760, 88);

        pnlSsd.setBackground(new java.awt.Color(0xffffff));
        pnlSsd.setLayout(null);

        lblSsdIcon.setText("storage");
        pnlSsd.add(lblSsdIcon);
        lblSsdIcon.setBounds(17, 22, 44, 44);

        lblSsdType.setForeground(new java.awt.Color(0x00236f));
        lblSsdType.setText("SSD");
        pnlSsd.add(lblSsdType);
        lblSsdType.setBounds(77, 17, 349, 16);

        lblSsdName.setForeground(new java.awt.Color(0x0b1c30));
        lblSsdName.setText("Samsung 990 Pro 1TB M.2 NVMe");
        pnlSsd.add(lblSsdName);
        lblSsdName.setBounds(77, 33, 349, 22);

        lblSsdSpecs.setForeground(new java.awt.Color(0x444651));
        lblSsdSpecs.setText("PCIe 4.0 x4 • Đọc 7450MB/s • Ghi 6900MB/s");
        pnlSsd.add(lblSsdSpecs);
        lblSsdSpecs.setBounds(77, 55, 349, 16);

        lblSsdPrice.setForeground(new java.awt.Color(0x0b1c30));
        lblSsdPrice.setText("2.790.000 ₫");
        pnlSsd.add(lblSsdPrice);
        lblSsdPrice.setBounds(442, 35, 88, 18);

        btnPickSsd.setText("Chọn linh kiện");
        pnlSsd.add(btnPickSsd);
        btnPickSsd.setBounds(544, 31, 101, 26);

        btnClearSsd.setText("Xóa lựa chọn");
        pnlSsd.add(btnClearSsd);
        btnClearSsd.setBounds(649, 31, 94, 26);
        pnlWorkspace.add(pnlSsd);
        pnlSsd.setBounds(24, 312, 760, 88);

        pnlVga.setBackground(new java.awt.Color(0xffffff));
        pnlVga.setLayout(null);

        lblVgaIcon.setText("videogame_asset");
        pnlVga.add(lblVgaIcon);
        lblVgaIcon.setBounds(17, 22, 44, 44);

        lblVgaType.setForeground(new java.awt.Color(0x00236f));
        lblVgaType.setText("VGA");
        pnlVga.add(lblVgaType);
        lblVgaType.setBounds(77, 17, 349, 16);

        lblVgaName.setForeground(new java.awt.Color(0x0b1c30));
        lblVgaName.setText("ASUS Dual GeForce RTX 4060 OC 8GB");
        pnlVga.add(lblVgaName);
        lblVgaName.setBounds(77, 33, 349, 22);

        lblVgaSpecs.setForeground(new java.awt.Color(0x444651));
        lblVgaSpecs.setText("8GB GDDR6 • 128-bit • Nguồn đề xuất 550W");
        pnlVga.add(lblVgaSpecs);
        lblVgaSpecs.setBounds(77, 55, 349, 16);

        lblVgaPrice.setForeground(new java.awt.Color(0x0b1c30));
        lblVgaPrice.setText("8.290.000 ₫");
        pnlVga.add(lblVgaPrice);
        lblVgaPrice.setBounds(442, 35, 88, 18);

        btnPickVga.setText("Chọn linh kiện");
        pnlVga.add(btnPickVga);
        btnPickVga.setBounds(544, 31, 101, 26);

        btnClearVga.setText("Xóa lựa chọn");
        pnlVga.add(btnClearVga);
        btnClearVga.setBounds(649, 31, 94, 26);
        pnlWorkspace.add(pnlVga);
        pnlVga.setBounds(24, 408, 760, 88);

        pnlPsu.setBackground(new java.awt.Color(0xffffff));
        pnlPsu.setLayout(null);

        lblPsuIcon.setText("bolt");
        pnlPsu.add(lblPsuIcon);
        lblPsuIcon.setBounds(17, 22, 44, 44);

        lblPsuType.setForeground(new java.awt.Color(0x00236f));
        lblPsuType.setText("Nguồn (PSU)");
        pnlPsu.add(lblPsuType);
        lblPsuType.setBounds(77, 17, 349, 16);

        lblPsuName.setForeground(new java.awt.Color(0x0b1c30));
        lblPsuName.setText("Corsair RM750e 750W 80 Plus Gold");
        pnlPsu.add(lblPsuName);
        lblPsuName.setBounds(77, 33, 349, 22);

        lblPsuSpecs.setForeground(new java.awt.Color(0x444651));
        lblPsuSpecs.setText("750W • Full Modular • Chuẩn ATX 3.0");
        pnlPsu.add(lblPsuSpecs);
        lblPsuSpecs.setBounds(77, 55, 349, 16);

        lblPsuPrice.setForeground(new java.awt.Color(0x0b1c30));
        lblPsuPrice.setText("2.890.000 ₫");
        pnlPsu.add(lblPsuPrice);
        lblPsuPrice.setBounds(442, 35, 88, 18);

        btnPickPsu.setText("Chọn linh kiện");
        pnlPsu.add(btnPickPsu);
        btnPickPsu.setBounds(544, 31, 101, 26);

        btnClearPsu.setText("Xóa lựa chọn");
        pnlPsu.add(btnClearPsu);
        btnClearPsu.setBounds(649, 31, 94, 26);
        pnlWorkspace.add(pnlPsu);
        pnlPsu.setBounds(24, 504, 760, 88);

        pnlCase.setBackground(new java.awt.Color(0xffffff));
        pnlCase.setLayout(null);

        lblCaseIcon.setText("computer");
        pnlCase.add(lblCaseIcon);
        lblCaseIcon.setBounds(17, 22, 44, 44);

        lblCaseType.setForeground(new java.awt.Color(0x00236f));
        lblCaseType.setText("Vỏ case");
        pnlCase.add(lblCaseType);
        lblCaseType.setBounds(77, 17, 349, 16);

        lblCaseName.setForeground(new java.awt.Color(0x0b1c30));
        lblCaseName.setText("NZXT H5 Flow Mid-Tower Đen");
        pnlCase.add(lblCaseName);
        lblCaseName.setBounds(77, 33, 349, 22);

        lblCaseSpecs.setForeground(new java.awt.Color(0x444651));
        lblCaseSpecs.setText("Hỗ trợ ATX / mATX • Kính cường lực");
        pnlCase.add(lblCaseSpecs);
        lblCaseSpecs.setBounds(77, 55, 349, 16);

        lblCasePrice.setForeground(new java.awt.Color(0x0b1c30));
        lblCasePrice.setText("2.290.000 ₫");
        pnlCase.add(lblCasePrice);
        lblCasePrice.setBounds(442, 35, 88, 18);

        btnPickCase.setText("Chọn linh kiện");
        pnlCase.add(btnPickCase);
        btnPickCase.setBounds(544, 31, 101, 26);

        btnClearCase.setText("Xóa lựa chọn");
        pnlCase.add(btnClearCase);
        btnClearCase.setBounds(649, 31, 94, 26);
        pnlWorkspace.add(pnlCase);
        pnlCase.setBounds(24, 600, 760, 88);

        pnlMonitor.setBackground(new java.awt.Color(0xffffff));
        pnlMonitor.setLayout(null);

        lblMonitorIcon.setText("monitor");
        pnlMonitor.add(lblMonitorIcon);
        lblMonitorIcon.setBounds(17, 17, 44, 44);

        lblMonitorType.setForeground(new java.awt.Color(0x444651));
        lblMonitorType.setText("Màn hình");
        pnlMonitor.add(lblMonitorType);
        lblMonitorType.setBounds(77, 21, 349, 16);

        lblMonitorName.setForeground(new java.awt.Color(0x444651));
        lblMonitorName.setText("Chưa chọn màn hình đi kèm");
        pnlMonitor.add(lblMonitorName);
        lblMonitorName.setBounds(77, 37, 500, 20);

        btnPickMonitor.setText("Chọn linh kiện");
        pnlMonitor.add(btnPickMonitor);
        btnPickMonitor.setBounds(628, 27, 115, 24);
        pnlWorkspace.add(pnlMonitor);
        pnlMonitor.setBounds(24, 696, 760, 78);

        pnlSummary.setBackground(new java.awt.Color(0xffffff));
        pnlSummary.setLayout(null);

        lblSummary.setText("Tóm tắt cấu hình");
        pnlSummary.add(lblSummary);
        lblSummary.setBounds(17, 17, 334, 24);

        sepTitle.setForeground(new java.awt.Color(0xc5c5d3));
        pnlSummary.add(sepTitle);
        sepTitle.setBounds(17, 49, 334, 1);

        sepCostTop.setForeground(new java.awt.Color(0xc5c5d3));
        pnlSummary.add(sepCostTop);
        sepCostTop.setBounds(17, 202, 334, 1);

        sepCostBottom.setForeground(new java.awt.Color(0xc5c5d3));
        pnlSummary.add(sepCostBottom);
        sepCostBottom.setBounds(17, 281, 334, 1);

        lblBuildName.setText("Tên cấu hình");
        pnlSummary.add(lblBuildName);
        lblBuildName.setBounds(17, 66, 334, 16);

        txtBuildName.setText("Cấu hình Gaming i5-14600K");
        pnlSummary.add(txtBuildName);
        txtBuildName.setBounds(17, 86, 334, 36);

        lblPurpose.setText("Nhu cầu sử dụng");
        pnlSummary.add(lblPurpose);
        lblPurpose.setBounds(17, 130, 163, 16);

        cboPurpose.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Gaming", "Văn phòng", "Đồ họa", "AI" }));
        pnlSummary.add(cboPurpose);
        cboPurpose.setBounds(17, 150, 163, 36);

        lblBudget.setText("Ngân sách dự kiến (₫)");
        pnlSummary.add(lblBudget);
        lblBudget.setBounds(188, 130, 163, 16);

        txtBudget.setText("35.000.000");
        pnlSummary.add(txtBudget);
        txtBudget.setBounds(188, 150, 163, 36);

        lblSelected.setForeground(new java.awt.Color(0x444651));
        lblSelected.setText("Đã chọn 7/8 linh kiện");
        pnlSummary.add(lblSelected);
        lblSelected.setBounds(17, 211, 334, 16);

        lblTotalCaption.setText("Tổng giá trị cấu hình");
        pnlSummary.add(lblTotalCaption);
        lblTotalCaption.setBounds(17, 231, 175, 16);

        lblTotal.setForeground(new java.awt.Color(0x00236f));
        lblTotal.setText("32.330.000 ₫");
        pnlSummary.add(lblTotal);
        lblTotal.setBounds(220, 231, 131, 22);

        lblRemainingCaption.setForeground(new java.awt.Color(0x444651));
        lblRemainingCaption.setText("Ngân sách còn lại");
        pnlSummary.add(lblRemainingCaption);
        lblRemainingCaption.setBounds(17, 257, 165, 16);

        lblRemaining.setForeground(new java.awt.Color(0x15803d));
        lblRemaining.setText("+2.670.000 ₫");
        pnlSummary.add(lblRemaining);
        lblRemaining.setBounds(220, 257, 131, 16);

        pnlWarning.setBackground(new java.awt.Color(0xfef3c7));
        pnlWarning.setLayout(null);

        lblWarningIcon.setText("warning");
        pnlWarning.add(lblWarningIcon);
        lblWarningIcon.setBounds(9, 9, 15, 15);

        lblWarningTitle.setForeground(new java.awt.Color(0x78350f));
        lblWarningTitle.setText("Cảnh báo tương thích");
        pnlWarning.add(lblWarningTitle);
        lblWarningTitle.setBounds(28, 9, 297, 16);

        lblWarningText.setForeground(new java.awt.Color(0x78350f));
        lblWarningText.setText("CPU (LGA1700) không khớp socket Mainboard (AM5).");
        pnlWarning.add(lblWarningText);
        lblWarningText.setBounds(28, 25, 297, 32);
        pnlSummary.add(pnlWarning);
        pnlWarning.setBounds(17, 298, 334, 66);

        pnlSuccess.setBackground(new java.awt.Color(0xdcfce7));
        pnlSuccess.setLayout(null);

        lblSuccessIcon.setText("check_circle");
        pnlSuccess.add(lblSuccessIcon);
        lblSuccessIcon.setBounds(8, 8, 15, 15);

        lblSuccessText.setForeground(new java.awt.Color(0x14532d));
        lblSuccessText.setText("Trạng thái đạt chuẩn: Tất cả linh kiện tương thích.");
        pnlSuccess.add(lblSuccessText);
        lblSuccessText.setBounds(27, 8, 299, 16);
        pnlSummary.add(pnlSuccess);
        pnlSuccess.setBounds(17, 368, 334, 32);

        btnCheck.setText("Kiểm tra tương thích");
        pnlSummary.add(btnCheck);
        btnCheck.setBounds(17, 420, 334, 40);

        btnAddToOrder.setText("Thêm vào đơn hàng");
        pnlSummary.add(btnAddToOrder);
        btnAddToOrder.setBounds(17, 464, 334, 40);

        btnSaveBuild.setText("Lưu cấu hình");
        pnlSummary.add(btnSaveBuild);
        btnSaveBuild.setBounds(17, 508, 165, 36);

        btnReset.setText("Làm mới");
        pnlSummary.add(btnReset);
        btnReset.setBounds(186, 508, 165, 36);
        pnlWorkspace.add(pnlSummary);
        pnlSummary.setBounds(808, 24, 368, 561);
        scrollBuilder.setViewportView(pnlWorkspace);
        add(scrollBuilder, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    public void openComponentPicker() {
        new com.pcstore.ui.pcbuilder.dialog.ComponentPickerDialog(SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }

    public void openSaveBuildDialog() {
        new com.pcstore.ui.pcbuilder.dialog.PCBuildSaveDialog(SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddToOrder;
    private javax.swing.JButton btnCheck;
    private javax.swing.JButton btnClearCase;
    private javax.swing.JButton btnClearCpu;
    private javax.swing.JButton btnClearMainboard;
    private javax.swing.JButton btnClearPsu;
    private javax.swing.JButton btnClearRam;
    private javax.swing.JButton btnClearSsd;
    private javax.swing.JButton btnClearVga;
    private javax.swing.JButton btnPickCase;
    private javax.swing.JButton btnPickCpu;
    private javax.swing.JButton btnPickMainboard;
    private javax.swing.JButton btnPickMonitor;
    private javax.swing.JButton btnPickPsu;
    private javax.swing.JButton btnPickRam;
    private javax.swing.JButton btnPickSsd;
    private javax.swing.JButton btnPickVga;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSaveBuild;
    private javax.swing.JComboBox<String> cboPurpose;
    private javax.swing.JLabel lblBudget;
    private javax.swing.JLabel lblBuildName;
    private javax.swing.JLabel lblCaseIcon;
    private javax.swing.JLabel lblCaseName;
    private javax.swing.JLabel lblCasePrice;
    private javax.swing.JLabel lblCaseSpecs;
    private javax.swing.JLabel lblCaseType;
    private javax.swing.JLabel lblCpuIcon;
    private javax.swing.JLabel lblCpuName;
    private javax.swing.JLabel lblCpuPrice;
    private javax.swing.JLabel lblCpuSpecs;
    private javax.swing.JLabel lblCpuType;
    private javax.swing.JLabel lblMainboardIcon;
    private javax.swing.JLabel lblMainboardName;
    private javax.swing.JLabel lblMainboardPrice;
    private javax.swing.JLabel lblMainboardSpecs;
    private javax.swing.JLabel lblMainboardType;
    private javax.swing.JLabel lblMonitorIcon;
    private javax.swing.JLabel lblMonitorName;
    private javax.swing.JLabel lblMonitorType;
    private javax.swing.JLabel lblPsuIcon;
    private javax.swing.JLabel lblPsuName;
    private javax.swing.JLabel lblPsuPrice;
    private javax.swing.JLabel lblPsuSpecs;
    private javax.swing.JLabel lblPsuType;
    private javax.swing.JLabel lblPurpose;
    private javax.swing.JLabel lblRamIcon;
    private javax.swing.JLabel lblRamName;
    private javax.swing.JLabel lblRamPrice;
    private javax.swing.JLabel lblRamSpecs;
    private javax.swing.JLabel lblRamType;
    private javax.swing.JLabel lblRemaining;
    private javax.swing.JLabel lblRemainingCaption;
    private javax.swing.JLabel lblSelected;
    private javax.swing.JLabel lblSsdIcon;
    private javax.swing.JLabel lblSsdName;
    private javax.swing.JLabel lblSsdPrice;
    private javax.swing.JLabel lblSsdSpecs;
    private javax.swing.JLabel lblSsdType;
    private javax.swing.JLabel lblSuccessIcon;
    private javax.swing.JLabel lblSuccessText;
    private javax.swing.JLabel lblSummary;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalCaption;
    private javax.swing.JLabel lblVgaIcon;
    private javax.swing.JLabel lblVgaName;
    private javax.swing.JLabel lblVgaPrice;
    private javax.swing.JLabel lblVgaSpecs;
    private javax.swing.JLabel lblVgaType;
    private javax.swing.JLabel lblWarningIcon;
    private javax.swing.JLabel lblWarningText;
    private javax.swing.JLabel lblWarningTitle;
    private javax.swing.JPanel pnlCase;
    private javax.swing.JPanel pnlCpu;
    private javax.swing.JPanel pnlMainboard;
    private javax.swing.JPanel pnlMonitor;
    private javax.swing.JPanel pnlPsu;
    private javax.swing.JPanel pnlRam;
    private javax.swing.JPanel pnlSsd;
    private javax.swing.JPanel pnlSuccess;
    private javax.swing.JPanel pnlSummary;
    private javax.swing.JPanel pnlVga;
    private javax.swing.JPanel pnlWarning;
    private javax.swing.JPanel pnlWorkspace;
    private javax.swing.JScrollPane scrollBuilder;
    private javax.swing.JSeparator sepCostBottom;
    private javax.swing.JSeparator sepCostTop;
    private javax.swing.JSeparator sepTitle;
    private javax.swing.JTextField txtBudget;
    private javax.swing.JTextField txtBuildName;
    // End of variables declaration//GEN-END:variables
}
