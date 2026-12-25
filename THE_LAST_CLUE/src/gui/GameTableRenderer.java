package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

/**
 * Custom table cell renderer and header renderer providing alternating row colours,
 * rounded selection highlight, status badges, no default grid lines, and sort indicators.
 */
public class GameTableRenderer extends DefaultTableCellRenderer {
    @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                             boolean hasFocus, int row, int column) {
        String text = value == null ? "" : value.toString();
        JLabel cell = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.setupQuality(g2);
                int w = getWidth(), h = getHeight();
                if (isSelected) {
                    g2.setColor(Theme.alpha(Theme.ACCENT, 130));
                    g2.fillRoundRect(2, 2, w - 4, h - 4, Theme.RADIUS_SM, Theme.RADIUS_SM);
                    g2.setColor(Theme.alpha(Theme.GOLD, 160));
                    g2.drawRoundRect(2, 2, w - 4, h - 4, Theme.RADIUS_SM, Theme.RADIUS_SM);
                } else {
                    g2.setColor(row % 2 == 0 ? Theme.PANEL : Theme.PANEL_ELEVATED);
                    g2.fillRect(0, 0, w, h);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        cell.setOpaque(false);
        cell.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        cell.setFont(column == 0 ? Theme.fontMonoBold(12) : Theme.fontBody(13));

        if (isSelected) {
            cell.setForeground(Color.WHITE);
        } else if ("Yes".equalsIgnoreCase(text) || "Analysed".equalsIgnoreCase(text) || "SOLVED".equalsIgnoreCase(text)) {
            cell.setForeground(Theme.SUCCESS);
            cell.setFont(Theme.fontMonoBold(12));
        } else if ("No".equalsIgnoreCase(text) || "FAILED".equalsIgnoreCase(text)) {
            cell.setForeground(Theme.ERROR);
            cell.setFont(Theme.fontMonoBold(12));
        } else if ("New".equalsIgnoreCase(text) || "Unanalysed".equalsIgnoreCase(text)) {
            cell.setForeground(Theme.GOLD);
            cell.setFont(Theme.fontMonoBold(12));
        } else {
            cell.setForeground(Theme.TEXT);
        }
        return cell;
    }

    public static class HeaderRenderer implements TableCellRenderer {
        private final JTable table;
        public HeaderRenderer(JTable table) { this.table = table; }

        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                                 boolean hasFocus, int row, int column) {
            String arrow = "";
            if (table.getRowSorter() != null) {
                List<? extends RowSorter.SortKey> keys = table.getRowSorter().getSortKeys();
                for (RowSorter.SortKey k : keys) {
                    if (k.getColumn() == column) {
                        arrow = k.getSortOrder() == SortOrder.ASCENDING ? "  ▲" :
                                k.getSortOrder() == SortOrder.DESCENDING ? "  ▼" : "";
                    }
                }
            }
            JLabel h = new JLabel((value == null ? "" : value.toString().toUpperCase()) + arrow) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    Theme.setupQuality(g2);
                    g2.setPaint(new GradientPaint(0, 0, Theme.PANEL_ELEVATED, 0, getHeight(), Theme.darken(Theme.PANEL, 0.1f)));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(Theme.alpha(Theme.GOLD, 120));
                    g2.fillRect(0, getHeight() - 2, getWidth(), 2);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            h.setFont(Theme.fontCaption());
            h.setForeground(Theme.GOLD);
            h.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return h;
        }
    }
}
