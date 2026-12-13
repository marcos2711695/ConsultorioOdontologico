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

/**
 * Protege todas las URL /admin/*: exige sesión con rol ADMIN.
 * Un paciente que escriba directamente una URL de administrador recibe 403.
 */
@WebFilter("/admin/*")
public class AdminFilter extends HttpFilter {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuarioSesion");

        if (usuario == null) {
            res.sendRedirect(req.getContextPath() + "/acceso-doctor");
            return;
        }
        if (!usuario.isAdmin()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        res.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, res);
    }
}
