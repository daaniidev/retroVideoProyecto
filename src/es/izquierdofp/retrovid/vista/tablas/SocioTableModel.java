package es.izquierdofp.retrovid.vista.tablas;

import es.izquierdofp.retrovid.datos.SocioDAO;
import es.izquierdofp.retrovid.modelo.Socio;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class SocioTableModel extends AbstractTableModel {

    private List<Socio> socios;

    private final String[] columnas = {
        "Nombre", "Email", "Teléfono", "Fecha de alta", "VIP"
    };

    public SocioTableModel() {
        recargar();
    }

    public void recargar() {
        socios = new SocioDAO().listar();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return socios.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int columna) {
        return columnas[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Socio s = socios.get(fila);

        return switch (columna) {
            case 0 -> s.getNombre();
            case 1 -> s.getEmail();
            case 2 -> s.getTelefono();
            case 3 -> s.getAlta();
            case 4 -> s.isVip() ? "Sí" : "No";
            default -> null;
        };
    }

    public Socio getSocio(int fila) {
        return socios.get(fila);
    }
}