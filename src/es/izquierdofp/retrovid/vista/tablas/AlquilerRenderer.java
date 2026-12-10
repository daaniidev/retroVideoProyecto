package es.izquierdofp.retrovid.vista.tablas;

import es.izquierdofp.retrovid.modelo.Alquiler;
import java.awt.Color;
import java.awt.Component;
import java.time.LocalDate;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class AlquilerRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value,
            boolean isSelected, boolean hasFocus,
            int row, int column) {

        Component c = super.getTableCellRendererComponent(
            table, value, isSelected, hasFocus, row, column
        );

        AlquilerTableModel modelo =
            (AlquilerTableModel) table.getModel();

        int filaModelo = table.convertRowIndexToModel(row);

        Alquiler alquiler = modelo.getAlquiler(filaModelo);

        if (!isSelected) {

            c.setBackground(table.getBackground());
            c.setForeground(table.getForeground());

            if (alquiler.getFechaDevolucion() != null) {

                c.setBackground(new Color(220, 220, 220));
                c.setForeground(Color.BLACK);

            } else {

                LocalDate prevista = LocalDate.parse(
                    alquiler.getFechaPrevista()
                );

                LocalDate hoy = LocalDate.now();

                if (prevista.isBefore(hoy)) {

                    c.setBackground(new Color(255, 170, 170));
                    c.setForeground(Color.BLACK);

                } else if (prevista.equals(hoy)) {

                    c.setBackground(new Color(255, 200, 130));
                    c.setForeground(Color.BLACK);
                }
            }
        }

        return c;
    }
}
