package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import logic.Investigation;
import model.*;

public class InvestigationPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final DefaultTableModel model = new DefaultTableModel(new String[] {"Type", "Evidence", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextArea log = Theme.area();
    private final JComboBox<Questionable> who = new JComboBox<>();
    private final JComboBox<String> question = new JComboBox<>();
    private final JLabel status = Theme.label(" ", 16);

    public InvestigationPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        JPanel p = Theme.panel();
        Theme.style(table);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), new JScrollPane(log));
        split.setDividerLocation(330);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bottom.setOpaque(false);
        bottom.add(Theme.button("Analyse Evidence", e -> analyse()));
        bottom.add(who);
        bottom.add(question);
        bottom.add(Theme.button("Ask", e -> ask()));
        bottom.add(Theme.button("Make Accusation", e -> accuse()));
        bottom.add(Theme.button("Back", e -> frame.show(MainFrame.CASES)));
        who.addActionListener(e -> fillQuestions());

        p.add(status, BorderLayout.NORTH);
        p.add(split);
        p.add(bottom, BorderLayout.SOUTH);
        add(p);
    }

    @Override public void onShow() {
        Case c = frame.getInvestigation().getCase();
        log.setText(c.getTitle().toUpperCase() + "\n" + c.getStory() + "\n\n");
        for (Suspect s : c.getSuspects()) log.append(s.describe() + "\n\n");
        who.removeAllItems();
        for (Questionable q : c.getInterviewees()) who.addItem(q);
        refresh();
    }

    private void refresh() {
        Investigation inv = frame.getInvestigation();
        model.setRowCount(0);
        for (Evidence e : inv.getCase().getEvidence()) {
            model.addRow(new Object[] {e.getType().getLabel(), e.getTitle(), inv.isCollected(e) ? "Analysed" : "New"});
        }
        status.setText("Clues analysed: " + inv.getCollectedCount() + " / " + inv.getCase().getEvidence().size());
    }

    private void fillQuestions() {
        question.removeAllItems();
        Questionable q = (Questionable) who.getSelectedItem();
        if (q != null) for (String s : q.getQuestions()) question.addItem(s);
    }

    private void analyse() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an evidence row first."); return; }
        Investigation inv = frame.getInvestigation();
        log.append(">> " + inv.getCase().getEvidence().get(row) + "\n" + inv.collect(row) + "\n\n");
        refresh();
    }

    private void ask() {
        Questionable q = (Questionable) who.getSelectedItem();
        String text = (String) question.getSelectedItem();
        if (q == null || text == null) return;
        log.append("You: " + text + "\n" + q.getName() + ": " + frame.getInvestigation().interrogate(q, text) + "\n\n");
    }

    private void accuse() {
        if (frame.getInvestigation().getCollectedCount() == 0) {
            JOptionPane.showMessageDialog(this, "Analyse at least one piece of evidence before accusing anyone.");
            return;
        }
        frame.show(MainFrame.VERDICT);
    }
}
