package pe.dentalnova.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexionDB {

    private static String url;
    private static String usuario;
    private static String password;

    private ConexionDB() { }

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
        Class.forName("com.mysql.cj.jdbc.Driver");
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
