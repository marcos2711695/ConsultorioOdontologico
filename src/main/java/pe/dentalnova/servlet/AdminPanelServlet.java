package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.ReservaDAO;
import pe.dentalnova.modelo.Reserva;
import pe.dentalnova.util.Web;

/** Panel del doctor: reservas de hoy y pendientes por confirmar. */
@WebServlet("/admin/panel")
public class AdminPanelServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ReservaDAO reservaDAO = new ReservaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setAttribute("reservasHoy", reservaDAO.listarTodas(LocalDate.now(), ""));
            req.setAttribute("pendientes", reservaDAO.listarTodas(null, Reserva.PENDIENTE).size());
            Web.mostrar(req, res, "admin/panel.jsp");
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }
}
