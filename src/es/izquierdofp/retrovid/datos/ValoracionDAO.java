package es.izquierdofp.retrovid.datos;

import es.izquierdofp.retrovid.modelo.Valoracion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ValoracionDAO {

    public List<Valoracion> listar() {
        List<Valoracion> lista = new ArrayList<>();
        String sql = "select * from valoracion order by fecha desc";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                lista.add(mapear(r));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Valoracion> buscar(String texto) {
        List<Valoracion> lista = new ArrayList<>();
        String sql = "select * from valoracion where comentario like ? order by fecha desc";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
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

    public List<Valoracion> listarPorPelicula(int peliculaId) {
        List<Valoracion> lista = new ArrayList<>();
        String sql = "select * from valoracion where pelicula_id = ? order by fecha desc";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, peliculaId);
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

    public Valoracion obtener(int id) {
        String sql = "select * from valoracion where id = ?";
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

    public int insertar(Valoracion v) {
        String sql = "insert into valoracion(pelicula_id,socio_id,puntuacion,comentario,fecha) values(?,?,?,?,?)";
        try (Connection c = DatabaseManager.getConnection()) {
            if (!haAlquilado(c, v.getSocioId(), v.getPeliculaId())) {
                return -1;
            }
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, v.getPeliculaId());
                ps.setInt(2, v.getSocioId());
                ps.setInt(3, v.getPuntuacion());
                ps.setString(4, v.getComentario());
                ps.setString(5, v.getFecha());
                ps.executeUpdate();
                try (ResultSet r = ps.getGeneratedKeys()) {
                    if (r.next()) {
                        v.setId(r.getInt(1));
                        return v.getId();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean actualizar(Valoracion v) {
        String sql = "update valoracion set pelicula_id=?,socio_id=?,puntuacion=?,comentario=?,fecha=? where id=?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, v.getPeliculaId());
            ps.setInt(2, v.getSocioId());
            ps.setInt(3, v.getPuntuacion());
            ps.setString(4, v.getComentario());
            ps.setString(5, v.getFecha());
            ps.setInt(6, v.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "delete from valoracion where id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int contar() {
        String sql = "select count(*) from valoracion";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            if (r.next()) {
                return r.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double media(int peliculaId) {
        String sql = "select avg(puntuacion) from valoracion where pelicula_id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, peliculaId);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    return r.getDouble(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private boolean haAlquilado(Connection c, int socioId, int peliculaId) throws SQLException {
        String sql = "select count(*) from alquiler where socio_id = ? and pelicula_id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, socioId);
            ps.setInt(2, peliculaId);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    return r.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private Valoracion mapear(ResultSet r) throws SQLException {
        Valoracion v = new Valoracion();
        v.setId(r.getInt("id"));
        v.setPeliculaId(r.getInt("pelicula_id"));
        v.setSocioId(r.getInt("socio_id"));
        v.setPuntuacion(r.getInt("puntuacion"));
        v.setComentario(r.getString("comentario"));
        v.setFecha(r.getString("fecha"));
        return v;
    }
}
