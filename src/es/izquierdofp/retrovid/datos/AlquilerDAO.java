package es.izquierdofp.retrovid.datos;

import es.izquierdofp.retrovid.modelo.Alquiler;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlquilerDAO {

    public List<Alquiler> listar() {
        List<Alquiler> lista = new ArrayList<>();
        String sql = "select * from alquiler order by fecha_alquiler desc";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                lista.add(mapear(r));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Alquiler> listarPorSocio(int socioId) {
        return listarPor("select * from alquiler where socio_id = ? order by fecha_alquiler desc", socioId);
    }

    public List<Alquiler> listarPorPelicula(int peliculaId) {
        return listarPor("select * from alquiler where pelicula_id = ? order by fecha_alquiler desc", peliculaId);
    }

    public Alquiler obtener(int id) {
        String sql = "select * from alquiler where id = ?";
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

    public int insertar(Alquiler a) {
        String sql = "insert into alquiler(socio_id,pelicula_id,fecha_alquiler,fecha_prevista,fecha_devolucion) values(?,?,?,?,?)";
        try (Connection c = DatabaseManager.getConnection()) {
            if (a.getFechaDevolucion() == null) {
                if (copiasDisponibles(c, a.getPeliculaId()) <= 0) {
                    return -1;
                }
                if (alquileresSinDevolver(c, a.getSocioId()) >= maximoAlquileres(c, a.getSocioId())) {
                    return -1;
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, a.getSocioId());
                ps.setInt(2, a.getPeliculaId());
                ps.setString(3, a.getFechaAlquiler());
                ps.setString(4, a.getFechaPrevista());
                ps.setString(5, a.getFechaDevolucion());
                ps.executeUpdate();
                try (ResultSet r = ps.getGeneratedKeys()) {
                    if (r.next()) {
                        a.setId(r.getInt(1));
                        return a.getId();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean actualizar(Alquiler a) {
        String sql = "update alquiler set socio_id=?,pelicula_id=?,fecha_alquiler=?,fecha_prevista=?,fecha_devolucion=? where id=?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getSocioId());
            ps.setInt(2, a.getPeliculaId());
            ps.setString(3, a.getFechaAlquiler());
            ps.setString(4, a.getFechaPrevista());
            ps.setString(5, a.getFechaDevolucion());
            ps.setInt(6, a.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "delete from alquiler where id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int contar() {
        String sql = "select count(*) from alquiler";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            if (r.next()) {
                return r.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean devolver(int alquilerId, String fecha) {
        String sql = "update alquiler set fecha_devolucion=? where id=? and fecha_devolucion is null";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fecha);
            ps.setInt(2, alquilerId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private List<Alquiler> listarPor(String sql, int id) {
        List<Alquiler> lista = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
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

    private int copiasDisponibles(Connection c, int peliculaId) throws SQLException {
        String sql = "select copias - (select count(*) from alquiler where pelicula_id = ? and fecha_devolucion is null) from pelicula where id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, peliculaId);
            ps.setInt(2, peliculaId);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    return r.getInt(1);
                }
            }
        }
        return 0;
    }

    private int alquileresSinDevolver(Connection c, int socioId) throws SQLException {
        String sql = "select count(*) from alquiler where socio_id = ? and fecha_devolucion is null";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, socioId);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    return r.getInt(1);
                }
            }
        }
        return 0;
    }

    private int maximoAlquileres(Connection c, int socioId) throws SQLException {
        String sql = "select vip from socio where id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, socioId);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    return r.getInt("vip") == 1 ? 5 : 3;
                }
            }
        }
        return 0;
    }

    private Alquiler mapear(ResultSet r) throws SQLException {
        Alquiler a = new Alquiler();
        a.setId(r.getInt("id"));
        a.setSocioId(r.getInt("socio_id"));
        a.setPeliculaId(r.getInt("pelicula_id"));
        a.setFechaAlquiler(r.getString("fecha_alquiler"));
        a.setFechaPrevista(r.getString("fecha_prevista"));
        a.setFechaDevolucion(r.getString("fecha_devolucion"));
        return a;
    }
}
