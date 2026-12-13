package pe.dentalnova.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.ServicioDAO;
import pe.dentalnova.modelo.Servicio;
import pe.dentalnova.util.Validador;
import pe.dentalnova.util.Web;

/**
 * Mantenimiento de servicios.
 * GET  accion = listar | nuevo | editar
 * POST accion = guardar | activar | desactivar | eliminar
 */
@WebServlet("/admin/servicios")
public class AdminServicioServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ServicioDAO servicioDAO = new ServicioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String accion = Web.param(req, "accion");
        try {
            if ("nuevo".equals(accion)) {
                Servicio nuevo = new Servicio();
                nuevo.setActivo(true);
                req.setAttribute("servicio", nuevo);
                Web.mostrar(req, res, "admin/servicio-form.jsp");
            } else if ("editar".equals(accion)) {
                Integer id = Validador.leerEntero(Web.param(req, "id"));
                Servicio s = id == null ? null : servicioDAO.buscarPorId(id);
                if (s == null) {
                    Web.error(req, "El servicio no existe.");
                    Web.redirigir(req, res, "/admin/servicios");
                    return;
                }
                req.setAttribute("servicio", s);
                Web.mostrar(req, res, "admin/servicio-form.jsp");
            } else {
                req.setAttribute("servicios", servicioDAO.listarTodos());
                Web.mostrar(req, res, "admin/servicios.jsp");
            }
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String accion = Web.param(req, "accion");
        Integer id = Validador.leerEntero(Web.param(req, "id"));
        try {
            switch (accion) {
                case "guardar":
                    guardar(req, res, id);
                    return;
                case "activar":
                case "desactivar":
                    if (id != null && servicioDAO.cambiarActivo(id, "activar".equals(accion))) {
                        Web.mensaje(req, "activar".equals(accion) ? "Servicio activado." : "Servicio desactivado: ya no aparecerá en nuevas reservas.");
                    }
                    break;
                case "eliminar":
                    if (id != null && servicioDAO.eliminarSinReservas(id)) {
                        Web.mensaje(req, "Servicio eliminado.");
                    } else {
                        Web.error(req, "No se puede eliminar un servicio que tiene reservas. Puede desactivarlo.");
                    }
                    break;
                default:
                    break;
            }
            Web.redirigir(req, res, "/admin/servicios");
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res, Integer id)
            throws SQLException, ServletException, IOException {
        Servicio s = new Servicio();
        s.setId(id == null ? 0 : id);
        s.setNombre(Web.param(req, "nombre"));
        s.setDescripcion(Web.param(req, "descripcion"));
        BigDecimal precio = Validador.leerPrecio(Web.param(req, "precio"));
        s.setPrecio(precio);
        s.setPrecioDesde(req.getParameter("precioDesde") != null);
        s.setActivo(req.getParameter("activo") != null);
        String imagen = Web.param(req, "imagen").toLowerCase();
        s.setImagen(imagen.isEmpty() ? null : imagen);

        String error = null;
        if (s.getNombre().length() < 3 || s.getNombre().length() > 80) {
            error = "El nombre debe tener entre 3 y 80 caracteres.";
        } else if (s.getDescripcion().length() < 10 || s.getDescripcion().length() > 300) {
            error = "La descripción debe tener entre 10 y 300 caracteres.";
        } else if (precio == null) {
            error = "Ingrese un precio válido mayor que cero.";
        } else if (s.getImagen() != null && !s.getImagen().matches("[a-z0-9_-]{1,50}")) {
            error = "El nombre de imagen solo admite letras minúsculas, números, guion y guion bajo.";
        } else if (servicioDAO.existeNombre(s.getNombre(), s.getId())) {
            error = "Ya existe un servicio con ese nombre.";
        }
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("servicio", s);
            Web.mostrar(req, res, "admin/servicio-form.jsp");
            return;
        }

        if (s.getId() == 0) {
            servicioDAO.insertar(s);
            Web.mensaje(req, "Servicio registrado.");
        } else {
            servicioDAO.actualizar(s);
            Web.mensaje(req, "Servicio actualizado.");
        }
        Web.redirigir(req, res, "/admin/servicios");
    }
}
