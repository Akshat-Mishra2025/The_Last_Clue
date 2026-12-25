package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Animated sidebar navigation button with active indicator bar, hover slide effect,
 * crisp vector icon, badge counter, and compact/expanded support.
 */
public class NavigationButton extends JButton {
    private String iconKind;
    private String badge;
    private boolean active = false;
    private boolean collapsed = false;
    private float hover = 0f;
    private float activeAmt = 0f;
    private boolean hovered = false;
    private Timer anim;

    public NavigationButton(String text, String iconKind) {
        super(text);
        this.iconKind = iconKind;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Theme.handCursor());
        setFont(Theme.fontBodyBold(13));
        setHorizontalAlignment(LEFT);
        setPreferredSize(new Dimension(210, 42));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        getAccessibleContext().setAccessibleName(text);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true; startAnim(); }
            @Override public void mouseExited(MouseEvent e) { hovered = false; startAnim(); }
        });
    }

    public void setActive(boolean active) { this.active = active; startAnim(); }
    public boolean isActive() { return active; }
    public void setBadge(String badge) { this.badge = badge; repaint(); }
    public void setCollapsed(boolean collapsed) {
        this.collapsed = collapsed;
        setPreferredSize(new Dimension(collapsed ? 56 : 210, 42));
        repaint();
    }

    private void startAnim() {
        if (!Theme.isAnimationsEnabled()) {
            hover = hovered ? 1f : 0f;
            activeAmt = active ? 1f : 0f;
            repaint();
            return;
        }
        if (anim != null && anim.isRunning()) return;
        anim = new Timer(16, e -> {
            float th = hovered ? 1f : 0f;
            float ta = active ? 1f : 0f;
            hover += (th - hover) * 0.24f;
            activeAmt += (ta - activeAmt) * 0.24f;
            if (Math.abs(th - hover) < 0.01f && Math.abs(ta - activeAmt) < 0.01f) {
                hover = th; activeAmt = ta;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        anim.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();

        float bgMix = Math.max(activeAmt, hover * 0.65f);
        if (bgMix > 0.01f) {
            Color base = activeAmt > 0.2f ? Theme.alpha(Theme.ACCENT, (int) (55 * activeAmt + 30 * hover))
                                          : Theme.alpha(Theme.PANEL_HOVER, (int) (190 * hover));
            g2.setColor(base);
            g2.fillRoundRect(4, 3, w - 8, h - 6, Theme.RADIUS_MD, Theme.RADIUS_MD);
        }

        // Animated active vertical indicator bar
        if (activeAmt > 0.02f) {
            int barH = Math.round((h - 16) * activeAmt);
            g2.setColor(Theme.ACCENT_BRIGHT);
            g2.fillRoundRect(4, (h - barH) / 2, 4, barH, 3, 3);
        }

        int slide = Math.round(hover * 3f + activeAmt * 2f);
        Color fg = activeAmt > 0.5f ? Theme.TEXT
                 : Theme.interpolate(Theme.TEXT_MUTED, Theme.TEXT, hover);
        Color iconColor = activeAmt > 0.5f ? Theme.ACCENT_BRIGHT
                        : Theme.interpolate(Theme.TEXT_MUTED, Theme.GOLD, hover);

        int icx = collapsed ? w / 2 : 24 + slide;
        int icy = h / 2;
        drawIcon(g2, icx, icy, iconColor);

        if (!collapsed) {
            g2.setColor(fg);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), 44 + slide, (h - fm.getHeight()) / 2 + fm.getAscent());

            if (badge != null && !badge.isEmpty()) {
                g2.setFont(Theme.fontMonoBold(10));
                FontMetrics bfm = g2.getFontMetrics();
                int bw = Math.max(20, bfm.stringWidth(badge) + 10);
                int bx = w - bw - 12;
                int by = (h - 18) / 2;
                g2.setColor(active ? Theme.ACCENT_BRIGHT : Theme.PANEL_ELEVATED);
                g2.fillRoundRect(bx, by, bw, 18, 9, 9);
                g2.setColor(active ? Color.WHITE : Theme.TEXT_MUTED);
                g2.drawString(badge, bx + (bw - bfm.stringWidth(badge)) / 2, by + 13);
            }
        }
        g2.dispose();
    }

    private void drawIcon(Graphics2D g2, int cx, int cy, Color c) {
        g2.setColor(c);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if ("evidence".equals(iconKind)) {
            g2.drawOval(cx - 6, cy - 6, 10, 10);
            g2.drawLine(cx + 2, cy + 2, cx + 7, cy + 7);
        } else if ("suspects".equals(iconKind)) {
            g2.drawOval(cx - 4, cy - 7, 8, 8);
            g2.drawArc(cx - 7, cy + 1, 14, 10, 0, 180);
        } else if ("board".equals(iconKind)) {
            g2.drawRect(cx - 7, cy - 6, 14, 12);
            g2.drawLine(cx - 4, cy - 3, cx + 4, cy + 3);
            g2.fillOval(cx - 5, cy - 4, 3, 3);
            g2.fillOval(cx + 3, cy + 2, 3, 3);
        } else if ("interview".equals(iconKind)) {
            g2.drawRoundRect(cx - 7, cy - 6, 14, 9, 4, 4);
            g2.drawLine(cx - 3, cy + 3, cx - 5, cy + 7);
            g2.drawLine(cx - 5, cy + 7, cx, cy + 3);
        } else if ("notes".equals(iconKind)) {
            g2.drawRoundRect(cx - 6, cy - 7, 12, 14, 3, 3);
            g2.drawLine(cx - 3, cy - 3, cx + 3, cy - 3);
            g2.drawLine(cx - 3, cy, cx + 3, cy);
            g2.drawLine(cx - 3, cy + 3, cx + 1, cy + 3);
        } else if ("timeline".equals(iconKind)) {
            g2.drawLine(cx, cy - 7, cx, cy + 7);
            g2.fillOval(cx - 2, cy - 6, 5, 5);
            g2.fillOval(cx - 2, cy - 1, 5, 5);
            g2.fillOval(cx - 2, cy + 4, 5, 5);
        } else if ("compare".equals(iconKind)) {
            g2.drawRect(cx - 7, cy - 5, 5, 10);
            g2.drawRect(cx + 2, cy - 5, 5, 10);
        } else {
            g2.fillOval(cx - 3, cy - 3, 6, 6);
        }
    }
}
