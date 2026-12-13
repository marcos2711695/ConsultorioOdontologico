# Pruebas manuales

URL base: `http://localhost:8080/ConsultorioOdontologico/`

## Resultados de la verificación del 12/12/2026

Ejecutadas con Tomcat 9.0.124 + MySQL 8.0.46 locales, enviando peticiones HTTP reales a la aplicación.

| # | Prueba | Resultado esperado | Resultado |
|---|---|---|---|
| 1 | Abrir inicio | Banner, Nosotros, galería, 6 servicios con foto y precio, ubicación y horario | ✅ |
| 2 | Registro de paciente válido | Redirige a login con “Registro exitoso” | ✅ |
| 3 | Registro con celular repetido | “Ese número de celular ya está registrado” | ✅ |
| 4 | Registro con contraseñas distintas | “Las contraseñas no coinciden” | ✅ |
| 5 | Registro enviando `rol=ADMIN` a mano | Se crea igual como PACIENTE | ✅ |
| 6 | Nombres con tildes y ñ (María Peña) | Se guardan y muestran correctamente | ✅ |
| 7 | Login con contraseña incorrecta | “Celular o contraseña incorrectos” | ✅ |
| 8 | Login correcto del paciente | Entra a “Reservar cita” | ✅ |
| 9 | Horarios por AJAX | JSON con horas y si están libres | ✅ |
| 10 | Reservar cita válida | Mensaje de éxito, estado PENDIENTE | ✅ |
| 11 | Otro paciente reserva la **misma fecha y hora** | Rechazada: “ya está reservado” (rollback) | ✅ |
| 12 | Reservar en domingo / a las 19:00 | Rechazada con mensaje claro | ✅ |
| 13 | Observación con `<b>` | Se muestra como texto, no como HTML | ✅ |
| 14 | Paciente ve solo sus reservas | Solo aparecen las propias | ✅ |
| 15 | Paciente abre `/admin/reservas` o `/admin/reportes` | Acceso denegado (403) | ✅ |
| 16 | Sin sesión abre `/paciente/reservar` | Redirige al login | ✅ |
| 17 | Paciente intenta entrar por “Acceso del doctor” | “Usuario o contraseña incorrectos” | ✅ |
| 18 | Login del doctor (`doctor.nova`) | Entra al panel | ✅ |
| 19 | Doctor abre `/paciente/reservar` | Acceso denegado (403) | ✅ |
| 20 | Filtro de reservas por fecha/estado | Lista filtrada | ✅ |
| 21 | Confirmar y cancelar reserva | Cambia el estado | ✅ |
| 22 | Reprogramar a una hora ocupada | “Ese horario ya está ocupado” | ✅ |
| 23 | Cancelar una reserva libera su horario | Otra reserva puede tomar esa hora | ✅ |
| 24 | Crear, desactivar y eliminar servicio | Inactivo no aparece en público ni se puede reservar; sin reservas se elimina | ✅ |
| 25 | Eliminar servicio con reservas | “No se puede eliminar… Puede desactivarlo” | ✅ |
| 26 | Modificar paciente con celular de otro | “Ese celular ya pertenece a otro usuario” | ✅ |
| 27 | Desactivar paciente e intentar login | “Su cuenta está desactivada” | ✅ |
| 28 | Abrir la cuenta del doctor desde el mantenimiento de pacientes | No se permite (vuelve al listado) | ✅ |
| 29 | Reporte por periodo | Tabla y totales por estado correctos | ✅ |
| 30 | Reporte con fecha final menor que la inicial | Mensaje de error | ✅ |
| 31 | Reporte de servicios más solicitados | Ordenado de mayor a menor, canceladas aparte | ✅ |
| 32 | Cerrar sesión y volver a `/admin/panel` | Redirige a “Acceso del doctor” | ✅ |
| 33 | Reiniciar Tomcat | La cuenta `doctor.nova` no se duplica y su hash no cambia | ✅ |
| 34 | Parámetros inválidos en la URL (`id=abc`, `fecha=xx`) | Sin errores 500 | ✅ |

**Pendiente de verificar por el usuario:** ejecución desde Eclipse (Run on Server), la apariencia en el celular
y las validaciones jQuery en el navegador (las pruebas anteriores son del lado del servidor).

Cuentas ficticias creadas durante la verificación: Ana Prueba Torres (911111111 / clave1234),
Luis Prueba Rojas Díaz (922222222 / clave5678), Hacker Prueba (933333333 / clave1234), María Peña Prueba (944444444 / clave1234).

---

## Guía para repetir las pruebas en el navegador

### Como visitante
1. Abrir el inicio y revisar las secciones, la nota de precios y el botón **Ver ubicación en Google Maps** (necesita internet).
2. Escribir `.../paciente/reservar` en la barra de direcciones → debe pedir iniciar sesión.
3. Escribir `.../admin/panel` → debe llevar a “Acceso del doctor”.

### Como paciente
1. **Registrarse** con datos ficticios. Probar primero dejando campos vacíos: jQuery marca los errores en rojo.
2. **Iniciar sesión** con el celular y la contraseña.
3. **Reservar cita:** elegir servicio y fecha; la lista de horas se llena sola y las ocupadas aparecen deshabilitadas.
4. Revisar **Mis reservas** (estado PENDIENTE).
5. Escribir `.../admin/reservas` → “Acceso denegado”.
6. **Cerrar sesión** y pulsar “Atrás” en el navegador → no debe mostrar datos de la sesión.

### Reserva duplicada (caso transaccional)
1. En un navegador, el paciente A reserva el lunes próximo a las 10:00.
2. En otra ventana de incógnito, el paciente B intenta esa misma fecha y hora
   (si la lista ya la muestra ocupada, abra el formulario **antes** de que A reserve, para forzar el choque).
3. Resultado: a B le aparece “El horario 10:00 del … ya está reservado. Por favor elija otro.” y no se guarda nada.

### Como doctor
1. Pie de página → **Acceso del doctor** → `doctor.nova` / `NovaDental#2026!`.
2. **Reservas:** filtrar, confirmar, cancelar, modificar fecha y hora.
3. **Servicios:** crear uno de prueba, desactivarlo (desaparece del inicio) y eliminarlo.
4. **Pacientes:** buscar, modificar el nombre, desactivar (el paciente ya no puede entrar) y volver a activar.
5. **Reportes:** por periodo (cambiar fechas) y servicios más solicitados.
