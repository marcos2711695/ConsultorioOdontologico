# Matriz de cumplimiento de la rúbrica

## Requisitos mínimos del proyecto

| # | Requisito | Dónde se cumple |
|---|---|---|
| 1 | Conexión con base de datos | `util/ConexionDB` (JDBC + `DriverManager`, credenciales en `WEB-INF/config/db.properties`), `listener/AppInicioListener`, script `sql/01_crear_base_datos.sql` |
| 2 | Gestión de roles | Roles PACIENTE y ADMIN (`usuarios.rol`), `filtro/PacienteFilter` (`/paciente/*`), `filtro/AdminFilter` (`/admin/*`), menú según rol en `comun/cabecera.jspf`, registro siempre como PACIENTE (`RegistroServlet`) |
| 3 | Gestión de sesiones | `HttpSession` en `LoginServlet.iniciarSesion()` (sesión nueva al ingresar), `LogoutServlet` (`invalidate()`), tiempo de inactividad de 20 min y cookie `HttpOnly` en `web.xml` |
| 4 | 3 casos de uso de mantenimiento | CU-01 Servicios (`AdminServicioServlet` + `ServicioDAO`), CU-02 Usuarios (`RegistroServlet`, `AdminUsuarioServlet` + `UsuarioDAO`), CU-03 Reservas (`AdminReservaServlet` + `ReservaDAO`) |
| 5a | 2 casos de uso de consulta | CU-04 Catálogo de servicios activos (`InicioServlet`, `inicio.jsp`), CU-05 Consulta de reservas (`MisReservasServlet` para el paciente; `AdminReservaServlet` con filtro por fecha/estado para el doctor) |
| 5b | 2 casos de uso de reportes | CU-06 Reservas por periodo con totales por estado (`ReporteServlet`, `ReporteDAO.totalesPorEstado`, `reporte-periodo.jsp`), CU-07 Servicios más solicitados (`ReporteDAO.serviciosMasSolicitados`, `reporte-servicios.jsp`) |
| 6 | 1 caso de uso transaccional | CU-08 Registrar reserva: `ReservaDAO.registrarReserva()` con `setAutoCommit(false)`, `commit()` y `rollback()` |

## Temas del curso Lenguaje de Programación II

| Tema | Implementación |
|---|---|
| Proyecto web en Eclipse | Dynamic Web Project (`.project`, `.settings`, Web Module 4.0) |
| HTML, JSP y Bootstrap | Vistas en `WEB-INF/views`, Bootstrap 5 local, diseño responsivo |
| Servlets | 13 servlets con `@WebServlet` en `pe.dentalnova.servlet` |
| Validaciones con jQuery y Bootstrap | `js/validaciones.js` (`is-invalid`, `invalid-feedback`); se repiten en el servidor con `util/Validador` |
| JDBC y conexión con MySQL | `ConexionDB`, `Class.forName("com.mysql.cj.jdbc.Driver")` |
| PreparedStatement / CRUD | Todos los DAO usan `PreparedStatement` (INSERT, SELECT, UPDATE, DELETE) |
| Patrón DAO | `UsuarioDAO`, `ServicioDAO`, `ReservaDAO`, `ReporteDAO` + modelos en `pe.dentalnova.modelo` |
| Lenguaje de expresiones (EL) | `${...}` en todas las JSP |
| Sesiones web y logueo | `LoginServlet`, `LoginDoctorServlet`, `LogoutServlet`, filtros |
| JSTL | `c:forEach`, `c:if`, `c:choose`, `c:out`, `c:set`, `c:remove`, `fn:escapeXml` |
| Listeners | `AppInicioListener` (`@WebListener`): configura la BD, crea el admin y localiza las imágenes |
| Transacciones JDBC | `ReservaDAO.registrarReserva()` y `ReservaDAO.actualizarReserva()` |
| AJAX | `DisponibilidadServlet` devuelve JSON; `$.getJSON` llena la lista de horas |

No se usaron procedimientos almacenados (`CallableStatement`), Custom Tags ni Display Tag: el proyecto se mantuvo con
`PreparedStatement` y JSTL estándar para que fuera más simple.

## Seguridad básica

| Aspecto | Implementación |
|---|---|
| Contraseñas | `PasswordUtil`: PBKDF2WithHmacSHA256, 120 000 iteraciones, sal aleatoria de 16 bytes |
| Cuenta ADMIN inicial | `AdminBootstrap`: se crea una sola vez desde `admin-inicial.properties` (no versionado), sin contraseña en Java ni SQL |
| Inyección SQL | Solo `PreparedStatement` con parámetros |
| XSS | Datos de usuarios mostrados con `<c:out>` |
| Acceso directo por URL | Filtros en el servidor (403 / redirección al login) |
| Datos de otros pacientes | El id del paciente siempre sale de la sesión |
| Secretos fuera del repositorio | `.gitignore` excluye `db.properties`, `admin-inicial.properties` y el script SQL local |
| Errores | Mensajes amigables; el detalle técnico solo va al log de Tomcat |
| Datos clínicos | No se guardan diagnósticos ni historias clínicas |
