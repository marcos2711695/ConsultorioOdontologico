package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.ReservaDAO;
import pe.dentalnova.modelo.Usuario;
import pe.dentalnova.util.Web;

/** Consulta de reservas del paciente: solo las suyas (id tomado de la sesión). */
@WebServlet("/paciente/mis-reservas")
public class MisReservasServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ReservaDAO reservaDAO = new ReservaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Usuario paciente = Web.usuarioSesion(req);
        try {
            req.setAttribute("reservas", reservaDAO.listarPorUsuario(paciente.getId()));
            Web.mostrar(req, res, "paciente/mis-reservas.jsp");
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }
}
