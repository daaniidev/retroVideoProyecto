package es.izquierdofp.retrovid.datos;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String SQL_FORMATO = """
            CREATE TABLE IF NOT EXISTS formato (
              id      INTEGER PRIMARY KEY AUTOINCREMENT,
              nombre  TEXT    NOT NULL UNIQUE
            )""";

    private static final String SQL_GENERO = """
            CREATE TABLE IF NOT EXISTS genero (
              id      INTEGER PRIMARY KEY AUTOINCREMENT,
              nombre  TEXT    NOT NULL UNIQUE
            )""";

    private static final String SQL_SOCIO = """
            CREATE TABLE IF NOT EXISTS socio (
              id        INTEGER PRIMARY KEY AUTOINCREMENT,
              nombre    TEXT    NOT NULL,
              email     TEXT    NOT NULL UNIQUE,
              telefono  TEXT,
              alta      TEXT    NOT NULL,
              vip       INTEGER NOT NULL DEFAULT 0 CHECK (vip IN (0,1)),
              foto      TEXT
            )""";

    private static final String SQL_PELICULA = """
            CREATE TABLE IF NOT EXISTS pelicula (
              id          INTEGER PRIMARY KEY AUTOINCREMENT,
              titulo      TEXT    NOT NULL,
              director    TEXT    NOT NULL,
              anio        INTEGER NOT NULL CHECK (anio BETWEEN 1950 AND 2010),
              formato_id  INTEGER NOT NULL REFERENCES formato(id) ON DELETE RESTRICT,
              genero_id   INTEGER NOT NULL REFERENCES genero(id) ON DELETE RESTRICT,
              copias      INTEGER NOT NULL CHECK (copias >= 0),
              caratula    TEXT
            )""";

    private static final String SQL_ALQUILER = """
            CREATE TABLE IF NOT EXISTS alquiler (
              id               INTEGER PRIMARY KEY AUTOINCREMENT,
              socio_id         INTEGER NOT NULL REFERENCES socio(id) ON DELETE CASCADE,
              pelicula_id      INTEGER NOT NULL REFERENCES pelicula(id) ON DELETE CASCADE,
              fecha_alquiler   TEXT    NOT NULL,
              fecha_prevista   TEXT    NOT NULL,
              fecha_devolucion TEXT,
              CHECK (fecha_prevista >= fecha_alquiler)
            )""";

    private static final String SQL_VALORACION = """
            CREATE TABLE IF NOT EXISTS valoracion (
              id           INTEGER PRIMARY KEY AUTOINCREMENT,
              pelicula_id  INTEGER NOT NULL REFERENCES pelicula(id) ON DELETE CASCADE,
              socio_id     INTEGER NOT NULL REFERENCES socio(id) ON DELETE CASCADE,
              puntuacion   INTEGER NOT NULL CHECK (puntuacion BETWEEN 1 AND 5),
              comentario   TEXT,
              fecha        TEXT    NOT NULL,
              UNIQUE (pelicula_id, socio_id)
            )""";

    private static String rutaBD = System.getProperty("user.home") + File.separator
            + ".retrovid" + File.separator + "retrovid.db";

    public static void setRutaBD(String ruta) {
        rutaBD = ruta;
    }

    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection("jdbc:sqlite:" + rutaBD);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return con;
    }

    public static void inicializar() {
        File carpeta = new File(rutaBD).getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }

        try (Connection con = getConnection();
                Statement st = con.createStatement()) {
            st.execute(SQL_FORMATO);
            st.execute(SQL_GENERO);
            st.execute(SQL_SOCIO);
            st.execute(SQL_PELICULA);
            st.execute(SQL_ALQUILER);
            st.execute(SQL_VALORACION);
            insertarDatosPrueba(con);
        } catch (SQLException e) {
            System.err.println("Error al inicializar la base de datos: " + e.getMessage());
        }
    }

    private static void insertarDatosPrueba(Connection con) throws SQLException {
    }
}
