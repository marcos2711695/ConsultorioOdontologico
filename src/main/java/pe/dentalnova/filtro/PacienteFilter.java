package pe.dentalnova.filtro;

import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import pe.dentalnova.modelo.Usuario;

/** Protege todas las URL /paciente/*: exige sesión iniciada con rol PACIENTE. */
@WebFilter("/paciente/*")
public class PacienteFilter extends HttpFilter {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuarioSesion");

        if (usuario == null) {
            req.getSession().setAttribute("error", "Para reservar una cita primero debe iniciar sesión.");
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!Usuario.ROL_PACIENTE.equals(usuario.getRol())) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        res.setHeader("Cache-Control", "no-store"); // evita ver la página con "Atrás" tras cerrar sesión
        chain.doFilter(req, res);
    }
}
