# Entorno detectado

Revisión realizada el 12/12/2026 en la computadora de desarrollo (Windows 11 Pro).

| Componente | Versión / ubicación | Cómo se verificó |
|---|---|---|
| Java JDK | **25.0.1** LTS (Oracle) – `C:\Program Files\Java\jdk-25` (`JAVA_HOME`) | `java -version`, `javac`, `JAVA_HOME` |
| Apache Tomcat | **9.0.124** – `D:\APACHE-TOMCAT\apache-tomcat-9.0.124` (sin `CATALINA_HOME` definido) | `bin\version.bat` |
| MySQL Server | **8.0.46** Community – servicio `MySQL80` en ejecución, puerto 3306 | `mysql --version`, servicios de Windows |
| MySQL Workbench | 8.0 – `C:\Program Files\MySQL\MySQL Workbench 8.0` | carpeta de instalación |
| Eclipse IDE | **2026-09** – `C:\Users\marbo\eclipse\java-2026-09`, workspace `C:\Users\marbo\eclipse-workspace` | carpeta y plugins `org.eclipse.jst.*` / `org.eclipse.wst.*` (soporte web y adaptador Tomcat presentes) |

## Decisiones de compatibilidad

- **Tomcat 9 usa Servlet 4.0 con el paquete `javax.servlet`.** Todo el proyecto usa `javax.servlet.*` (no `jakarta`).
- **Nivel de Java: 11.** Tomcat 9 compila las JSP con su compilador interno (ECJ 4.20), que no lee clases de versiones muy nuevas.
  Compilar con nivel 11 evita ese problema y funciona igual sobre el JDK 25.
- **Facetas Eclipse:** Dynamic Web Module 4.0, Java 11, runtime “Apache Tomcat v9.0”.
- **`servlet-api.jar` no se incluye en `WEB-INF/lib`**: lo aporta Tomcat.

## Bibliotecas añadidas al proyecto (`WEB-INF/lib`)

| Biblioteca | Origen |
|---|---|
| `taglibs-standard-impl-1.2.5.jar`, `taglibs-standard-spec-1.2.5.jar` (JSTL 1.2) | Copiadas de `webapps/examples/WEB-INF/lib` del Tomcat instalado |
| `mysql-connector-j-8.4.0.jar` | Maven Central (verificado con su SHA-1). Compatible con MySQL 8.0 y Java 8+ |

Recursos web locales: Bootstrap 5.3.3 y jQuery 3.7.1 en `src/main/webapp/vendor` (no dependen de internet).

## Configuración realizada

- Base de datos `consultorio_odontologico` creada con `sql/01_crear_base_datos.sql`.
- Usuario MySQL `dentalnova_app` con permisos solo sobre esa base (`sql/02_...`).
- No se modificaron variables de entorno, ni la instalación de Tomcat, Eclipse o MySQL.
- Las pruebas se ejecutaron con el Tomcat instalado usando una carpeta de trabajo temporal (`CATALINA_BASE`) en el puerto 8090,
  para no alterar su configuración ni su carpeta `webapps`.

## Pasos manuales pendientes en Eclipse

Registrar el servidor Tomcat 9 en Eclipse (no estaba registrado en el workspace). Ver el README, sección “Importar en Eclipse”.
