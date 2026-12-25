package gui;

import java.awt.*;
import java.awt.geom.Arc2D;
import javax.swing.*;

/**
 * Illustrated empty-state panel used when case history is empty or a search returns no results.
 */
public class EmptyStatePanel extends JPanel {
    private final String title;
    private final String message;
    private final String kind; // "folder", "search", "history"

    public EmptyStatePanel(String kind, String title, String message) {
        super(new GridBagLayout());
        this.kind = kind == null ? "folder" : kind;
        this.title = title;
        this.message = message;
        setOpaque(false);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JComponent art = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(120, 100); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.setupQuality(g2);
                int cx = getWidth() / 2, cy = getHeight() / 2;
                g2.setColor(Theme.alpha(Theme.GOLD, 28));
                g2.fillOval(cx - 42, cy - 42, 84, 84);
                g2.setColor(Theme.alpha(Theme.BORDER_STRONG, 180));
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4f, 4f}, 0f));
                g2.drawOval(cx - 42, cy - 42, 84, 84);

                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Theme.GOLD);
                if ("search".equals(EmptyStatePanel.this.kind)) {
                    g2.drawOval(cx - 18, cy - 20, 30, 30);
                    g2.drawLine(cx + 8, cy + 6, cx + 22, cy + 20);
                    g2.setColor(Theme.ACCENT_BRIGHT);
                    g2.drawLine(cx - 9, cy - 11, cx + 3, cy + 1);
                    g2.drawLine(cx + 3, cy - 11, cx - 9, cy + 1);
                } else {
                    g2.drawRoundRect(cx - 26, cy - 18, 52, 38, 6, 6);
                    g2.drawLine(cx - 26, cy - 8, cx + 26, cy - 8);
                    g2.draw(new Arc2D.Float(cx - 10, cy - 25, 20, 14, 0, 180, Arc2D.OPEN));
                    g2.setColor(Theme.ACCENT_BRIGHT);
                    g2.drawLine(cx - 14, cy + 2, cx + 14, cy + 2);
                    g2.drawLine(cx - 14, cy + 10, cx + 6, cy + 10);
                }
                g2.dispose();
            }
        };
        art.setAlignmentX(CENTER_ALIGNMENT);
        JLabel t = new JLabel(title);
        t.setFont(Theme.fontHeading(18));
        t.setForeground(Theme.TEXT);
        t.setAlignmentX(CENTER_ALIGNMENT);

        JLabel m = new JLabel(message);
        m.setFont(Theme.fontBody(13));
        m.setForeground(Theme.TEXT_MUTED);
        m.setAlignmentX(CENTER_ALIGNMENT);

        content.add(art);
        content.add(Box.createVerticalStrut(10));
        content.add(t);
        content.add(Box.createVerticalStrut(4));
        content.add(m);
        add(content);
    }

    public String getTitleText() { return title; }
    public String getMessageText() { return message; }
}
