package pe.dentalnova.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Properties;
import pe.dentalnova.dao.UsuarioDAO;
import pe.dentalnova.modelo.Usuario;

// crea doctor.nova solo si no existe
public final class AdminBootstrap {

    private AdminBootstrap() { }

    public static String inicializar(InputStream archivoCredenciales) throws SQLException, IOException {
        UsuarioDAO usuarioDAO = new UsuarioDAO();

        if (archivoCredenciales == null) {
            return usuarioDAO.existeAlgunAdmin()
                    ? "Cuenta ADMIN existente. Archivo admin-inicial.properties no presente (correcto)."
                    : "ATENCIÓN: no existe cuenta ADMIN y falta WEB-INF/config/admin-inicial.properties. "
                      + "Créelo a partir de admin-inicial.properties.example y reinicie Tomcat.";
        }

        Properties props = new Properties();
        try (InputStream in = archivoCredenciales) {
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        String nombreUsuario = props.getProperty("admin.usuario", "").trim();
        String nombre = props.getProperty("admin.nombre", "").trim();
        String password = props.getProperty("admin.password", "");

        if (nombreUsuario.isEmpty() || nombre.isEmpty() || password.isEmpty()) {
            return "ATENCIÓN: admin-inicial.properties está incompleto "
                    + "(se necesitan admin.usuario, admin.nombre y admin.password).";
        }
        if (usuarioDAO.buscarPorNombreUsuario(nombreUsuario) != null) {
            return "La cuenta ADMIN '" + nombreUsuario + "' ya existe: no se realizan cambios. "
                    + "Ya puede retirar WEB-INF/config/admin-inicial.properties.";
        }

        Usuario admin = new Usuario();
        admin.setNombre(nombre);
        admin.setNombreUsuario(nombreUsuario);
        admin.setPasswordHash(PasswordUtil.generarHash(password));
        admin.setRol(Usuario.ROL_ADMIN);
        admin.setEstado(Usuario.ACTIVO);
        usuarioDAO.insertar(admin);
        return "Cuenta ADMIN '" + nombreUsuario + "' creada con contraseña cifrada (PBKDF2). "
                + "Ya puede retirar WEB-INF/config/admin-inicial.properties.";
    }
}
