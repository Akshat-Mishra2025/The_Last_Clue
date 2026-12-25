package gui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/**
 * Reusable rounded content panel with gradient fill, custom border, soft drop shadow,
 * alpha transparency, optional glow accent, and expandable/collapsible support.
 */
public class GamePanel extends JPanel {
    private int radius = Theme.RADIUS_LG;
    private float bgAlpha = 0.94f;
    private Color topColor;
    private Color bottomColor;
    private Color borderColor;
    private Color glowColor;
    private float borderThickness = Theme.BORDER_THIN;
    private boolean showShadow = true;
    private boolean dashedBorder = false;
    private boolean topAccentLine = false;
    private boolean cautionStripe = false;
    private String cornerStamp = null;

    public GamePanel() {
        this(new BorderLayout(Theme.SPACE_MD, Theme.SPACE_MD));
    }

    public GamePanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(Theme.SPACE_MD, Theme.SPACE_MD + 2, Theme.SPACE_MD, Theme.SPACE_MD + 2));
    }

    public GamePanel setRadius(int r) { this.radius = r; repaint(); return this; }
    public GamePanel setBgAlpha(float a) { this.bgAlpha = Math.max(0f, Math.min(1f, a)); repaint(); return this; }
    public GamePanel setGradient(Color top, Color bottom) { this.topColor = top; this.bottomColor = bottom; repaint(); return this; }
    public GamePanel setBorderStyle(Color c, float thickness) { this.borderColor = c; this.borderThickness = thickness; repaint(); return this; }
    public GamePanel setGlowColor(Color c) { this.glowColor = c; repaint(); return this; }
    public GamePanel setShadow(boolean show) { this.showShadow = show; repaint(); return this; }
    public GamePanel setDashed(boolean dashed) { this.dashedBorder = dashed; repaint(); return this; }
    public GamePanel setTopAccentLine(boolean show) { this.topAccentLine = show; repaint(); return this; }
    public GamePanel setCautionStripe(boolean show) { this.cautionStripe = show; repaint(); return this; }
    public GamePanel setCornerStamp(String stamp) { this.cornerStamp = stamp; repaint(); return this; }

    /** Creates an expandable/collapsible section wrapping content with an animated chevron header. */
    public static GamePanel collapsible(String number, String title, Component body, boolean initiallyExpanded) {
        GamePanel card = new GamePanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        final boolean[] expanded = {initiallyExpanded};
        JPanel contentWrap = new JPanel(new BorderLayout());
        contentWrap.setOpaque(false);
        contentWrap.add(body, BorderLayout.CENTER);
        contentWrap.setVisible(initiallyExpanded);

        JButton header = new JButton();
        header.setLayout(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.setContentAreaFilled(false);
        header.setBorderPainted(false);
        header.setFocusPainted(false);
        header.setCursor(Theme.handCursor());

        JLabel left = new JLabel(number + "  " + title.toUpperCase());
        left.setFont(Theme.fontCaption());
        left.setForeground(Theme.GOLD);
        JLabel chevron = new JLabel(initiallyExpanded ? "▼" : "▶");
        chevron.setFont(Theme.fontMonoBold(11));
        chevron.setForeground(Theme.TEXT_MUTED);
        header.add(left, BorderLayout.WEST);
        header.add(chevron, BorderLayout.EAST);

        header.addActionListener(e -> {
            expanded[0] = !expanded[0];
            contentWrap.setVisible(expanded[0]);
            chevron.setText(expanded[0] ? "▼" : "▶");
            card.revalidate();
            card.repaint();
            if (card.getParent() != null) { card.getParent().revalidate(); card.getParent().repaint(); }
        });

        card.add(header, BorderLayout.NORTH);
        card.add(contentWrap, BorderLayout.CENTER);
        return card;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth();
        int h = getHeight();
        int off = showShadow ? 4 : 1;
        int rw = w - off * 2;
        int rh = h - off * 2;
        if (rw <= 0 || rh <= 0) { g2.dispose(); return; }

        if (showShadow) {
            for (int i = 4; i >= 1; i--) {
                int a = (int) (Theme.SHADOW.getAlpha() * (0.28f / i));
                g2.setColor(Theme.alpha(Theme.SHADOW, a));
                g2.fill(new RoundRectangle2D.Float(off - i + 1, off - i + 3, rw + (i - 1) * 2, rh + (i - 1) * 2, radius + i, radius + i));
            }
        }

        if (glowColor != null) {
            g2.setColor(Theme.alpha(glowColor, 48));
            g2.setStroke(new BasicStroke(5f));
            g2.draw(new RoundRectangle2D.Float(off, off, rw - 1, rh - 1, radius, radius));
        }

        Color cTop = topColor != null ? topColor : Theme.PANEL_ELEVATED;
        Color cBot = bottomColor != null ? bottomColor : Theme.PANEL;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, bgAlpha));
        g2.setPaint(new GradientPaint(0, off, cTop, 0, off + rh, cBot));
        g2.fill(new RoundRectangle2D.Float(off, off, rw - 1, rh - 1, radius, radius));
        g2.setComposite(AlphaComposite.SrcOver);

        if (cautionStripe) {
            Shape oldClip = g2.getClip();
            g2.setClip(new RoundRectangle2D.Float(off, off, rw - 1, 6, 4, 4));
            g2.setColor(Theme.alpha(Theme.GOLD, 160));
            for (int x = -12; x < w + 12; x += 14) {
                g2.fillPolygon(new int[]{x, x + 7, x + 13, x + 6}, new int[]{off + 6, off + 6, off, off}, 4);
            }
            g2.setClip(oldClip);
        }

        if (topAccentLine) {
            GradientPaint gp = new GradientPaint(off + 14, off, Theme.alpha(Theme.ACCENT_BRIGHT, 0),
                w / 2f, off, Theme.alpha(Theme.ACCENT_BRIGHT, 210), true);
            g2.setPaint(gp);
            g2.fillRect(off + 14, off + 1, Math.max(0, rw - 28), 2);
        }

        if (cornerStamp != null && !cornerStamp.isEmpty()) {
            g2.setColor(Theme.alpha(Theme.ACCENT_BRIGHT, 110));
            g2.setFont(Theme.fontMonoBold(9));
            FontMetrics fm = g2.getFontMetrics();
            int sw = fm.stringWidth(cornerStamp);
            g2.rotate(-0.14, w - sw - 26, off + 22);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(w - sw - 32, off + 9, sw + 12, 16, 4, 4);
            g2.drawString(cornerStamp, w - sw - 26, off + 20);
        }

        Color bc = borderColor != null ? borderColor : Theme.BORDER;
        g2.setColor(bc);
        if (dashedBorder) {
            g2.setStroke(new BasicStroke(borderThickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 4f}, 0f));
        } else {
            g2.setStroke(new BasicStroke(borderThickness));
        }
        g2.draw(new RoundRectangle2D.Float(off, off, rw - 1, rh - 1, radius, radius));

        g2.dispose();
        super.paintComponent(g);
    }
}
