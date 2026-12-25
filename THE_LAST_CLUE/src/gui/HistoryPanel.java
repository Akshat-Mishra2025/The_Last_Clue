package gui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.ResultRecord;

/**
 * Full Detective History & Analytics Dashboard featuring:
 * - 6 StatisticsCards (Played, Solved, Failed, Highest, Average, Accuracy)
 * - Custom Graphics2D Circular Progress Rings, Bar Chart, Pie Chart, Score-History Line Graph
 * - Searchable, filterable, sortable Recent Investigations table
 * - Storage-status badge (MySQL database / Local files / Offline mode)
 * - Empty-history illustration and animated delete confirmation
 */
public class HistoryPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final StatisticsCard playedCard = new StatisticsCard("Cases Played", "0", "Total recorded", Theme.INFO);
    private final StatisticsCard solvedCard = new StatisticsCard("Cases Solved", "0", "Correct verdicts", Theme.SUCCESS);
    private final StatisticsCard failedCard = new StatisticsCard("Cases Failed", "0", "Missed culprits", Theme.ERROR);
    private final StatisticsCard highCard = new StatisticsCard("Highest Score", "0", "Best performance", Theme.GOLD);
    private final StatisticsCard avgCard = new StatisticsCard("Average Score", "0", "Mean per case", Theme.ACCENT_BRIGHT);
    private final StatisticsCard accCard = new StatisticsCard("Accuracy", "0%", "Solve ratio", Theme.SUCCESS);

    private final ProgressRing accuracyRing = new ProgressRing("Accuracy", 0, Theme.SUCCESS);
    private final JLabel storageBadge = new JLabel();
    private final GameTextField searchField = new GameTextField("Filter by detective or case title...", true);
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All Outcomes", "Solved Only", "Failed Only"});

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Detective", "Case", "Score", "Solved", "Played"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
        @Override public Class<?> getColumnClass(int col) {
            if (col == 0 || col == 3) return Integer.class;
            return String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final JPanel tableContainer = new JPanel(new CardLayout());
    private final ChartPanel barChart = new ChartPanel(ChartPanel.Mode.BAR);
    private final ChartPanel lineChart = new ChartPanel(ChartPanel.Mode.LINE);
    private final ChartPanel pieChart = new ChartPanel(ChartPanel.Mode.PIE);

    private List<ResultRecord> cached = new ArrayList<>();

    public HistoryPanel(MainFrame frame) {
        super(new BorderLayout(12, 12));
        this.frame = frame;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 22, 16, 22));

        // Top header
        GamePanel header = new GamePanel(new BorderLayout(12, 0));
        header.setTopAccentLine(true);
        header.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        JPanel hl = new JPanel(new GridLayout(2, 1, 0, 2));
        hl.setOpaque(false);
        hl.add(Theme.caption("ARCHIVE TELEMETRY  •  CASE HISTORY"));
        hl.add(Theme.heading("Detective Performance Records", 22));

        JPanel hr = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        hr.setOpaque(false);
        storageBadge.setFont(Theme.fontMonoBold(10));
        hr.add(storageBadge);
        GameButton back = new GameButton("Back", GameButton.Style.SECONDARY).setIconKind("back");
        back.addActionListener(e -> frame.show(frame.getDetective() != null ? MainFrame.CASES : MainFrame.WELCOME));
        hr.add(back);
        header.add(hl, BorderLayout.WEST);
        header.add(hr, BorderLayout.EAST);

        // 6 Statistics cards row
        JPanel statsGrid = new JPanel(new GridLayout(1, 6, 10, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(playedCard);
        statsGrid.add(solvedCard);
        statsGrid.add(failedCard);
        statsGrid.add(highCard);
        statsGrid.add(avgCard);
        statsGrid.add(accCard);

        // Charts row
        JPanel chartsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        chartsRow.setOpaque(false);
        chartsRow.setPreferredSize(new Dimension(0, 175));
        chartsRow.add(wrapChart("SCORE TREND", lineChart));
        chartsRow.add(wrapChart("CASE SCORES", barChart));
        chartsRow.add(wrapChart("OUTCOME SPLIT", pieChart));
        GamePanel ringCard = new GamePanel(new BorderLayout());
        ringCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        ringCard.add(Theme.caption("ACCURACY RING"), BorderLayout.NORTH);
        ringCard.add(accuracyRing, BorderLayout.CENTER);
        chartsRow.add(ringCard);

        // Table + filter bar
        GamePanel tableCard = new GamePanel(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JPanel filterBar = new JPanel(new BorderLayout(10, 0));
        filterBar.setOpaque(false);
        searchField.setPreferredSize(new Dimension(280, 36));
        searchField.addChangeListener(this::applyFilter);
        Theme.styleComboBox(statusFilter);
        statusFilter.addActionListener(e -> applyFilter());

        JPanel fRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        fRight.setOpaque(false);
        fRight.add(statusFilter);
        GameButton delBtn = new GameButton("Delete Selected", GameButton.Style.DANGER);
        delBtn.addActionListener(e -> deleteSelected());
        fRight.add(delBtn);

        filterBar.add(searchField, BorderLayout.CENTER);
        filterBar.add(fRight, BorderLayout.EAST);

        Theme.style(table);
        table.setRowSorter(sorter);
        tableContainer.setOpaque(false);
        tableContainer.add(Theme.scrollPane(table), "table");
        tableContainer.add(new EmptyStatePanel("history", "No Investigations Recorded",
            "Complete a case dossier to see your score analytics and history here."), "empty");

        tableCard.add(filterBar, BorderLayout.NORTH);
        tableCard.add(tableContainer, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        JPanel topBlocks = new JPanel(new BorderLayout(0, 12));
        topBlocks.setOpaque(false);
        topBlocks.add(statsGrid, BorderLayout.NORTH);
        topBlocks.add(chartsRow, BorderLayout.CENTER);
        center.add(topBlocks, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel wrapChart(String cap, ChartPanel cp) {
        GamePanel p = new GamePanel(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        p.add(Theme.caption(cap), BorderLayout.NORTH);
        p.add(cp, BorderLayout.CENTER);
        return p;
    }

    @Override public void onShow() {
        String label = frame.getStorage().getLabel();
        boolean isDb = label.toLowerCase().contains("mysql");
        storageBadge.setText(isDb ? "● DATABASE: MYSQL" : "● LOCAL OFFLINE MODE");
        storageBadge.setForeground(isDb ? Theme.SUCCESS : Theme.GOLD);

        new SwingWorker<List<ResultRecord>, Void>() {
            @Override protected List<ResultRecord> doInBackground() throws Exception {
                return frame.getRepository().findAll();
            }
            @Override protected void done() {
                try {
                    cached = get();
                    updateStatsAndCharts();
                    applyFilter();
                } catch (Exception ex) {
                    frame.notifyError("Could not load history: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void updateStatsAndCharts() {
        int total = cached.size(), solved = 0, high = 0, sum = 0;
        for (ResultRecord r : cached) {
            if (r.isSolved()) solved++;
            if (r.getScore() > high) high = r.getScore();
            sum += r.getScore();
        }
        int failed = total - solved;
        int avg = total == 0 ? 0 : Math.round((float) sum / total);
        int acc = total == 0 ? 0 : Math.round((float) solved * 100f / total);

        playedCard.setNumericValue(total, "");
        solvedCard.setNumericValue(solved, "");
        failedCard.setNumericValue(failed, "");
        highCard.setNumericValue(high, "");
        avgCard.setNumericValue(avg, "");
        accCard.setNumericValue(acc, "%");
        accuracyRing.setValue(acc, true);

        barChart.setData(cached);
        lineChart.setData(cached);
        pieChart.setPie(solved, failed);
    }

    private void applyFilter() {
        model.setRowCount(0);
        String q = searchField.getText().trim().toLowerCase();
        String sf = (String) statusFilter.getSelectedItem();
        for (ResultRecord r : cached) {
            if (!q.isEmpty() && !(r.getDetective().toLowerCase().contains(q)
                || r.getCaseTitle().toLowerCase().contains(q))) continue;
            if ("Solved Only".equals(sf) && !r.isSolved()) continue;
            if ("Failed Only".equals(sf) && r.isSolved()) continue;
            model.addRow(new Object[]{r.getId(), r.getDetective(), r.getCaseTitle(),
                r.getScore(), r.isSolved() ? "Yes" : "No", r.getPlayedAt()});
        }
        ((CardLayout) tableContainer.getLayout()).show(tableContainer, model.getRowCount() == 0 ? "empty" : "table");
    }

    private void deleteSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            GameDialog.warning(this, "No Row Selected", "Select an investigation record from the table to delete.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (Integer) model.getValueAt(modelRow, 0);
        boolean ok = GameDialog.confirm(this, "Delete History Record",
            "Permanently delete investigation record #" + id + " from " + frame.getStorage().getLabel() + "?",
            "Delete Record", "Cancel");
        if (!ok) return;
        try {
            frame.getRepository().delete(id);
            frame.notifySuccess("Deleted record #" + id + ".");
            onShow();
        } catch (exception.DataAccessException ex) {
            GameDialog.error(this, "Delete Failed", ex.getMessage());
        }
    }

    /** Custom Graphics2D chart renderer supporting BAR, LINE, and PIE charts. */
    private static class ChartPanel extends JComponent {
        enum Mode { BAR, LINE, PIE }
        private final Mode mode;
        private List<ResultRecord> records = new ArrayList<>();
        private int solvedCount = 0, failedCount = 0;

        ChartPanel(Mode mode) { this.mode = mode; setOpaque(false); }
        void setData(List<ResultRecord> recs) { this.records = recs == null ? new ArrayList<>() : recs; repaint(); }
        void setPie(int solved, int failed) { this.solvedCount = solved; this.failedCount = failed; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.setupQuality(g2);
            int w = getWidth(), h = getHeight();

            if (mode == Mode.PIE) {
                int total = solvedCount + failedCount;
                int size = Math.min(w, h) - 22;
                int x = (w - size) / 2, y = (h - size) / 2;
                if (total == 0) {
                    g2.setColor(Theme.alpha(Theme.BORDER, 150));
                    g2.fillOval(x, y, size, size);
                } else {
                    int sAngle = Math.round(360f * solvedCount / total);
                    g2.setColor(Theme.SUCCESS);
                    g2.fillArc(x, y, size, size, 90, -sAngle);
                    g2.setColor(Theme.ERROR);
                    g2.fillArc(x, y, size, size, 90 - sAngle, -(360 - sAngle));
                    g2.setColor(Theme.PANEL);
                    int inner = size / 2;
                    g2.fillOval(x + inner / 2, y + inner / 2, inner, inner);
                    g2.setFont(Theme.fontMonoBold(12));
                    g2.setColor(Theme.TEXT);
                    String lbl = solvedCount + "/" + total;
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(lbl, w / 2 - fm.stringWidth(lbl) / 2, h / 2 + 4);
                }
                g2.dispose();
                return;
            }

            if (records.isEmpty()) {
                g2.setColor(Theme.TEXT_DIM);
                g2.setFont(Theme.fontMono(10));
                String msg = "No data yet";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
                g2.dispose();
                return;
            }

            int start = Math.max(0, records.size() - 8);
            int count = records.size() - start;
            int pad = 16;
            int cw = w - pad * 2, ch = h - pad * 2;

            // Grid lines
            g2.setColor(Theme.alpha(Theme.BORDER, 90));
            g2.drawLine(pad, pad + ch, pad + cw, pad + ch);
            g2.drawLine(pad, pad + ch / 2, pad + cw, pad + ch / 2);

            if (mode == Mode.BAR) {
                int bw = Math.max(10, (cw / Math.max(1, count)) - 8);
                for (int i = 0; i < count; i++) {
                    ResultRecord r = records.get(start + i);
                    int bh = Math.round(ch * (r.getScore() / 100f));
                    int bx = pad + i * (cw / count) + 4;
                    int by = pad + ch - bh;
                    Color bc = r.isSolved() ? Theme.SUCCESS : Theme.ACCENT_BRIGHT;
                    g2.setPaint(new GradientPaint(bx, by, Theme.brighten(bc, 0.2f), bx, by + bh, Theme.darken(bc, 0.2f)));
                    g2.fillRoundRect(bx, by, bw, Math.max(3, bh), 5, 5);
                }
            } else {
                int[] xs = new int[count];
                int[] ys = new int[count];
                for (int i = 0; i < count; i++) {
                    ResultRecord r = records.get(start + i);
                    xs[i] = count == 1 ? pad + cw / 2 : pad + i * cw / (count - 1);
                    ys[i] = pad + ch - Math.round(ch * (r.getScore() / 100f));
                }
                g2.setColor(Theme.GOLD);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < count - 1; i++) g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
                for (int i = 0; i < count; i++) {
                    g2.setColor(Theme.ACCENT_BRIGHT);
                    g2.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
                    g2.setColor(Theme.GOLD);
                    g2.drawOval(xs[i] - 4, ys[i] - 4, 8, 8);
                }
            }
            g2.dispose();
        }
    }
}
