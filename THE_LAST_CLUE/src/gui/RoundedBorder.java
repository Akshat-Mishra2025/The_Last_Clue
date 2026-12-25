package gui;

import java.awt.*;
import javax.swing.border.AbstractBorder;

/**
 * Custom rounded, dashed, dotted, and glowing border implementation.
 */
public class RoundedBorder extends AbstractBorder {
    public enum LineStyle { SOLID, DASHED, DOTTED }

    private Color color;
    private int radius;
    private float thickness;
    private LineStyle style;
    private boolean glow;
    private int padding;

    public RoundedBorder(Color color, int radius, float thickness) {
        this(color, radius, thickness, LineStyle.SOLID, false, 0);
    }

    public RoundedBorder(Color color, int radius, float thickness, LineStyle style, boolean glow, int padding) {
        this.color = color;
        this.radius = radius;
        this.thickness = thickness;
        this.style = style;
        this.glow = glow;
        this.padding = padding;
    }

    public static RoundedBorder dashed(Color color, int radius, float thickness) {
        return new RoundedBorder(color, radius, thickness, LineStyle.DASHED, false, 2);
    }

    public static RoundedBorder dotted(Color color, int radius, float thickness) {
        return new RoundedBorder(color, radius, thickness, LineStyle.DOTTED, false, 2);
    }

    public static RoundedBorder glowing(Color color, int radius, float thickness) {
        return new RoundedBorder(color, radius, thickness, LineStyle.SOLID, true, 3);
    }

    public void setColor(Color color) { this.color = color; }
    public Color getColor() { return color; }
    public void setRadius(int radius) { this.radius = radius; }
    public void setThickness(float thickness) { this.thickness = thickness; }
    public void setGlow(boolean glow) { this.glow = glow; }

    @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int inset = Math.max(1, (int) Math.ceil(thickness / 2f) + (glow ? 2 : 0));
        int w = width - inset * 2 - 1;
        int h = height - inset * 2 - 1;
        if (w <= 0 || h <= 0) { g2.dispose(); return; }

        if (glow) {
            g2.setColor(Theme.alpha(color, 55));
            g2.setStroke(new BasicStroke(thickness + 4f));
            g2.drawRoundRect(x + inset, y + inset, w, h, radius, radius);
            g2.setColor(Theme.alpha(color, 100));
            g2.setStroke(new BasicStroke(thickness + 2f));
            g2.drawRoundRect(x + inset, y + inset, w, h, radius, radius);
        }

        Stroke stroke;
        if (style == LineStyle.DASHED) {
            stroke = new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{7f, 5f}, 0f);
        } else if (style == LineStyle.DOTTED) {
            stroke = new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{1.5f, 4.5f}, 0f);
        } else {
            stroke = new BasicStroke(thickness);
        }
        g2.setColor(color);
        g2.setStroke(stroke);
        g2.drawRoundRect(x + inset, y + inset, w, h, radius, radius);
        g2.dispose();
    }

    @Override public Insets getBorderInsets(Component c) {
        int m = Math.max(1, (int) Math.ceil(thickness) + (glow ? 2 : 0)) + padding;
        return new Insets(m, m, m, m);
    }

    @Override public Insets getBorderInsets(Component c, Insets insets) {
        int m = Math.max(1, (int) Math.ceil(thickness) + (glow ? 2 : 0)) + padding;
        insets.left = m; insets.right = m; insets.top = m; insets.bottom = m;
        return insets;
    }
}
