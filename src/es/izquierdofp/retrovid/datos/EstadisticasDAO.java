package es.izquierdofp.retrovid.datos;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class EstadisticasDAO {

    public int alquileresActivos() {
        String sql = "select count(*) from alquiler where fecha_devolucion is null";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            if (r.next()) {
                return r.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int retrasados(String hoy) {
        String sql = "select count(*) from alquiler where fecha_devolucion is null and fecha_prevista < ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hoy);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    return r.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Map<String, Integer> topPeliculas(int n) {
        Map<String, Integer> top = new LinkedHashMap<>();
        String sql = "select p.titulo, count(*) as total from alquiler a join pelicula p on p.id = a.pelicula_id group by p.id order by total desc, p.titulo limit ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, n);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    top.put(r.getString("titulo"), r.getInt("total"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return top;
    }
}
