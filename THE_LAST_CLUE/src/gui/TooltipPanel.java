package gui;

import java.awt.*;
import javax.swing.*;

/**
 * Custom styled dark tooltip panel and UIManager styling hook so Swing tooltips
 * match the cinematic detective interface.
 */
public class TooltipPanel extends JPanel {
    private final JLabel titleLabel = new JLabel();
    private final JLabel bodyLabel = new JLabel();

    public TooltipPanel(String title, String body) {
        super(new BorderLayout(0, 3));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        titleLabel.setText(title == null ? "" : title.toUpperCase());
        titleLabel.setFont(Theme.fontMonoBold(10));
        titleLabel.setForeground(Theme.GOLD);
        bodyLabel.setText("<html><body style='width:220px'>" + (body == null ? "" : body) + "</body></html>");
        bodyLabel.setFont(Theme.fontBody(12));
        bodyLabel.setForeground(Theme.TEXT);
        if (title != null && !title.isEmpty()) add(titleLabel, BorderLayout.NORTH);
        add(bodyLabel, BorderLayout.CENTER);
    }

    public static void installGlobalTooltipStyle() {
        UIManager.put("ToolTip.background", Theme.PANEL_ELEVATED);
        UIManager.put("ToolTip.foreground", Theme.TEXT);
        UIManager.put("ToolTip.font", Theme.fontBody(12));
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
            new RoundedBorder(Theme.GOLD_DIM, Theme.RADIUS_SM, 1f),
            BorderFactory.createEmptyBorder(5, 9, 5, 9)));
        ToolTipManager.sharedInstance().setInitialDelay(320);
        ToolTipManager.sharedInstance().setDismissDelay(9000);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.setupQuality(g2);
        int w = getWidth(), h = getHeight();
        g2.setColor(Theme.alpha(Color.BLACK, 130));
        g2.fillRoundRect(2, 3, w - 3, h - 3, Theme.RADIUS_SM, Theme.RADIUS_SM);
        g2.setColor(Theme.alpha(Theme.PANEL_ELEVATED, 248));
        g2.fillRoundRect(0, 0, w - 2, h - 2, Theme.RADIUS_SM, Theme.RADIUS_SM);
        g2.setColor(Theme.GOLD_DIM);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, w - 2, h - 2, Theme.RADIUS_SM, Theme.RADIUS_SM);
        g2.dispose();
        super.paintComponent(g);
    }
}
