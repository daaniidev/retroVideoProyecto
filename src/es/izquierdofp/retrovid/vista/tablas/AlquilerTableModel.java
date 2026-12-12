package es.izquierdofp.retrovid.vista.tablas;

import es.izquierdofp.retrovid.datos.AlquilerDAO;
import es.izquierdofp.retrovid.datos.SocioDAO;
import es.izquierdofp.retrovid.datos.PeliculaDAO;
import es.izquierdofp.retrovid.modelo.Alquiler;
import es.izquierdofp.retrovid.modelo.Socio;
import es.izquierdofp.retrovid.modelo.Pelicula;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

public class AlquilerTableModel extends AbstractTableModel {

    private List<Alquiler> alquileres;

    private final Map<Integer, String> socios = new HashMap<>();
    private final Map<Integer, String> peliculas = new HashMap<>();

    private final String[] columnas = {
        "Socio", "Película", "Fecha de alquiler",
        "Fecha prevista", "Fecha de devolución"
    };

    public AlquilerTableModel() {
        recargar();
    }

    public void recargar() {
        alquileres = new AlquilerDAO().listar();

        socios.clear();
        peliculas.clear();

        for (Socio s : new SocioDAO().listar()) {
            socios.put(s.getId(), s.getNombre());
        }

        for (Pelicula p : new PeliculaDAO().listar()) {
            peliculas.put(p.getId(), p.getTitulo());
        }

        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return alquileres.size();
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
        Alquiler a = alquileres.get(fila);

        return switch (columna) {
            case 0 -> socios.get(a.getSocioId());
            case 1 -> peliculas.get(a.getPeliculaId());
            case 2 -> a.getFechaAlquiler();
            case 3 -> a.getFechaPrevista();
            case 4 -> a.getFechaDevolucion() == null
                    ? "Pendiente" : a.getFechaDevolucion();
            default -> null;
        };
    }

    public Alquiler getAlquiler(int fila) {
        return alquileres.get(fila);
    }
}
