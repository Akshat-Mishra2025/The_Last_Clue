package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Custom vertical and horizontal scrollbar UI with rounded translucent thumbs and hover glow.
 */
public class GameScrollBarUI extends BasicScrollBarUI {
    @Override protected void configureScrollBarColors() {
        thumbColor = Theme.alpha(Theme.BORDER_STRONG, 190);
        trackColor = Theme.alpha(Theme.PANEL, 90);
    }

    @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
    @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }

    private JButton zeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        g2.setColor(Theme.alpha(Theme.BG, 80));
        g2.fillRoundRect(r.x + 2, r.y + 2, Math.max(0, r.width - 4), Math.max(0, r.height - 4), 8, 8);
        g2.dispose();
    }

    @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        Color color = isDragging ? Theme.ACCENT_BRIGHT
                    : isThumbRollover() ? Theme.GOLD
                    : Theme.alpha(Theme.BORDER_STRONG, 195);
        g2.setColor(color);
        g2.fillRoundRect(r.x + 2, r.y + 2, Math.max(4, r.width - 4), Math.max(4, r.height - 4), 8, 8);
        g2.dispose();
    }

    @Override public Dimension getPreferredSize(JComponent c) {
        return scrollbar.getOrientation() == JScrollBar.VERTICAL
            ? new Dimension(10, super.getPreferredSize(c).height)
            : new Dimension(super.getPreferredSize(c).width, 10);
    }
}
