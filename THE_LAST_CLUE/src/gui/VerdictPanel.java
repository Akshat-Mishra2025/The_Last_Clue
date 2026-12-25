package gui;

import java.awt.*;
import javax.swing.*;
import logic.Investigation;
import model.*;

public class VerdictPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final JComboBox<Suspect> suspects = new JComboBox<>();

    public VerdictPanel(MainFrame frame) {
        super(new GridBagLayout());
        this.frame = frame;
        setBackground(Theme.BG);
        JPanel box = new JPanel(new GridLayout(0, 1, 10, 10));
        box.setOpaque(false);
        box.add(Theme.label("FINAL VERDICT", 30));
        box.add(Theme.label("Who is the culprit?", 14));
        box.add(suspects);
        box.add(Theme.button("Submit Verdict", e -> submit()));
        box.add(Theme.button("Back to Investigation", e -> frame.show(MainFrame.INVEST)));
        add(box);
    }

    @Override public void onShow() {
        suspects.removeAllItems();
        for (Suspect s : frame.getInvestigation().getCase().getSuspects()) suspects.addItem(s);
    }

    private void submit() {
        Suspect accused = (Suspect) suspects.getSelectedItem();
        if (accused == null) return;
        Investigation inv = frame.getInvestigation();
        boolean right = inv.isCorrect(accused);
        int score = inv.score(accused);
        frame.getDetective().addScore(score);
        ResultRecord record = new ResultRecord(frame.getDetective().getName(), inv.getCase().getTitle(), score, right);

        // Saving runs on a background thread so the window never freezes.
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception { frame.getRepository().add(record); return null; }
            @Override protected void done() {
                String msg = (right ? "CASE SOLVED!" : "Wrong suspect. The culprit escaped.") + "\nScore: " + score;
                try { get(); } catch (Exception ex) { msg += "\n(Result not saved: " + ex.getCause().getMessage() + ")"; }
                JOptionPane.showMessageDialog(VerdictPanel.this, msg);
                frame.show(MainFrame.CASES);
            }
        }.execute();
    }
}
