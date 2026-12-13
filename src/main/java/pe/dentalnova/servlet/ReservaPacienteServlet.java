package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.ReservaDAO;
import pe.dentalnova.dao.ServicioDAO;
import pe.dentalnova.modelo.Reserva;
import pe.dentalnova.modelo.Usuario;
import pe.dentalnova.util.NegocioException;
import pe.dentalnova.util.Validador;
import pe.dentalnova.util.Web;

/** Formulario de reserva del paciente y registro (caso transaccional). */
@WebServlet("/paciente/reservar")
public class ReservaPacienteServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ServicioDAO servicioDAO = new ServicioDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            mostrarFormulario(req, res);
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Usuario paciente = Web.usuarioSesion(req);
        Integer servicioId = Validador.leerEntero(Web.param(req, "servicioId"));
        LocalDate fecha = Validador.leerFecha(Web.param(req, "fecha"));
        LocalTime hora = Validador.leerHora(Web.param(req, "hora"));
        String observacion = Web.param(req, "observacion");

        try {
            String error = null;
            if (servicioId == null) {
                error = "Seleccione un servicio.";
            } else if (observacion.length() > 200) {
                error = "La observación no debe superar los 200 caracteres.";
            } else {
                error = Validador.validarFechaHoraCita(fecha, hora);
            }
            if (error != null) {
                req.setAttribute("error", error);
                mostrarFormulario(req, res);
                return;
            }

            Reserva reserva = new Reserva();
            reserva.setUsuarioId(paciente.getId()); // el paciente sale de la sesión, no del formulario
            reserva.setServicioId(servicioId);
            reserva.setFecha(fecha);
            reserva.setHora(hora);
            reserva.setObservacion(observacion.isEmpty() ? null : observacion);

            reservaDAO.registrarReserva(reserva);
            Web.mensaje(req, "Su solicitud de cita fue registrada para el " + reserva.getFechaTexto()
                    + " a las " + reserva.getHoraTexto() + ". Estado: PENDIENTE de confirmación.");
            Web.redirigir(req, res, "/paciente/mis-reservas");

        } catch (NegocioException e) {
            req.setAttribute("error", e.getMessage());
            try {
                mostrarFormulario(req, res);
            } catch (SQLException ex) {
                Web.errorBD(req, res, ex);
            }
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        req.setAttribute("servicios", servicioDAO.listarActivos());
        req.setAttribute("servicioElegido", Validador.leerEntero(Web.param(req, "servicioId")));
        req.setAttribute("hoy", LocalDate.now().toString());
        req.setAttribute("fechaMaxima", LocalDate.now().plusMonths(3).toString());
        Web.mostrar(req, res, "paciente/reservar.jsp");
    }
}
