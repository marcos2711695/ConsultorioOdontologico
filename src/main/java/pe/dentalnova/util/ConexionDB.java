package pe.dentalnova.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase reutilizable para obtener conexiones JDBC a MySQL.
 * Las credenciales se leen del archivo local WEB-INF/config/db.properties
 * (no se escriben en el código ni se suben a un repositorio).
 */
public final class ConexionDB {

    private static String url;
    private static String usuario;
    private static String password;

    private ConexionDB() { }

    /** Se llama una sola vez al iniciar la aplicación (AppInicioListener). */
    public static void configurar(InputStream archivoPropiedades) throws IOException, ClassNotFoundException {
        if (archivoPropiedades == null) {
            throw new IOException("No se encontró WEB-INF/config/db.properties. "
                    + "Cópielo desde db.properties.example y complete sus datos.");
        }
        Properties props = new Properties();
        try (InputStream in = archivoPropiedades) {
            props.load(in);
        }
        url = props.getProperty("db.url");
        usuario = props.getProperty("db.usuario");
        password = props.getProperty("db.password", "");
        Class.forName("com.mysql.cj.jdbc.Driver"); // carga del driver Connector/J
    }

    public static boolean estaConfigurada() {
        return url != null;
    }

    public static Connection getConexion() throws SQLException {
        if (url == null) {
            throw new SQLException("La conexión a la base de datos no está configurada.");
        }
        return DriverManager.getConnection(url, usuario, password);
    }
}
