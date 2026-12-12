package es.izquierdofp.retrovid.vista.tablas;

import es.izquierdofp.retrovid.datos.PeliculaDAO;
import es.izquierdofp.retrovid.datos.FormatoDAO;
import es.izquierdofp.retrovid.datos.GeneroDAO;
import es.izquierdofp.retrovid.modelo.Pelicula;
import es.izquierdofp.retrovid.modelo.Formato;
import es.izquierdofp.retrovid.modelo.Genero;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

public class PeliculaTableModel extends AbstractTableModel {

    private List<Pelicula> peliculas;

    private final Map<Integer, String> formatos = new HashMap<>();
    private final Map<Integer, String> generos = new HashMap<>();

    private final String[] columnas = {
        "Título", "Director", "Año", "Formato", "Género", "Copias"
    };

    public PeliculaTableModel() {
        recargar();
    }

    public void recargar() {
        peliculas = new PeliculaDAO().listar();

        formatos.clear();
        generos.clear();

        for (Formato f : new FormatoDAO().listar()) {
            formatos.put(f.getId(), f.getNombre());
        }

        for (Genero g : new GeneroDAO().listar()) {
            generos.put(g.getId(), g.getNombre());
        }

        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return peliculas.size();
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
        if (columna == 2 || columna == 5) {
            return Integer.class;
        }
        return String.class;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Pelicula p = peliculas.get(fila);

        return switch (columna) {
            case 0 -> p.getTitulo();
            case 1 -> p.getDirector();
            case 2 -> p.getAnio();
            case 3 -> formatos.get(p.getFormatoId());
            case 4 -> generos.get(p.getGeneroId());
            case 5 -> p.getCopias();
            default -> null;
        };
    }

    public Pelicula getPelicula(int fila) {
        return peliculas.get(fila);
    }
}
