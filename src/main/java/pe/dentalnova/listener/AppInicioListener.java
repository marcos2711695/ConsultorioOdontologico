package pe.dentalnova.listener;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import pe.dentalnova.util.AdminBootstrap;
import pe.dentalnova.util.ConexionDB;

/**
 * Listener que se ejecuta una vez al iniciar la aplicación:
 * 1) configura la conexión JDBC (db.properties),
 * 2) crea la cuenta ADMIN inicial si no existe (AdminBootstrap),
 * 3) localiza las fotografías de /img sin importar su extensión real.
 */
@WebListener
public class AppInicioListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(AppInicioListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        ServletContext ctx = evento.getServletContext();
        ctx.setAttribute("imagenes", buscarImagenes(ctx));

        try {
            ConexionDB.configurar(ctx.getResourceAsStream("/WEB-INF/config/db.properties"));
            String resultado = AdminBootstrap.inicializar(
                    ctx.getResourceAsStream("/WEB-INF/config/admin-inicial.properties"));
            LOG.info("[Dental Nova] " + resultado);
        } catch (Exception e) {
            // La página pública sigue funcionando; el detalle técnico queda solo en el log de Tomcat
            LOG.log(Level.SEVERE, "[Dental Nova] No se pudo inicializar la base de datos: " + e.getMessage(), e);
            ctx.setAttribute("errorConfiguracion",
                    "El sistema de reservas no está disponible en este momento (base de datos no configurada).");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        // Nada que liberar: cada operación abre y cierra su propia conexión.
    }

    /** Mapa nombreBase -> ruta, por ejemplo "dentista" -> "img/dentista.jpg". */
    private Map<String, String> buscarImagenes(ServletContext ctx) {
        Map<String, String> imagenes = new HashMap<>();
        Set<String> rutas = ctx.getResourcePaths("/img/");
        if (rutas != null) {
            for (String ruta : rutas) {
                String archivo = ruta.substring(ruta.lastIndexOf('/') + 1);
                int punto = archivo.lastIndexOf('.');
                String extension = punto > 0 ? archivo.substring(punto + 1).toLowerCase() : "";
                if (extension.matches("jpg|jpeg|png|webp")) {
                    imagenes.put(archivo.substring(0, punto).toLowerCase(), "img/" + archivo);
                }
            }
        }
        LOG.info("[Dental Nova] Imágenes encontradas en /img: " + imagenes.keySet());
        return imagenes;
    }
}
