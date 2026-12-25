package gui;

import java.awt.*;
import javax.swing.JPanel;

/**
 * Reusable smooth gradient panel with optional rounded clipping and border.
 */
public class GradientPanel extends JPanel {
    private Color topColor;
    private Color bottomColor;
    private Color borderColor;
    private int radius;
    private boolean horizontal;

    public GradientPanel() {
        this(Theme.PANEL_ELEVATED, Theme.PANEL, Theme.BORDER, Theme.RADIUS_LG, false);
    }

    public GradientPanel(Color topColor, Color bottomColor, Color borderColor, int radius, boolean horizontal) {
        this.topColor = topColor;
        this.bottomColor = bottomColor;
        this.borderColor = borderColor;
        this.radius = radius;
        this.horizontal = horizontal;
        setOpaque(false);
    }

    public void setColors(Color top, Color bottom) {
        this.topColor = top; this.bottomColor = bottom; repaint();
    }

    public void setBorderColor(Color c) { this.borderColor = c; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        Color c1 = topColor != null ? topColor : Theme.PANEL_ELEVATED;
        Color c2 = bottomColor != null ? bottomColor : Theme.PANEL;
        GradientPaint gp = horizontal
            ? new GradientPaint(0, 0, c1, w, 0, c2)
            : new GradientPaint(0, 0, c1, 0, h, c2);
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(Theme.BORDER_THIN));
            g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
