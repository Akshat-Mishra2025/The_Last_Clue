package gui;

import exception.InvalidInputException;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import logic.Validator;
import model.ResultRecord;

/**
 * Cinematic animated welcome / home dashboard screen with fade-in opening animation,
 * animated detective crest logo, custom rounded detective name input field with validation,
 * Begin / Continue Investigation, View History, How to Play, Achievements, and Settings actions.
 */
public class DashboardPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final GameTextField nameField = new GameTextField("Enter detective codename (e.g. Sharma)");
    private final AnimatedLabel feedback = new AnimatedLabel(" ");
    private final GameButton continueBtn = new GameButton("Continue Investigation", GameButton.Style.GOLD);
    private final AnimatedLabel liveStatus = new AnimatedLabel("BUREAU ARCHIVE ONLINE");
    private final StatisticsCard playedCard = new StatisticsCard("Cases Played", "0", "Total investigations", Theme.INFO);
    private final StatisticsCard solvedCard = new StatisticsCard("Cases Solved", "0", "Closed files", Theme.SUCCESS);
    private final StatisticsCard bestCard = new StatisticsCard("Highest Score", "0", "Personal best", Theme.GOLD);
    private float logoPhase = 0f;
    private float openFade = 0f;
    private final Timer logoTimer;

    public DashboardPanel(MainFrame frame) {
        super(new GridBagLayout());
        this.frame = frame;
        setOpaque(false);

        JPanel wrapper = new JPanel(new BorderLayout(24, 18));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(1020, 620));

        // Left cinematic brand column
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));

        JComponent logo = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(92, 92); }
            @Override public Dimension getMaximumSize() { return new Dimension(92, 92); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.setupQuality(g2);
                int cx = 46, cy = 46;
                float p = 0.5f + 0.5f * (float) Math.sin(logoPhase);
                g2.setColor(Theme.alpha(Theme.ACCENT_BRIGHT, 38 + (int) (32 * p)));
                g2.fillOval(cx - 40, cy - 40, 80, 80);
                g2.setColor(Theme.alpha(Theme.GOLD, 180));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawOval(cx - 34, cy - 34, 68, 68);
                g2.drawImage(CaseAssets.createAppIcon(52), cx - 26, cy - 26, null);
                g2.dispose();
            }
        };
        logo.setAlignmentX(LEFT_ALIGNMENT);

        liveStatus.setFont(Theme.fontMonoBold(10));
        liveStatus.setForeground(Theme.SUCCESS);
        liveStatus.setBlinkingDot(true, Theme.SUCCESS);
        liveStatus.setAlignmentX(LEFT_ALIGNMENT);

        JLabel kicker = new JLabel("SPECIAL CRIME BUREAU  •  DOSSIER SYSTEM v2.0");
        kicker.setFont(Theme.fontMonoBold(11));
        kicker.setForeground(Theme.GOLD);
        kicker.setAlignmentX(LEFT_ALIGNMENT);

        AnimatedLabel title = new AnimatedLabel("THE LAST CLUE", Theme.fontTitle(52), Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        AnimatedLabel subtitle = new AnimatedLabel("Every crime leaves one clue behind. Follow the evidence.");
        subtitle.setFont(Theme.fontHeading(17));
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel crimsonNote = new JLabel("CLASSIFIED  •  FIVE ACTIVE INVESTIGATIONS  •  NO SECOND GUESSES");
        crimsonNote.setFont(Theme.fontMonoBold(10));
        crimsonNote.setForeground(Theme.ACCENT_BRIGHT);
        crimsonNote.setAlignmentX(LEFT_ALIGNMENT);

        // Quick stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 12, 0));
        statsRow.setOpaque(false);
        statsRow.setAlignmentX(LEFT_ALIGNMENT);
        statsRow.setMaximumSize(new Dimension(540, 96));
        statsRow.add(playedCard);
        statsRow.add(solvedCard);
        statsRow.add(bestCard);

        brand.add(logo);
        brand.add(Box.createVerticalStrut(12));
        brand.add(liveStatus);
        brand.add(Box.createVerticalStrut(8));
        brand.add(kicker);
        brand.add(Box.createVerticalStrut(4));
        brand.add(title);
        brand.add(Box.createVerticalStrut(6));
        brand.add(subtitle);
        brand.add(Box.createVerticalStrut(8));
        brand.add(crimsonNote);
        brand.add(Box.createVerticalStrut(24));
        brand.add(statsRow);

        // Right entry card
        GamePanel card = new GamePanel(new BorderLayout(0, 14));
        card.setPreferredSize(new Dimension(370, 415));
        card.setTopAccentLine(true);
        card.setCornerStamp("CLEARANCE");
        card.setBorder(BorderFactory.createEmptyBorder(26, 26, 24, 26));

        JPanel cardHead = new JPanel(new GridLayout(2, 1, 0, 4));
        cardHead.setOpaque(false);
        cardHead.add(Theme.caption("01  •  DETECTIVE LOGIN"));
        cardHead.add(Theme.heading("Open Your Dossier", 24));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel nameLbl = new JLabel("DETECTIVE NAME");
        nameLbl.setFont(Theme.fontMonoBold(10));
        nameLbl.setForeground(Theme.TEXT_MUTED);
        nameLbl.setAlignmentX(LEFT_ALIGNMENT);

        nameField.setAlignmentX(LEFT_ALIGNMENT);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        nameField.addActionListener(e -> begin());

        feedback.setFont(Theme.fontBodyBold(12));
        feedback.setForeground(Theme.ERROR);
        feedback.setAlignmentX(LEFT_ALIGNMENT);

        GameButton beginBtn = new GameButton("Begin Investigation", GameButton.Style.PRIMARY).setIconKind("play");
        beginBtn.setAlignmentX(LEFT_ALIGNMENT);
        beginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        beginBtn.addActionListener(e -> begin());

        continueBtn.setAlignmentX(LEFT_ALIGNMENT);
        continueBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        continueBtn.setVisible(false);
        continueBtn.addActionListener(e -> frame.show(MainFrame.INVEST));

        JPanel navGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        navGrid.setOpaque(false);
        navGrid.setAlignmentX(LEFT_ALIGNMENT);
        navGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        GameButton histBtn = new GameButton("View History", GameButton.Style.SECONDARY).setIconKind("history");
        histBtn.addActionListener(e -> frame.show(MainFrame.HISTORY));
        GameButton howBtn = new GameButton("How to Play", GameButton.Style.SECONDARY);
        howBtn.addActionListener(e -> frame.show(MainFrame.HOW_TO_PLAY));
        GameButton achBtn = new GameButton("Achievements", GameButton.Style.SECONDARY);
        achBtn.addActionListener(e -> frame.show(MainFrame.ACHIEVEMENTS));
        GameButton setBtn = new GameButton("Settings", GameButton.Style.SECONDARY);
        setBtn.addActionListener(e -> frame.show(MainFrame.SETTINGS));

        navGrid.add(histBtn);
        navGrid.add(howBtn);
        navGrid.add(achBtn);
        navGrid.add(setBtn);

        form.add(nameLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(nameField);
        form.add(Box.createVerticalStrut(4));
        form.add(feedback);
        form.add(Box.createVerticalStrut(10));
        form.add(beginBtn);
        form.add(Box.createVerticalStrut(8));
        form.add(continueBtn);
        form.add(Box.createVerticalStrut(14));
        form.add(Theme.separator(false));
        form.add(Box.createVerticalStrut(12));
        form.add(navGrid);

        JLabel footer = new JLabel("Storage: " + frame.getStorage().getLabel());
        footer.setFont(Theme.fontMono(10));
        footer.setForeground(Theme.TEXT_DIM);

        card.add(cardHead, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        wrapper.add(brand, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.EAST);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 28, 20, 28);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        add(wrapper, gbc);

        logoTimer = new Timer(45, e -> {
            if (!isShowing() || !Theme.isAnimationsEnabled()) return;
            logoPhase += 0.08f;
            logo.repaint();
        });
        logoTimer.start();

        onShow();
    }

    private void begin() {
        try {
            String valid = Validator.validateName(nameField.getText());
            feedback.setText(" ");
            nameField.setErrorState(false);
            frame.notifySuccess("Welcome aboard, Detective " + valid + ".");
            frame.login(valid);
        } catch (InvalidInputException ex) {
            feedback.setText(ex.getMessage());
            feedback.fadeIn(220);
            nameField.triggerErrorShake();
            frame.notifyWarning(ex.getMessage());
        }
    }

    @Override public void onShow() {
        continueBtn.setVisible(frame.getInvestigation() != null && frame.getDetective() != null);
        if (frame.getDetective() != null && nameField.getText().trim().isEmpty()) {
            nameField.setText(frame.getDetective().getName());
        }
        // Fade-in opening animation
        openFade = 0f;
        AnimationTimer.animate(420, p -> {
            openFade = AnimationTimer.easeOutCubic(p);
            repaint();
        });

        // Refresh dashboard stats asynchronously
        new SwingWorker<List<ResultRecord>, Void>() {
            @Override protected List<ResultRecord> doInBackground() throws Exception {
                return frame.getRepository().findAll();
            }
            @Override protected void done() {
                try {
                    List<ResultRecord> all = get();
                    int solved = 0, best = 0;
                    for (ResultRecord r : all) {
                        if (r.isSolved()) solved++;
                        if (r.getScore() > best) best = r.getScore();
                    }
                    playedCard.setNumericValue(all.size(), "");
                    solvedCard.setNumericValue(solved, "");
                    bestCard.setNumericValue(best, "");
                } catch (Exception ignored) { }
            }
        }.execute();
    }

    @Override protected void paintChildren(Graphics g) {
        if (openFade < 0.99f && Theme.isAnimationsEnabled()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.05f, openFade)));
            super.paintChildren(g2);
            g2.dispose();
        } else {
            super.paintChildren(g);
        }
    }
}
