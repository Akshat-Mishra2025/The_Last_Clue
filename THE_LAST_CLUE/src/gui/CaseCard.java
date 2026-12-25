package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import model.Case;
import model.Difficulty;

/**
 * Image-based rounded case card with procedurally generated noir thumbnail,
 * difficulty badge, monospaced case number, description preview, status indicators
 * (open, completed, locked), selection border, and smooth hover glow animation.
 */
public class CaseCard extends JPanel {
    private final Case theCase;
    private boolean selected = false;
    private boolean completed = false;
    private boolean locked = false;
    private boolean hovered = false;
    private float hoverAmt = 0f;
    private Timer anim;

    public CaseCard(Case theCase, boolean completed, boolean locked, Runnable onSelect, Runnable onOpen) {
        super(new BorderLayout(14, 0));
        this.theCase = theCase;
        this.completed = completed;
        this.locked = locked;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        setCursor(locked ? Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR) : Theme.handCursor());
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));
        setPreferredSize(new Dimension(560, 124));

        // Thumbnail
        JLabel thumb = new JLabel(CaseAssets.caseThumbnail(theCase, 134, 96));
        add(thumb, BorderLayout.WEST);

        // Info column
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel topMeta = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topMeta.setOpaque(false);
        topMeta.setAlignmentX(LEFT_ALIGNMENT);

        JLabel caseNum = new JLabel(String.format("CASE #%03d", theCase.getId()));
        caseNum.setFont(Theme.fontMonoBold(11));
        caseNum.setForeground(Theme.ACCENT_BRIGHT);

        Difficulty d = theCase.getDifficulty();
        Color diffColor = d == Difficulty.EASY ? Theme.SUCCESS : d == Difficulty.MEDIUM ? Theme.WARNING : Theme.ERROR;
        JLabel diffBadge = pillLabel(d.getLabel().toUpperCase(), diffColor);

        String statusTxt = locked ? "LOCKED" : completed ? "✓ SOLVED" : "OPEN FILE";
        Color statusColor = locked ? Theme.TEXT_DIM : completed ? Theme.SUCCESS : Theme.GOLD;
        JLabel statusBadge = pillLabel(statusTxt, statusColor);

        topMeta.add(caseNum);
        topMeta.add(diffBadge);
        topMeta.add(statusBadge);

        JLabel title = new JLabel(theCase.getTitle());
        title.setFont(Theme.fontHeading(19));
        title.setForeground(locked ? Theme.TEXT_DIM : Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        String story = theCase.getStory();
        if (story.length() > 108) story = story.substring(0, 105) + "...";
        JLabel desc = new JLabel("<html><body style='width:360px'>" + story + "</body></html>");
        desc.setFont(Theme.fontBody(12));
        desc.setForeground(Theme.TEXT_MUTED);
        desc.setAlignmentX(LEFT_ALIGNMENT);

        JLabel counts = new JLabel("SUSPECTS: " + theCase.getSuspects().size()
            + "   •   WITNESSES: " + theCase.getWitnesses().size()
            + "   •   CLUES: " + theCase.getEvidence().size());
        counts.setFont(Theme.fontMono(10));
        counts.setForeground(Theme.TEXT_DIM);
        counts.setAlignmentX(LEFT_ALIGNMENT);

        info.add(topMeta);
        info.add(Box.createVerticalStrut(4));
        info.add(title);
        info.add(Box.createVerticalStrut(3));
        info.add(desc);
        info.add(Box.createVerticalStrut(5));
        info.add(counts);
        add(info, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true; animate(); }
            @Override public void mouseExited(MouseEvent e) { hovered = false; animate(); }
            @Override public void mouseClicked(MouseEvent e) {
                if (onSelect != null) onSelect.run();
                if (e.getClickCount() == 2 && !locked && onOpen != null) onOpen.run();
            }
        });
    }

    private JLabel pillLabel(String txt, Color c) {
        JLabel l = new JLabel(" " + txt + " ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.setupQuality(g2);
                g2.setColor(Theme.alpha(c, 36));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.setColor(Theme.alpha(c, 150));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(Theme.fontMonoBold(9));
        l.setForeground(c);
        return l;
    }

    public Case getCase() { return theCase; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; repaint(); }
    public void setCompleted(boolean completed) { this.completed = completed; repaint(); }
    public void setLocked(boolean locked) { this.locked = locked; repaint(); }

    private void animate() {
        if (!Theme.isAnimationsEnabled()) { hoverAmt = hovered ? 1f : 0f; repaint(); return; }
        if (anim != null && anim.isRunning()) return;
        anim = new Timer(16, e -> {
            float target = hovered ? 1f : 0f;
            hoverAmt += (target - hoverAmt) * 0.24f;
            if (Math.abs(target - hoverAmt) < 0.02f) { hoverAmt = target; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        anim.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        int lift = Math.round(hoverAmt * 2f);

        if (selected || hoverAmt > 0.05f) {
            Color glow = selected ? Theme.ACCENT_BRIGHT : (completed ? Theme.SUCCESS : Theme.GOLD);
            g2.setColor(Theme.alpha(glow, (int) (selected ? 62 : 36 * hoverAmt)));
            g2.setStroke(new BasicStroke(4.5f));
            g2.drawRoundRect(3, 3, w - 7, h - 7, Theme.RADIUS_LG, Theme.RADIUS_LG);
        }

        Color cTop = Theme.interpolate(Theme.PANEL, Theme.PANEL_ELEVATED, Math.max(hoverAmt, selected ? 0.85f : 0f));
        Color cBot = Theme.darken(cTop, 0.08f);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, locked ? 0.62f : 0.96f));
        g2.setPaint(new GradientPaint(0, 0, cTop, 0, h, cBot));
        g2.fillRoundRect(3, 3 - lift / 2, w - 6, h - 6, Theme.RADIUS_LG, Theme.RADIUS_LG);
        g2.setComposite(AlphaComposite.SrcOver);

        Color border = selected ? Theme.ACCENT_BRIGHT
                     : completed ? Theme.alpha(Theme.SUCCESS, 150)
                     : Theme.interpolate(Theme.BORDER, Theme.GOLD, hoverAmt);
        g2.setColor(border);
        g2.setStroke(new BasicStroke(selected ? Theme.BORDER_MED : Theme.BORDER_THIN));
        g2.drawRoundRect(3, 3 - lift / 2, w - 6, h - 6, Theme.RADIUS_LG, Theme.RADIUS_LG);

        if (selected) {
            g2.setColor(Theme.ACCENT_BRIGHT);
            g2.fillRoundRect(3, 14, 4, h - 28, 3, 3);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
