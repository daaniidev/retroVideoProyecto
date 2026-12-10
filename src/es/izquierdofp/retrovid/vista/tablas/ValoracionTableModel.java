package es.izquierdofp.retrovid.vista.tablas;

import es.izquierdofp.retrovid.datos.ValoracionDAO;
import es.izquierdofp.retrovid.datos.SocioDAO;
import es.izquierdofp.retrovid.modelo.Valoracion;
import es.izquierdofp.retrovid.modelo.Socio;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

public class ValoracionTableModel extends AbstractTableModel {

    private List<Valoracion> valoraciones = new ArrayList<>();

    private final Map<Integer, String> socios = new HashMap<>();

    private final String[] columnas = {
        "Socio", "Puntuación", "Comentario", "Fecha"
    };

    public void recargar(int peliculaId) {
        valoraciones = new ValoracionDAO().listarPorPelicula(peliculaId);

        socios.clear();

        for (Socio s : new SocioDAO().listar()) {
            socios.put(s.getId(), s.getNombre());
        }

        fireTableDataChanged();
    }

    public void limpiar() {
        valoraciones.clear();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return valoraciones.size();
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
    public Class<?> getColumnClass(int columna) {
        return columna == 1 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Valoracion v = valoraciones.get(fila);

        return switch (columna) {
            case 0 -> socios.get(v.getSocioId());
            case 1 -> v.getPuntuacion();
            case 2 -> v.getComentario();
            case 3 -> v.getFecha();
            default -> null;
        };
    }

    public Valoracion getValoracion(int fila) {
        return valoraciones.get(fila);
    }
}
