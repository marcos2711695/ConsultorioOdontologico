-- =====================================================================
-- Dental Nova - Centro Odontológico
-- Script de creación de la base de datos (MySQL 8.0, InnoDB, utf8mb4)
-- No contiene DROP ni instrucciones destructivas: se puede ejecutar
-- más de una vez sin perder datos (usa IF NOT EXISTS / INSERT IGNORE).
-- La cuenta ADMIN NO se crea aquí: la crea la clase AdminBootstrap
-- al iniciar la aplicación (con la contraseña cifrada con PBKDF2).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS consultorio_odontologico
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_spanish_ci;

USE consultorio_odontologico;

-- ---------------------------------------------------------------------
-- Tabla usuarios: pacientes (se identifican con su celular) y
-- administrador (se identifica con nombre_usuario).
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  nombre          VARCHAR(100) NOT NULL,
  telefono        VARCHAR(9)   NULL,           -- obligatorio para PACIENTE
  nombre_usuario  VARCHAR(40)  NULL,           -- obligatorio para ADMIN
  password_hash   VARCHAR(255) NOT NULL,       -- PBKDF2 + sal aleatoria
  rol             ENUM('PACIENTE','ADMIN') NOT NULL DEFAULT 'PACIENTE',
  estado          ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
  fecha_registro  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_usuarios_telefono UNIQUE (telefono),
  CONSTRAINT uq_usuarios_nombre_usuario UNIQUE (nombre_usuario)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla servicios: catálogo de servicios odontológicos.
-- La columna imagen guarda el nombre base de la foto (sin extensión).
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS servicios (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  nombre       VARCHAR(80)   NOT NULL,
  descripcion  VARCHAR(300)  NOT NULL,
  precio       DECIMAL(10,2) NOT NULL,
  precio_desde TINYINT(1)    NOT NULL DEFAULT 0, -- 1 = se muestra "Desde S/ ..."
  imagen       VARCHAR(50)   NULL,
  activo       TINYINT(1)    NOT NULL DEFAULT 1,
  CONSTRAINT uq_servicios_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla reservas: relaciona paciente y servicio con una fecha y hora.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reservas (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  usuario_id      INT  NOT NULL,
  servicio_id     INT  NOT NULL,
  fecha           DATE NOT NULL,
  hora            TIME NOT NULL,
  estado          ENUM('PENDIENTE','CONFIRMADA','CANCELADA') NOT NULL DEFAULT 'PENDIENTE',
  observacion     VARCHAR(200) NULL,
  fecha_creacion  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_reservas_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuarios(id)  ON DELETE RESTRICT,
  CONSTRAINT fk_reservas_servicio FOREIGN KEY (servicio_id) REFERENCES servicios(id) ON DELETE RESTRICT,
  INDEX idx_reservas_fecha_hora (fecha, hora),   -- búsqueda de horario ocupado
  INDEX idx_reservas_estado (estado)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Datos iniciales: los seis servicios de DATOS_CONSULTORIO_DENTAL_NOVA.md
-- (precios ficticios, solo para la demostración académica).
-- INSERT IGNORE evita duplicados si el script se ejecuta otra vez.
-- ---------------------------------------------------------------------
INSERT IGNORE INTO servicios (nombre, descripcion, precio, precio_desde, imagen, activo) VALUES
('Blanqueamiento dental',   'Procedimiento estético orientado a aclarar el tono de los dientes, previa evaluación profesional.', 350.00, 0, 'blanqueamiento', 1),
('Curación dental',         'Tratamiento para reparar una pieza afectada por caries u otro daño, según evaluación del odontólogo.', 90.00, 0, 'curacion', 1),
('Evaluación odontológica', 'Revisión inicial de la salud bucal para identificar necesidades y orientar al paciente sobre posibles tratamientos.', 40.00, 0, 'evaluacion', 1),
('Extracción dental',       'Retiro de una pieza dental cuando el odontólogo determina que está indicado.', 120.00, 0, 'extraccion', 1),
('Limpieza dental',         'Higiene profesional para retirar placa y sarro acumulados y contribuir al cuidado bucal.', 80.00, 0, 'limpieza', 1),
('Ortodoncia',              'Evaluación y tratamiento para corregir la posición de los dientes y mejorar la mordida.', 1500.00, 1, 'ortodoncia', 1);
