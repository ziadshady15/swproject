package ui;

import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

public class TableRenderer extends DefaultTableCellRenderer {
    private final int statuscolumn;
    private final int flagcolumn;

    public TableRenderer(int statuscolumn, int flagcolumn) {
        this.statuscolumn = statuscolumn;
        this.flagcolumn = flagcolumn;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, false, row, column);
        label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        label.setFont(Theme.font);
        label.setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
        Color back = row % 2 == 0 ? Theme.panel : Theme.zebra;
        Color fore = Theme.text;
        if (flagcolumn >= 0) {
            int modelrow = table.convertRowIndexToModel(row);
            Object flag = table.getModel().getValueAt(modelrow, flagcolumn);
            String f = flag == null ? "" : flag.toString();
            if (f.contains("LOW")) {
                back = Theme.lowrow;
            } else if (f.contains("EXPIRES SOON")) {
                back = Theme.soonrow;
            }
        }
        if (table.convertColumnIndexToModel(column) == statuscolumn && value != null) {
            Color c = Theme.colorfor(value.toString());
            if (c != null) {
                fore = c;
                label.setFont(Theme.bold);
                label.setText("\u25CF  " + value);
            }
        }
        if (selected) {
            back = Theme.accentlight;
        }
        label.setBackground(back);
        label.setForeground(fore);
        return label;
    }
}
