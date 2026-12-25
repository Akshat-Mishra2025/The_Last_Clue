package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import logic.Investigation;
import model.Questionable;
import model.Suspect;

/**
 * Interrogation & Interview studio featuring suspect/witness selector combo box,
 * clickable question selection cards with animated highlight, detective and suspect
 * dialogue bubbles, typewriter suspect responses, and interview progress indicator.
 */
public class InterrogationPanel extends JPanel {
    private final JComboBox<Questionable> whoBox = new JComboBox<>();
    private final JPanel questionsPanel = new JPanel();
    private final JPanel transcriptPanel = new JPanel();
    private final JScrollPane transcriptScroll;
    private final JLabel progressLbl = new JLabel("Questions asked: 0");
    private final JProgressBar progressBar = new JProgressBar(0, 5);
    private final JLabel portraitLbl = new JLabel();
    private final JLabel roleLbl = new JLabel("SELECT SUBJECT");
    private Investigation investigation;
    private Runnable onUpdate;

    public InterrogationPanel() {
        super(new BorderLayout(12, 12));
        setOpaque(false);

        // Top subject selector & progress bar
        GamePanel top = new GamePanel(new BorderLayout(12, 0));
        top.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        Theme.styleComboBox(whoBox);
        whoBox.setPreferredSize(new Dimension(240, 36));
        whoBox.addActionListener(e -> populateQuestions());

        JPanel subjectMeta = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        subjectMeta.setOpaque(false);
        subjectMeta.add(portraitLbl);
        JPanel smText = new JPanel(new GridLayout(2, 1, 0, 2));
        smText.setOpaque(false);
        roleLbl.setFont(Theme.fontMonoBold(10));
        roleLbl.setForeground(Theme.GOLD);
        smText.add(roleLbl);
        smText.add(whoBox);
        subjectMeta.add(smText);

        JPanel progWrap = new JPanel(new GridLayout(2, 1, 0, 4));
        progWrap.setOpaque(false);
        progWrap.setPreferredSize(new Dimension(190, 36));
        progressLbl.setFont(Theme.fontMonoBold(10));
        progressLbl.setForeground(Theme.GOLD);
        progressBar.setForeground(Theme.ACCENT_BRIGHT);
        progressBar.setBackground(Theme.PANEL);
        progressBar.setBorderPainted(false);
        progWrap.add(progressLbl);
        progWrap.add(progressBar);

        top.add(subjectMeta, BorderLayout.WEST);
        top.add(progWrap, BorderLayout.EAST);

        // Split: Left question cards, Right dialogue bubble transcript
        questionsPanel.setOpaque(false);
        questionsPanel.setLayout(new BoxLayout(questionsPanel, BoxLayout.Y_AXIS));

        JPanel qWrap = new JPanel(new BorderLayout(0, 8));
        qWrap.setOpaque(false);
        qWrap.setPreferredSize(new Dimension(290, 0));
        qWrap.add(Theme.sectionHeader("Q&A", "Select Question", null), BorderLayout.NORTH);
        qWrap.add(Theme.scrollPane(questionsPanel), BorderLayout.CENTER);

        transcriptPanel.setOpaque(false);
        transcriptPanel.setLayout(new BoxLayout(transcriptPanel, BoxLayout.Y_AXIS));
        transcriptScroll = Theme.scrollPane(transcriptPanel);

        JPanel tWrap = new JPanel(new BorderLayout(0, 8));
        tWrap.setOpaque(false);
        tWrap.add(Theme.sectionHeader("LOG", "Interrogation Transcript", "RECORDED"), BorderLayout.NORTH);
        tWrap.add(transcriptScroll, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, qWrap, tWrap);
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerSize(8);
        split.setDividerLocation(290);

        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    public void load(Investigation inv, Runnable onUpdate) {
        this.investigation = inv;
        this.onUpdate = onUpdate;
        whoBox.removeAllItems();
        transcriptPanel.removeAll();
        if (inv == null) return;
        for (Questionable q : inv.getCase().getInterviewees()) whoBox.addItem(q);
        // Replay existing dialogue log
        for (String entry : inv.getDialogueLog()) {
            String[] parts = entry.split("\\|", 3);
            if (parts.length == 3) {
                addBubble("DETECTIVE", parts[1], true, false);
                addBubble(parts[0].toUpperCase(), parts[2], false, false);
            }
        }
        updateProgress();
        populateQuestions();
    }

    public void focusSubject(Questionable q) {
        if (q != null) whoBox.setSelectedItem(q);
    }

    private void populateQuestions() {
        questionsPanel.removeAll();
        Questionable who = (Questionable) whoBox.getSelectedItem();
        if (who == null || investigation == null) return;

        boolean isSuspect = who instanceof Suspect;
        portraitLbl.setIcon(CaseAssets.portrait(who.getName(), 42, isSuspect));
        roleLbl.setText(isSuspect ? "SUSPECT INTERROGATION" : "WITNESS INTERVIEW");

        List<String> qs = who.getQuestions();
        for (int i = 0; i < qs.size(); i++) {
            final String qText = qs.get(i);
            final boolean asked = investigation.hasAsked(who, qText);
            GamePanel qCard = new GamePanel(new BorderLayout(8, 2));
            qCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            qCard.setCursor(Theme.handCursor());
            qCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
            qCard.setBorderStyle(asked ? Theme.alpha(Theme.SUCCESS, 130) : Theme.BORDER, Theme.BORDER_THIN);

            JLabel num = new JLabel(asked ? "✓ ASKED" : String.format("QUESTION 0%d", i + 1));
            num.setFont(Theme.fontMonoBold(9));
            num.setForeground(asked ? Theme.SUCCESS : Theme.GOLD);

            JLabel txt = new JLabel("<html><body style='width:225px'>" + qText + "</body></html>");
            txt.setFont(Theme.fontBody(12));
            txt.setForeground(asked ? Theme.TEXT_MUTED : Theme.TEXT);

            qCard.add(num, BorderLayout.NORTH);
            qCard.add(txt, BorderLayout.CENTER);
            qCard.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                    qCard.setBorderStyle(Theme.GOLD, Theme.BORDER_MED);
                }
                @Override public void mouseExited(java.awt.event.MouseEvent e) {
                    qCard.setBorderStyle(investigation.hasAsked(who, qText) ? Theme.alpha(Theme.SUCCESS, 130) : Theme.BORDER, Theme.BORDER_THIN);
                }
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    askQuestion(who, qText);
                }
            });
            questionsPanel.add(qCard);
            questionsPanel.add(Box.createVerticalStrut(8));
        }
        questionsPanel.revalidate();
        questionsPanel.repaint();
    }

    private void askQuestion(Questionable who, String qText) {
        if (investigation == null) return;
        String answer = investigation.interrogate(who, qText);
        addBubble("DETECTIVE", qText, true, false);
        addBubble(who.getName().toUpperCase(), answer, false, true);
        updateProgress();
        populateQuestions();
        if (onUpdate != null) onUpdate.run();
    }

    private void addBubble(String speaker, String message, boolean isDetective, boolean typewriter) {
        JPanel row = new JPanel(new FlowLayout(isDetective ? FlowLayout.RIGHT : FlowLayout.LEFT, 4, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        GamePanel bubble = new GamePanel(new BorderLayout(0, 4));
        bubble.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
        bubble.setGradient(
            isDetective ? Theme.alpha(Theme.ACCENT, 85) : Theme.PANEL_ELEVATED,
            isDetective ? Theme.alpha(Theme.ACCENT_DARK, 95) : Theme.PANEL
        );
        bubble.setBorderStyle(isDetective ? Theme.ACCENT_BRIGHT : Theme.GOLD_DIM, Theme.BORDER_THIN);
        bubble.setShadow(false);

        JLabel sp = new JLabel(speaker);
        sp.setFont(Theme.fontMonoBold(9));
        sp.setForeground(isDetective ? Color.WHITE : Theme.GOLD);

        JTextArea body = new JTextArea();
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setOpaque(false);
        body.setBorder(null);
        body.setColumns(34);
        body.setFont(Theme.fontBody(13));
        body.setForeground(isDetective ? Color.WHITE : Theme.TEXT);
        if (typewriter && Theme.isAnimationsEnabled()) {
            final int[] idx = {0};
            new Timer(14, ev -> {
                idx[0]++;
                if (idx[0] >= message.length()) {
                    body.setText(message);
                    ((Timer) ev.getSource()).stop();
                } else {
                    body.setText(message.substring(0, idx[0]));
                }
                bubble.revalidate();
            }).start();
        } else {
            body.setText(message);
        }

        bubble.add(sp, BorderLayout.NORTH);
        bubble.add(body, BorderLayout.CENTER);
        row.add(bubble);
        transcriptPanel.add(row);
        transcriptPanel.revalidate();
        SwingUtilities.invokeLater(() -> {
            JScrollBar v = transcriptScroll.getVerticalScrollBar();
            v.setValue(v.getMaximum());
        });
    }

    private void updateProgress() {
        if (investigation == null) return;
        int asked = investigation.getAskedCount();
        progressLbl.setText("Questions asked: " + asked + "  (max 5 scored)");
        progressBar.setValue(Math.min(5, asked));
    }
}
