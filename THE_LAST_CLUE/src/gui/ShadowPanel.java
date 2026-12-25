package gui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/**
 * Wrapper panel rendering layered soft drop-shadow behind its rounded child content.
 */
public class ShadowPanel extends JPanel {
    private int shadowSize;
    private int radius;
    private Color shadowColor;

    public ShadowPanel(Component content) {
        this(content, 8, Theme.RADIUS_LG);
    }

    public ShadowPanel(Component content, int shadowSize, int radius) {
        super(new BorderLayout());
        this.shadowSize = shadowSize;
        this.radius = radius;
        this.shadowColor = Theme.SHADOW;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(shadowSize / 2, shadowSize, shadowSize + 2, shadowSize));
        if (content != null) add(content, BorderLayout.CENTER);
    }

    public void setShadowColor(Color c) { this.shadowColor = c; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth();
        int h = getHeight();
        Color base = shadowColor != null ? shadowColor : Theme.SHADOW;
        for (int i = shadowSize; i >= 1; i--) {
            float ratio = 1f - (float) i / (shadowSize + 1f);
            int a = Math.round(base.getAlpha() * ratio * 0.28f);
            g2.setColor(Theme.alpha(base, a));
            int pad = shadowSize - i;
            g2.fill(new RoundRectangle2D.Float(pad, pad + 3, w - pad * 2, h - pad * 2 - 2, radius + i * 0.5f, radius + i * 0.5f));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
