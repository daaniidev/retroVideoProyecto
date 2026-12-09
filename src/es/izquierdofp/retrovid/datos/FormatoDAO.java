package es.izquierdofp.retrovid.datos;

import es.izquierdofp.retrovid.modelo.Formato;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FormatoDAO {

    public List<Formato> listar() {
        List<Formato> lista = new ArrayList<>();
        String sql = "select * from formato order by id";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                lista.add(mapear(r));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Formato obtener(int id) {
        String sql = "select * from formato where id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    return mapear(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int insertar(Formato f) {
        String sql = "insert into formato(nombre) values(?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getNombre());
            ps.executeUpdate();
            try (ResultSet r = ps.getGeneratedKeys()) {
                if (r.next()) {
                    f.setId(r.getInt(1));
                    return f.getId();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean actualizar(Formato f) {
        String sql = "update formato set nombre=? where id=?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getNombre());
            ps.setInt(2, f.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "delete from formato where id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int contar() {
        String sql = "select count(*) from formato";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            if (r.next()) {
                return r.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Formato mapear(ResultSet r) throws SQLException {
        Formato f = new Formato();
        f.setId(r.getInt("id"));
        f.setNombre(r.getString("nombre"));
        return f;
    }
}
