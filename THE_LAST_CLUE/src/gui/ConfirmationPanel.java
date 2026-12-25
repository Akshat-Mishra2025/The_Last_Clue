package gui;

import java.awt.*;
import javax.swing.*;

/**
 * Reusable dramatic confirmation card used before destructive actions (deleting history)
 * or irreversible accusations.
 */
public class ConfirmationPanel extends GamePanel {
    public ConfirmationPanel(String badge, String title, String message, String confirmLabel,
                             Runnable onConfirm, Runnable onCancel) {
        super(new BorderLayout(12, 12));
        setBorderStyle(Theme.alpha(Theme.ACCENT_BRIGHT, 190), Theme.BORDER_MED);
        setGlowColor(Theme.ACCENT);
        setCautionStripe(true);
        setCornerStamp("CONFIRM");
        setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));

        JPanel head = new JPanel(new GridLayout(2, 1, 0, 4));
        head.setOpaque(false);
        head.add(Theme.caption(badge));
        head.add(Theme.heading(title, 22));

        JLabel msg = new JLabel("<html><body style='width:380px'>" + message + "</body></html>");
        msg.setFont(Theme.fontBody(13));
        msg.setForeground(Theme.TEXT_MUTED);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        GameButton cancel = new GameButton("Cancel", GameButton.Style.SECONDARY);
        cancel.addActionListener(e -> { if (onCancel != null) onCancel.run(); });
        GameButton confirm = new GameButton(confirmLabel, GameButton.Style.DANGER);
        confirm.addActionListener(e -> { if (onConfirm != null) onConfirm.run(); });
        actions.add(cancel);
        actions.add(confirm);

        add(head, BorderLayout.NORTH);
        add(msg, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }
}
