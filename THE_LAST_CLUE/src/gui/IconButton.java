package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Compact rounded vector-icon button for custom title bar controls, zoom buttons,
 * clear-search icons, and toolbar actions.
 */
public class IconButton extends JButton {
    public enum IconType {
        MINIMIZE, MAXIMIZE, CLOSE, SUN_MOON, SETTINGS, HELP, ZOOM_IN, ZOOM_OUT,
        RESET, CLEAR, MENU, FULLSCREEN, TRASH, LOCK, CHECK, PLUS
    }

    private final IconType type;
    private float hover = 0f;
    private boolean hovered = false;
    private boolean dangerHover = false;
    private Timer timer;
    private int size = 32;

    public IconButton(IconType type, String tooltip) {
        this.type = type;
        this.dangerHover = (type == IconType.CLOSE || type == IconType.TRASH);
        setToolTipText(tooltip);
        getAccessibleContext().setAccessibleName(tooltip);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Theme.handCursor());
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true; animate(); }
            @Override public void mouseExited(MouseEvent e) { hovered = false; animate(); }
        });
    }

    public IconButton setButtonSize(int px) {
        this.size = px;
        setPreferredSize(new Dimension(px, px));
        setMinimumSize(new Dimension(px, px));
        setMaximumSize(new Dimension(px, px));
        return this;
    }

    private void animate() {
        if (!Theme.isAnimationsEnabled()) { hover = hovered ? 1f : 0f; repaint(); return; }
        if (timer != null && timer.isRunning()) return;
        timer = new Timer(16, e -> {
            float target = hovered ? 1f : 0f;
            hover += (target - hover) * 0.28f;
            if (Math.abs(target - hover) < 0.02f) { hover = target; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        timer.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        int cx = w / 2, cy = h / 2;

        if (hover > 0.01f) {
            Color bg = dangerHover ? Theme.alpha(Theme.ERROR, (int) (210 * hover))
                                   : Theme.alpha(Theme.PANEL_HOVER, (int) (230 * hover));
            g2.setColor(bg);
            g2.fillRoundRect(2, 2, w - 4, h - 4, Theme.RADIUS_SM, Theme.RADIUS_SM);
        }

        Color fg = dangerHover && hover > 0.5f ? Color.WHITE
                 : Theme.interpolate(Theme.TEXT_MUTED, Theme.TEXT, hover);
        if (!isEnabled()) fg = Theme.TEXT_DIM;
        g2.setColor(fg);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case MINIMIZE:
                g2.drawLine(cx - 5, cy + 3, cx + 5, cy + 3);
                break;
            case MAXIMIZE:
            case FULLSCREEN:
                g2.drawRect(cx - 5, cy - 5, 10, 10);
                break;
            case CLOSE:
            case CLEAR:
                g2.drawLine(cx - 4, cy - 4, cx + 4, cy + 4);
                g2.drawLine(cx + 4, cy - 4, cx - 4, cy + 4);
                break;
            case SUN_MOON:
                g2.drawOval(cx - 4, cy - 4, 8, 8);
                g2.fillArc(cx - 4, cy - 4, 8, 8, 90, 180);
                break;
            case SETTINGS:
                g2.drawOval(cx - 4, cy - 4, 8, 8);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4.0;
                    int x1 = cx + (int) Math.round(Math.cos(a) * 5);
                    int y1 = cy + (int) Math.round(Math.sin(a) * 5);
                    int x2 = cx + (int) Math.round(Math.cos(a) * 7.2);
                    int y2 = cy + (int) Math.round(Math.sin(a) * 7.2);
                    g2.drawLine(x1, y1, x2, y2);
                }
                break;
            case HELP:
                g2.drawOval(cx - 6, cy - 6, 12, 12);
                g2.setFont(Theme.fontBodyBold(11));
                g2.drawString("?", cx - 3, cy + 4);
                break;
            case ZOOM_IN:
            case PLUS:
                g2.drawLine(cx - 5, cy, cx + 5, cy);
                g2.drawLine(cx, cy - 5, cx, cy + 5);
                break;
            case ZOOM_OUT:
                g2.drawLine(cx - 5, cy, cx + 5, cy);
                break;
            case RESET:
                g2.drawArc(cx - 5, cy - 5, 10, 10, 45, 290);
                g2.drawLine(cx + 3, cy - 5, cx + 6, cy - 2);
                g2.drawLine(cx + 3, cy - 5, cx + 2, cy - 1);
                break;
            case MENU:
                g2.drawLine(cx - 6, cy - 4, cx + 6, cy - 4);
                g2.drawLine(cx - 6, cy, cx + 6, cy);
                g2.drawLine(cx - 6, cy + 4, cx + 6, cy + 4);
                break;
            case TRASH:
                g2.drawLine(cx - 5, cy - 4, cx + 5, cy - 4);
                g2.drawRect(cx - 4, cy - 4, 8, 9);
                g2.drawLine(cx - 1, cy - 1, cx - 1, cy + 3);
                g2.drawLine(cx + 1, cy - 1, cx + 1, cy + 3);
                break;
            case LOCK:
                g2.drawRoundRect(cx - 5, cy - 1, 10, 7, 2, 2);
                g2.drawArc(cx - 3, cy - 6, 6, 7, 0, 180);
                break;
            case CHECK:
                g2.drawLine(cx - 5, cy, cx - 1, cy + 4);
                g2.drawLine(cx - 1, cy + 4, cx + 6, cy - 4);
                break;
        }
        g2.dispose();
    }
}
