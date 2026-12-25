package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import model.ResultRecord;

/**
 * Gold achievement badges, progress indicators, and detective rank ladder panel.
 */
public class AchievementPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
    private final RankBadge rankBadge = new RankBadge(RankBadge.Rank.ROOKIE);

    public AchievementPanel(MainFrame frame) {
        super(new BorderLayout(14, 14));
        this.frame = frame;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 26, 20, 26));

        GamePanel head = new GamePanel(new BorderLayout(14, 0));
        head.setTopAccentLine(true);
        head.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JPanel hl = new JPanel(new GridLayout(2, 1, 0, 2));
        hl.setOpaque(false);
        hl.add(Theme.caption("COMMENDATIONS  •  SERVICE MEDALS"));
        hl.add(Theme.heading("Achievements & Ranks", 24));
        JPanel hr = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        hr.setOpaque(false);
        hr.add(rankBadge);
        GameButton back = new GameButton("Back", GameButton.Style.SECONDARY).setIconKind("back");
        back.addActionListener(e -> frame.show(frame.getDetective() != null ? MainFrame.CASES : MainFrame.WELCOME));
        hr.add(back);
        head.add(hl, BorderLayout.WEST);
        head.add(hr, BorderLayout.EAST);

        grid.setOpaque(false);
        add(head, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        onShow();
    }

    @Override public void onShow() {
        new SwingWorker<List<ResultRecord>, Void>() {
            @Override protected List<ResultRecord> doInBackground() throws Exception {
                return frame.getRepository().findAll();
            }
            @Override protected void done() {
                int played = 0, solved = 0, best = 0, totalScore = 0;
                try {
                    List<ResultRecord> list = get();
                    played = list.size();
                    for (ResultRecord r : list) {
                        totalScore += r.getScore();
                        if (r.isSolved()) solved++;
                        if (r.getScore() > best) best = r.getScore();
                    }
                } catch (Exception ignored) { }
                rankBadge.setRank(RankBadge.rankForScore(totalScore), true);

                grid.removeAll();
                grid.add(badge("First Case Filed", "Complete your very first investigation.", played, 1));
                grid.add(badge("Truth Seeker", "Successfully solve 1 case dossier.", solved, 1));
                grid.add(badge("Lead Investigator", "Solve 3 separate cases.", solved, 3));
                grid.add(badge("Master Closure", "Solve all 5 bureau cases.", solved, 5));
                grid.add(badge("High Precision", "Achieve a case score of 85 or higher.", best, 85));
                grid.add(badge("Perfect Deduction", "Score 95+ in a single investigation.", best, 95));
                grid.revalidate();
                grid.repaint();
            }
        }.execute();
    }

    private GamePanel badge(String title, String desc, int current, int target) {
        boolean unlocked = current >= target;
        Color accent = unlocked ? Theme.GOLD : Theme.TEXT_DIM;
        GamePanel c = new GamePanel(new BorderLayout(0, 8));
        c.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        c.setBorderStyle(unlocked ? Theme.GOLD : Theme.BORDER, unlocked ? Theme.BORDER_MED : Theme.BORDER_THIN);
        if (unlocked) c.setGlowColor(Theme.GOLD);

        JLabel medal = new JLabel(unlocked ? "★ UNLOCKED" : "LOCKED");
        medal.setFont(Theme.fontMonoBold(10));
        medal.setForeground(accent);

        JPanel mid = new JPanel(new GridLayout(2, 1, 0, 3));
        mid.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(Theme.fontHeading(17));
        t.setForeground(unlocked ? Theme.TEXT : Theme.TEXT_MUTED);
        JLabel d = new JLabel("<html>" + desc + "</html>");
        d.setFont(Theme.fontBody(12));
        d.setForeground(Theme.TEXT_MUTED);
        mid.add(t);
        mid.add(d);

        JProgressBar pb = new JProgressBar(0, target);
        pb.setValue(Math.min(target, current));
        pb.setForeground(unlocked ? Theme.GOLD : Theme.ACCENT);
        pb.setBackground(Theme.PANEL);
        pb.setStringPainted(true);
        pb.setString(Math.min(target, current) + " / " + target);
        pb.setBorderPainted(false);

        c.add(medal, BorderLayout.NORTH);
        c.add(mid, BorderLayout.CENTER);
        c.add(pb, BorderLayout.SOUTH);
        return c;
    }
}
