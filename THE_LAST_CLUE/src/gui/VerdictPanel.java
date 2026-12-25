package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import logic.Investigation;
import model.*;

/**
 * Dramatic accusation confirmation screen and cinematic Case Closed / Case Failed verdict reveal:
 * animated success checkmark / failure cross, animated glow borders, score counting animation,
 * score breakdown cards (accusation, evidence, interview, hint penalty), rank reveal,
 * completion % & accuracy %, and personal best notification.
 */
public class VerdictPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final CardLayout cards = new CardLayout();
    private final JPanel stack = new JPanel(cards);

    // Accusation view
    private final JPanel suspectGrid = new JPanel(new GridLayout(1, 0, 14, 0));
    private final JLabel selectedNameLbl = Theme.heading("Choose a Suspect", 20);
    private Suspect chosenSuspect = null;

    // Result reveal view
    private boolean resultSolved = false;
    private int finalScore = 0;
    private float revealAnim = 0f;
    private final AnimatedLabel resultTitle = new AnimatedLabel("CASE CLOSED", Theme.fontTitle(40), Theme.SUCCESS);
    private final JLabel resultSub = new JLabel();
    private final AnimatedLabel scoreCounter = new AnimatedLabel("0", Theme.fontMonoBold(44), Theme.GOLD);
    private final StatisticsCard accCard = new StatisticsCard("Accusation", "0", "Right culprit bonus", Theme.SUCCESS);
    private final StatisticsCard evCard = new StatisticsCard("Evidence", "0", "Clues analysed", Theme.INFO);
    private final StatisticsCard qCard = new StatisticsCard("Interviews", "0", "Questions asked", Theme.GOLD);
    private final StatisticsCard penCard = new StatisticsCard("Hint Penalty", "0", "Deduction", Theme.ERROR);
    private final RankBadge rankBadge = new RankBadge(RankBadge.Rank.ROOKIE);
    private final ProgressRing completionRing = new ProgressRing("Complete", 0, Theme.GOLD);
    private final JLabel pbBanner = new JLabel();

    public VerdictPanel(MainFrame frame) {
        super(new BorderLayout());
        this.frame = frame;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));
        stack.setOpaque(false);
        stack.add(buildAccusationView(), "accuse");
        stack.add(buildResultView(), "result");
        add(stack, BorderLayout.CENTER);
    }

    private JPanel buildAccusationView() {
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setOpaque(false);

        GamePanel head = new GamePanel(new BorderLayout(0, 6));
        head.setTopAccentLine(true);
        head.setCornerStamp("FINAL ACTION");
        head.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        head.add(Theme.caption("FINAL VERDICT  •  IRREVERSIBLE ACCUSATION"), BorderLayout.NORTH);
        head.add(Theme.heading("Name the Culprit", 30), BorderLayout.CENTER);
        JLabel note = new JLabel("Select the suspect you believe committed the crime, then submit your formal accusation.");
        note.setFont(Theme.fontBody(13));
        note.setForeground(Theme.TEXT_MUTED);
        head.add(note, BorderLayout.SOUTH);

        suspectGrid.setOpaque(false);

        GamePanel foot = new GamePanel(new BorderLayout(16, 0));
        foot.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(Theme.caption("SELECTED SUSPECT"));
        left.add(selectedNameLbl);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        GameButton back = new GameButton("Back to Case", GameButton.Style.SECONDARY).setIconKind("back");
        back.addActionListener(e -> frame.show(MainFrame.INVEST));
        GameButton submit = new GameButton("Submit Final Accusation", GameButton.Style.DANGER).setIconKind("shield");
        submit.setPreferredSize(new Dimension(228, 44));
        submit.addActionListener(e -> confirmAndSubmit());
        right.add(back);
        right.add(submit);

        foot.add(left, BorderLayout.WEST);
        foot.add(right, BorderLayout.EAST);

        p.add(head, BorderLayout.NORTH);
        p.add(suspectGrid, BorderLayout.CENTER);
        p.add(foot, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildResultView() {
        GamePanel card = new GamePanel(new BorderLayout(0, 18)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.setupQuality(g2);
                Color vc = resultSolved ? Theme.SUCCESS : Theme.ERROR;
                g2.setColor(Theme.alpha(vc, (int) (140 * revealAnim)));
                g2.setStroke(new BasicStroke(2.8f));
                g2.drawRoundRect(5, 5, getWidth() - 11, getHeight() - 11, Theme.RADIUS_XL, Theme.RADIUS_XL);
                g2.dispose();
            }
        };
        card.setRadius(Theme.RADIUS_XL);
        card.setBorder(BorderFactory.createEmptyBorder(26, 30, 22, 30));

        // Top emblem + verdict heading
        JPanel top = new JPanel(new BorderLayout(20, 0));
        top.setOpaque(false);
        JComponent emblem = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(92, 92); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.setupQuality(g2);
                Color vc = resultSolved ? Theme.SUCCESS : Theme.ERROR;
                int cx = 46, cy = 46;
                g2.setColor(Theme.alpha(vc, (int) (45 * revealAnim)));
                g2.fillOval(cx - 42, cy - 42, 84, 84);
                g2.setColor(vc);
                g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(cx - 34, cy - 34, 68, 68);
                g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (resultSolved) {
                    int x1 = cx - 15, y1 = cy + 2;
                    int x2 = cx - 4, y2 = cy + 14;
                    int x3 = cx + 17, y3 = cy - 12;
                    if (revealAnim < 0.5f) {
                        float t = revealAnim * 2f;
                        g2.drawLine(x1, y1, AnimationTimer.lerpInt(x1, x2, t), AnimationTimer.lerpInt(y1, y2, t));
                    } else {
                        float t = (revealAnim - 0.5f) * 2f;
                        g2.drawLine(x1, y1, x2, y2);
                        g2.drawLine(x2, y2, AnimationTimer.lerpInt(x2, x3, t), AnimationTimer.lerpInt(y2, y3, t));
                    }
                } else {
                    int d = Math.round(14 * revealAnim);
                    g2.drawLine(cx - d, cy - d, cx + d, cy + d);
                    g2.drawLine(cx + d, cy - d, cx - d, cy + d);
                }
                g2.dispose();
            }
        };
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        resultSub.setFont(Theme.fontBody(14));
        resultSub.setForeground(Theme.TEXT_MUTED);
        pbBanner.setFont(Theme.fontMonoBold(11));
        pbBanner.setForeground(Theme.GOLD);
        titles.add(Theme.caption("VERDICT RECORDED"));
        titles.add(resultTitle);
        titles.add(Box.createVerticalStrut(4));
        titles.add(resultSub);
        titles.add(Box.createVerticalStrut(4));
        titles.add(pbBanner);

        JPanel scoreWrap = new JPanel(new BorderLayout(0, 2));
        scoreWrap.setOpaque(false);
        JLabel sCap = Theme.caption("FINAL SCORE / 100");
        sCap.setHorizontalAlignment(SwingConstants.RIGHT);
        scoreCounter.setHorizontalAlignment(SwingConstants.RIGHT);
        scoreWrap.add(sCap, BorderLayout.NORTH);
        scoreWrap.add(scoreCounter, BorderLayout.CENTER);

        top.add(emblem, BorderLayout.WEST);
        top.add(titles, BorderLayout.CENTER);
        top.add(scoreWrap, BorderLayout.EAST);

        // Middle: Breakdown cards + rank + completion ring
        JPanel mid = new JPanel(new BorderLayout(0, 16));
        mid.setOpaque(false);
        JPanel breakdown = new JPanel(new GridLayout(1, 4, 12, 0));
        breakdown.setOpaque(false);
        breakdown.add(accCard);
        breakdown.add(evCard);
        breakdown.add(qCard);
        breakdown.add(penCard);

        JPanel rankRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 4));
        rankRow.setOpaque(false);
        rankRow.add(rankBadge);
        rankRow.add(completionRing);

        mid.add(breakdown, BorderLayout.NORTH);
        mid.add(rankRow, BorderLayout.CENTER);

        // Footer actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actions.setOpaque(false);
        GameButton histBtn = new GameButton("View History", GameButton.Style.SECONDARY).setIconKind("history");
        histBtn.addActionListener(e -> frame.show(MainFrame.HISTORY));
        GameButton archiveBtn = new GameButton("Next Case", GameButton.Style.PRIMARY).setIconKind("play");
        archiveBtn.addActionListener(e -> frame.show(MainFrame.CASES));
        actions.add(histBtn);
        actions.add(archiveBtn);

        card.add(top, BorderLayout.NORTH);
        card.add(mid, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    @Override public void onShow() {
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        cards.show(stack, "accuse");
        suspectGrid.removeAll();
        List<Suspect> list = inv.getCase().getSuspects();
        chosenSuspect = list.isEmpty() ? null : list.get(0);

        for (Suspect s : list) {
            boolean questioned = inv.getDialogueLog().stream().anyMatch(d -> d.startsWith(s.getName() + "|"));
            SuspectCard sc = new SuspectCard(s, inv.getSuspicionPercent(s), questioned, () -> selectSuspect(s));
            sc.setSelected(s.equals(chosenSuspect));
            suspectGrid.add(sc);
        }
        selectedNameLbl.setText(chosenSuspect != null ? CaseAssets.cleanName(chosenSuspect.getName()) : "None");
        suspectGrid.revalidate();
        suspectGrid.repaint();
    }

    private void selectSuspect(Suspect s) {
        chosenSuspect = s;
        selectedNameLbl.setText(CaseAssets.cleanName(s.getName()));
        for (Component c : suspectGrid.getComponents()) {
            if (c instanceof SuspectCard) ((SuspectCard) c).setSelected(((SuspectCard) c).getSuspect().equals(s));
        }
    }

    private void confirmAndSubmit() {
        if (chosenSuspect == null) return;
        boolean ok = GameDialog.confirm(this, "Confirm Formal Accusation",
            "Are you certain you want to accuse " + chosenSuspect.getName() + "?\nThis action will close the investigation.",
            "Confirm Accusation", "Review Evidence");
        if (!ok) return;

        final Investigation inv = frame.getInvestigation();
        final Suspect accused = chosenSuspect;
        resultSolved = inv.isCorrect(accused);
        finalScore = inv.score(accused);
        int accPts = inv.getAccusationScore(accused);
        int evPts = inv.getEvidenceScore();
        int qPts = inv.getInterviewScore();
        int penPts = inv.getHintPenalty();

        frame.getDetective().addScore(finalScore);
        final ResultRecord record = new ResultRecord(frame.getDetective().getName(), inv.getCase().getTitle(), finalScore, resultSolved);

        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                int prevBest = 0;
                for (ResultRecord r : frame.getRepository().findAll()) {
                    if (r.getScore() > prevBest) prevBest = r.getScore();
                }
                frame.getRepository().add(record);
                return finalScore > prevBest;
            }
            @Override protected void done() {
                boolean isPB = false;
                try { isPB = get(); }
                catch (Exception ex) { frame.notifyWarning("Result could not be saved: " + ex.getMessage()); }

                cards.show(stack, "result");
                resultTitle.setText(resultSolved ? "CASE CLOSED" : "CASE FAILED");
                resultTitle.setForeground(resultSolved ? Theme.SUCCESS : Theme.ERROR);
                resultSub.setText(resultSolved
                    ? "Correct! " + accused.getName() + " has been apprehended."
                    : "Wrong accusation. The real culprit was " + inv.getCase().getCulprit() + ".");
                pbBanner.setText(isPB ? "★ NEW PERSONAL BEST SCORE ACHIEVED!" : "Saved to " + frame.getStorage().getLabel());

                scoreCounter.animateNumber(0, finalScore, "", "", 900);
                accCard.setNumericValue(accPts, " pts");
                evCard.setNumericValue(evPts, " pts");
                qCard.setNumericValue(qPts, " pts");
                penCard.setNumericValue(-penPts, " pts");
                completionRing.setValue(inv.getCompletionPercent(), true);
                rankBadge.setRank(RankBadge.rankForScore(frame.getDetective().getTotalScore()), true);

                revealAnim = 0f;
                AnimationTimer.animate(750, p -> {
                    revealAnim = AnimationTimer.easeOutCubic(p);
                    repaint();
                });

                if (resultSolved) frame.notifySuccess("Case solved! Score: " + finalScore + "/100");
                else frame.notifyError("Case failed. Culprit escaped.");
            }
        }.execute();
    }
}
