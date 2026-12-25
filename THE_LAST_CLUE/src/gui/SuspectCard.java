package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import model.Suspect;

/**
 * Custom suspect profile card featuring procedural noir portrait, name, occupation,
 * alibi, motive indicator, animated suspicion percentage meter, status indicator, and selection glow.
 */
public class SuspectCard extends JPanel {
    private final Suspect suspect;
    private final int suspicionTarget;
    private float suspicionDisplay = 0f;
    private boolean selected = false;
    private boolean questioned = false;
    private boolean hovered = false;
    private float hoverAmt = 0f;
    private Timer anim;

    public SuspectCard(Suspect suspect, int suspicionPct, boolean questioned, Runnable onClick) {
        super(new BorderLayout(12, 0));
        this.suspect = suspect;
        this.suspicionTarget = Math.max(0, Math.min(100, suspicionPct));
        this.questioned = questioned;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        setCursor(Theme.handCursor());
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));
        setPreferredSize(new Dimension(340, 124));

        JLabel portrait = new JLabel(CaseAssets.portrait(suspect.getName(), 68, true));
        add(portrait, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel head = new JPanel(new BorderLayout(6, 0));
        head.setOpaque(false);
        head.setAlignmentX(LEFT_ALIGNMENT);
        JLabel nameLbl = new JLabel(CaseAssets.cleanName(suspect.getName()));
        nameLbl.setFont(Theme.fontHeading(16));
        nameLbl.setForeground(Theme.TEXT);
        JLabel status = new JLabel(questioned ? "INTERVIEWED" : "UNQUESTIONED");
        status.setFont(Theme.fontMonoBold(9));
        status.setForeground(questioned ? Theme.SUCCESS : Theme.WARNING);
        head.add(nameLbl, BorderLayout.WEST);
        head.add(status, BorderLayout.EAST);

        JLabel occ = new JLabel("ROLE: " + CaseAssets.extractOccupation(suspect.getName()).toUpperCase());
        occ.setFont(Theme.fontMonoBold(10));
        occ.setForeground(Theme.GOLD);
        occ.setAlignmentX(LEFT_ALIGNMENT);

        String alibi = suspect.getAlibi();
        if (alibi.length() > 64) alibi = alibi.substring(0, 61) + "...";
        JLabel alibiLbl = new JLabel("Alibi: " + alibi);
        alibiLbl.setFont(Theme.fontBody(11));
        alibiLbl.setForeground(Theme.TEXT_MUTED);
        alibiLbl.setAlignmentX(LEFT_ALIGNMENT);

        JComponent meter = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(180, 22); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.setupQuality(g2);
                int w = getWidth();
                Color mc = suspicionDisplay >= 65 ? Theme.ERROR : suspicionDisplay >= 40 ? Theme.WARNING : Theme.SUCCESS;
                g2.setFont(Theme.fontMonoBold(9));
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("SUSPICION", 0, 9);
                String pct = Math.round(suspicionDisplay) + "%";
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(mc);
                g2.drawString(pct, w - fm.stringWidth(pct), 9);

                g2.setColor(Theme.alpha(Theme.BORDER, 150));
                g2.fillRoundRect(0, 13, w, 6, 6, 6);
                int fw = Math.round(w * (suspicionDisplay / 100f));
                g2.setPaint(new GradientPaint(0, 13, Theme.darken(mc, 0.15f), fw, 13, mc));
                g2.fillRoundRect(0, 13, Math.max(4, fw), 6, 6, 6);
                g2.dispose();
            }
        };
        meter.setAlignmentX(LEFT_ALIGNMENT);

        info.add(head);
        info.add(Box.createVerticalStrut(2));
        info.add(occ);
        info.add(Box.createVerticalStrut(3));
        info.add(alibiLbl);
        info.add(Box.createVerticalStrut(6));
        info.add(meter);
        add(info, BorderLayout.CENTER);

        AnimationTimer.animate(700, p -> {
            suspicionDisplay = suspicionTarget * AnimationTimer.easeOutCubic(p);
            meter.repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true; animateHover(); }
            @Override public void mouseExited(MouseEvent e) { hovered = false; animateHover(); }
            @Override public void mouseClicked(MouseEvent e) { if (onClick != null) onClick.run(); }
        });
    }

    public Suspect getSuspect() { return suspect; }
    public int getSuspicionTarget() { return suspicionTarget; }
    public void setSelected(boolean selected) { this.selected = selected; repaint(); }

    private void animateHover() {
        if (!Theme.isAnimationsEnabled()) { hoverAmt = hovered ? 1f : 0f; repaint(); return; }
        if (anim != null && anim.isRunning()) return;
        anim = new Timer(16, e -> {
            float t = hovered ? 1f : 0f;
            hoverAmt += (t - hoverAmt) * 0.25f;
            if (Math.abs(t - hoverAmt) < 0.02f) { hoverAmt = t; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        anim.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        Color hi = suspicionTarget >= 65 ? Theme.ACCENT_BRIGHT : Theme.GOLD;
        if (selected || hoverAmt > 0.05f) {
            g2.setColor(Theme.alpha(hi, (int) (selected ? 68 : 35 * hoverAmt)));
            g2.setStroke(new BasicStroke(4f));
            g2.drawRoundRect(3, 3, w - 7, h - 7, Theme.RADIUS_LG, Theme.RADIUS_LG);
        }
        Color top = Theme.interpolate(Theme.PANEL, Theme.PANEL_ELEVATED, Math.max(hoverAmt, selected ? 0.9f : 0f));
        g2.setPaint(new GradientPaint(0, 0, top, 0, h, Theme.darken(top, 0.08f)));
        g2.fillRoundRect(3, 3, w - 6, h - 6, Theme.RADIUS_LG, Theme.RADIUS_LG);
        g2.setColor(selected ? hi : Theme.interpolate(Theme.BORDER, Theme.GOLD, hoverAmt));
        g2.setStroke(new BasicStroke(selected ? Theme.BORDER_MED : Theme.BORDER_THIN));
        g2.drawRoundRect(3, 3, w - 6, h - 6, Theme.RADIUS_LG, Theme.RADIUS_LG);
        g2.dispose();
        super.paintComponent(g);
    }
}
