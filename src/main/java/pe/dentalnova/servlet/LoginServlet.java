package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import pe.dentalnova.dao.UsuarioDAO;
import pe.dentalnova.modelo.Usuario;
import pe.dentalnova.util.PasswordUtil;
import pe.dentalnova.util.Validador;
import pe.dentalnova.util.Web;

/** Inicio de sesión del paciente con celular y contraseña. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Web.mostrar(req, res, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String telefono = Validador.limpiarCelular(Web.param(req, "telefono"));
        String password = req.getParameter("password");
        try {
            Usuario usuario = Validador.celularValido(telefono) ? usuarioDAO.buscarPacientePorTelefono(telefono) : null;

            if (usuario == null || !PasswordUtil.verificar(password, usuario.getPasswordHash())) {
                req.setAttribute("error", "Celular o contraseña incorrectos.");
                req.setAttribute("telefono", telefono);
                Web.mostrar(req, res, "login.jsp");
                return;
            }
            if (!usuario.isActivo()) {
                req.setAttribute("error", "Su cuenta está desactivada. Comuníquese con el consultorio.");
                Web.mostrar(req, res, "login.jsp");
                return;
            }
            iniciarSesion(req, usuario);
            Web.redirigir(req, res, "/paciente/reservar");
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }

    /** Crea una sesión nueva (descarta la anterior) y guarda al usuario sin su hash. */
    static void iniciarSesion(HttpServletRequest req, Usuario usuario) {
        HttpSession anterior = req.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        usuario.setPasswordHash(null);
        HttpSession sesion = req.getSession(true);
        sesion.setAttribute("usuarioSesion", usuario);
    }
}
