package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.ReservaDAO;
import pe.dentalnova.dao.UsuarioDAO;
import pe.dentalnova.modelo.Usuario;
import pe.dentalnova.util.Validador;
import pe.dentalnova.util.Web;

/**
 * Mantenimiento de usuarios (pacientes).
 * GET  accion = listar | ver
 * POST accion = guardar | activar | desactivar
 * No permite cambiar el rol ni borrar físicamente (se desactiva la cuenta).
 */
@WebServlet("/admin/usuarios")
public class AdminUsuarioServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if ("ver".equals(Web.param(req, "accion"))) {
                Integer id = Validador.leerEntero(Web.param(req, "id"));
                if (!mostrarDetalle(req, res, id)) {
                    Web.error(req, "El paciente no existe.");
                    Web.redirigir(req, res, "/admin/usuarios");
                }
                return;
            }
            String buscar = Web.param(req, "q");
            req.setAttribute("q", buscar);
            req.setAttribute("usuarios", usuarioDAO.listarPacientes(buscar));
            Web.mostrar(req, res, "admin/usuarios.jsp");
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String accion = Web.param(req, "accion");
        Integer id = Validador.leerEntero(Web.param(req, "id"));
        if (id == null) {
            Web.redirigir(req, res, "/admin/usuarios");
            return;
        }
        try {
            if ("guardar".equals(accion)) {
                String nombre = Web.param(req, "nombre").replaceAll("\\s+", " ");
                String telefono = Validador.limpiarCelular(Web.param(req, "telefono"));
                String error = null;
                if (!Validador.nombreValido(nombre)) {
                    error = "Nombre no válido.";
                } else if (!Validador.celularValido(telefono)) {
                    error = "El celular debe tener 9 dígitos y empezar con 9.";
                } else if (usuarioDAO.existeTelefono(telefono, id)) {
                    error = "Ese celular ya pertenece a otro usuario.";
                }
                if (error != null) {
                    req.setAttribute("error", error);
                    mostrarDetalle(req, res, id);
                    return;
                }
                usuarioDAO.actualizarPaciente(id, nombre, telefono);
                Web.mensaje(req, "Datos del paciente actualizados.");
            } else if ("activar".equals(accion) || "desactivar".equals(accion)) {
                String estado = "activar".equals(accion) ? Usuario.ACTIVO : Usuario.INACTIVO;
                usuarioDAO.cambiarEstadoPaciente(id, estado);
                Web.mensaje(req, "La cuenta ahora está " + estado + ".");
            }
            Web.redirigir(req, res, "/admin/usuarios?accion=ver&id=" + id);
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }

    /** Muestra datos del paciente y su historial de reservas. */
    private boolean mostrarDetalle(HttpServletRequest req, HttpServletResponse res, Integer id)
            throws SQLException, ServletException, IOException {
        Usuario u = id == null ? null : usuarioDAO.buscarPorId(id);
        if (u == null || u.isAdmin()) {
            return false;
        }
        req.setAttribute("paciente", u);
        req.setAttribute("reservas", reservaDAO.listarPorUsuario(u.getId()));
        Web.mostrar(req, res, "admin/usuario-form.jsp");
        return true;
    }
}
