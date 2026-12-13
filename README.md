# Dental Nova – Centro Odontológico

Sistema web informativo y de gestión de reservas para **Dental Nova – Centro Odontológico** (Dr. Sebastián Alejandro Ramírez Castillo).
Proyecto académico del curso **Lenguaje de Programación II** (Cibertec). Se ejecuta de forma **local** con Eclipse, Apache Tomcat 9 y MySQL 8.

> Los precios mostrados son ficticios y referenciales, solo para la demostración académica.

## Tecnologías

| Capa | Tecnología |
|---|---|
| Vista | JSP, HTML, CSS, Bootstrap 5.3.3 (local), JSTL 1.2.5, EL |
| Validación en cliente | JavaScript + jQuery 3.7.1 (local), AJAX para horarios libres |
| Controlador | Servlets (`javax.servlet`, Servlet 4.0), filtros por rol |
| Datos | JDBC + PreparedStatement, patrón DAO, transacción JDBC |
| Base de datos | MySQL 8.0 (InnoDB) con MySQL Connector/J 8.4.0 |
| Servidor | Apache Tomcat 9.0 |
| Seguridad | Contraseñas con PBKDF2 + sal aleatoria, HttpSession, filtros |

Bootstrap y jQuery están dentro del proyecto (`src/main/webapp/vendor`), así que la página funciona sin internet.
Solo el botón **“Ver ubicación en Google Maps”** necesita internet.

## Requisitos

- JDK 11 o superior (probado con JDK 25).
- Apache Tomcat **9.0.x** (usa `javax.servlet`; Tomcat 10+ no es compatible con este proyecto).
- MySQL Server 8.0 y MySQL Workbench.
- Eclipse IDE con soporte web (Enterprise Java and Web Developers, o Eclipse con WTP).

## Estructura

```
ConsultorioOdontologico/
├── sql/
│   ├── 01_crear_base_datos.sql            # BD, tablas y los 6 servicios
│   └── 02_crear_usuario_app.example.sql   # usuario MySQL de la aplicación
├── src/main/java/pe/dentalnova/
│   ├── modelo/     Usuario, Servicio, Reserva, ReporteServicio, Formatos
│   ├── dao/        UsuarioDAO, ServicioDAO, ReservaDAO, ReporteDAO
│   ├── servlet/    Inicio, Registro, Login, LoginDoctor, Logout, ReservaPaciente,
│   │               MisReservas, Disponibilidad (AJAX), AdminPanel, AdminServicio,
│   │               AdminUsuario, AdminReserva, Reporte
│   ├── filtro/     PacienteFilter (/paciente/*), AdminFilter (/admin/*)
│   ├── listener/   AppInicioListener (configuración al iniciar)
│   └── util/       ConexionDB, PasswordUtil, AdminBootstrap, Validador, Web, NegocioException
├── src/main/webapp/
│   ├── WEB-INF/
│   │   ├── config/  db.properties.example, admin-inicial.properties.example
│   │   ├── lib/     mysql-connector-j, taglibs-standard (JSTL)
│   │   ├── views/   JSP (públicas, paciente/, admin/, comun/)
│   │   └── web.xml
│   ├── css/ js/ img/ vendor/
│   └── index.jsp
└── docs/  ENTORNO_DETECTADO, CASOS_DE_USO, PRUEBAS_MANUALES, MATRIZ_RUBRICA, GUIA_EXPOSICION
```

## Instalación paso a paso

### 1. Base de datos (MySQL Workbench)

1. Abra MySQL Workbench y conéctese con su usuario **root**.
2. **File → Open SQL Script…** → `sql/01_crear_base_datos.sql` → ejecute con el rayo ⚡.
   Crea la base `consultorio_odontologico`, las tablas `usuarios`, `servicios` y `reservas`, y carga los 6 servicios.
   No borra nada: se puede ejecutar varias veces.
3. Copie `sql/02_crear_usuario_app.example.sql` como `sql/02_crear_usuario_app_LOCAL.sql`, cambie
   `CAMBIAR_ESTA_CONTRASENA` por una contraseña propia y ejecútelo. Crea el usuario `dentalnova_app`,
   que solo tiene permisos sobre esta base de datos.

### 2. Archivos de configuración locales (no se suben a GitHub)

En `src/main/webapp/WEB-INF/config/`:

1. Copie `db.properties.example` como **`db.properties`** y escriba en `db.password` la contraseña del paso anterior.
2. Copie `admin-inicial.properties.example` como **`admin-inicial.properties`** y escriba la contraseña inicial del doctor
   (para la demostración: `NovaDental#2026!`).

Ambos archivos están en `.gitignore`.

### 3. Importar en Eclipse

1. **File → Import… → General → Existing Projects into Workspace** → *Select root directory*: la carpeta `ConsultorioOdontologico` → **Finish**.
2. Registrar Tomcat (solo la primera vez):
   **Window → Preferences → Server → Runtime Environments → Add… → Apache → Apache Tomcat v9.0** →
   *Tomcat installation directory*: la carpeta de Tomcat 9 (por ejemplo `D:\APACHE-TOMCAT\apache-tomcat-9.0.124`) →
   *JRE*: su JDK → **Finish**.
   El nombre debe quedar como **`Apache Tomcat v9.0`** (es el que usa el proyecto).
3. Si el proyecto muestra un error de JRE: clic derecho al proyecto → **Properties → Java Build Path → Libraries** →
   edite *JRE System Library* y elija su JDK (*Workspace default JRE*).
4. Si la carpeta `build` no existe, Eclipse la crea al compilar (**Project → Clean…**).

### 4. Ejecutar

1. Clic derecho al proyecto → **Run As → Run on Server** → elija *Tomcat v9.0 Server at localhost* → **Finish**.
2. Abra **http://localhost:8080/ConsultorioOdontologico/**
3. En la consola de Eclipse debe aparecer:
   `[Dental Nova] Cuenta ADMIN 'doctor.nova' creada con contraseña cifrada (PBKDF2)...`
   En los siguientes inicios aparece que la cuenta ya existe y **no** se modifica.
4. Después del primer inicio puede borrar `admin-inicial.properties`; el acceso del doctor sigue funcionando.

> Si el puerto 8080 está ocupado, cámbielo en la vista **Servers** (doble clic en el servidor → *Ports*).

## Cuentas de acceso

| Rol | Dónde ingresa | Usuario | Contraseña |
|---|---|---|---|
| ADMIN (doctor) | Enlace **“Acceso del doctor”** en el pie de página (`/acceso-doctor`) | `doctor.nova` | `NovaDental#2026!` |
| PACIENTE | **Iniciar sesión** (`/login`) | su número de celular | la que registró |

⚠️ Son **credenciales académicas de ejemplo** para la demostración local. Deben cambiarse antes de cualquier uso real
o publicación en internet. La contraseña nunca se guarda en texto plano: en MySQL solo queda su hash PBKDF2.

Los pacientes se crean desde **Registrarse** (nombre completo, celular, contraseña y confirmación).
El formulario público no permite crear administradores.

## Funcionalidades

- **Página pública:** inicio, nosotros, servicios con precios demostrativos, ubicación y horario.
- **Paciente:** registro, inicio de sesión, solicitar cita (servicio, fecha, hora, observación opcional), ver sus reservas.
- **Doctor:** panel, mantenimiento de servicios, pacientes y reservas, y dos reportes.

Detalle en [docs/CASOS_DE_USO.md](docs/CASOS_DE_USO.md) y en [docs/MATRIZ_RUBRICA.md](docs/MATRIZ_RUBRICA.md).

## Problemas frecuentes

| Síntoma | Solución |
|---|---|
| Aviso “base de datos no configurada” | Revise `db.properties`, que el servicio MySQL esté iniciado y que se ejecutaron los scripts SQL. Vea el detalle en la consola de Tomcat. |
| `Access denied for user 'dentalnova_app'` | La contraseña de `db.properties` no coincide con la del script 02. |
| No se crea la cuenta del doctor | Falta `admin-inicial.properties` o está incompleto. Créelo y reinicie Tomcat. |
| Errores `jakarta.servlet` / 404 en todo | Está usando Tomcat 10 u 11. Este proyecto requiere Tomcat 9. |
