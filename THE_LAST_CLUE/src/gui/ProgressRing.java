package gui;

import java.awt.*;
import java.awt.geom.Arc2D;
import javax.swing.*;

/**
 * Custom circular progress indicator drawn with Graphics2D featuring
 * animated arc filling, gradient stroke, glow ring, and centered value/caption.
 */
public class ProgressRing extends JComponent {
    private float targetValue = 0f; // 0..100
    private float currentValue = 0f;
    private Color ringColor = Theme.ACCENT_BRIGHT;
    private String caption = "";
    private String suffix = "%";
    private int thickness = 9;
    private Timer anim;

    public ProgressRing(String caption, float initialValue, Color color) {
        this.caption = caption == null ? "" : caption;
        this.ringColor = color;
        setValue(initialValue, true);
        setPreferredSize(new Dimension(112, 112));
        setMinimumSize(new Dimension(84, 84));
        setOpaque(false);
    }

    public void setColor(Color c) { this.ringColor = c; repaint(); }
    public void setSuffix(String s) { this.suffix = s == null ? "" : s; repaint(); }
    public void setCaption(String c) { this.caption = c == null ? "" : c; repaint(); }
    public void setThickness(int px) { this.thickness = px; repaint(); }

    public void setValue(float value, boolean animate) {
        targetValue = Math.max(0f, Math.min(100f, value));
        if (!animate || !Theme.isAnimationsEnabled()) {
            currentValue = targetValue;
            repaint();
            return;
        }
        if (anim != null) anim.stop();
        final float start = currentValue;
        anim = AnimationTimer.animate(650, p -> {
            currentValue = AnimationTimer.lerp(start, targetValue, AnimationTimer.easeOutCubic(p));
            repaint();
        });
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        int size = Math.min(w, h) - thickness - 10;
        if (size <= 10) { g2.dispose(); return; }
        int x = (w - size) / 2;
        int y = (h - size) / 2;

        // Track ring
        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.alpha(Theme.BORDER, 140));
        g2.drawOval(x, y, size, size);

        // Glow ring
        float angle = -(currentValue / 100f) * 360f;
        if (currentValue > 0.5f) {
            g2.setColor(Theme.alpha(ringColor, 55));
            g2.setStroke(new BasicStroke(thickness + 5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Arc2D.Float(x, y, size, size, 90, angle, Arc2D.OPEN));

            g2.setPaint(new GradientPaint(x, y, Theme.brighten(ringColor, 0.2f), x + size, y + size, ringColor));
            g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Arc2D.Float(x, y, size, size, 90, angle, Arc2D.OPEN));
        }

        // Value text
        String valStr = Math.round(currentValue) + suffix;
        g2.setFont(Theme.fontMonoBold(Math.max(14, size / 4)));
        FontMetrics fm = g2.getFontMetrics();
        int vx = (w - fm.stringWidth(valStr)) / 2;
        int vy = h / 2 + (caption.isEmpty() ? fm.getAscent() / 3 : 2);
        g2.setColor(Theme.TEXT);
        g2.drawString(valStr, vx, vy);

        if (!caption.isEmpty()) {
            g2.setFont(Theme.fontCaption().deriveFont((float) Math.max(8, Theme.scaled(9))));
            FontMetrics cfm = g2.getFontMetrics();
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(caption.toUpperCase(), (w - cfm.stringWidth(caption.toUpperCase())) / 2, vy + cfm.getHeight() + 1);
        }
        g2.dispose();
    }
}
