package gui;

import java.awt.*;
import java.awt.geom.GeneralPath;
import javax.swing.*;

/**
 * Detective rank progression system and custom Graphics2D rank badge renderer:
 * Rookie Detective, Investigator, Senior Detective, Elite Detective, Master Detective.
 */
public class RankBadge extends JPanel {
    public enum Rank {
        ROOKIE("Rookie Detective", 0, new Color(156, 152, 142)),
        INVESTIGATOR("Investigator", 100, new Color(84, 168, 224)),
        SENIOR("Senior Detective", 250, new Color(62, 188, 128)),
        ELITE("Elite Detective", 450, new Color(214, 174, 92)),
        MASTER("Master Detective", 700, new Color(235, 86, 92));

        private final String title;
        private final int minScore;
        private final Color color;
        Rank(String title, int minScore, Color color) { this.title = title; this.minScore = minScore; this.color = color; }
        public String getTitle() { return title; }
        public int getMinScore() { return minScore; }
        public Color getColor() { return color; }
    }

    private Rank rank;
    private float reveal = 1f;
    private float glowPulse = 0f;
    private Timer pulseTimer;

    public RankBadge(Rank rank) {
        this.rank = rank == null ? Rank.ROOKIE : rank;
        setOpaque(false);
        setPreferredSize(new Dimension(210, 62));
        pulseTimer = new Timer(45, e -> {
            if (!isShowing() || !Theme.isAnimationsEnabled()) return;
            glowPulse = AnimationTimer.pulse(System.currentTimeMillis(), 2200f);
            repaint();
        });
        pulseTimer.start();
    }

    public static Rank rankForScore(int totalScore) {
        Rank best = Rank.ROOKIE;
        for (Rank r : Rank.values()) {
            if (totalScore >= r.minScore) best = r;
        }
        return best;
    }

    public void setRank(Rank rank, boolean animateReveal) {
        this.rank = rank == null ? Rank.ROOKIE : rank;
        if (animateReveal && Theme.isAnimationsEnabled()) {
            reveal = 0f;
            AnimationTimer.animate(650, p -> {
                reveal = AnimationTimer.easeOutBack(p);
                repaint();
            });
        } else {
            reveal = 1f;
            repaint();
        }
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        float scale = 0.72f + 0.28f * reveal;
        g2.translate(w / 2.0, h / 2.0);
        g2.scale(scale, scale);
        g2.translate(-w / 2.0, -h / 2.0);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, reveal))));

        Color c = rank.getColor();
        g2.setColor(Theme.alpha(c, 28 + (int) (18 * glowPulse)));
        g2.fillRoundRect(2, 4, w - 4, h - 8, Theme.RADIUS_LG, Theme.RADIUS_LG);
        g2.setColor(Theme.alpha(c, 165));
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawRoundRect(2, 4, w - 4, h - 8, Theme.RADIUS_LG, Theme.RADIUS_LG);

        // Shield emblem
        int cx = 30, cy = h / 2;
        GeneralPath shield = new GeneralPath();
        shield.moveTo(cx, cy - 16);
        shield.lineTo(cx + 13, cy - 10);
        shield.lineTo(cx + 11, cy + 5);
        shield.lineTo(cx, cy + 16);
        shield.lineTo(cx - 11, cy + 5);
        shield.lineTo(cx - 13, cy - 10);
        shield.closePath();
        g2.setPaint(new GradientPaint(cx - 12, cy - 14, Theme.brighten(c, 0.25f), cx + 12, cy + 14, Theme.darken(c, 0.2f)));
        g2.fill(shield);
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.fontMonoBold(13));
        g2.drawString("★", cx - 5, cy + 5);

        g2.setFont(Theme.fontMonoBold(9));
        g2.setColor(Theme.GOLD);
        g2.drawString("RANK CLASSIFICATION", 54, h / 2 - 6);
        g2.setFont(Theme.fontHeading(16));
        g2.setColor(Theme.TEXT);
        g2.drawString(rank.getTitle(), 54, h / 2 + 14);
        g2.dispose();
    }
}
