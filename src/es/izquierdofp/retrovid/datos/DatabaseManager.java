package es.izquierdofp.retrovid.datos;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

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

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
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

    private static final String[] DATOS_PRUEBA = {
        // Formatos
        "insert into formato(id,nombre) values(1,'VHS'),(2,'Beta'),(3,'LaserDisc'),(4,'DVD')",
        // Géneros
        "insert into genero(id,nombre) values(1,'Drama'),(2,'Comedia'),(3,'Terror'),(4,'Ciencia ficción'),(5,'Western'),(6,'Animación')",
        // Socios (Hector y Pedro son VIP)
        "insert into socio(id,nombre,email,telefono,alta,vip,foto) values"
        + "(1,'Daniel Ortin','daniel.ortin@gmail.com','612345678','2025-03-12',0,null),"
        + "(2,'Sergio Yaraya','sergio.yaraya@gmail.com','623456789','2025-05-20',0,null),"
        + "(3,'Hector Avenida','hector.avenida@gmail.com','634567890','2024-11-02',1,null),"
        + "(4,'Marcos Villotus','marcos.villotus@gmail.com','645678901','2025-09-15',0,null),"
        + "(5,'Wiliwardo Mariano','wiliwardo.mariano@gmail.com','656789012','2026-01-08',0,null),"
        + "(6,'Pedro Quevedo','pedro.quevedo@gmail.com','667890123','2024-06-30',1,null),"
        + "(7,'Javier Alcoverro','javier.alcoverro@gmail.com','678901234','2026-02-14',0,null),"
        + "(8,'Telémaco Cortés','telemaco.cortes@gmail.com','689012345','2026-04-21',0,null)",
        // Películas
        "insert into pelicula(id,titulo,director,anio,formato_id,genero_id,copias,caratula) values"
        + "(1,'Misión: Imposible','Brian De Palma',1996,1,1,2,null),"
        + "(2,'Misión: Imposible II','John Woo',2000,4,1,2,null),"
        + "(3,'Spider-Man','Sam Raimi',2002,4,4,3,null),"
        + "(4,'Torrente, el brazo tonto de la ley','Santiago Segura',1998,1,2,3,null),"
        + "(5,'Spider-Man 2','Sam Raimi',2004,3,4,2,null),"
        + "(6,'Torrente 2: Misión en Marbella','Santiago Segura',2001,2,2,2,null),"
        + "(7,'Los 4 Fantásticos','Tim Story',2005,4,4,2,null),"
        + "(8,'Misión: Imposible III','J.J. Abrams',2006,3,1,3,null),"
        + "(9,'Spider-Man 3','Sam Raimi',2007,2,4,1,null),"
        + "(10,'Torrente 3: El protector','Santiago Segura',2005,4,2,2,null),"
        + "(11,'Los 4 Fantásticos y Silver Surfer','Tim Story',2007,1,4,2,null)",
        // Alquileres ya devueltos
        "insert into alquiler(socio_id,pelicula_id,fecha_alquiler,fecha_prevista,fecha_devolucion) values"
        + "(1,1,'2026-10-02','2026-10-05','2026-10-04'),"
        + "(1,4,'2026-10-10','2026-10-13','2026-10-13'),"
        + "(2,3,'2026-10-05','2026-10-08','2026-10-10'),"
        + "(2,8,'2026-10-20','2026-10-23','2026-10-22'),"
        + "(3,2,'2026-10-07','2026-10-10','2026-10-09'),"
        + "(4,4,'2026-10-15','2026-10-18','2026-10-17'),"
        + "(4,6,'2026-11-02','2026-11-05','2026-11-08'),"
        + "(6,9,'2026-11-03','2026-11-06','2026-11-05'),"
        + "(7,10,'2026-11-10','2026-11-13','2026-11-12'),"
        + "(8,8,'2026-11-12','2026-11-15','2026-11-15'),"
        + "(6,3,'2026-11-18','2026-11-21','2026-11-20')",
        // Valoraciones
        "insert into valoracion(pelicula_id,socio_id,puntuacion,comentario,fecha) values"
        + "(1,1,5,'Tom Cruise es el mejor','2026-10-05'),"
        + "(4,1,5,'Me he reído muchísimo','2026-10-14'),"
        + "(3,2,4,'El mejor SpiderMan','2026-10-11'),"
        + "(8,2,5,'La mejor','2026-10-23'),"
        + "(2,3,5,'Las persecuciones en moto son lo mejor','2026-10-10'),"
        + "(4,4,4,'Muy bruta pero divertida','2026-10-18'),"
        + "(6,4,3,'Peor que la primera','2026-11-09'),"
        + "(9,6,5,'Me gustó','2026-11-06'),"
        + "(10,7,4,'Para pasar el rato','2026-11-13'),"
        + "(8,8,5,'Increíble','2026-11-16')"
    };

    private static void insertarDatosPrueba(Connection con) throws SQLException {
        // Si ya hay datos no se vuelven a insertar
        try (Statement st = con.createStatement(); ResultSet r = st.executeQuery("select count(*) from formato")) {
            if (r.next() && r.getInt(1) > 0) {
                return;
            }
        }

        try (Statement st = con.createStatement()) {
            for (String sql : DATOS_PRUEBA) {
                st.executeUpdate(sql);
            }
        }

        // Alquileres sin devolver, con fechas a partir de hoy
        LocalDate hoy = LocalDate.now();
        String sql = "insert into alquiler(socio_id,pelicula_id,fecha_alquiler,fecha_prevista) values(?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            // Retrasado
            insertarSinDevolver(ps, 1, 3, hoy.minusDays(10), hoy.minusDays(7));
            // Retrasado
            insertarSinDevolver(ps, 2, 1, hoy.minusDays(8), hoy.minusDays(5));
            // En plazo
            insertarSinDevolver(ps, 3, 7, hoy.minusDays(1), hoy.plusDays(2));
            // Vence hoy
            insertarSinDevolver(ps, 5, 5, hoy.minusDays(3), hoy);
        }
    }

    private static void insertarSinDevolver(PreparedStatement ps, int socioId, int peliculaId, LocalDate alquiler, LocalDate prevista) throws SQLException {
        ps.setInt(1, socioId);
        ps.setInt(2, peliculaId);
        ps.setString(3, alquiler.toString());
        ps.setString(4, prevista.toString());
        ps.executeUpdate();
    }
}
