package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.ReporteDAO;
import pe.dentalnova.dao.ReservaDAO;
import pe.dentalnova.modelo.ReporteServicio;
import pe.dentalnova.util.Validador;
import pe.dentalnova.util.Web;

/** Reportes del administrador: tipo=periodo | servicios. */
@WebServlet("/admin/reportes")
public class ReporteServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ReporteDAO reporteDAO = new ReporteDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if ("servicios".equals(Web.param(req, "tipo"))) {
                List<ReporteServicio> filas = reporteDAO.serviciosMasSolicitados();
                int total = 0;
                int canceladas = 0;
                for (ReporteServicio f : filas) {
                    total += f.getTotalSolicitudes();
                    canceladas += f.getTotalCanceladas();
                }
                req.setAttribute("filas", filas);
                req.setAttribute("totalSolicitudes", total);
                req.setAttribute("totalCanceladas", canceladas);
                Web.mostrar(req, res, "admin/reporte-servicios.jsp");
                return;
            }

            // Reporte por periodo: por defecto, el mes actual
            LocalDate desde = Validador.leerFecha(Web.param(req, "desde"));
            LocalDate hasta = Validador.leerFecha(Web.param(req, "hasta"));
            if (desde == null || hasta == null) {
                desde = LocalDate.now().withDayOfMonth(1);
                hasta = desde.plusMonths(1).minusDays(1);
            }
            if (hasta.isBefore(desde)) {
                req.setAttribute("error", "La fecha final no puede ser anterior a la fecha inicial.");
            } else {
                Map<String, Integer> totales = reporteDAO.totalesPorEstado(desde, hasta);
                int total = 0;
                for (int n : totales.values()) {
                    total += n;
                }
                req.setAttribute("reservas", reservaDAO.listarPorPeriodo(desde, hasta));
                req.setAttribute("totales", totales);
                req.setAttribute("totalGeneral", total);
            }
            req.setAttribute("desde", desde.toString());
            req.setAttribute("hasta", hasta.toString());
            Web.mostrar(req, res, "admin/reporte-periodo.jsp");
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }
}
