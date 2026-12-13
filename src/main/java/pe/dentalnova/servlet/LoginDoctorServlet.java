package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.UsuarioDAO;
import pe.dentalnova.modelo.Usuario;
import pe.dentalnova.util.PasswordUtil;
import pe.dentalnova.util.Web;

/** Acceso separado del doctor (ADMIN) con nombre de usuario y contraseña. */
@WebServlet("/acceso-doctor")
public class LoginDoctorServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Web.mostrar(req, res, "login-doctor.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String nombreUsuario = Web.param(req, "usuario");
        String password = req.getParameter("password");
        try {
            Usuario admin = nombreUsuario.isEmpty() ? null : usuarioDAO.buscarPorNombreUsuario(nombreUsuario);

            if (admin == null || !admin.isActivo() || !PasswordUtil.verificar(password, admin.getPasswordHash())) {
                req.setAttribute("error", "Usuario o contraseña incorrectos.");
                req.setAttribute("usuarioIngresado", nombreUsuario);
                Web.mostrar(req, res, "login-doctor.jsp");
                return;
            }
            LoginServlet.iniciarSesion(req, admin);
            Web.redirigir(req, res, "/admin/panel");
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }
}
