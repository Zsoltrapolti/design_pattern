package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;


public class TaskTableRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        String description = table.getValueAt(row, 0).toString();

        if (description.contains("[FONTOS]") && description.contains("[HATÁRIDŐS]")) {
            c.setBackground(new Color(255, 200, 200));
        } else if (description.contains("[FONTOS]")) {
            c.setBackground(new Color(255, 255, 200));
        } else if (description.contains("[HATÁRIDŐS]")) {
            c.setBackground(new Color(200, 220, 255));
        } else {
            c.setBackground(Color.WHITE);
        }

        if (isSelected) {
            c.setBackground(table.getSelectionBackground());
        }

        return c;
    }
}