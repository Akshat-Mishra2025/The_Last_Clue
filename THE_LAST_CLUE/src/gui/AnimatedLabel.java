package gui;

import java.awt.*;
import javax.swing.*;

/**
 * Animated label supporting typewriter text reveal, fade-in entrance,
 * animated numeric counting, glowing pulse text, and blinking status dot.
 */
public class AnimatedLabel extends JLabel {
    private float opacity = 1f;
    private boolean blinkingDot = false;
    private Color dotColor = Theme.SUCCESS;
    private boolean pulsing = false;
    private float pulsePhase = 0f;
    private Timer typeTimer;
    private Timer countTimer;
    private Timer pulseTimer;

    public AnimatedLabel(String text) { super(text); }
    public AnimatedLabel(String text, Font font, Color color) {
        super(text);
        setFont(font);
        setForeground(color);
    }

    public void setOpacity(float alpha) {
        this.opacity = Math.max(0f, Math.min(1f, alpha));
        repaint();
    }

    public void fadeIn(int durationMs) {
        opacity = 0f;
        AnimationTimer.animate(durationMs, p -> {
            opacity = AnimationTimer.easeOutCubic(p);
            repaint();
        });
    }

    public void setTypewriter(String fullText, int msPerChar) {
        if (typeTimer != null) typeTimer.stop();
        if (fullText == null) { setText(""); return; }
        if (!Theme.isAnimationsEnabled() || msPerChar <= 0) { setText(fullText); return; }
        setText("");
        final int[] idx = {0};
        typeTimer = new Timer(msPerChar, e -> {
            idx[0]++;
            if (idx[0] >= fullText.length()) {
                setText(fullText);
                ((Timer) e.getSource()).stop();
            } else {
                setText(fullText.substring(0, idx[0]));
            }
        });
        typeTimer.start();
    }

    public void animateNumber(int from, int to, String prefix, String suffix, int durationMs) {
        if (countTimer != null) countTimer.stop();
        countTimer = AnimationTimer.animate(durationMs, p -> {
            int val = AnimationTimer.lerpInt(from, to, AnimationTimer.easeOutCubic(p));
            setText((prefix == null ? "" : prefix) + val + (suffix == null ? "" : suffix));
        });
    }

    public void setBlinkingDot(boolean enabled, Color color) {
        this.blinkingDot = enabled;
        this.dotColor = color;
        if (enabled) ensurePulseTimer();
        repaint();
    }

    public void setPulsing(boolean pulsing) {
        this.pulsing = pulsing;
        if (pulsing) ensurePulseTimer();
        repaint();
    }

    private void ensurePulseTimer() {
        if (pulseTimer != null && pulseTimer.isRunning()) return;
        pulseTimer = new Timer(40, e -> {
            if (!isShowing()) return;
            pulsePhase = AnimationTimer.pulse(System.currentTimeMillis(), 1400f);
            repaint();
        });
        pulseTimer.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        float a = opacity;
        if (pulsing) a *= (0.65f + 0.35f * pulsePhase);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, a))));
        if (blinkingDot) {
            int cy = getHeight() / 2;
            g2.setColor(Theme.alpha(dotColor, 80 + (int) (140 * pulsePhase)));
            g2.fillOval(0, cy - 6, 12, 12);
            g2.setColor(dotColor);
            g2.fillOval(2, cy - 4, 8, 8);
            g2.translate(16, 0);
        }
        super.paintComponent(g2);
        g2.dispose();
    }
}
