package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.ResultRecord;

public class HistoryPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final DefaultTableModel model = new DefaultTableModel(
        new String[] {"ID", "Detective", "Case", "Score", "Solved", "Played"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel status = Theme.label(" ", 14);

    public HistoryPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        JPanel p = Theme.panel();
        Theme.style(table);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        buttons.add(Theme.button("Delete Selected", e -> deleteSelected()));
        buttons.add(Theme.button("Back", e -> frame.show(MainFrame.CASES)));
        p.add(status, BorderLayout.NORTH);
        p.add(new JScrollPane(table));
        p.add(buttons, BorderLayout.SOUTH);
        add(p);
    }

    @Override public void onShow() {
        status.setText("Loading from " + frame.getStorage().getLabel() + "...");
        new SwingWorker<List<ResultRecord>, Void>() {
            @Override protected List<ResultRecord> doInBackground() throws Exception { return frame.getRepository().findAll(); }
            @Override protected void done() {
                try {
                    model.setRowCount(0);
                    for (ResultRecord r : get()) {
                        model.addRow(new Object[] {r.getId(), r.getDetective(), r.getCaseTitle(),
                            r.getScore(), r.isSolved() ? "Yes" : "No", r.getPlayedAt()});
                    }
                    status.setText("Storage: " + frame.getStorage().getLabel());
                } catch (Exception ex) { status.setText("Error: " + ex.getCause().getMessage()); }
            }
        }.execute();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a row to delete."); return; }
        int id = (Integer) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete result #" + id + "?") != JOptionPane.YES_OPTION) return;
        try { frame.getRepository().delete(id); onShow(); }
        catch (exception.DataAccessException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
}
