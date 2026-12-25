package gui;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import model.Case;
import model.Difficulty;
import model.ResultRecord;

/**
 * Case-selection archive dashboard featuring image-based CaseCards, search bar with icon & clear button,
 * difficulty filter, status filter, sorting selector, scrollable archive, locked/completed indicators,
 * case briefing preview panel with classified stamp, and animated case-opening transition.
 */
public class CaseArchivePanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final JLabel detectiveLbl = new JLabel();
    private final RankBadge rankBadge = new RankBadge(RankBadge.Rank.ROOKIE);
    private final GameTextField searchField = new GameTextField("Search case files by title or keyword...", true);
    private final JComboBox<String> diffFilter = new JComboBox<>(new String[]{"All Difficulties", "Easy", "Medium", "Hard"});
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All Statuses", "Open", "Solved"});
    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{"Sort: Case #", "Sort: Title A–Z", "Sort: Difficulty", "Sort: Clue Count"});
    private final JPanel cardList = new JPanel();
    private final JScrollPane listScroll;
    private final JLabel previewImg = new JLabel();
    private final JLabel previewCode = Theme.caseCode("CASE #001");
    private final JLabel previewTitle = Theme.heading("Select a Case", 22);
    private final JTextArea previewStory = Theme.area();
    private final JLabel previewMeta = new JLabel();
    private final GameButton openBtn = new GameButton("Open Investigation", GameButton.Style.PRIMARY).setIconKind("play");

    private final List<CaseCard> cards = new ArrayList<>();
    private final Set<String> solvedTitles = new HashSet<>();
    private Case selectedCase = null;

    public CaseArchivePanel(MainFrame frame) {
        super(new BorderLayout(Theme.SPACE_MD, Theme.SPACE_MD));
        this.frame = frame;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 22, 16, 22));

        // Top header bar
        GamePanel header = new GamePanel(new BorderLayout(16, 0));
        header.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        header.setTopAccentLine(true);

        JPanel headLeft = new JPanel(new GridLayout(2, 1, 0, 2));
        headLeft.setOpaque(false);
        headLeft.add(Theme.caption("02  •  CASE ARCHIVE & DISPATCH"));
        detectiveLbl.setFont(Theme.fontHeading(22));
        detectiveLbl.setForeground(Theme.TEXT);
        headLeft.add(detectiveLbl);

        JPanel headRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headRight.setOpaque(false);
        headRight.add(rankBadge);
        GameButton histBtn = new GameButton("History", GameButton.Style.SECONDARY).setIconKind("history");
        histBtn.addActionListener(e -> frame.show(MainFrame.HISTORY));
        GameButton switchBtn = new GameButton("Switch", GameButton.Style.GHOST).setIconKind("back");
        switchBtn.addActionListener(e -> frame.show(MainFrame.WELCOME));
        headRight.add(histBtn);
        headRight.add(switchBtn);

        header.add(headLeft, BorderLayout.WEST);
        header.add(headRight, BorderLayout.EAST);

        // Filter toolbar
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        searchField.setPreferredSize(new Dimension(280, 38));
        searchField.addChangeListener(this::rebuildList);
        Theme.styleComboBox(diffFilter);
        Theme.styleComboBox(statusFilter);
        Theme.styleComboBox(sortBox);
        diffFilter.addActionListener(e -> rebuildList());
        statusFilter.addActionListener(e -> rebuildList());
        sortBox.addActionListener(e -> rebuildList());

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        filters.add(diffFilter);
        filters.add(statusFilter);
        filters.add(sortBox);

        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(filters, BorderLayout.EAST);

        // Scrollable list of case cards
        cardList.setOpaque(false);
        cardList.setLayout(new BoxLayout(cardList, BoxLayout.Y_AXIS));
        listScroll = Theme.scrollPane(cardList);

        JPanel leftCol = new JPanel(new BorderLayout(0, 10));
        leftCol.setOpaque(false);
        leftCol.add(toolbar, BorderLayout.NORTH);
        leftCol.add(listScroll, BorderLayout.CENTER);

        // Right case briefing drawer
        GamePanel preview = new GamePanel(new BorderLayout(0, 12));
        preview.setPreferredSize(new Dimension(330, 0));
        preview.setCornerStamp("CLASSIFIED");
        preview.setTopAccentLine(true);
        preview.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel pTop = new JPanel();
        pTop.setOpaque(false);
        pTop.setLayout(new BoxLayout(pTop, BoxLayout.Y_AXIS));
        previewImg.setAlignmentX(LEFT_ALIGNMENT);
        previewCode.setAlignmentX(LEFT_ALIGNMENT);
        previewTitle.setAlignmentX(LEFT_ALIGNMENT);
        previewMeta.setFont(Theme.fontMono(11));
        previewMeta.setForeground(Theme.GOLD);
        previewMeta.setAlignmentX(LEFT_ALIGNMENT);

        pTop.add(Theme.sectionHeader("FILE", "Briefing Preview", "ACTIVE"));
        pTop.add(Box.createVerticalStrut(10));
        pTop.add(previewImg);
        pTop.add(Box.createVerticalStrut(10));
        pTop.add(previewCode);
        pTop.add(Box.createVerticalStrut(2));
        pTop.add(previewTitle);
        pTop.add(Box.createVerticalStrut(6));
        pTop.add(previewMeta);

        previewStory.setOpaque(false);
        previewStory.setFont(Theme.fontBody(13));
        previewStory.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));

        openBtn.setPreferredSize(new Dimension(260, 44));
        openBtn.addActionListener(e -> openSelected());

        preview.add(pTop, BorderLayout.NORTH);
        preview.add(Theme.scrollPane(previewStory), BorderLayout.CENTER);
        preview.add(openBtn, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(leftCol, BorderLayout.CENTER);
        body.add(preview, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override public void onShow() {
        String det = frame.getDetective() != null ? frame.getDetective().getName() : "Guest";
        int sessionScore = frame.getDetective() != null ? frame.getDetective().getTotalScore() : 0;
        detectiveLbl.setText("Detective " + det + "  •  Session Score: " + sessionScore);
        rankBadge.setRank(RankBadge.rankForScore(sessionScore), true);

        new SwingWorker<List<ResultRecord>, Void>() {
            @Override protected List<ResultRecord> doInBackground() throws Exception {
                return frame.getRepository().findAll();
            }
            @Override protected void done() {
                solvedTitles.clear();
                int bestTotal = sessionScore;
                try {
                    for (ResultRecord r : get()) {
                        if (r.isSolved()) {
                            solvedTitles.add(r.getCaseTitle());
                            bestTotal += r.getScore() / 2;
                        }
                    }
                    rankBadge.setRank(RankBadge.rankForScore(bestTotal), false);
                } catch (Exception ignored) { }
                rebuildList();
            }
        }.execute();
    }

    private void rebuildList() {
        cardList.removeAll();
        cards.clear();
        String query = searchField.getText().trim().toLowerCase();
        String df = (String) diffFilter.getSelectedItem();
        String sf = (String) statusFilter.getSelectedItem();
        String srt = (String) sortBox.getSelectedItem();

        List<Case> filtered = new ArrayList<>();
        for (Case c : frame.getCases()) {
            boolean solved = solvedTitles.contains(c.getTitle());
            if (!query.isEmpty() && !(c.getTitle().toLowerCase().contains(query)
                || c.getStory().toLowerCase().contains(query)
                || String.valueOf(c.getId()).contains(query))) continue;
            if ("Easy".equals(df) && c.getDifficulty() != Difficulty.EASY) continue;
            if ("Medium".equals(df) && c.getDifficulty() != Difficulty.MEDIUM) continue;
            if ("Hard".equals(df) && c.getDifficulty() != Difficulty.HARD) continue;
            if ("Solved".equals(sf) && !solved) continue;
            if ("Open".equals(sf) && solved) continue;
            filtered.add(c);
        }

        if ("Sort: Title A–Z".equals(srt)) {
            filtered.sort(Comparator.comparing(Case::getTitle));
        } else if ("Sort: Difficulty".equals(srt)) {
            filtered.sort(Comparator.comparingInt(c -> c.getDifficulty().ordinal()));
        } else if ("Sort: Clue Count".equals(srt)) {
            filtered.sort((a, b) -> Integer.compare(b.getEvidence().size(), a.getEvidence().size()));
        } else {
            filtered.sort(Comparator.comparingInt(Case::getId));
        }

        if (filtered.isEmpty()) {
            cardList.add(new EmptyStatePanel("search", "No Matching Cases", "Try clearing your search or changing filters."));
        } else {
            for (Case c : filtered) {
                boolean solved = solvedTitles.contains(c.getTitle());
                CaseCard cc = new CaseCard(c, solved, false, () -> selectCase(c), this::openSelected);
                cards.add(cc);
                cardList.add(cc);
                cardList.add(Box.createVerticalStrut(10));
            }
            if (selectedCase == null || !filtered.contains(selectedCase)) {
                selectCase(filtered.get(0));
            } else {
                selectCase(selectedCase);
            }
        }
        cardList.revalidate();
        cardList.repaint();
    }

    private void selectCase(Case c) {
        this.selectedCase = c;
        for (CaseCard cc : cards) cc.setSelected(cc.getCase().equals(c));
        previewImg.setIcon(CaseAssets.caseThumbnail(c, 286, 152));
        previewCode.setText(String.format("CASE #%03d  •  %s", c.getId(), c.getDifficulty().getLabel().toUpperCase()));
        previewTitle.setText(c.getTitle());
        previewMeta.setText(c.getSuspects().size() + " Suspects  •  " + c.getWitnesses().size()
            + " Witnesses  •  " + c.getEvidence().size() + " Clues");
        previewStory.setText(c.getStory() + "\n\nPrimary Objective:\nExamine physical and digital evidence, "
            + "cross-check alibis during interrogation, and accuse the culprit to close the case.");
    }

    private void openSelected() {
        if (selectedCase == null) {
            GameDialog.warning(this, "No Case Selected", "Choose a case dossier from the archive first.");
            return;
        }
        final Case target = selectedCase;
        frame.showLoading("OPENING CASE #" + String.format("%03d", target.getId()),
            target.getTitle() + " — Loading forensic dossier", 950, () -> frame.startCase(target));
    }
}
