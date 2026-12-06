package es.izquierdofp.retrovid.datos;

import es.izquierdofp.retrovid.modelo.Socio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SocioDAO {

    public List<Socio> listar() {
        List<Socio> lista = new ArrayList<>();
        String sql = "select * from socio order by nombre";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                lista.add(mapear(r));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Socio> buscar(String texto) {
        List<Socio> lista = new ArrayList<>();
        String sql = "select * from socio where nombre like ? or email like ? order by nombre";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    lista.add(mapear(r));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Socio obtener(int id) {
        String sql = "select * from socio where id = ?";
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

    public int insertar(Socio s) {
        String sql = "insert into socio(nombre,email,telefono,alta,vip,foto) values(?,?,?,?,?,?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getTelefono());
            ps.setString(4, s.getAlta());
            ps.setInt(5, s.isVip() ? 1 : 0);
            ps.setString(6, s.getFoto());
            ps.executeUpdate();
            try (ResultSet r = ps.getGeneratedKeys()) {
                if (r.next()) {
                    s.setId(r.getInt(1));
                    return s.getId();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean actualizar(Socio s) {
        String sql = "update socio set nombre=?,email=?,telefono=?,alta=?,vip=?,foto=? where id=?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getTelefono());
            ps.setString(4, s.getAlta());
            ps.setInt(5, s.isVip() ? 1 : 0);
            ps.setString(6, s.getFoto());
            ps.setInt(7, s.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "delete from socio where id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int contar() {
        String sql = "select count(*) from socio";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            if (r.next()) {
                return r.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Socio mapear(ResultSet r) throws SQLException {
        Socio s = new Socio();
        s.setId(r.getInt("id"));
        s.setNombre(r.getString("nombre"));
        s.setEmail(r.getString("email"));
        s.setTelefono(r.getString("telefono"));
        s.setAlta(r.getString("alta"));
        s.setVip(r.getInt("vip") == 1);
        s.setFoto(r.getString("foto"));
        return s;
    }
}
