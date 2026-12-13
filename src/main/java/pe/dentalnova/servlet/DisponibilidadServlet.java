package pe.dentalnova.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.ReservaDAO;
import pe.dentalnova.modelo.Formatos;
import pe.dentalnova.util.Validador;

/**
 * Consulta AJAX: devuelve en JSON las horas de un día y si están libres.
 * Ejemplo: /paciente/disponibilidad?fecha=2026-12-15
 * Es solo una ayuda visual; la validación definitiva la hace la transacción.
 */
@WebServlet(urlPatterns = {"/paciente/disponibilidad", "/admin/disponibilidad"})
public class DisponibilidadServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ReservaDAO reservaDAO = new ReservaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        PrintWriter out = res.getWriter();

        LocalDate fecha = Validador.leerFecha(req.getParameter("fecha"));
        if (fecha == null) {
            out.print("{\"horas\":[]}");
            return;
        }
        try {
            List<LocalTime> ocupadas = reservaDAO.horasOcupadas(fecha);
            LocalDateTime ahora = LocalDateTime.now();
            StringBuilder json = new StringBuilder("{\"horas\":[");
            boolean primero = true;
            for (LocalTime h : Validador.horasDeAtencion(fecha)) {
                boolean libre = !ocupadas.contains(h) && fecha.atTime(h).isAfter(ahora);
                if (!primero) {
                    json.append(',');
                }
                json.append("{\"hora\":\"").append(h.format(Formatos.HORA))
                    .append("\",\"libre\":").append(libre).append('}');
                primero = false;
            }
            json.append("]}");
            out.print(json);
        } catch (SQLException e) {
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"horas\":[],\"error\":true}");
        }
    }
}
