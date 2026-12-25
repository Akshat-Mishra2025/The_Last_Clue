package gui;

import java.awt.*;
import javax.swing.*;

/**
 * Illustrated How-To-Play field manual with numbered sections, classified stamps,
 * scoring breakdown, and detective rank progression ladder.
 */
public class HowToPlayPanel extends JPanel {
    public HowToPlayPanel(MainFrame frame) {
        super(new BorderLayout(16, 16));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 26, 20, 26));

        GamePanel head = new GamePanel(new BorderLayout());
        head.setTopAccentLine(true);
        head.setCornerStamp("MANUAL");
        head.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JPanel hl = new JPanel(new GridLayout(2, 1, 0, 2));
        hl.setOpaque(false);
        hl.add(Theme.caption("FIELD MANUAL  •  INVESTIGATION PROTOCOL"));
        hl.add(Theme.heading("How to Play THE LAST CLUE", 24));
        GameButton back = new GameButton("Back", GameButton.Style.SECONDARY).setIconKind("back");
        back.addActionListener(e -> frame.show(frame.getDetective() != null ? MainFrame.CASES : MainFrame.WELCOME));
        head.add(hl, BorderLayout.WEST);
        head.add(back, BorderLayout.EAST);

        JPanel body = new JPanel(new GridLayout(2, 2, 14, 14));
        body.setOpaque(false);
        body.add(manualCard("01", "Analyse Forensic Evidence",
            "Open the Evidence tab to inspect every Physical and Digital item.\n"
            + "Click 'Analyse Evidence' to uncover lab findings and add them to the Discovery Timeline.\n"
            + "Up to 30 points are awarded based on the percentage of clues examined."));
        body.add(manualCard("02", "Interrogate Suspects & Witnesses",
            "Use the Interrogation studio to ask sharp questions.\n"
            + "Watch for contradictions between stated alibis, witness accounts, and scene timestamps.\n"
            + "Each unique question earns 4 points (up to 5 counted = 20 points)."));
        body.add(manualCard("03", "Trace Leads on the Board",
            "Switch to the Evidence Board to drag suspect photos and evidence cards.\n"
            + "Click any card or red thread to highlight connected clues and zoom/pan around the board.\n"
            + "Use Case Notes and the Compare view to verify motives."));
        body.add(manualCard("04", "Make Your Final Accusation",
            "Once you have analysed at least one clue, click 'Make an Accusation'.\n"
            + "Correct culprit = +50 points. Each hint used incurs a -5 point penalty.\n"
            + "Earn higher Detective Ranks from Rookie Detective up to Master Detective!"));

        add(head, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    private GamePanel manualCard(String num, String title, String content) {
        GamePanel c = new GamePanel(new BorderLayout(0, 10));
        c.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        c.add(Theme.sectionHeader(num, title, null), BorderLayout.NORTH);
        JTextArea area = Theme.area();
        area.setOpaque(false);
        area.setFont(Theme.fontBody(13));
        area.setText(content);
        c.add(area, BorderLayout.CENTER);
        return c;
    }
}
