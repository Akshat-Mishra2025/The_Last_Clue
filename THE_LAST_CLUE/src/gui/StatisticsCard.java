package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Reusable dashboard statistics card with animated score/number counting,
 * accent bar, subtle hover lift glow, and metadata caption.
 */
public class StatisticsCard extends GamePanel {
    private final JLabel captionLbl = new JLabel();
    private final AnimatedLabel valueLbl = new AnimatedLabel("0");
    private final JLabel subLbl = new JLabel();
    private Color accent;
    private int currentVal = 0;

    public StatisticsCard(String title, String initialValue, String subtitle, Color accent) {
        super(new BorderLayout(0, 6));
        this.accent = accent != null ? accent : Theme.GOLD;
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBorderStyle(Theme.alpha(this.accent, 110), Theme.BORDER_THIN);
        setTopAccentLine(true);
        setPreferredSize(new Dimension(170, 102));

        captionLbl.setText(title.toUpperCase());
        captionLbl.setFont(Theme.fontCaption());
        captionLbl.setForeground(Theme.TEXT_MUTED);

        valueLbl.setText(initialValue);
        valueLbl.setFont(Theme.fontMonoBold(26));
        valueLbl.setForeground(this.accent);

        subLbl.setText(subtitle == null ? "" : subtitle);
        subLbl.setFont(Theme.fontBody(11));
        subLbl.setForeground(Theme.TEXT_DIM);

        add(captionLbl, BorderLayout.NORTH);
        add(valueLbl, BorderLayout.CENTER);
        add(subLbl, BorderLayout.SOUTH);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                setGlowColor(StatisticsCard.this.accent);
                setBorderStyle(StatisticsCard.this.accent, Theme.BORDER_MED);
            }
            @Override public void mouseExited(MouseEvent e) {
                setGlowColor(null);
                setBorderStyle(Theme.alpha(StatisticsCard.this.accent, 110), Theme.BORDER_THIN);
            }
        });
    }

    public void setNumericValue(int val, String suffix) {
        int old = currentVal;
        currentVal = val;
        valueLbl.animateNumber(old, val, "", suffix == null ? "" : suffix, 600);
    }

    public void setValueText(String text) {
        valueLbl.setText(text);
    }

    public void setSubtitle(String sub) {
        subLbl.setText(sub == null ? "" : sub);
    }
}
