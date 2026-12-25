package gui;

import java.awt.*;
import javax.swing.*;

/**
 * Animated loading and case-opening overlay with typewriter text,
 * animated loading dots, glowing progress bar, and spinning magnifying/radar emblem.
 */
public class LoadingPanel extends JPanel {
    private String headline = "ACCESSING CASE ARCHIVE";
    private String subline = "Decrypting forensic records";
    private String typedLine = "";
    private float progress = 0f;
    private float angle = 0f;
    private int dots = 0;
    private Timer anim;
    private Timer progressTimer;

    public LoadingPanel() {
        setOpaque(false);
        setVisible(false);
        anim = new Timer(40, e -> {
            if (!isVisible()) return;
            angle += 0.10f;
            if ((int) (angle * 10) % 7 == 0) dots = (dots + 1) % 4;
            repaint();
        });
        anim.start();
    }

    public void playSequence(String title, String subtitle, int durationMs, Runnable onDone) {
        this.headline = title == null ? "LOADING" : title.toUpperCase();
        this.subline = subtitle == null ? "Preparing workspace" : subtitle;
        this.typedLine = "";
        this.progress = 0f;
        setVisible(true);
        if (progressTimer != null) progressTimer.stop();
        progressTimer = AnimationTimer.animate(durationMs, p -> {
            progress = AnimationTimer.easeInOutCubic(p);
            int chars = Math.round(this.subline.length() * Math.min(1f, p * 1.4f));
            typedLine = this.subline.substring(0, Math.min(this.subline.length(), chars));
            repaint();
        }, () -> {
            setVisible(false);
            if (onDone != null) onDone.run();
        });
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        g2.setColor(Theme.OVERLAY);
        g2.fillRect(0, 0, w, h);

        int cx = w / 2, cy = h / 2;
        int cw = Math.min(460, w - 60), ch = 220;
        g2.setColor(Theme.alpha(Theme.PANEL_ELEVATED, 245));
        g2.fillRoundRect(cx - cw / 2, cy - ch / 2, cw, ch, Theme.RADIUS_XL, Theme.RADIUS_XL);
        g2.setColor(Theme.alpha(Theme.GOLD, 160));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(cx - cw / 2, cy - ch / 2, cw, ch, Theme.RADIUS_XL, Theme.RADIUS_XL);

        // Spinning radar / magnifier emblem
        int er = 26;
        int ey = cy - 48;
        g2.setColor(Theme.alpha(Theme.BORDER, 180));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(cx - er, ey - er, er * 2, er * 2);
        g2.setColor(Theme.ACCENT_BRIGHT);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int deg = (int) Math.toDegrees(angle);
        g2.drawArc(cx - er, ey - er, er * 2, er * 2, deg, 110);
        g2.setColor(Theme.GOLD);
        g2.drawArc(cx - 14, ey - 14, 28, 28, -deg * 2, 160);

        // Headline
        g2.setFont(Theme.fontMonoBold(15));
        g2.setColor(Theme.GOLD);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(headline, cx - fm.stringWidth(headline) / 2, cy + 12);

        // Typewriter subtitle + loading dots
        String dotStr = dots == 0 ? "" : dots == 1 ? "." : dots == 2 ? ".." : "...";
        String sub = typedLine + dotStr;
        g2.setFont(Theme.fontBody(13));
        g2.setColor(Theme.TEXT_MUTED);
        FontMetrics sfm = g2.getFontMetrics();
        g2.drawString(sub, cx - sfm.stringWidth(sub) / 2, cy + 36);

        // Glowing progress bar
        int bw = cw - 80;
        int bx = cx - bw / 2;
        int by = cy + 60;
        g2.setColor(Theme.alpha(Theme.BORDER, 150));
        g2.fillRoundRect(bx, by, bw, 8, 8, 8);
        int fillW = Math.max(8, Math.round(bw * progress));
        g2.setColor(Theme.alpha(Theme.ACCENT_BRIGHT, 70));
        g2.fillRoundRect(bx - 2, by - 2, fillW + 4, 12, 10, 10);
        g2.setPaint(new GradientPaint(bx, by, Theme.ACCENT, bx + bw, by, Theme.GOLD));
        g2.fillRoundRect(bx, by, fillW, 8, 8, 8);

        g2.setFont(Theme.fontMono(11));
        g2.setColor(Theme.TEXT_DIM);
        String pct = Math.round(progress * 100f) + "%";
        FontMetrics pfm = g2.getFontMetrics();
        g2.drawString(pct, cx - pfm.stringWidth(pct) / 2, by + 26);

        g2.dispose();
    }
}
