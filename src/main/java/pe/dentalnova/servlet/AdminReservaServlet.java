package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.ReservaDAO;
import pe.dentalnova.dao.ServicioDAO;
import pe.dentalnova.modelo.Reserva;
import pe.dentalnova.util.NegocioException;
import pe.dentalnova.util.Validador;
import pe.dentalnova.util.Web;

/**
 * Mantenimiento y consulta de reservas del administrador.
 * GET  accion = listar (filtro fecha/estado) | editar
 * POST accion = guardar | confirmar | cancelar
 */
@WebServlet("/admin/reservas")
public class AdminReservaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final List<String> ESTADOS = Arrays.asList(Reserva.PENDIENTE, Reserva.CONFIRMADA, Reserva.CANCELADA);
    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final ServicioDAO servicioDAO = new ServicioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if ("editar".equals(Web.param(req, "accion"))) {
                Integer id = Validador.leerEntero(Web.param(req, "id"));
                Reserva r = id == null ? null : reservaDAO.buscarPorId(id);
                if (r == null) {
                    Web.error(req, "La reserva no existe.");
                    Web.redirigir(req, res, "/admin/reservas");
                    return;
                }
                mostrarFormulario(req, res, r);
                return;
            }
            String fechaTxt = Web.param(req, "fecha");
            String estado = Web.param(req, "estado");
            if (!ESTADOS.contains(estado)) {
                estado = "";
            }
            req.setAttribute("fecha", fechaTxt);
            req.setAttribute("estado", estado);
            req.setAttribute("reservas", reservaDAO.listarTodas(Validador.leerFecha(fechaTxt), estado));
            Web.mostrar(req, res, "admin/reservas.jsp");
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String accion = Web.param(req, "accion");
        Integer id = Validador.leerEntero(Web.param(req, "id"));
        if (id == null) {
            Web.redirigir(req, res, "/admin/reservas");
            return;
        }
        try {
            if ("confirmar".equals(accion)) {
                reservaDAO.cambiarEstado(id, Reserva.CONFIRMADA);
                Web.mensaje(req, "Reserva #" + id + " confirmada.");
            } else if ("cancelar".equals(accion)) {
                reservaDAO.cambiarEstado(id, Reserva.CANCELADA);
                Web.mensaje(req, "Reserva #" + id + " cancelada.");
            } else if ("guardar".equals(accion)) {
                if (!guardar(req, res, id)) {
                    return;
                }
                Web.mensaje(req, "Reserva #" + id + " actualizada.");
            }
        } catch (NegocioException e) {
            Web.error(req, e.getMessage());
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
            return;
        }
        Web.redirigir(req, res, "/admin/reservas");
    }

    /** Devuelve false si hubo un error de validación (ya se mostró el formulario). */
    private boolean guardar(HttpServletRequest req, HttpServletResponse res, int id)
            throws SQLException, NegocioException, ServletException, IOException {
        Reserva actual = reservaDAO.buscarPorId(id);
        if (actual == null) {
            throw new NegocioException("La reserva no existe.");
        }
        Integer servicioId = Validador.leerEntero(Web.param(req, "servicioId"));
        LocalDate fecha = Validador.leerFecha(Web.param(req, "fecha"));
        LocalTime hora = Validador.leerHora(Web.param(req, "hora"));
        String estado = Web.param(req, "estado");

        String error = null;
        if (servicioId == null || servicioDAO.buscarPorId(servicioId) == null) {
            error = "Seleccione un servicio válido.";
        } else if (!ESTADOS.contains(estado)) {
            error = "Estado no válido.";
        } else if (fecha == null || hora == null) {
            error = "Ingrese fecha y hora.";
        } else if (!Validador.horasDeAtencion(fecha).contains(hora)) {
            error = "La fecha u hora está fuera del horario de atención.";
        } else if (!Reserva.CANCELADA.equals(estado) && fecha.isBefore(LocalDate.now())
                && !(fecha.equals(actual.getFecha()) && hora.equals(actual.getHora()))) {
            error = "No se puede reprogramar a una fecha pasada.";
        }
        if (error != null) {
            req.setAttribute("error", error);
            mostrarFormulario(req, res, actual);
            return false;
        }
        try {
            reservaDAO.actualizarReserva(id, servicioId, fecha, hora, estado);
        } catch (NegocioException e) {
            req.setAttribute("error", e.getMessage());
            mostrarFormulario(req, res, actual);
            return false;
        }
        return true;
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res, Reserva r)
            throws SQLException, ServletException, IOException {
        req.setAttribute("reserva", r);
        req.setAttribute("servicios", servicioDAO.listarTodos());
        req.setAttribute("estados", ESTADOS);
        Web.mostrar(req, res, "admin/reserva-form.jsp");
    }
}
