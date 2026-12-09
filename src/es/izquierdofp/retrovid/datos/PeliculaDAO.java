package es.izquierdofp.retrovid.datos;

import es.izquierdofp.retrovid.modelo.Pelicula;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeliculaDAO {

    public List<Pelicula> listar() {
        List<Pelicula> lista = new ArrayList<>();
        String sql = "select * from pelicula order by titulo";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                lista.add(mapear(r));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Pelicula> buscar(String texto) {
        List<Pelicula> lista = new ArrayList<>();
        String sql = "select * from pelicula where titulo like ? or director like ? order by titulo";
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

    public Pelicula obtener(int id) {
        String sql = "select * from pelicula where id = ?";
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

    public int insertar(Pelicula p) {
        String sql = "insert into pelicula(titulo,director,anio,formato_id,genero_id,copias,caratula) values(?,?,?,?,?,?,?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getTitulo());
            ps.setString(2, p.getDirector());
            ps.setInt(3, p.getAnio());
            ps.setInt(4, p.getFormatoId());
            ps.setInt(5, p.getGeneroId());
            ps.setInt(6, p.getCopias());
            ps.setString(7, p.getCaratula());
            ps.executeUpdate();
            try (ResultSet r = ps.getGeneratedKeys()) {
                if (r.next()) {
                    p.setId(r.getInt(1));
                    return p.getId();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean actualizar(Pelicula p) {
        String sql = "update pelicula set titulo=?,director=?,anio=?,formato_id=?,genero_id=?,copias=?,caratula=? where id=?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getTitulo());
            ps.setString(2, p.getDirector());
            ps.setInt(3, p.getAnio());
            ps.setInt(4, p.getFormatoId());
            ps.setInt(5, p.getGeneroId());
            ps.setInt(6, p.getCopias());
            ps.setString(7, p.getCaratula());
            ps.setInt(8, p.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "delete from pelicula where id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int contar() {
        String sql = "select count(*) from pelicula";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            if (r.next()) {
                return r.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Pelicula mapear(ResultSet r) throws SQLException {
        Pelicula p = new Pelicula();
        p.setId(r.getInt("id"));
        p.setTitulo(r.getString("titulo"));
        p.setDirector(r.getString("director"));
        p.setAnio(r.getInt("anio"));
        p.setFormatoId(r.getInt("formato_id"));
        p.setGeneroId(r.getInt("genero_id"));
        p.setCopias(r.getInt("copias"));
        p.setCaratula(r.getString("caratula"));
        return p;
    }
}
