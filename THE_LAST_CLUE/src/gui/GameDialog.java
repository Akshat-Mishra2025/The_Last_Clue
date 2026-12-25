package gui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/**
 * Custom dark-themed undecorated animated modal dialog supporting info, warning,
 * error, and confirmation variants with custom icons, styled titles, fade-in/out, and GameButtons.
 */
public class GameDialog extends JDialog {
    public enum Type { INFO, SUCCESS, WARNING, ERROR, CONFIRM }

    private boolean confirmed = false;

    private GameDialog(Window owner, String title, String message, Type type, String okLabel, String cancelLabel) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        Color accent;
        String glyph;
        switch (type) {
            case SUCCESS: accent = Theme.SUCCESS; glyph = "✓"; break;
            case WARNING: accent = Theme.WARNING; glyph = "!"; break;
            case ERROR:   accent = Theme.ERROR;   glyph = "✕"; break;
            case CONFIRM: accent = Theme.GOLD;    glyph = "?"; break;
            default:      accent = Theme.INFO;    glyph = "i"; break;
        }

        GamePanel card = new GamePanel(new BorderLayout(14, 14));
        card.setRadius(Theme.RADIUS_XL);
        card.setBgAlpha(0.98f);
        card.setBorderStyle(Theme.alpha(accent, 190), Theme.BORDER_MED);
        card.setGlowColor(accent);
        card.setTopAccentLine(true);
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        card.setPreferredSize(new Dimension(440, 210));

        // Header with icon
        JPanel top = new JPanel(new BorderLayout(14, 0));
        top.setOpaque(false);
        JComponent iconComp = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(44, 44); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.setupQuality(g2);
                g2.setColor(Theme.alpha(accent, 44));
                g2.fillOval(2, 2, 40, 40);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(2, 2, 40, 40);
                g2.setFont(Theme.fontMonoBold(20));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(glyph, 22 - fm.stringWidth(glyph) / 2, 22 + fm.getAscent() / 3);
                g2.dispose();
            }
        };
        JPanel titleWrap = new JPanel(new GridLayout(2, 1, 0, 2));
        titleWrap.setOpaque(false);
        JLabel cap = Theme.caption(type.name());
        cap.setForeground(accent);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.fontHeading(20));
        titleLbl.setForeground(Theme.TEXT);
        titleWrap.add(cap);
        titleWrap.add(titleLbl);
        top.add(iconComp, BorderLayout.WEST);
        top.add(titleWrap, BorderLayout.CENTER);

        // Message body
        JLabel msgLbl = new JLabel("<html><body style='width:350px'>" + escapeHtml(message) + "</body></html>");
        msgLbl.setFont(Theme.fontBody(13));
        msgLbl.setForeground(Theme.TEXT_MUTED);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        if (cancelLabel != null) {
            GameButton cancel = new GameButton(cancelLabel, GameButton.Style.SECONDARY);
            cancel.addActionListener(e -> closeAnimated(false));
            btns.add(cancel);
        }
        GameButton ok = new GameButton(okLabel, type == Type.ERROR || type == Type.CONFIRM ? GameButton.Style.DANGER : GameButton.Style.PRIMARY);
        ok.addActionListener(e -> closeAnimated(true));
        btns.add(ok);

        card.add(top, BorderLayout.NORTH);
        card.add(msgLbl, BorderLayout.CENTER);
        card.add(btns, BorderLayout.SOUTH);

        setContentPane(card);
        pack();
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), Theme.RADIUS_XL, Theme.RADIUS_XL));
        setLocationRelativeTo(owner);

        // Fade-in animation if window translucency is supported
        try {
            if (Theme.isAnimationsEnabled()) {
                setOpacity(0f);
                AnimationTimer.animate(200, p -> {
                    try { setOpacity(AnimationTimer.easeOutCubic(p)); } catch (Exception ignored) { }
                });
            }
        } catch (Exception ignored) { }

        getRootPane().registerKeyboardAction(e -> closeAnimated(false),
            KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(ok);
    }

    private void closeAnimated(boolean result) {
        this.confirmed = result;
        try {
            if (Theme.isAnimationsEnabled()) {
                AnimationTimer.animate(150, p -> {
                    try { setOpacity(Math.max(0f, 1f - p)); } catch (Exception ignored) { }
                }, this::dispose);
                return;
            }
        } catch (Exception ignored) { }
        dispose();
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    public static void info(Component parent, String title, String message) {
        new GameDialog(SwingUtilities.getWindowAncestor(parent), title, message, Type.INFO, "Understood", null).setVisible(true);
    }

    public static void success(Component parent, String title, String message) {
        new GameDialog(SwingUtilities.getWindowAncestor(parent), title, message, Type.SUCCESS, "Continue", null).setVisible(true);
    }

    public static void warning(Component parent, String title, String message) {
        new GameDialog(SwingUtilities.getWindowAncestor(parent), title, message, Type.WARNING, "Got It", null).setVisible(true);
    }

    public static void error(Component parent, String title, String message) {
        new GameDialog(SwingUtilities.getWindowAncestor(parent), title, message, Type.ERROR, "Close", null).setVisible(true);
    }

    public static boolean confirm(Component parent, String title, String message, String confirmText, String cancelText) {
        GameDialog d = new GameDialog(SwingUtilities.getWindowAncestor(parent), title, message, Type.CONFIRM, confirmText, cancelText);
        d.setVisible(true);
        return d.confirmed;
    }
}
