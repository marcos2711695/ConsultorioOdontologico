package pe.dentalnova.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import pe.dentalnova.dao.UsuarioDAO;
import pe.dentalnova.modelo.Usuario;
import pe.dentalnova.util.PasswordUtil;
import pe.dentalnova.util.Validador;
import pe.dentalnova.util.Web;

/** Registro público de pacientes. Siempre se crea con rol PACIENTE. */
@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Web.mostrar(req, res, "registro.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String nombre = Web.param(req, "nombre").replaceAll("\\s+", " ");
        String telefono = Validador.limpiarCelular(Web.param(req, "telefono"));
        String password = req.getParameter("password");
        String confirmar = req.getParameter("confirmarPassword");

        String error = null;
        if (!Validador.nombreValido(nombre)) {
            error = "Ingrese su nombre completo (solo letras, mínimo 3 caracteres).";
        } else if (!Validador.celularValido(telefono)) {
            error = "El celular debe tener 9 dígitos y empezar con 9.";
        } else if (!Validador.passwordValida(password)) {
            error = "La contraseña debe tener al menos 8 caracteres, con letras y números.";
        } else if (!password.equals(confirmar)) {
            error = "Las contraseñas no coinciden.";
        }

        try {
            if (error == null && usuarioDAO.existeTelefono(telefono, 0)) {
                error = "Ese número de celular ya está registrado. Inicie sesión.";
            }
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("nombre", nombre);
                req.setAttribute("telefono", telefono);
                Web.mostrar(req, res, "registro.jsp");
                return;
            }

            Usuario paciente = new Usuario();
            paciente.setNombre(nombre);
            paciente.setTelefono(telefono);
            paciente.setPasswordHash(PasswordUtil.generarHash(password));
            paciente.setRol(Usuario.ROL_PACIENTE); // el rol no se toma del formulario
            paciente.setEstado(Usuario.ACTIVO);
            usuarioDAO.insertar(paciente);

            Web.mensaje(req, "Registro exitoso. Ya puede iniciar sesión con su celular.");
            Web.redirigir(req, res, "/login");
        } catch (SQLIntegrityConstraintViolationException e) {
            req.setAttribute("error", "Ese número de celular ya está registrado.");
            Web.mostrar(req, res, "registro.jsp");
        } catch (SQLException e) {
            Web.errorBD(req, res, e);
        }
    }
}
