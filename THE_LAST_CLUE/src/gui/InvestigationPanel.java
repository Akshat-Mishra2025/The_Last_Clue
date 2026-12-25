package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import logic.Investigation;
import model.Case;
import model.Evidence;
import model.Suspect;

/**
 * Three-column investigation dashboard featuring:
 * - Animated collapsible navigation sidebar (Evidence, Suspects, Board, Interview, Timeline, Notes, Compare)
 * - Central interactive workspace with sliding tab/card switching
 * - Right live status & telemetry rail (progress ring, discovered/remaining counters, questions asked,
 *   suspects questioned, live animated score, timer, blinking status dot, hint panel, accusation CTA)
 */
public class InvestigationPanel extends JPanel implements Refreshable {
    private final MainFrame frame;

    // Sidebar
    private final JPanel sidebar = new JPanel();
    private boolean sidebarCollapsed = false;
    private final NavigationButton navEvidence = new NavigationButton("Evidence", "evidence");
    private final NavigationButton navSuspects = new NavigationButton("Suspects", "suspects");
    private final NavigationButton navBoard = new NavigationButton("Evidence Board", "board");
    private final NavigationButton navInterview = new NavigationButton("Interrogation", "interview");
    private final NavigationButton navTimeline = new NavigationButton("Timeline", "timeline");
    private final NavigationButton navCompare = new NavigationButton("Compare", "compare");
    private final NavigationButton navNotes = new NavigationButton("Case Notes", "notes");

    // Center workspace cards
    private final CardLayout viewCards = new CardLayout();
    private final JPanel viewStack = new JPanel(viewCards);

    // Evidence tab
    private final JPanel evCardList = new JPanel();
    private final JLabel evPreviewPhoto = new JLabel();
    private final JLabel evPreviewTitle = Theme.heading("Select Evidence", 20);
    private final JLabel evPreviewType = Theme.caption("FORENSIC TRACE");
    private final JTextArea evPreviewText = Theme.area();
    private final GameButton analyseBtn = new GameButton("Analyse Evidence", GameButton.Style.PRIMARY).setIconKind("search");
    private Evidence selectedEvidence = null;

    // Suspects tab
    private final JPanel suspectCardList = new JPanel();
    private final JLabel susPhoto = new JLabel();
    private final JLabel susName = Theme.heading("Select Suspect", 20);
    private final JLabel susOcc = Theme.caption("ROLE");
    private final JTextArea susDetail = Theme.area();
    private final GameButton questionSusBtn = new GameButton("Interrogate Subject", GameButton.Style.GOLD);
    private Suspect selectedSuspect = null;

    // Evidence Board & Interrogation
    private final EvidenceBoard board = new EvidenceBoard();
    private final InterrogationPanel interrogation = new InterrogationPanel();

    // Timeline tab
    private final JPanel timelineList = new JPanel();

    // Compare tab
    private final JComboBox<Evidence> cmpEvA = new JComboBox<>();
    private final JComboBox<Evidence> cmpEvB = new JComboBox<>();
    private final JTextArea cmpEvOutA = Theme.area();
    private final JTextArea cmpEvOutB = Theme.area();
    private final JComboBox<Suspect> cmpSusA = new JComboBox<>();
    private final JComboBox<Suspect> cmpSusB = new JComboBox<>();
    private final JTextArea cmpSusOutA = Theme.area();
    private final JTextArea cmpSusOutB = Theme.area();

    // Case notes tab
    private final JTextArea notesArea = new JTextArea();
    private final JLabel charCountLbl = new JLabel("0 characters");

    // Right status & telemetry rail
    private final JLabel caseCodeLbl = Theme.caseCode("CASE #001");
    private final JLabel caseTitleLbl = Theme.heading("Investigation", 17);
    private final AnimatedLabel statusDot = new AnimatedLabel("ACTIVE INVESTIGATION");
    private final JLabel timerLbl = new JLabel("00:00");
    private final ProgressRing progressRing = new ProgressRing("Progress", 0, Theme.GOLD);
    private final JLabel discoveredLbl = new JLabel("0");
    private final JLabel remainingLbl = new JLabel("0");
    private final JLabel askedLbl = new JLabel("0");
    private final JLabel questionedLbl = new JLabel("0");
    private final AnimatedLabel scoreLbl = new AnimatedLabel("0");
    private final JLabel hintCounterLbl = new JLabel("Hints: 0 / 3");
    private final JTextArea hintArea = Theme.area();
    private final GameButton hintBtn = new GameButton("Reveal Hint (-5 pts)", GameButton.Style.SECONDARY).setIconKind("hint");

    private Timer clockTimer;
    private int lastScoreShown = 0;

    public InvestigationPanel(MainFrame frame) {
        super(new BorderLayout(12, 12));
        this.frame = frame;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));

        // 1. LEFT SIDEBAR
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false);
        GamePanel sideWrap = new GamePanel(new BorderLayout(0, 10));
        sideWrap.setPreferredSize(new Dimension(224, 0));
        sideWrap.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));

        JPanel sideTop = new JPanel(new BorderLayout());
        sideTop.setOpaque(false);
        JLabel sideCap = Theme.caption("  DOSSIER NAV");
        IconButton collapseBtn = new IconButton(IconButton.IconType.MENU, "Toggle sidebar");
        collapseBtn.addActionListener(e -> {
            sidebarCollapsed = !sidebarCollapsed;
            int targetW = sidebarCollapsed ? 72 : 224;
            sideWrap.setPreferredSize(new Dimension(targetW, 0));
            sideCap.setVisible(!sidebarCollapsed);
            for (NavigationButton nb : new NavigationButton[]{navEvidence, navSuspects, navBoard, navInterview, navTimeline, navCompare, navNotes}) {
                nb.setCollapsed(sidebarCollapsed);
            }
            sideWrap.revalidate();
            revalidate();
        });
        sideTop.add(sideCap, BorderLayout.WEST);
        sideTop.add(collapseBtn, BorderLayout.EAST);

        navEvidence.addActionListener(e -> switchView("evidence", navEvidence));
        navSuspects.addActionListener(e -> switchView("suspects", navSuspects));
        navBoard.addActionListener(e -> { board.loadInvestigation(frame.getInvestigation()); switchView("board", navBoard); });
        navInterview.addActionListener(e -> switchView("interview", navInterview));
        navTimeline.addActionListener(e -> { rebuildTimeline(); switchView("timeline", navTimeline); });
        navCompare.addActionListener(e -> { refreshCompare(); switchView("compare", navCompare); });
        navNotes.addActionListener(e -> switchView("notes", navNotes));

        sidebar.add(navEvidence);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navSuspects);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navBoard);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navInterview);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navTimeline);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navCompare);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navNotes);

        GameButton backBtn = new GameButton("Case Archive", GameButton.Style.GHOST).setIconKind("back");
        backBtn.addActionListener(e -> frame.show(MainFrame.CASES));

        sideWrap.add(sideTop, BorderLayout.NORTH);
        sideWrap.add(sidebar, BorderLayout.CENTER);
        sideWrap.add(backBtn, BorderLayout.SOUTH);

        // 2. CENTER WORKSPACE
        viewStack.setOpaque(false);
        viewStack.add(buildEvidenceTab(), "evidence");
        viewStack.add(buildSuspectsTab(), "suspects");
        viewStack.add(board, "board");
        viewStack.add(interrogation, "interview");
        viewStack.add(buildTimelineTab(), "timeline");
        viewStack.add(buildCompareTab(), "compare");
        viewStack.add(buildNotesTab(), "notes");

        // 3. RIGHT TELEMETRY RAIL
        GamePanel rightRail = buildRightRail();

        add(sideWrap, BorderLayout.WEST);
        add(viewStack, BorderLayout.CENTER);
        add(rightRail, BorderLayout.EAST);

        // Live investigation timer
        clockTimer = new Timer(1000, e -> {
            if (!isShowing() || frame.getInvestigation() == null) return;
            frame.getInvestigation().tickSecond();
            timerLbl.setText(Theme.formatTime(frame.getInvestigation().getElapsedSeconds()));
        });
        clockTimer.start();

        switchView("evidence", navEvidence);
    }

    private JPanel buildEvidenceTab() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setOpaque(false);

        evCardList.setOpaque(false);
        evCardList.setLayout(new BoxLayout(evCardList, BoxLayout.Y_AXIS));

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        left.add(Theme.sectionHeader("01", "Forensic Evidence Locker", "PHYSICAL & DIGITAL"), BorderLayout.NORTH);
        left.add(Theme.scrollPane(evCardList), BorderLayout.CENTER);

        GamePanel preview = new GamePanel(new BorderLayout(0, 10));
        preview.setPreferredSize(new Dimension(280, 0));
        preview.setTopAccentLine(true);
        preview.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel pt = new JPanel();
        pt.setOpaque(false);
        pt.setLayout(new BoxLayout(pt, BoxLayout.Y_AXIS));
        evPreviewPhoto.setAlignmentX(LEFT_ALIGNMENT);
        evPreviewType.setAlignmentX(LEFT_ALIGNMENT);
        evPreviewTitle.setAlignmentX(LEFT_ALIGNMENT);
        pt.add(Theme.sectionHeader("LAB", "Inspection Viewer", null));
        pt.add(Box.createVerticalStrut(10));
        pt.add(evPreviewPhoto);
        pt.add(Box.createVerticalStrut(10));
        pt.add(evPreviewType);
        pt.add(evPreviewTitle);

        evPreviewText.setOpaque(false);
        analyseBtn.addActionListener(e -> analyseSelected());

        preview.add(pt, BorderLayout.NORTH);
        preview.add(Theme.scrollPane(evPreviewText), BorderLayout.CENTER);
        preview.add(analyseBtn, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, preview);
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerSize(8);
        split.setResizeWeight(0.60);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildSuspectsTab() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setOpaque(false);

        suspectCardList.setOpaque(false);
        suspectCardList.setLayout(new BoxLayout(suspectCardList, BoxLayout.Y_AXIS));

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        left.add(Theme.sectionHeader("02", "Persons of Interest", "PROFILES"), BorderLayout.NORTH);
        left.add(Theme.scrollPane(suspectCardList), BorderLayout.CENTER);

        GamePanel detail = new GamePanel(new BorderLayout(0, 10));
        detail.setPreferredSize(new Dimension(280, 0));
        detail.setCornerStamp("DOSSIER");
        detail.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel dt = new JPanel();
        dt.setOpaque(false);
        dt.setLayout(new BoxLayout(dt, BoxLayout.Y_AXIS));
        susPhoto.setAlignmentX(LEFT_ALIGNMENT);
        susOcc.setAlignmentX(LEFT_ALIGNMENT);
        susName.setAlignmentX(LEFT_ALIGNMENT);
        dt.add(susPhoto);
        dt.add(Box.createVerticalStrut(10));
        dt.add(susOcc);
        dt.add(susName);

        susDetail.setOpaque(false);
        questionSusBtn.addActionListener(e -> {
            if (selectedSuspect != null) {
                interrogation.focusSubject(selectedSuspect);
                switchView("interview", navInterview);
            }
        });

        detail.add(dt, BorderLayout.NORTH);
        detail.add(Theme.scrollPane(susDetail), BorderLayout.CENTER);
        detail.add(questionSusBtn, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, detail);
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerSize(8);
        split.setResizeWeight(0.60);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildTimelineTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.add(Theme.sectionHeader("05", "Discovery Timeline", "CHRONOLOGICAL"), BorderLayout.NORTH);
        timelineList.setOpaque(false);
        timelineList.setLayout(new BoxLayout(timelineList, BoxLayout.Y_AXIS));
        p.add(Theme.scrollPane(timelineList), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildCompareTab() {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 12));
        p.setOpaque(false);

        // Evidence comparison
        GamePanel evCmp = new GamePanel(new BorderLayout(10, 8));
        evCmp.add(Theme.sectionHeader("CMP-A", "Evidence Comparison", null), BorderLayout.NORTH);
        Theme.styleComboBox(cmpEvA); Theme.styleComboBox(cmpEvB);
        cmpEvA.addActionListener(e -> updateCompareText());
        cmpEvB.addActionListener(e -> updateCompareText());
        JPanel evGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        evGrid.setOpaque(false);
        evGrid.add(wrapCmp(cmpEvA, cmpEvOutA));
        evGrid.add(wrapCmp(cmpEvB, cmpEvOutB));
        evCmp.add(evGrid, BorderLayout.CENTER);

        // Suspect comparison
        GamePanel susCmp = new GamePanel(new BorderLayout(10, 8));
        susCmp.add(Theme.sectionHeader("CMP-B", "Suspect Comparison", null), BorderLayout.NORTH);
        Theme.styleComboBox(cmpSusA); Theme.styleComboBox(cmpSusB);
        cmpSusA.addActionListener(e -> updateCompareText());
        cmpSusB.addActionListener(e -> updateCompareText());
        JPanel susGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        susGrid.setOpaque(false);
        susGrid.add(wrapCmp(cmpSusA, cmpSusOutA));
        susGrid.add(wrapCmp(cmpSusB, cmpSusOutB));
        susCmp.add(susGrid, BorderLayout.CENTER);

        p.add(evCmp);
        p.add(susCmp);
        return p;
    }

    private JPanel wrapCmp(JComboBox<?> box, JTextArea out) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(box, BorderLayout.NORTH);
        out.setOpaque(false);
        p.add(Theme.scrollPane(out), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildNotesTab() {
        GamePanel p = new GamePanel(new BorderLayout(0, 10));
        p.setTopAccentLine(true);
        p.setCornerStamp("PRIVATE");
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        p.add(Theme.sectionHeader("07", "Detective Case Notes", "AUTOSAVED"), BorderLayout.NORTH);

        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBackground(Theme.PANEL);
        notesArea.setForeground(Theme.TEXT);
        notesArea.setCaretColor(Theme.ACCENT_BRIGHT);
        notesArea.setSelectionColor(Theme.alpha(Theme.ACCENT, 160));
        notesArea.setSelectedTextColor(Color.WHITE);
        notesArea.setFont(Theme.fontMono(14));
        notesArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        notesArea.getDocument().addDocumentListener(new DocumentListener() {
            private void sync() {
                String txt = notesArea.getText();
                charCountLbl.setText(txt.length() + " characters");
                if (frame.getInvestigation() != null) frame.getInvestigation().setNotes(txt);
            }
            @Override public void insertUpdate(DocumentEvent e) { sync(); }
            @Override public void removeUpdate(DocumentEvent e) { sync(); }
            @Override public void changedUpdate(DocumentEvent e) { sync(); }
        });

        JPanel foot = new JPanel(new BorderLayout());
        foot.setOpaque(false);
        charCountLbl.setFont(Theme.fontMono(11));
        charCountLbl.setForeground(Theme.GOLD);
        JLabel hint = new JLabel("Write contradictions, timestamps, and motives here.");
        hint.setFont(Theme.fontBody(11));
        hint.setForeground(Theme.TEXT_DIM);
        foot.add(hint, BorderLayout.WEST);
        foot.add(charCountLbl, BorderLayout.EAST);

        p.add(Theme.scrollPane(notesArea), BorderLayout.CENTER);
        p.add(foot, BorderLayout.SOUTH);
        return p;
    }

    private GamePanel buildRightRail() {
        GamePanel rail = new GamePanel(new BorderLayout(0, 10));
        rail.setPreferredSize(new Dimension(252, 0));
        rail.setTopAccentLine(true);
        rail.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        statusDot.setFont(Theme.fontMonoBold(9));
        statusDot.setForeground(Theme.SUCCESS);
        statusDot.setBlinkingDot(true, Theme.SUCCESS);
        statusDot.setAlignmentX(LEFT_ALIGNMENT);

        caseCodeLbl.setAlignmentX(LEFT_ALIGNMENT);
        caseTitleLbl.setAlignmentX(LEFT_ALIGNMENT);

        JPanel timerRow = new JPanel(new BorderLayout());
        timerRow.setOpaque(false);
        timerRow.setAlignmentX(LEFT_ALIGNMENT);
        timerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel tCap = new JLabel("ELAPSED TIME");
        tCap.setFont(Theme.fontMono(10));
        tCap.setForeground(Theme.TEXT_DIM);
        timerLbl.setFont(Theme.fontMonoBold(13));
        timerLbl.setForeground(Theme.GOLD);
        timerRow.add(tCap, BorderLayout.WEST);
        timerRow.add(timerLbl, BorderLayout.EAST);

        progressRing.setAlignmentX(CENTER_ALIGNMENT);
        progressRing.setPreferredSize(new Dimension(110, 110));

        JPanel ringWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        ringWrap.setOpaque(false);
        ringWrap.setAlignmentX(LEFT_ALIGNMENT);
        ringWrap.add(progressRing);

        // Mini telemetry grid
        JPanel metrics = new JPanel(new GridLayout(2, 2, 6, 6));
        metrics.setOpaque(false);
        metrics.setAlignmentX(LEFT_ALIGNMENT);
        metrics.add(miniMetric("DISCOVERED", discoveredLbl, Theme.SUCCESS));
        metrics.add(miniMetric("REMAINING", remainingLbl, Theme.WARNING));
        metrics.add(miniMetric("QUESTIONS", askedLbl, Theme.INFO));
        metrics.add(miniMetric("SUBJECTS", questionedLbl, Theme.GOLD));

        // Live score pill
        GamePanel scoreBox = new GamePanel(new BorderLayout());
        scoreBox.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        scoreBox.setShadow(false);
        scoreBox.setAlignmentX(LEFT_ALIGNMENT);
        scoreBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JLabel sCap = Theme.caption("LIVE SCORE");
        scoreLbl.setFont(Theme.fontMonoBold(22));
        scoreLbl.setForeground(Theme.GOLD);
        scoreBox.add(sCap, BorderLayout.WEST);
        scoreBox.add(scoreLbl, BorderLayout.EAST);

        // Hint panel
        hintCounterLbl.setFont(Theme.fontMonoBold(10));
        hintCounterLbl.setForeground(Theme.GOLD);
        hintArea.setFont(Theme.fontBody(11));
        hintArea.setText("Need a lead? Request a forensic hint.");
        hintArea.setBackground(Theme.PANEL);
        hintBtn.addActionListener(e -> revealHint());

        top.add(statusDot);
        top.add(Box.createVerticalStrut(4));
        top.add(caseCodeLbl);
        top.add(caseTitleLbl);
        top.add(Box.createVerticalStrut(6));
        top.add(timerRow);
        top.add(Theme.separator(false));
        top.add(ringWrap);
        top.add(metrics);
        top.add(Box.createVerticalStrut(8));
        top.add(scoreBox);

        JPanel hintPanel = new JPanel(new BorderLayout(0, 6));
        hintPanel.setOpaque(false);
        hintPanel.add(hintCounterLbl, BorderLayout.NORTH);
        hintPanel.add(Theme.scrollPane(hintArea), BorderLayout.CENTER);
        hintPanel.add(hintBtn, BorderLayout.SOUTH);

        GameButton accuseBtn = new GameButton("Make an Accusation", GameButton.Style.DANGER).setIconKind("shield");
        accuseBtn.setPreferredSize(new Dimension(220, 44));
        accuseBtn.addActionListener(e -> accuse());

        rail.add(top, BorderLayout.NORTH);
        rail.add(hintPanel, BorderLayout.CENTER);
        rail.add(accuseBtn, BorderLayout.SOUTH);
        return rail;
    }

    private JPanel miniMetric(String cap, JLabel val, Color c) {
        GamePanel box = new GamePanel(new GridLayout(2, 1, 0, 1));
        box.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        box.setShadow(false);
        JLabel cl = new JLabel(cap);
        cl.setFont(Theme.fontMonoBold(8));
        cl.setForeground(Theme.TEXT_DIM);
        val.setFont(Theme.fontMonoBold(15));
        val.setForeground(c);
        box.add(cl);
        box.add(val);
        return box;
    }

    private void switchView(String name, NavigationButton activeBtn) {
        for (NavigationButton nb : new NavigationButton[]{navEvidence, navSuspects, navBoard, navInterview, navTimeline, navCompare, navNotes}) {
            nb.setActive(nb == activeBtn);
        }
        viewCards.show(viewStack, name);
    }

    @Override public void onShow() {
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        Case c = inv.getCase();
        caseCodeLbl.setText(String.format("CASE #%03d  •  %s", c.getId(), c.getDifficulty().getLabel().toUpperCase()));
        caseTitleLbl.setText(c.getTitle());
        timerLbl.setText(Theme.formatTime(inv.getElapsedSeconds()));
        notesArea.setText(inv.getNotes());
        lastScoreShown = inv.getCurrentEstimatedScore();
        scoreLbl.setText(String.valueOf(lastScoreShown));

        hintArea.setText(inv.getHintsRevealed().isEmpty()
            ? "Need a lead? Request a forensic hint."
            : String.join("\n\n", inv.getHintsRevealed()));
        hintCounterLbl.setText("Hints: " + inv.getHintsUsed() + " / " + inv.getMaxHints());

        selectedEvidence = c.getEvidence().isEmpty() ? null : c.getEvidence().get(0);
        selectedSuspect = c.getSuspects().isEmpty() ? null : c.getSuspects().get(0);
        interrogation.load(inv, this::refreshTelemetry);
        board.loadInvestigation(inv);
        refreshEvidence();
        refreshSuspects();
        refreshCompare();
        rebuildTimeline();
        refreshTelemetry();
    }

    private void refreshEvidence() {
        evCardList.removeAll();
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        List<Evidence> list = inv.getCase().getEvidence();
        for (int i = 0; i < list.size(); i++) {
            final Evidence ev = list.get(i);
            final boolean anal = inv.isCollected(ev);
            EvidenceCard card = new EvidenceCard(i + 1, ev, anal, () -> {
                selectedEvidence = ev;
                updateEvidencePreview();
                refreshEvidenceSelection();
            });
            card.setSelected(ev.equals(selectedEvidence));
            evCardList.add(card);
            evCardList.add(Box.createVerticalStrut(8));
        }
        updateEvidencePreview();
        evCardList.revalidate();
        evCardList.repaint();
    }

    private void refreshEvidenceSelection() {
        for (Component c : evCardList.getComponents()) {
            if (c instanceof EvidenceCard) {
                EvidenceCard ec = (EvidenceCard) c;
                ec.setSelected(ec.getEvidence().equals(selectedEvidence));
            }
        }
    }

    private void updateEvidencePreview() {
        Investigation inv = frame.getInvestigation();
        if (selectedEvidence == null || inv == null) return;
        boolean anal = inv.isCollected(selectedEvidence);
        evPreviewPhoto.setIcon(CaseAssets.evidencePhoto(selectedEvidence, 240, 128, anal));
        evPreviewType.setText(selectedEvidence.getType().getLabel().toUpperCase() + (anal ? "  •  ANALYSED" : "  •  UNANALYSED"));
        evPreviewType.setForeground(anal ? Theme.SUCCESS : Theme.WARNING);
        evPreviewTitle.setText(selectedEvidence.getTitle());
        evPreviewText.setText(anal ? selectedEvidence.analyze() : "This item has not yet been examined by the lab.\nClick 'Analyse Evidence' to uncover forensic findings.");
        analyseBtn.setText(anal ? "Re-Read Report" : "Analyse Evidence");
    }

    private void analyseSelected() {
        Investigation inv = frame.getInvestigation();
        if (selectedEvidence == null || inv == null) return;
        boolean wasNew = !inv.isCollected(selectedEvidence);
        inv.collect(selectedEvidence);
        refreshEvidence();
        refreshTelemetry();
        if (wasNew) {
            frame.notifySuccess("Analysed: " + selectedEvidence.getTitle());
        } else {
            frame.notifyInfo("Reviewed report for " + selectedEvidence.getTitle());
        }
    }

    private void refreshSuspects() {
        suspectCardList.removeAll();
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        for (Suspect s : inv.getCase().getSuspects()) {
            boolean questioned = inv.getDialogueLog().stream().anyMatch(d -> d.startsWith(s.getName() + "|"));
            SuspectCard sc = new SuspectCard(s, inv.getSuspicionPercent(s), questioned, () -> {
                selectedSuspect = s;
                updateSuspectPreview();
                refreshSuspects();
            });
            sc.setSelected(s.equals(selectedSuspect));
            suspectCardList.add(sc);
            suspectCardList.add(Box.createVerticalStrut(10));
        }
        updateSuspectPreview();
        suspectCardList.revalidate();
        suspectCardList.repaint();
    }

    private void updateSuspectPreview() {
        Investigation inv = frame.getInvestigation();
        if (selectedSuspect == null || inv == null) return;
        susPhoto.setIcon(CaseAssets.portrait(selectedSuspect.getName(), 92, true));
        susOcc.setText("ROLE: " + CaseAssets.extractOccupation(selectedSuspect.getName()).toUpperCase());
        susName.setText(CaseAssets.cleanName(selectedSuspect.getName()));
        susDetail.setText("STATED ALIBI:\n" + selectedSuspect.getAlibi()
            + "\n\nSUSPICION INDEX: " + inv.getSuspicionPercent(selectedSuspect) + "%"
            + "\n\nSTATUS: Check interrogation statements against physical and digital evidence.");
    }

    private void rebuildTimeline() {
        timelineList.removeAll();
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        List<Evidence> order = inv.getCollectedOrder();
        if (order.isEmpty()) {
            timelineList.add(new EmptyStatePanel("folder", "Timeline Empty", "Analyse evidence clues to populate the forensic timeline."));
        } else {
            for (int i = 0; i < order.size(); i++) {
                Evidence ev = order.get(i);
                Long ts = inv.getCollectedTimestamp(ev);
                GamePanel row = new GamePanel(new BorderLayout(12, 4));
                row.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
                JLabel time = new JLabel(String.format("STEP %02d  •  T+%s", i + 1, Theme.formatTime(ts == null ? 0 : ts)));
                time.setFont(Theme.fontMonoBold(10));
                time.setForeground(Theme.GOLD);
                JLabel title = new JLabel(ev.getTitle() + "  (" + ev.getType().getLabel() + ")");
                title.setFont(Theme.fontBodyBold(13));
                title.setForeground(Theme.TEXT);
                JLabel f = new JLabel(ev.getFinding());
                f.setFont(Theme.fontBody(12));
                f.setForeground(Theme.TEXT_MUTED);
                row.add(time, BorderLayout.NORTH);
                row.add(title, BorderLayout.CENTER);
                row.add(f, BorderLayout.SOUTH);
                timelineList.add(row);
                timelineList.add(Box.createVerticalStrut(8));
            }
        }
        timelineList.revalidate();
        timelineList.repaint();
    }

    private void refreshCompare() {
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        cmpEvA.removeAllItems(); cmpEvB.removeAllItems();
        for (Evidence e : inv.getCase().getEvidence()) { cmpEvA.addItem(e); cmpEvB.addItem(e); }
        if (cmpEvB.getItemCount() > 1) cmpEvB.setSelectedIndex(1);

        cmpSusA.removeAllItems(); cmpSusB.removeAllItems();
        for (Suspect s : inv.getCase().getSuspects()) { cmpSusA.addItem(s); cmpSusB.addItem(s); }
        if (cmpSusB.getItemCount() > 1) cmpSusB.setSelectedIndex(1);
        updateCompareText();
    }

    private void updateCompareText() {
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        Evidence ea = (Evidence) cmpEvA.getSelectedItem();
        Evidence eb = (Evidence) cmpEvB.getSelectedItem();
        cmpEvOutA.setText(ea == null ? "" : ea.getType().getLabel() + "\n" + (inv.isCollected(ea) ? ea.getFinding() : "Not yet analysed."));
        cmpEvOutB.setText(eb == null ? "" : eb.getType().getLabel() + "\n" + (inv.isCollected(eb) ? eb.getFinding() : "Not yet analysed."));

        Suspect sa = (Suspect) cmpSusA.getSelectedItem();
        Suspect sb = (Suspect) cmpSusB.getSelectedItem();
        cmpSusOutA.setText(sa == null ? "" : sa.describe() + "\nSuspicion: " + inv.getSuspicionPercent(sa) + "%");
        cmpSusOutB.setText(sb == null ? "" : sb.describe() + "\nSuspicion: " + inv.getSuspicionPercent(sb) + "%");
    }

    private void revealHint() {
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        String hint = inv.useHint();
        if (hint == null) {
            frame.notifyWarning("All hints already revealed for this case.");
            return;
        }
        hintArea.setText(String.join("\n\n", inv.getHintsRevealed()));
        hintCounterLbl.setText("Hints: " + inv.getHintsUsed() + " / " + inv.getMaxHints());
        refreshTelemetry();
        frame.notifyWarning("Hint revealed (-5 pts penalty).");
    }

    private void refreshTelemetry() {
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        int disc = inv.getCollectedCount();
        int rem = inv.getRemainingEvidenceCount();
        int asked = inv.getAskedCount();
        int quest = inv.getSuspectsQuestionedCount();
        int score = inv.getCurrentEstimatedScore();
        int pct = inv.getCompletionPercent();

        discoveredLbl.setText(String.valueOf(disc));
        remainingLbl.setText(String.valueOf(rem));
        askedLbl.setText(String.valueOf(asked));
        questionedLbl.setText(String.valueOf(quest));
        progressRing.setValue(pct, true);

        navEvidence.setBadge(disc + "/" + inv.getCase().getEvidence().size());
        navInterview.setBadge(String.valueOf(asked));

        if (score != lastScoreShown) {
            scoreLbl.animateNumber(lastScoreShown, score, "", "", 450);
            lastScoreShown = score;
        }
    }

    private void accuse() {
        Investigation inv = frame.getInvestigation();
        if (inv == null) return;
        if (inv.getCollectedCount() == 0) {
            GameDialog.warning(this, "Insufficient Evidence", "Analyse at least one piece of evidence before accusing a suspect.");
            return;
        }
        frame.show(MainFrame.VERDICT);
    }
}
