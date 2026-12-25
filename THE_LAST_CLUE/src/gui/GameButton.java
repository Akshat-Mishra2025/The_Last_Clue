package gui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/**
 * Custom Graphics2D rounded button with gradient backgrounds, smooth hover interpolation,
 * click press depth & scaling, animated border glow, focus ring, custom cursor, and disabled state.
 */
public class GameButton extends JButton {
    public enum Style { PRIMARY, SECONDARY, GOLD, DANGER, GHOST }

    private Style style;
    private int radius = Theme.RADIUS_MD;
    private float hover = 0f;
    private float press = 0f;
    private float focusAmt = 0f;
    private Timer animTimer;
    private boolean hovered = false;
    private boolean pressed = false;
    private String badgeText = null;
    private String iconKind = null; // optional vector glyph

    public GameButton(String text) {
        this(text, Style.PRIMARY);
    }

    public GameButton(String text, Style style) {
        super(text);
        this.style = style;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Theme.handCursor());
        setFont(Theme.fontBodyBold(13));
        setForeground(style == Style.SECONDARY || style == Style.GHOST ? Theme.TEXT : Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        setPreferredSize(new Dimension(Math.max(108, getPreferredSize().width + 8), Theme.BTN_HEIGHT));
        getAccessibleContext().setAccessibleName(text);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (isEnabled()) { hovered = true; startAnim(); } }
            @Override public void mouseExited(MouseEvent e) { hovered = false; pressed = false; startAnim(); }
            @Override public void mousePressed(MouseEvent e) { if (isEnabled() && SwingUtilities.isLeftMouseButton(e)) { pressed = true; startAnim(); } }
            @Override public void mouseReleased(MouseEvent e) { pressed = false; startAnim(); }
        });

        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { startAnim(); }
            @Override public void focusLost(FocusEvent e) { startAnim(); }
        });
    }

    public GameButton setStyle(Style style) { this.style = style; repaint(); return this; }
    public GameButton setRadius(int radius) { this.radius = radius; repaint(); return this; }
    public GameButton setBadge(String badge) { this.badgeText = badge; repaint(); return this; }
    public GameButton setIconKind(String kind) { this.iconKind = kind; repaint(); return this; }

    private void startAnim() {
        if (!Theme.isAnimationsEnabled()) {
            hover = hovered ? 1f : 0f;
            press = pressed ? 1f : 0f;
            focusAmt = isFocusOwner() ? 1f : 0f;
            repaint();
            return;
        }
        if (animTimer != null && animTimer.isRunning()) return;
        animTimer = new Timer(16, e -> {
            float th = hovered ? 1f : 0f;
            float tp = pressed ? 1f : 0f;
            float tf = isFocusOwner() ? 1f : 0f;
            hover += (th - hover) * 0.22f;
            press += (tp - press) * 0.35f;
            focusAmt += (tf - focusAmt) * 0.25f;
            if (Math.abs(th - hover) < 0.01f && Math.abs(tp - press) < 0.01f && Math.abs(tf - focusAmt) < 0.01f) {
                hover = th; press = tp; focusAmt = tf;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        animTimer.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth();
        int h = getHeight();
        boolean en = isEnabled();

        // Subtle press depth and hover scale
        float scale = 1f + hover * 0.012f - press * 0.025f;
        int dy = Math.round(press * 2f);
        g2.translate(w / 2.0, h / 2.0 + dy);
        g2.scale(scale, scale);
        g2.translate(-w / 2.0, -h / 2.0);

        int inset = 3;
        int rw = w - inset * 2;
        int rh = h - inset * 2;

        Color top, bot, border, glow, fg;
        if (!en) {
            top = Theme.PANEL;
            bot = Theme.darken(Theme.PANEL, 0.12f);
            border = Theme.alpha(Theme.BORDER, 120);
            glow = null;
            fg = Theme.TEXT_DIM;
        } else if (style == Style.GOLD) {
            top = Theme.interpolate(Theme.GOLD, Theme.brighten(Theme.GOLD, 0.20f), hover);
            bot = Theme.interpolate(Theme.GOLD_DIM, Theme.GOLD, hover);
            border = Theme.interpolate(Theme.GOLD_DIM, Theme.brighten(Theme.GOLD, 0.35f), hover);
            glow = Theme.GOLD;
            fg = new Color(22, 18, 10);
        } else if (style == Style.DANGER) {
            top = Theme.interpolate(new Color(185, 30, 38), new Color(235, 58, 66), hover);
            bot = Theme.interpolate(new Color(110, 14, 22), new Color(165, 24, 34), hover);
            border = Theme.interpolate(new Color(220, 62, 68), new Color(255, 132, 132), hover);
            glow = new Color(235, 56, 64);
            fg = Color.WHITE;
        } else if (style == Style.SECONDARY) {
            top = Theme.interpolate(Theme.PANEL_ELEVATED, Theme.PANEL_HOVER, hover);
            bot = Theme.interpolate(Theme.PANEL, Theme.PANEL_ELEVATED, hover);
            border = Theme.interpolate(Theme.BORDER, Theme.GOLD, hover * 0.7f);
            glow = hover > 0.05f ? Theme.GOLD : null;
            fg = Theme.TEXT;
        } else if (style == Style.GHOST) {
            top = Theme.alpha(Theme.PANEL_HOVER, hover * 0.8f);
            bot = Theme.alpha(Theme.PANEL, hover * 0.6f);
            border = Theme.alpha(Theme.BORDER_STRONG, hover * 0.9f);
            glow = null;
            fg = Theme.interpolate(Theme.TEXT_MUTED, Theme.TEXT, hover);
        } else {
            top = Theme.interpolate(Theme.ACCENT_BRIGHT, Theme.brighten(Theme.ACCENT_BRIGHT, 0.14f), hover);
            bot = Theme.interpolate(Theme.ACCENT_DARK, Theme.ACCENT, hover);
            border = Theme.interpolate(Theme.ACCENT_BRIGHT, Theme.GOLD, hover * 0.55f);
            glow = Theme.ACCENT_BRIGHT;
            fg = Color.WHITE;
        }

        // Glow aura
        if (glow != null && (hover > 0.01f || focusAmt > 0.01f)) {
            float ga = Math.max(hover, focusAmt);
            g2.setColor(Theme.alpha(glow, (int) (72 * ga)));
            g2.setStroke(new BasicStroke(5.5f));
            g2.draw(new RoundRectangle2D.Float(inset, inset, rw - 1, rh - 1, radius + 2, radius + 2));
        }

        // Background gradient
        g2.setPaint(new GradientPaint(0, inset, top, 0, inset + rh, bot));
        g2.fill(new RoundRectangle2D.Float(inset, inset, rw - 1, rh - 1, radius, radius));

        // Subtle top highlight sheen
        if (en && style != Style.GHOST) {
            g2.setColor(new Color(255, 255, 255, 24 + (int) (22 * hover)));
            g2.fill(new RoundRectangle2D.Float(inset + 2, inset + 1, rw - 5, rh * 0.42f, radius - 2, radius - 2));
        }

        // Border (plus animated focus border)
        g2.setColor(focusAmt > 0.1f ? Theme.interpolate(border, Theme.GOLD, focusAmt) : border);
        g2.setStroke(new BasicStroke(Theme.BORDER_THIN + hover * 0.5f + focusAmt * 0.6f));
        g2.draw(new RoundRectangle2D.Float(inset, inset, rw - 1, rh - 1, radius, radius));

        // Draw icon & label
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String txt = getText() == null ? "" : getText();
        int tw = fm.stringWidth(txt);
        int iconGap = iconKind != null ? 18 : 0;
        int tx = (w - tw - iconGap) / 2 + iconGap;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();

        if (iconKind != null) {
            drawGlyph(g2, iconKind, tx - 14, h / 2, fg);
        }
        g2.setColor(fg);
        g2.drawString(txt, tx, ty);

        // Optional badge pill
        if (badgeText != null && !badgeText.isEmpty()) {
            g2.setFont(Theme.fontMonoBold(9));
            FontMetrics bfm = g2.getFontMetrics();
            int bw = bfm.stringWidth(badgeText) + 10;
            int bx = w - bw - 8;
            int by = (h - 16) / 2;
            g2.setColor(Theme.alpha(Color.BLACK, 110));
            g2.fillRoundRect(bx, by, bw, 16, 8, 8);
            g2.setColor(fg);
            g2.drawString(badgeText, bx + 5, by + 12);
        }
        g2.dispose();
    }

    private void drawGlyph(Graphics2D g2, String kind, int cx, int cy, Color c) {
        g2.setColor(c);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if ("play".equals(kind)) {
            g2.fillPolygon(new int[]{cx - 3, cx - 3, cx + 5}, new int[]{cy - 5, cy + 5, cy}, 3);
        } else if ("search".equals(kind)) {
            g2.drawOval(cx - 5, cy - 5, 8, 8);
            g2.drawLine(cx + 2, cy + 2, cx + 6, cy + 6);
        } else if ("back".equals(kind)) {
            g2.drawLine(cx + 4, cy, cx - 4, cy);
            g2.drawLine(cx - 4, cy, cx, cy - 4);
            g2.drawLine(cx - 4, cy, cx, cy + 4);
        } else if ("shield".equals(kind)) {
            g2.drawPolygon(new int[]{cx, cx + 5, cx + 4, cx, cx - 4, cx - 5},
                new int[]{cy - 6, cy - 3, cy + 2, cy + 6, cy + 2, cy - 3}, 6);
        } else if ("history".equals(kind)) {
            g2.drawOval(cx - 5, cy - 5, 10, 10);
            g2.drawLine(cx, cy - 3, cx, cy);
            g2.drawLine(cx, cy, cx + 3, cy + 2);
        } else if ("hint".equals(kind)) {
            g2.drawOval(cx - 4, cy - 5, 8, 8);
            g2.drawLine(cx - 2, cy + 5, cx + 2, cy + 5);
        }
    }
}
