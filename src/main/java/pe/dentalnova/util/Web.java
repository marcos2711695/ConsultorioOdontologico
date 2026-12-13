package pe.dentalnova.util;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.modelo.Usuario;

/** Métodos de apoyo repetidos en los servlets. */
public final class Web {

    private static final Logger LOG = Logger.getLogger(Web.class.getName());

    private Web() { }

    /** Muestra una JSP ubicada en /WEB-INF/views (no accesible directamente desde el navegador). */
    public static void mostrar(HttpServletRequest req, HttpServletResponse res, String vista)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + vista).forward(req, res);
    }

    /** Guarda un mensaje en sesión para mostrarlo una sola vez después de un redirect. */
    public static void mensaje(HttpServletRequest req, String texto) {
        req.getSession().setAttribute("mensaje", texto);
    }

    public static void error(HttpServletRequest req, String texto) {
        req.getSession().setAttribute("error", texto);
    }

    public static void redirigir(HttpServletRequest req, HttpServletResponse res, String ruta) throws IOException {
        res.sendRedirect(req.getContextPath() + ruta);
    }

    /** Usuario que inició sesión (o null). */
    public static Usuario usuarioSesion(HttpServletRequest req) {
        return req.getSession(false) == null ? null : (Usuario) req.getSession(false).getAttribute("usuarioSesion");
    }

    /** Registra el error técnico en el log y muestra un mensaje comprensible (sin trazas). */
    public static void errorBD(HttpServletRequest req, HttpServletResponse res, SQLException e)
            throws ServletException, IOException {
        LOG.log(Level.SEVERE, "Error de base de datos", e);
        req.setAttribute("error", "Ocurrió un problema al acceder a la base de datos. Intente nuevamente.");
        mostrar(req, res, "comun/error.jsp");
    }

    /** Valor de un parámetro sin espacios al inicio/fin ("" si no viene). */
    public static String param(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }
}
