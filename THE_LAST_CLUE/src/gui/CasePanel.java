package gui;

import javax.swing.*;
import model.Case;

public class CasePanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final JLabel hello = Theme.label(" ", 18);
    private final DefaultListModel<Case> listModel = new DefaultListModel<>();
    private final JList<Case> list = new JList<>(listModel);
    private final JTextArea story = Theme.area();

    public CasePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new java.awt.BorderLayout());
        JPanel p = Theme.panel();
        for (Case c : frame.getCases()) listModel.addElement(c);
        list.setBackground(Theme.PANEL);
        list.setForeground(Theme.TEXT);
        list.setSelectionBackground(Theme.ACCENT);
        list.addListSelectionListener(e -> {
            Case c = list.getSelectedValue();
            story.setText(c == null ? "" : c.getStory() + "\n\nSuspects: " + c.getSuspects().size()
                + "   Clues: " + c.getEvidence().size());
        });
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(list), new JScrollPane(story));
        split.setDividerLocation(330);
        JPanel buttons = new JPanel(new java.awt.GridLayout(1, 0, 8, 8));
        buttons.setOpaque(false);
        buttons.add(Theme.button("Open Case", e -> {
            Case c = list.getSelectedValue();
            if (c == null) JOptionPane.showMessageDialog(this, "Select a case first.");
            else frame.startCase(c);
        }));
        buttons.add(Theme.button("Case History", e -> frame.show(MainFrame.HISTORY)));
        buttons.add(Theme.button("Switch Detective", e -> frame.show(MainFrame.WELCOME)));
        p.add(hello, java.awt.BorderLayout.NORTH);
        p.add(split);
        p.add(buttons, java.awt.BorderLayout.SOUTH);
        add(p);
        list.setSelectedIndex(0);
    }

    @Override public void onShow() {
        hello.setText("Detective " + frame.getDetective().getName()
            + "   |   Session score: " + frame.getDetective().getTotalScore());
    }
}
