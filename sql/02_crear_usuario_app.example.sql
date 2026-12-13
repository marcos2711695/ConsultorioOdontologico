-- Usuario de MySQL exclusivo para la aplicación (solo tiene permisos sobre esta base de datos).
-- Ejecútelo con root en MySQL Workbench, cambiando la contraseña por una propia,
-- y escriba esa misma contraseña en WEB-INF/config/db.properties.
CREATE USER IF NOT EXISTS 'dentalnova_app'@'localhost' IDENTIFIED BY 'CAMBIAR_ESTA_CONTRASENA';
GRANT SELECT, INSERT, UPDATE, DELETE ON consultorio_odontologico.* TO 'dentalnova_app'@'localhost';
