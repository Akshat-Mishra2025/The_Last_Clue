package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import model.Evidence;
import model.EvidenceType;

/**
 * Custom evidence card displaying procedural evidence photograph ImageIcon,
 * evidence number label, type indicator, description, analysed checkmark,
 * unanalysed highlight, glow, selection and discovery pulse animation.
 */
public class EvidenceCard extends JPanel {
    private final Evidence evidence;
    private final int number;
    private boolean analysed;
    private boolean selected;
    private boolean hovered;
    private float hoverAmt = 0f;
    private float discoverGlow = 0f;
    private Timer hoverTimer;

    public EvidenceCard(int number, Evidence evidence, boolean analysed, Runnable onClick) {
        super(new BorderLayout(12, 0));
        this.number = number;
        this.evidence = evidence;
        this.analysed = analysed;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        setCursor(Theme.magnifierCursor());
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        setPreferredSize(new Dimension(320, 88));

        JLabel photo = new JLabel(CaseAssets.evidencePhoto(evidence, 72, 62, analysed));
        add(photo, BorderLayout.WEST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        top.setOpaque(false);
        top.setAlignmentX(LEFT_ALIGNMENT);
        JLabel numLbl = new JLabel(String.format("EV-%02d", number));
        numLbl.setFont(Theme.fontMonoBold(10));
        numLbl.setForeground(Theme.GOLD);
        Color typeColor = evidence.getType() == EvidenceType.DIGITAL ? Theme.INFO : Theme.GOLD;
        JLabel typeLbl = new JLabel(evidence.getType().getLabel().toUpperCase());
        typeLbl.setFont(Theme.fontMonoBold(9));
        typeLbl.setForeground(typeColor);
        top.add(numLbl);
        top.add(new JLabel("•") {{ setForeground(Theme.TEXT_DIM); }});
        top.add(typeLbl);

        JLabel title = new JLabel(evidence.getTitle());
        title.setFont(Theme.fontBodyBold(13));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        String preview = analysed ? evidence.getFinding() : "Unanalysed — click to examine forensic trace.";
        if (preview.length() > 62) preview = preview.substring(0, 59) + "...";
        JLabel desc = new JLabel(preview);
        desc.setFont(Theme.fontBody(11));
        desc.setForeground(analysed ? Theme.TEXT_MUTED : Theme.WARNING);
        desc.setAlignmentX(LEFT_ALIGNMENT);

        center.add(top);
        center.add(Box.createVerticalStrut(3));
        center.add(title);
        center.add(Box.createVerticalStrut(3));
        center.add(desc);
        add(center, BorderLayout.CENTER);

        JLabel check = new JLabel(analysed ? "✓" : "●");
        check.setFont(Theme.fontMonoBold(analysed ? 16 : 11));
        check.setForeground(analysed ? Theme.SUCCESS : Theme.WARNING);
        add(check, BorderLayout.EAST);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true; animateHover(); }
            @Override public void mouseExited(MouseEvent e) { hovered = false; animateHover(); }
            @Override public void mouseClicked(MouseEvent e) { if (onClick != null) onClick.run(); }
        });
    }

    public Evidence getEvidence() { return evidence; }
    public int getNumber() { return number; }
    public void setSelected(boolean selected) { this.selected = selected; repaint(); }

    public void triggerDiscoveryAnimation() {
        this.analysed = true;
        AnimationTimer.animate(750, p -> {
            discoverGlow = (float) Math.sin(p * Math.PI);
            repaint();
        });
    }

    private void animateHover() {
        if (!Theme.isAnimationsEnabled()) { hoverAmt = hovered ? 1f : 0f; repaint(); return; }
        if (hoverTimer != null && hoverTimer.isRunning()) return;
        hoverTimer = new Timer(16, e -> {
            float t = hovered ? 1f : 0f;
            hoverAmt += (t - hoverAmt) * 0.25f;
            if (Math.abs(t - hoverAmt) < 0.02f) { hoverAmt = t; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        hoverTimer.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();

        Color accent = analysed ? Theme.SUCCESS : Theme.GOLD;
        if (selected || discoverGlow > 0.02f || hoverAmt > 0.05f) {
            float ga = Math.max(discoverGlow, selected ? 0.85f : hoverAmt * 0.45f);
            g2.setColor(Theme.alpha(selected ? Theme.ACCENT_BRIGHT : accent, (int) (75 * ga)));
            g2.setStroke(new BasicStroke(4f));
            g2.drawRoundRect(3, 3, w - 7, h - 7, Theme.RADIUS_MD, Theme.RADIUS_MD);
        }

        Color bgTop = Theme.interpolate(Theme.PANEL, Theme.PANEL_ELEVATED, Math.max(hoverAmt, selected ? 0.9f : 0f));
        g2.setPaint(new GradientPaint(0, 0, bgTop, 0, h, Theme.darken(bgTop, 0.08f)));
        g2.fillRoundRect(3, 3, w - 6, h - 6, Theme.RADIUS_MD, Theme.RADIUS_MD);

        Color border = selected ? Theme.ACCENT_BRIGHT
                     : analysed ? Theme.alpha(Theme.SUCCESS, 140)
                     : Theme.interpolate(Theme.alpha(Theme.WARNING, 120), Theme.GOLD, hoverAmt);
        g2.setColor(border);
        g2.setStroke(new BasicStroke(selected ? Theme.BORDER_MED : Theme.BORDER_THIN));
        g2.drawRoundRect(3, 3, w - 6, h - 6, Theme.RADIUS_MD, Theme.RADIUS_MD);
        g2.dispose();
        super.paintComponent(g);
    }
}
