package gui;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Centralised design system for THE LAST CLUE.
 * Supports multiple detective colour themes, light/dark toggle, custom accent colour,
 * high-contrast accessibility mode, adjustable font scaling, and theme-change listeners.
 */
public final class Theme {
    private Theme() { }

    public enum ThemeMode {
        NOIR_CRIMSON("Noir Crimson", true),
        MIDNIGHT_AMBER("Midnight Amber", true),
        SLATE_CYAN("Slate Cyan", true),
        PARCHMENT_LIGHT("Parchment Light", false);

        private final String label;
        private final boolean dark;
        ThemeMode(String label, boolean dark) { this.label = label; this.dark = dark; }
        public String getLabel() { return label; }
        public boolean isDark() { return dark; }
        @Override public String toString() { return label; }
    }

    // Mutable active theme settings
    private static ThemeMode currentMode = ThemeMode.NOIR_CRIMSON;
    private static boolean highContrast = false;
    private static boolean animationsEnabled = true;
    private static float fontScale = 1.0f;
    private static Color customAccent = null;
    private static final List<Runnable> listeners = new ArrayList<>();

    // Dynamic palette (kept public static for easy access and backward compatibility)
    public static Color BG = new Color(12, 13, 18);
    public static Color BG_ALT = new Color(18, 20, 28);
    public static Color PANEL = new Color(24, 27, 36);
    public static Color PANEL_ELEVATED = new Color(32, 36, 48);
    public static Color PANEL_HOVER = new Color(40, 45, 60);
    public static Color BORDER = new Color(56, 62, 82);
    public static Color BORDER_STRONG = new Color(88, 96, 122);
    public static Color TEXT = new Color(236, 229, 210);
    public static Color TEXT_MUTED = new Color(156, 152, 142);
    public static Color TEXT_DIM = new Color(108, 108, 120);
    public static Color ACCENT = new Color(185, 38, 48);
    public static Color ACCENT_BRIGHT = new Color(224, 64, 72);
    public static Color ACCENT_DARK = new Color(122, 22, 30);
    public static Color GOLD = new Color(214, 174, 92);
    public static Color GOLD_DIM = new Color(150, 120, 62);
    public static Color SUCCESS = new Color(58, 176, 118);
    public static Color WARNING = new Color(228, 168, 56);
    public static Color ERROR = new Color(224, 70, 74);
    public static Color INFO = new Color(78, 156, 224);
    public static Color SHADOW = new Color(0, 0, 0, 130);
    public static Color OVERLAY = new Color(8, 9, 14, 185);
    public static Color BOARD_BG = new Color(26, 22, 19);

    // Consistent geometry & spacing system
    public static final int RADIUS_SM = 6;
    public static final int RADIUS_MD = 10;
    public static final int RADIUS_LG = 14;
    public static final int RADIUS_XL = 18;
    public static final int SPACE_XS = 4;
    public static final int SPACE_SM = 8;
    public static final int SPACE_MD = 12;
    public static final int SPACE_LG = 18;
    public static final int SPACE_XL = 24;
    public static final float BORDER_THIN = 1.0f;
    public static final float BORDER_MED = 1.6f;
    public static final float BORDER_THICK = 2.4f;
    public static final int ICON_SM = 16;
    public static final int ICON_MD = 20;
    public static final int ICON_LG = 28;
    public static final int BTN_HEIGHT = 38;
    public static final int FIELD_HEIGHT = 40;
    public static final int TABLE_ROW_HEIGHT = 36;
    public static final int TITLE_BAR_HEIGHT = 42;

    public static final Color[] ACCENT_PRESETS = new Color[] {
        new Color(185, 38, 48),   // Crimson
        new Color(204, 140, 42),  // Amber
        new Color(44, 142, 186),  // Steel Cyan
        new Color(142, 72, 196),  // Noir Violet
        new Color(52, 158, 112),  // Emerald
        new Color(214, 96, 48)    // Burnt Rust
    };

    static { applyPalette(); }

    public static ThemeMode getMode() { return currentMode; }
    public static boolean isDark() { return currentMode.isDark(); }
    public static boolean isHighContrast() { return highContrast; }
    public static boolean isAnimationsEnabled() { return animationsEnabled; }
    public static float getFontScale() { return fontScale; }
    public static Color getCustomAccent() { return customAccent; }

    public static void setMode(ThemeMode mode) {
        if (mode == null) return;
        currentMode = mode;
        applyPalette();
        notifyListeners();
    }

    public static void toggleLightDark() {
        setMode(currentMode.isDark() ? ThemeMode.PARCHMENT_LIGHT : ThemeMode.NOIR_CRIMSON);
    }

    public static void setCustomAccent(Color c) {
        customAccent = c;
        applyPalette();
        notifyListeners();
    }

    public static void setHighContrast(boolean hc) {
        highContrast = hc;
        applyPalette();
        notifyListeners();
    }

    public static void setAnimationsEnabled(boolean enabled) {
        animationsEnabled = enabled;
        notifyListeners();
    }

    public static void setFontScale(float scale) {
        fontScale = Math.max(0.85f, Math.min(1.35f, scale));
        notifyListeners();
    }

    public static void addListener(Runnable r) { if (r != null && !listeners.contains(r)) listeners.add(r); }
    public static void removeListener(Runnable r) { listeners.remove(r); }

    private static void notifyListeners() {
        for (Runnable r : new ArrayList<>(listeners)) {
            try { r.run(); } catch (Exception ignored) { }
        }
    }

    private static void applyPalette() {
        switch (currentMode) {
            case MIDNIGHT_AMBER:
                BG = new Color(11, 14, 22);
                BG_ALT = new Color(17, 22, 34);
                PANEL = new Color(22, 28, 42);
                PANEL_ELEVATED = new Color(30, 38, 56);
                PANEL_HOVER = new Color(38, 48, 70);
                BORDER = new Color(56, 70, 98);
                BORDER_STRONG = new Color(92, 110, 148);
                TEXT = new Color(240, 234, 220);
                TEXT_MUTED = new Color(158, 168, 186);
                TEXT_DIM = new Color(104, 116, 138);
                ACCENT = new Color(204, 136, 38);
                ACCENT_BRIGHT = new Color(238, 174, 68);
                ACCENT_DARK = new Color(132, 84, 18);
                GOLD = new Color(232, 190, 96);
                GOLD_DIM = new Color(158, 128, 62);
                BOARD_BG = new Color(22, 26, 34);
                SHADOW = new Color(0, 0, 0, 145);
                OVERLAY = new Color(7, 10, 18, 190);
                break;
            case SLATE_CYAN:
                BG = new Color(12, 17, 22);
                BG_ALT = new Color(18, 25, 32);
                PANEL = new Color(23, 32, 40);
                PANEL_ELEVATED = new Color(31, 42, 52);
                PANEL_HOVER = new Color(39, 53, 66);
                BORDER = new Color(56, 78, 92);
                BORDER_STRONG = new Color(86, 118, 138);
                TEXT = new Color(226, 238, 244);
                TEXT_MUTED = new Color(142, 168, 182);
                TEXT_DIM = new Color(94, 116, 130);
                ACCENT = new Color(42, 146, 186);
                ACCENT_BRIGHT = new Color(74, 184, 224);
                ACCENT_DARK = new Color(24, 92, 122);
                GOLD = new Color(220, 186, 102);
                GOLD_DIM = new Color(146, 124, 68);
                BOARD_BG = new Color(18, 26, 32);
                SHADOW = new Color(0, 0, 0, 140);
                OVERLAY = new Color(6, 10, 14, 190);
                break;
            case PARCHMENT_LIGHT:
                BG = new Color(242, 236, 222);
                BG_ALT = new Color(234, 226, 208);
                PANEL = new Color(250, 246, 238);
                PANEL_ELEVATED = new Color(255, 253, 248);
                PANEL_HOVER = new Color(238, 230, 212);
                BORDER = new Color(196, 184, 160);
                BORDER_STRONG = new Color(148, 134, 108);
                TEXT = new Color(34, 28, 24);
                TEXT_MUTED = new Color(94, 84, 72);
                TEXT_DIM = new Color(138, 128, 112);
                ACCENT = new Color(162, 34, 42);
                ACCENT_BRIGHT = new Color(196, 52, 60);
                ACCENT_DARK = new Color(112, 20, 26);
                GOLD = new Color(156, 112, 26);
                GOLD_DIM = new Color(120, 90, 34);
                BOARD_BG = new Color(214, 196, 166);
                SHADOW = new Color(40, 30, 16, 48);
                OVERLAY = new Color(24, 20, 14, 145);
                break;
            case NOIR_CRIMSON:
            default:
                BG = new Color(12, 13, 18);
                BG_ALT = new Color(18, 20, 28);
                PANEL = new Color(24, 27, 36);
                PANEL_ELEVATED = new Color(32, 36, 48);
                PANEL_HOVER = new Color(40, 45, 60);
                BORDER = new Color(56, 62, 82);
                BORDER_STRONG = new Color(92, 100, 128);
                TEXT = new Color(236, 229, 210);
                TEXT_MUTED = new Color(156, 152, 142);
                TEXT_DIM = new Color(108, 108, 120);
                ACCENT = new Color(185, 38, 48);
                ACCENT_BRIGHT = new Color(224, 64, 72);
                ACCENT_DARK = new Color(122, 22, 30);
                GOLD = new Color(214, 174, 92);
                GOLD_DIM = new Color(150, 120, 62);
                BOARD_BG = new Color(26, 22, 19);
                SHADOW = new Color(0, 0, 0, 135);
                OVERLAY = new Color(8, 9, 14, 185);
                break;
        }

        if (customAccent != null) {
            ACCENT = customAccent;
            ACCENT_BRIGHT = brighten(customAccent, 0.22f);
            ACCENT_DARK = darken(customAccent, 0.30f);
        }

        if (highContrast) {
            if (currentMode.isDark()) {
                BG = Color.BLACK;
                BG_ALT = new Color(10, 10, 10);
                PANEL = new Color(16, 16, 20);
                PANEL_ELEVATED = new Color(26, 26, 34);
                BORDER = new Color(220, 220, 230);
                BORDER_STRONG = Color.WHITE;
                TEXT = Color.WHITE;
                TEXT_MUTED = new Color(225, 225, 225);
                GOLD = new Color(255, 224, 92);
                ACCENT_BRIGHT = new Color(255, 90, 96);
            } else {
                BG = Color.WHITE;
                PANEL = new Color(248, 248, 248);
                BORDER = Color.BLACK;
                BORDER_STRONG = Color.BLACK;
                TEXT = Color.BLACK;
                TEXT_MUTED = new Color(36, 36, 36);
            }
        }
    }

    // Typography hierarchy
    public static int scaled(int px) { return Math.max(9, Math.round(px * fontScale)); }
    public static Font fontTitle(int size) { return new Font("Serif", Font.BOLD, scaled(size)); }
    public static Font fontHeading(int size) { return new Font("Serif", Font.BOLD, scaled(size)); }
    public static Font fontBody(int size) { return new Font("SansSerif", Font.PLAIN, scaled(size)); }
    public static Font fontBodyBold(int size) { return new Font("SansSerif", Font.BOLD, scaled(size)); }
    public static Font fontMono(int size) { return new Font(Font.MONOSPACED, Font.PLAIN, scaled(size)); }
    public static Font fontMonoBold(int size) { return new Font(Font.MONOSPACED, Font.BOLD, scaled(size)); }
    public static Font fontCaption() { return new Font("SansSerif", Font.BOLD, scaled(11)); }

    // Colour helpers
    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Color alpha(Color c, float ratio) {
        return alpha(c, Math.round(Math.max(0f, Math.min(1f, ratio)) * 255f));
    }

    public static Color interpolate(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = Math.round(a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        int al = Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t);
        return new Color(r, g, bl, al);
    }

    public static Color brighten(Color c, float amount) {
        return interpolate(c, Color.WHITE, amount);
    }

    public static Color darken(Color c, float amount) {
        return interpolate(c, Color.BLACK, amount);
    }

    public static void setupQuality(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // Custom magnifying-glass / crosshair / hand cursors
    public static Cursor magnifierCursor() {
        try {
            BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            setupQuality(g);
            g.setColor(alpha(BG, 210));
            g.fillOval(3, 3, 18, 18);
            g.setColor(GOLD);
            g.setStroke(new BasicStroke(2.2f));
            g.drawOval(3, 3, 18, 18);
            g.drawLine(18, 18, 28, 28);
            g.setColor(alpha(ACCENT_BRIGHT, 190));
            g.setStroke(new BasicStroke(1.2f));
            g.drawLine(12, 7, 12, 17);
            g.drawLine(7, 12, 17, 12);
            g.dispose();
            return Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(12, 12), "magnifier");
        } catch (Exception e) {
            return Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR);
        }
    }

    public static Cursor handCursor() { return Cursor.getPredefinedCursor(Cursor.HAND_CURSOR); }

    // Legacy & convenience factories kept compatible with existing classes
    public static JButton button(String text, ActionListener action) {
        GameButton b = new GameButton(text, GameButton.Style.PRIMARY);
        if (action != null) b.addActionListener(action);
        return b;
    }

    public static JLabel label(String text, int size) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(fontBodyBold(size));
        return l;
    }

    public static JLabel caption(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setForeground(GOLD);
        l.setFont(fontCaption());
        return l;
    }

    public static JLabel heading(String text, int size) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(fontHeading(size));
        return l;
    }

    public static JLabel caseCode(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(ACCENT_BRIGHT);
        l.setFont(fontMonoBold(12));
        return l;
    }

    public static JTextArea area() {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBackground(PANEL);
        a.setForeground(TEXT);
        a.setCaretColor(ACCENT_BRIGHT);
        a.setSelectionColor(alpha(ACCENT, 160));
        a.setSelectedTextColor(Color.WHITE);
        a.setFont(fontMono(13));
        a.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return a;
    }

    public static void style(JTable t) {
        t.setBackground(PANEL);
        t.setForeground(TEXT);
        t.setSelectionBackground(alpha(ACCENT, 175));
        t.setSelectionForeground(Color.WHITE);
        t.setRowHeight(TABLE_ROW_HEIGHT);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 2));
        t.setFillsViewportHeight(true);
        t.setFont(fontBody(13));
        t.setDefaultRenderer(Object.class, new GameTableRenderer());
        if (t.getTableHeader() != null) {
            t.getTableHeader().setDefaultRenderer(new GameTableRenderer.HeaderRenderer(t));
            t.getTableHeader().setReorderingAllowed(false);
            t.getTableHeader().setPreferredSize(new Dimension(0, 38));
        }
    }

    public static JPanel panel() {
        JPanel p = new JPanel(new BorderLayout(SPACE_MD, SPACE_MD));
        p.setBackground(BG);
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(SPACE_MD, SPACE_LG, SPACE_MD, SPACE_LG));
        return p;
    }

    public static JScrollPane scrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(new RoundedBorder(BORDER, RADIUS_MD, BORDER_THIN));
        sp.getVerticalScrollBar().setUI(new GameScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new GameScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getHorizontalScrollBar().setUnitIncrement(18);
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getHorizontalScrollBar().setOpaque(false);
        return sp;
    }

    public static JComponent separator(boolean vertical) {
        return new JComponent() {
            @Override public Dimension getPreferredSize() {
                return vertical ? new Dimension(9, 24) : new Dimension(24, 9);
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                setupQuality(g2);
                int w = getWidth(), h = getHeight();
                if (vertical) {
                    GradientPaint gp = new GradientPaint(w / 2f, 0, alpha(GOLD, 0), w / 2f, h / 2f, alpha(GOLD, 110), true);
                    g2.setPaint(gp);
                    g2.fillRect(w / 2, 2, 1, h - 4);
                } else {
                    GradientPaint gp = new GradientPaint(0, h / 2f, alpha(GOLD, 0), w / 2f, h / 2f, alpha(GOLD, 110), true);
                    g2.setPaint(gp);
                    g2.fillRect(2, h / 2, w - 4, 1);
                }
                g2.dispose();
            }
        };
    }

    public static JComponent sectionHeader(String number, String title, String stamp) {
        JPanel p = new JPanel(new BorderLayout(8, 2));
        p.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JLabel num = new JLabel(number);
        num.setFont(fontMonoBold(11));
        num.setForeground(ACCENT_BRIGHT);
        JLabel t = new JLabel(title.toUpperCase());
        t.setFont(fontCaption());
        t.setForeground(GOLD);
        left.add(num);
        left.add(t);
        p.add(left, BorderLayout.WEST);
        if (stamp != null && !stamp.isEmpty()) {
            JLabel st = new JLabel(" " + stamp.toUpperCase() + " ") {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    setupQuality(g2);
                    g2.setColor(alpha(ACCENT, 40));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 5, 5);
                    g2.setColor(alpha(ACCENT_BRIGHT, 160));
                    g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4f, 3f}, 0f));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 5, 5);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            st.setFont(fontMonoBold(10));
            st.setForeground(ACCENT_BRIGHT);
            p.add(st, BorderLayout.EAST);
        }
        p.add(separator(false), BorderLayout.SOUTH);
        return p;
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(PANEL_ELEVATED);
        combo.setForeground(TEXT);
        combo.setFont(fontBody(13));
        combo.setBorder(new RoundedBorder(BORDER, RADIUS_SM, BORDER_THIN));
        combo.setFocusable(true);
        combo.setCursor(handCursor());
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                    boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(fontBody(13));
                l.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    l.setBackground(ACCENT);
                    l.setForeground(Color.WHITE);
                } else {
                    l.setBackground(index % 2 == 0 ? PANEL_ELEVATED : PANEL);
                    l.setForeground(TEXT);
                }
                return l;
            }
        });
    }

    public static String formatTime(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        if (h > 0) return String.format("%02d:%02d:%02d", h, m, s);
        return String.format("%02d:%02d", m, s);
    }

    public static void attachShortcut(JComponent comp, KeyStroke key, String name, Runnable action) {
        InputMap im = comp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = comp.getActionMap();
        im.put(key, name);
        am.put(name, new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { action.run(); }
        });
    }
}
