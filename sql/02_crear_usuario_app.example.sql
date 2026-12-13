-- ejecutar con root, misma clave que en db.properties
CREATE USER IF NOT EXISTS 'dentalnova_app'@'localhost' IDENTIFIED BY 'CAMBIAR_ESTA_CONTRASENA';
GRANT SELECT, INSERT, UPDATE, DELETE ON consultorio_odontologico.* TO 'dentalnova_app'@'localhost';
