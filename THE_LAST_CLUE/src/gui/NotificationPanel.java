package gui;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.*;

/**
 * Floating toast notification overlay painted smoothly in a JLayeredPane layer.
 * Supports success, warning, error, and info notifications with animated entry,
 * countdown progress bar, and animated fade-out dismissal.
 */
public class NotificationPanel extends JPanel {
    public enum Kind { INFO, SUCCESS, WARNING, ERROR }

    private static class Toast {
        final String title;
        final String message;
        final Kind kind;
        final long createdAt;
        final long durationMs;
        Toast(String title, String message, Kind kind, long durationMs) {
            this.title = title;
            this.message = message;
            this.kind = kind;
            this.createdAt = System.currentTimeMillis();
            this.durationMs = durationMs;
        }
    }

    private final List<Toast> toasts = new ArrayList<>();
    private final Timer ticker;

    public NotificationPanel() {
        setOpaque(false);
        ticker = new Timer(30, e -> {
            if (toasts.isEmpty()) return;
            long now = System.currentTimeMillis();
            Iterator<Toast> it = toasts.iterator();
            while (it.hasNext()) {
                Toast t = it.next();
                if (now - t.createdAt >= t.durationMs + 350) it.remove();
            }
            repaint();
        });
        ticker.start();
    }

    public void push(String title, String message, Kind kind) {
        push(title, message, kind, 3400);
    }

    public void push(String title, String message, Kind kind, long durationMs) {
        if (toasts.size() >= 4) toasts.remove(0);
        toasts.add(new Toast(title, message, kind == null ? Kind.INFO : kind, Math.max(1200, durationMs)));
        repaint();
    }

    public void success(String message) { push("SUCCESS", message, Kind.SUCCESS); }
    public void warning(String message) { push("WARNING", message, Kind.WARNING); }
    public void error(String message) { push("ALERT", message, Kind.ERROR, 4200); }
    public void info(String message) { push("CASE UPDATE", message, Kind.INFO); }

    @Override protected void paintComponent(Graphics g) {
        if (toasts.isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        long now = System.currentTimeMillis();
        int w = getWidth();
        int tw = 330;
        int th = 68;
        int gap = 10;
        int baseY = 56;

        for (int i = toasts.size() - 1; i >= 0; i--) {
            Toast t = toasts.get(i);
            long age = now - t.createdAt;
            float inT = AnimationTimer.easeOutCubic(Math.min(1f, age / 240f));
            float outT = age > t.durationMs ? Math.max(0f, 1f - (age - t.durationMs) / 300f) : 1f;
            float alpha = Math.min(inT, outT);
            int slideX = Math.round((1f - inT) * 40f);
            int x = w - tw - 20 + slideX;
            int y = baseY + (toasts.size() - 1 - i) * (th + gap);

            Color accent;
            String icon;
            switch (t.kind) {
                case SUCCESS: accent = Theme.SUCCESS; icon = "✓"; break;
                case WARNING: accent = Theme.WARNING; icon = "!"; break;
                case ERROR:   accent = Theme.ERROR;   icon = "✕"; break;
                default:      accent = Theme.INFO;    icon = "i"; break;
            }

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
            // Drop shadow
            g2.setColor(Theme.alpha(Color.BLACK, 110));
            g2.fillRoundRect(x + 2, y + 4, tw, th, Theme.RADIUS_MD, Theme.RADIUS_MD);
            // Body
            g2.setColor(Theme.alpha(Theme.PANEL_ELEVATED, 245));
            g2.fillRoundRect(x, y, tw, th, Theme.RADIUS_MD, Theme.RADIUS_MD);
            // Accent left strip
            g2.setColor(accent);
            g2.fillRoundRect(x, y, 5, th, 4, 4);
            // Border
            g2.setColor(Theme.alpha(accent, 145));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, tw, th, Theme.RADIUS_MD, Theme.RADIUS_MD);

            // Icon circle
            g2.setColor(Theme.alpha(accent, 50));
            g2.fillOval(x + 14, y + 18, 28, 28);
            g2.setColor(accent);
            g2.setFont(Theme.fontMonoBold(14));
            FontMetrics ifm = g2.getFontMetrics();
            g2.drawString(icon, x + 28 - ifm.stringWidth(icon) / 2, y + 37);

            // Title & message
            g2.setColor(accent);
            g2.setFont(Theme.fontMonoBold(10));
            g2.drawString(t.title, x + 52, y + 24);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.fontBody(12));
            String msg = t.message == null ? "" : t.message;
            if (msg.length() > 42) msg = msg.substring(0, 39) + "...";
            g2.drawString(msg, x + 52, y + 44);

            // Countdown progress bar
            float remain = Math.max(0f, 1f - (float) age / t.durationMs);
            int barW = Math.round((tw - 14) * remain);
            g2.setColor(Theme.alpha(accent, 190));
            g2.fillRoundRect(x + 7, y + th - 5, barW, 3, 2, 2);
        }
        g2.dispose();
    }
}
