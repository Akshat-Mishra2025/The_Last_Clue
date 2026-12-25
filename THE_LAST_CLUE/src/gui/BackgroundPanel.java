package gui;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.Random;
import javax.swing.*;

/**
 * Atmospheric detective-themed background painted with Graphics2D:
 * dark gradient, subtle crimson glow, decorative grid, fingerprint watermark,
 * magnifying-glass illustration, crime-scene markings, animated radar sweep,
 * floating dust particles, horizontal scanning line, and moving spotlight.
 */
public class BackgroundPanel extends JPanel {
    private final float[][] particles = new float[28][4]; // x, y, speed, size
    private float phase = 0f;
    private float scanY = 0f;
    private boolean showRadar = true;
    private boolean showCrimeTape = false;
    private Timer anim;

    public BackgroundPanel() {
        this(new BorderLayout());
    }

    public BackgroundPanel(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        Random rnd = new Random(42);
        for (int i = 0; i < particles.length; i++) {
            particles[i][0] = rnd.nextFloat();
            particles[i][1] = rnd.nextFloat();
            particles[i][2] = 0.0004f + rnd.nextFloat() * 0.0010f;
            particles[i][3] = 1.2f + rnd.nextFloat() * 2.4f;
        }
        anim = new Timer(45, e -> {
            if (!isShowing() || !Theme.isAnimationsEnabled()) return;
            phase += 0.025f;
            scanY = (scanY + 0.0045f) % 1.0f;
            for (float[] p : particles) {
                p[1] -= p[2];
                if (p[1] < 0f) p[1] = 1f;
            }
            repaint();
        });
        anim.start();
    }

    public BackgroundPanel setShowRadar(boolean show) { this.showRadar = show; repaint(); return this; }
    public BackgroundPanel setShowCrimeTape(boolean show) { this.showCrimeTape = show; repaint(); return this; }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) { g2.dispose(); return; }

        // Base dark gradient
        g2.setPaint(new GradientPaint(0, 0, Theme.BG, 0, h, Theme.BG_ALT));
        g2.fillRect(0, 0, w, h);

        // Animated spotlight cone
        float spotX = w * (0.28f + 0.44f * (0.5f + 0.5f * (float) Math.sin(phase * 0.35f)));
        float spotY = h * 0.16f;
        float spotR = Math.max(w, h) * 0.62f;
        RadialGradientPaint spot = new RadialGradientPaint(
            spotX, spotY, spotR,
            new float[]{0f, 0.55f, 1f},
            new Color[]{
                Theme.alpha(Theme.GOLD, Theme.isDark() ? 18 : 22),
                Theme.alpha(Theme.BG_ALT, 0),
                Theme.alpha(Color.BLACK, Theme.isDark() ? 90 : 12)
            }
        );
        g2.setPaint(spot);
        g2.fillRect(0, 0, w, h);

        // Subtle crimson glow at bottom-right and top-left
        RadialGradientPaint glow1 = new RadialGradientPaint(
            w * 0.88f, h * 0.86f, Math.max(260, w * 0.42f),
            new float[]{0f, 1f},
            new Color[]{Theme.alpha(Theme.ACCENT, Theme.isDark() ? 38 : 18), Theme.alpha(Theme.ACCENT, 0)}
        );
        g2.setPaint(glow1);
        g2.fillRect(0, 0, w, h);

        RadialGradientPaint glow2 = new RadialGradientPaint(
            w * 0.10f, h * 0.12f, Math.max(220, w * 0.34f),
            new float[]{0f, 1f},
            new Color[]{Theme.alpha(Theme.ACCENT, Theme.isDark() ? 24 : 10), Theme.alpha(Theme.ACCENT, 0)}
        );
        g2.setPaint(glow2);
        g2.fillRect(0, 0, w, h);

        // Decorative background grid
        g2.setColor(Theme.alpha(Theme.BORDER, Theme.isDark() ? 28 : 32));
        g2.setStroke(new BasicStroke(1f));
        int step = 48;
        for (int x = 0; x < w; x += step) g2.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += step) g2.drawLine(0, y, w, y);

        // Animated radar sweep (subtle, top-right corner)
        if (showRadar) {
            int rSize = Math.min(340, Math.min(w, h) / 2);
            int rx = w - rSize / 2 - 40;
            int ry = h / 2 - 20;
            g2.setColor(Theme.alpha(Theme.GOLD, Theme.isDark() ? 20 : 18));
            for (int i = 1; i <= 3; i++) {
                int r = rSize * i / 3;
                g2.drawOval(rx - r, ry - r, r * 2, r * 2);
            }
            float sweepDeg = (phase * 40f) % 360f;
            g2.setColor(Theme.alpha(Theme.ACCENT_BRIGHT, Theme.isDark() ? 26 : 16));
            g2.fill(new Arc2D.Float(rx - rSize, ry - rSize, rSize * 2, rSize * 2, sweepDeg, 28, Arc2D.PIE));
        }

        // Fingerprint watermark (bottom-left)
        drawFingerprint(g2, 92, h - 102, 72, Theme.alpha(Theme.GOLD, Theme.isDark() ? 20 : 22));

        // Subtle magnifying-glass illustration (top-right area)
        drawMagnifier(g2, w - 135, 118, 52, Theme.alpha(Theme.TEXT_MUTED, Theme.isDark() ? 18 : 20));

        // Crime-scene corner crosshairs / markings
        g2.setColor(Theme.alpha(Theme.GOLD, Theme.isDark() ? 45 : 40));
        g2.setStroke(new BasicStroke(1.2f));
        int m = 18;
        g2.drawLine(m, m, m + 22, m); g2.drawLine(m, m, m, m + 22);
        g2.drawLine(w - m, m, w - m - 22, m); g2.drawLine(w - m, m, w - m, m + 22);
        g2.drawLine(m, h - m, m + 22, h - m); g2.drawLine(m, h - m, m, h - m - 22);
        g2.drawLine(w - m, h - m, w - m - 22, h - m); g2.drawLine(w - m, h - m, w - m, h - m - 22);

        if (showCrimeTape) {
            Graphics2D tg = (Graphics2D) g2.create();
            tg.rotate(-0.08, w * 0.5, h - 28);
            tg.setColor(Theme.alpha(Theme.GOLD, 28));
            tg.fillRect(-40, h - 38, w + 80, 22);
            tg.setColor(Theme.alpha(Theme.BG, 80));
            tg.setFont(Theme.fontMonoBold(10));
            for (int x = -20; x < w + 80; x += 220) {
                tg.drawString("CRIME SCENE  •  DO NOT CROSS  •  ", x, h - 23);
            }
            tg.dispose();
        }

        // Animated horizontal scanning line
        if (Theme.isAnimationsEnabled()) {
            int sy = Math.round(scanY * h);
            GradientPaint scanGrad = new GradientPaint(0, sy - 18, Theme.alpha(Theme.ACCENT_BRIGHT, 0),
                0, sy, Theme.alpha(Theme.ACCENT_BRIGHT, Theme.isDark() ? 22 : 12));
            g2.setPaint(scanGrad);
            g2.fillRect(0, sy - 18, w, 18);
            g2.setColor(Theme.alpha(Theme.ACCENT_BRIGHT, Theme.isDark() ? 38 : 18));
            g2.drawLine(0, sy, w, sy);
        }

        // Floating ambient dust particles
        for (float[] p : particles) {
            int px = Math.round(p[0] * w);
            int py = Math.round(p[1] * h);
            float sz = p[3];
            g2.setColor(Theme.alpha(Theme.GOLD, Theme.isDark() ? 36 : 24));
            g2.fill(new Ellipse2D.Float(px, py, sz, sz));
        }

        g2.dispose();
    }

    private void drawFingerprint(Graphics2D g2, int cx, int cy, int r, Color c) {
        g2.setColor(c);
        g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        float pulse = 1f + 0.03f * (float) Math.sin(phase * 1.1f);
        for (int i = 1; i <= 9; i++) {
            int rx = Math.round((r * i / 10f) * pulse);
            int ry = Math.round(rx * 1.28f);
            int start = (i * 29) % 360;
            int extent = 200 + (i % 3) * 35;
            g2.draw(new Arc2D.Float(cx - rx, cy - ry, rx * 2, ry * 2, start, extent, Arc2D.OPEN));
        }
    }

    private void drawMagnifier(Graphics2D g2, int cx, int cy, int r, Color c) {
        Graphics2D mg = (Graphics2D) g2.create();
        mg.translate(cx, cy);
        mg.rotate(Math.sin(phase * 0.45f) * 0.08);
        mg.setColor(c);
        mg.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        mg.drawOval(-r / 2, -r / 2, r, r);
        mg.setStroke(new BasicStroke(1.6f));
        mg.drawOval(-r / 2 + 7, -r / 2 + 7, r - 14, r - 14);
        mg.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        mg.drawLine(r / 3, r / 3, r / 2 + 30, r / 2 + 30);
        mg.dispose();
    }
}
