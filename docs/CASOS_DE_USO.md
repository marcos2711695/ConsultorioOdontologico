# Casos de uso

Actores: **Visitante** (sin sesión), **Paciente** (rol PACIENTE) y **Doctor** (rol ADMIN).

## Mantenimientos (3)

### CU-01 Mantener servicios (Doctor)
- **Ruta:** `/admin/servicios` – `AdminServicioServlet`, `ServicioDAO`, `servicios.jsp`, `servicio-form.jsp`.
- **Flujo:** el doctor lista los servicios con su cantidad de reservas → puede **registrar** uno nuevo, **modificar** nombre,
  descripción, precio, “precio desde”, imagen y estado → **activar/desactivar** → **eliminar** solo si no tiene reservas.
- **Reglas:** nombre único; precio mayor que cero; un servicio inactivo no aparece en la página pública ni se puede reservar;
  si tiene reservas no se elimina (se sugiere desactivarlo).

### CU-02 Mantener usuarios / pacientes
- **Registro (Visitante):** `/registro` – `RegistroServlet`. Pide nombre completo, celular, contraseña y confirmación.
  El rol siempre es PACIENTE (no se toma del formulario). Celular único de 9 dígitos que empieza con 9.
- **Administración (Doctor):** `/admin/usuarios` – `AdminUsuarioServlet`, `UsuarioDAO`, `usuarios.jsp`, `usuario-form.jsp`.
  Lista y busca pacientes por nombre o celular, consulta el detalle con su historial de reservas, modifica nombre y celular,
  y activa/desactiva la cuenta.
- **Reglas:** no se puede cambiar el rol desde la interfaz; no se borran usuarios (desactivación lógica);
  un paciente desactivado no puede iniciar sesión; la cuenta del doctor no aparece en este mantenimiento.

### CU-03 Mantener reservas (Doctor)
- **Ruta:** `/admin/reservas` – `AdminReservaServlet`, `ReservaDAO`, `reservas.jsp`, `reserva-form.jsp`.
- **Flujo:** lista todas las reservas → **confirmar**, **cancelar** (eliminación lógica: estado CANCELADA) o **modificar**
  servicio, fecha, hora y estado (PENDIENTE, CONFIRMADA, CANCELADA).
- **Reglas:** al modificar, el nuevo horario no puede chocar con otra reserva activa y debe estar dentro del horario de atención.
  Se mantiene siempre la relación reserva–paciente–servicio (claves foráneas).

## Consultas (2)

### CU-04 Consultar catálogo de servicios activos (Visitante / Paciente)
- **Ruta:** `/inicio#servicios` – `InicioServlet`, `ServicioDAO.listarActivos()`, `inicio.jsp` (JSTL `c:forEach`).
- Muestra foto, nombre, descripción y precio de los servicios activos, con la nota de precios demostrativos.

### CU-05 Consultar reservas
- **Paciente:** `/paciente/mis-reservas` – `MisReservasServlet`, `ReservaDAO.listarPorUsuario()`.
  El id del paciente se toma de la **sesión**, no de la URL: no puede ver reservas de otros.
- **Doctor:** `/admin/reservas` con **filtro por fecha y estado** – `ReservaDAO.listarTodas(fecha, estado)`.

## Reportes (2)

### CU-06 Reporte de reservas por periodo (Doctor)
- **Ruta:** `/admin/reportes?tipo=periodo` – `ReporteServlet`, `ReservaDAO.listarPorPeriodo()`, `ReporteDAO.totalesPorEstado()`.
- El doctor elige fecha inicial y final (por defecto, el mes actual). Se muestra una tabla con fecha, hora, paciente,
  servicio y estado, más los totales por estado y el total general. Incluye botón Imprimir.

### CU-07 Reporte de servicios más solicitados (Doctor)
- **Ruta:** `/admin/reportes?tipo=servicios` – `ReporteDAO.serviciosMasSolicitados()`.
- Cuenta por servicio las reservas PENDIENTES y CONFIRMADAS, ordenadas de mayor a menor. Las CANCELADAS se muestran
  en una columna aparte y no influyen en el orden.

## Caso transaccional (1)

### CU-08 Registrar una reserva de cita (Paciente)
- **Ruta:** `/paciente/reservar` – `ReservaPacienteServlet`, `ReservaDAO.registrarReserva()`.
- **Precondición:** paciente con sesión iniciada (lo exige `PacienteFilter`).
- **Flujo:**
  1. El paciente elige servicio, fecha, hora (las horas libres se cargan por **AJAX** desde `/paciente/disponibilidad`)
     y una observación opcional.
  2. El servidor valida: fecha no pasada, máximo 3 meses, no domingo, hora dentro del horario en bloques de 30 minutos.
  3. **Transacción JDBC** (`setAutoCommit(false)`):
     - verifica que el servicio exista y esté activo (`SELECT ... FOR UPDATE`);
     - verifica que no exista otra reserva PENDIENTE o CONFIRMADA en esa fecha y hora;
     - inserta la reserva con estado **PENDIENTE**;
     - `commit()`.
  4. Ante cualquier problema: `rollback()`, se cierra la conexión y se muestra un mensaje claro
     (por ejemplo, “El horario 10:00 del 14/12/2026 ya está reservado. Por favor elija otro.”).
- **Postcondición:** la reserva aparece en “Mis reservas” y en el panel del doctor.
