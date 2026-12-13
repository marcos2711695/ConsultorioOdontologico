# Guía para la exposición

## 1. ¿Qué es el sistema? (1 minuto)
Es una página web para el consultorio **Dental Nova**. Los visitantes conocen el consultorio y sus servicios,
los pacientes se registran y piden citas, y el doctor administra todo desde un panel.

## 2. ¿Cómo está organizado? (2 minutos)
Usamos el patrón **MVC con DAO**:

- **Vista (JSP):** lo que ve el usuario. Usamos EL `${}` y JSTL para mostrar listas sin escribir Java en la página.
- **Controlador (Servlets):** reciben el formulario, validan los datos y deciden qué página mostrar.
- **DAO:** las únicas clases que hablan con MySQL, siempre con `PreparedStatement`.
- **Modelo:** clases simples como `Usuario`, `Servicio` y `Reserva`.

Ejemplo del recorrido: el paciente pulsa “Enviar solicitud” → `ReservaPacienteServlet` valida →
`ReservaDAO` guarda en MySQL → se redirige a “Mis reservas”.

## 3. Base de datos (1 minuto)
Tres tablas: **usuarios**, **servicios** y **reservas**. Una reserva une a un paciente con un servicio en una fecha y hora.
Las claves foráneas impiden borrar un servicio o un usuario que tenga reservas.

## 4. Roles y sesiones (2 minutos)
- Al iniciar sesión guardamos al usuario en la `HttpSession`.
- Dos **filtros** revisan cada petición: `/paciente/*` solo para pacientes y `/admin/*` solo para el doctor.
  Aunque alguien escriba la URL a mano, el servidor lo bloquea.
- El paciente entra con su **celular**; el doctor por un acceso separado con su **usuario**.
- La sesión se cierra sola tras 20 minutos sin actividad o con “Cerrar sesión”.

**Demostración:** entrar como paciente y escribir `/admin/reservas` → “Acceso denegado”.

## 5. Caso transaccional (2 minutos) ⭐
Registrar una reserva es una **transacción**: o se hace todo o no se hace nada.

1. `setAutoCommit(false)`: empieza la transacción.
2. Se revisa que el servicio esté activo.
3. Se revisa que nadie tenga ya esa fecha y hora.
4. Se inserta la reserva.
5. `commit()` guarda. Si algo falla, `rollback()` deshace todo.

**Demostración:** dos pacientes intentan la misma hora; al segundo le sale “ya está reservado”.
Además, con **AJAX** el formulario consulta las horas libres sin recargar la página.

## 6. Mantenimientos, consultas y reportes (2 minutos)
- **Mantenimientos:** servicios, pacientes y reservas (registrar, modificar, activar/desactivar, cancelar).
- **Consultas:** catálogo de servicios activos y consulta de reservas (el paciente ve solo las suyas; el doctor filtra).
- **Reportes:** reservas por periodo con totales por estado, y servicios más solicitados.

## 7. Seguridad (1 minuto)
- Las contraseñas se guardan cifradas con **PBKDF2** y sal aleatoria, nunca en texto plano.
- La contraseña de MySQL está en un archivo local que no se sube a GitHub.
- Validamos en el navegador con jQuery **y también** en el servidor.

## Preguntas probables
- **¿Por qué PreparedStatement?** Evita la inyección SQL y separa los datos de la consulta.
- **¿Qué pasa si dos personas reservan a la vez?** La transacción bloquea y revisa el horario antes de insertar; si está ocupado, hace rollback.
- **¿Se puede registrar un administrador desde la web?** No. El registro siempre crea PACIENTE; la cuenta del doctor la crea `AdminBootstrap` al iniciar.
- **¿Por qué no se borran pacientes?** Porque tienen reservas relacionadas; se desactivan (eliminación lógica).
