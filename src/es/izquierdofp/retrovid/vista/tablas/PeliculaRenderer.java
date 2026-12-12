package es.izquierdofp.retrovid.vista.tablas;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class PeliculaRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value,
            boolean isSelected, boolean hasFocus,
            int row, int column) {

        Component c = super.getTableCellRendererComponent(
            table, value, isSelected, hasFocus, row, column
        );

        int filaModelo = table.convertRowIndexToModel(row);

        String formato = String.valueOf(
            table.getModel().getValueAt(filaModelo, 3)
        );

        if (isSelected) {
            c.setBackground(table.getSelectionBackground());
            c.setForeground(table.getSelectionForeground());
        } else {

            c.setBackground(table.getBackground());
            c.setForeground(Color.BLACK);

            switch (formato) {

                case "VHS":
                    c.setBackground(new Color(190, 220, 255));
                    break;

                case "Beta":
                    c.setBackground(new Color(200, 240, 200));
                    break;

                case "LaserDisc":
                    c.setBackground(new Color(225, 200, 250));
                    break;

                case "DVD":
                    c.setBackground(new Color(255, 240, 180));
                    break;

                default:
                    c.setForeground(table.getForeground());
                    break;
            }
        }

        return c;
    }
}
