package gui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/**
 * Animated screen container supporting smooth fade, slide, and crossfade
 * transitions between panels using offscreen BufferedImage snapshots.
 */
public class TransitionPanel extends JPanel {
    public enum Effect { CROSSFADE, SLIDE_LEFT, SLIDE_RIGHT, FADE }

    private final CardLayout cards = new CardLayout();
    private final JPanel container = new JPanel(cards);
    private BufferedImage prevSnapshot;
    private float progress = 1f;
    private Effect effect = Effect.CROSSFADE;
    private Timer anim;

    public TransitionPanel() {
        super(new BorderLayout());
        setOpaque(false);
        container.setOpaque(false);
        add(container, BorderLayout.CENTER);
    }

    public void addScreen(String name, JPanel panel) {
        container.add(panel, name);
    }

    public void showScreen(String name, Effect effect) {
        if (!Theme.isAnimationsEnabled() || getWidth() <= 0 || getHeight() <= 0) {
            cards.show(container, name);
            revalidate();
            repaint();
            return;
        }
        try {
            prevSnapshot = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = prevSnapshot.createGraphics();
            container.paint(g);
            g.dispose();
        } catch (Exception ex) {
            prevSnapshot = null;
        }
        cards.show(container, name);
        revalidate();
        this.effect = effect != null ? effect : Effect.CROSSFADE;
        this.progress = 0f;
        if (anim != null) anim.stop();
        container.setVisible(false);
        anim = AnimationTimer.animate(260, p -> {
            progress = AnimationTimer.easeOutCubic(p);
            repaint();
        }, () -> {
            prevSnapshot = null;
            progress = 1f;
            container.setVisible(true);
            repaint();
        });
    }

    @Override protected void paintChildren(Graphics g) {
        if (prevSnapshot != null && progress < 1f) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.setupQuality(g2);
            int w = getWidth(), h = getHeight();
            BufferedImage nextSnap = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
            Graphics2D ng = nextSnap.createGraphics();
            boolean oldVis = container.isVisible();
            container.setVisible(true);
            container.paint(ng);
            container.setVisible(oldVis);
            ng.dispose();

            if (effect == Effect.SLIDE_LEFT) {
                int shift = Math.round(w * progress);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - progress * 0.4f));
                g2.drawImage(prevSnapshot, -shift / 3, 0, null);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, progress));
                g2.drawImage(nextSnap, w - shift, 0, null);
            } else if (effect == Effect.SLIDE_RIGHT) {
                int shift = Math.round(w * progress);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - progress * 0.4f));
                g2.drawImage(prevSnapshot, shift / 3, 0, null);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, progress));
                g2.drawImage(nextSnap, -(w - shift), 0, null);
            } else {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - progress));
                g2.drawImage(prevSnapshot, 0, 0, null);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, progress));
                g2.drawImage(nextSnap, 0, 0, null);
            }
            g2.dispose();
        } else {
            super.paintChildren(g);
        }
    }
}
