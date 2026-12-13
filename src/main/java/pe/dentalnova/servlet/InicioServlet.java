package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.ServicioDAO;
import pe.dentalnova.util.ConexionDB;
import pe.dentalnova.util.Web;

/** Página pública principal con el catálogo de servicios activos. */
@WebServlet("/inicio")
public class InicioServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(InicioServlet.class.getName());
    private final ServicioDAO servicioDAO = new ServicioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (ConexionDB.estaConfigurada()) {
            try {
                req.setAttribute("servicios", servicioDAO.listarActivos());
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "No se pudo cargar el catálogo", e);
                req.setAttribute("avisoServicios", "No se pudo cargar el catálogo de servicios en este momento.");
            }
        }
        Web.mostrar(req, res, "inicio.jsp");
    }
}
