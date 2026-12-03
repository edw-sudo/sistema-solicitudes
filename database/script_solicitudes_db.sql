-- =====================================================================
-- Sistema Web de Solicitudes Administrativas
-- Script de creación de la base de datos (MySQL 8.x)
-- Ejecutar completo en MySQL Workbench (rayo ⚡) antes de iniciar la app.
-- =====================================================================

DROP DATABASE IF EXISTS solicitudes_db;
CREATE DATABASE solicitudes_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE solicitudes_db;

-- ---------------------------------------------------------------------
-- 1. Rol: perfil de acceso (ESTUDIANTE, PERSONAL, ADMIN)
-- ---------------------------------------------------------------------
CREATE TABLE rol (
    id_rol       INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(30)  NOT NULL UNIQUE,
    descripcion  VARCHAR(150)
);

-- ---------------------------------------------------------------------
-- 2. Area: unidad de la institución que atiende solicitudes
-- ---------------------------------------------------------------------
CREATE TABLE area (
    id_area  INT AUTO_INCREMENT PRIMARY KEY,
    nombre   VARCHAR(100) NOT NULL UNIQUE,
    activo   BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ---------------------------------------------------------------------
-- 3. Usuario: datos comunes de los tres perfiles.
--    codigo_estudiante solo se llena para estudiantes;
--    id_area solo para el personal administrativo.
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id_usuario         INT AUTO_INCREMENT PRIMARY KEY,
    username           VARCHAR(50)  NOT NULL UNIQUE,
    password           VARCHAR(100) NOT NULL,
    nombre             VARCHAR(120) NOT NULL,
    correo             VARCHAR(120) NOT NULL UNIQUE,
    codigo_estudiante  VARCHAR(20)  UNIQUE,
    activo             BOOLEAN      NOT NULL DEFAULT TRUE,
    id_rol             INT          NOT NULL,
    id_area            INT          NULL,
    CONSTRAINT fk_usuario_rol  FOREIGN KEY (id_rol)  REFERENCES rol(id_rol),
    CONSTRAINT fk_usuario_area FOREIGN KEY (id_area) REFERENCES area(id_area)
);

-- ---------------------------------------------------------------------
-- 4. TipoSolicitud: catálogo de trámites con su área responsable
-- ---------------------------------------------------------------------
CREATE TABLE tipo_solicitud (
    id_tipo      INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL UNIQUE,
    requisitos   VARCHAR(500),
    activo       BOOLEAN      NOT NULL DEFAULT TRUE,
    id_area      INT          NOT NULL,
    CONSTRAINT fk_tipo_area FOREIGN KEY (id_area) REFERENCES area(id_area)
);

-- ---------------------------------------------------------------------
-- 5. EstadoSolicitud: estados del ciclo de vida
-- ---------------------------------------------------------------------
CREATE TABLE estado_solicitud (
    id_estado  INT AUTO_INCREMENT PRIMARY KEY,
    codigo     VARCHAR(20) NOT NULL UNIQUE,
    nombre     VARCHAR(50) NOT NULL,
    orden      INT         NOT NULL
);

-- ---------------------------------------------------------------------
-- 6. Solicitud: cabecera del trámite
-- ---------------------------------------------------------------------
CREATE TABLE solicitud (
    id_solicitud          INT AUTO_INCREMENT PRIMARY KEY,
    codigo_seguimiento    VARCHAR(20)  NOT NULL UNIQUE,
    asunto                VARCHAR(150) NOT NULL,
    descripcion           VARCHAR(1000) NOT NULL,
    fecha_registro        DATETIME     NOT NULL,
    fecha_cierre          DATETIME     NULL,
    id_estudiante         INT          NOT NULL,
    id_tipo               INT          NOT NULL,
    id_estado             INT          NOT NULL,
    id_area               INT          NOT NULL,
    id_responsable        INT          NULL,
    CONSTRAINT fk_sol_estudiante  FOREIGN KEY (id_estudiante)  REFERENCES usuario(id_usuario),
    CONSTRAINT fk_sol_tipo        FOREIGN KEY (id_tipo)        REFERENCES tipo_solicitud(id_tipo),
    CONSTRAINT fk_sol_estado      FOREIGN KEY (id_estado)      REFERENCES estado_solicitud(id_estado),
    CONSTRAINT fk_sol_area        FOREIGN KEY (id_area)        REFERENCES area(id_area),
    CONSTRAINT fk_sol_responsable FOREIGN KEY (id_responsable) REFERENCES usuario(id_usuario)
);

-- ---------------------------------------------------------------------
-- 7. HistorialSolicitud: cada cambio del trámite (trazabilidad).
--    Aquí también se guardan las observaciones y respuestas.
-- ---------------------------------------------------------------------
CREATE TABLE historial_solicitud (
    id_historial         INT AUTO_INCREMENT PRIMARY KEY,
    id_solicitud         INT          NOT NULL,
    id_usuario           INT          NOT NULL,
    accion               VARCHAR(30)  NOT NULL,
    id_estado_anterior   INT          NULL,
    id_estado_nuevo      INT          NOT NULL,
    observacion          VARCHAR(1000),
    fecha_cambio         DATETIME     NOT NULL,
    CONSTRAINT fk_hist_solicitud FOREIGN KEY (id_solicitud)       REFERENCES solicitud(id_solicitud),
    CONSTRAINT fk_hist_usuario   FOREIGN KEY (id_usuario)         REFERENCES usuario(id_usuario),
    CONSTRAINT fk_hist_est_ant   FOREIGN KEY (id_estado_anterior) REFERENCES estado_solicitud(id_estado),
    CONSTRAINT fk_hist_est_nuevo FOREIGN KEY (id_estado_nuevo)    REFERENCES estado_solicitud(id_estado)
);

-- ---------------------------------------------------------------------
-- 8. Adjunto: metadatos del archivo; el archivo vive en la carpeta uploads/
-- ---------------------------------------------------------------------
CREATE TABLE adjunto (
    id_adjunto       INT AUTO_INCREMENT PRIMARY KEY,
    id_solicitud     INT          NOT NULL,
    id_usuario       INT          NOT NULL,
    nombre_archivo   VARCHAR(255) NOT NULL,
    ruta_archivo     VARCHAR(255) NOT NULL,
    tipo_contenido   VARCHAR(100) NOT NULL,
    tamano_bytes     BIGINT       NOT NULL,
    fecha_carga      DATETIME     NOT NULL,
    CONSTRAINT fk_adj_solicitud FOREIGN KEY (id_solicitud) REFERENCES solicitud(id_solicitud),
    CONSTRAINT fk_adj_usuario   FOREIGN KEY (id_usuario)   REFERENCES usuario(id_usuario)
);

-- ---------------------------------------------------------------------
-- 9. Auditoria y 10. Parametro: definidas en el diseño.
--    Se implementarán en el siguiente avance (trabajo pendiente).
-- ---------------------------------------------------------------------
CREATE TABLE auditoria (
    id_auditoria    BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_hora      DATETIME     NOT NULL,
    id_usuario      INT          NULL,
    accion          VARCHAR(50)  NOT NULL,
    entidad         VARCHAR(50),
    id_entidad      VARCHAR(50),
    valor_anterior  TEXT,
    valor_nuevo     TEXT,
    ip_origen       VARCHAR(45),
    resultado       VARCHAR(20)  NOT NULL,
    CONSTRAINT fk_aud_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);

CREATE TABLE parametro (
    id_parametro  INT AUTO_INCREMENT PRIMARY KEY,
    clave         VARCHAR(50)  NOT NULL UNIQUE,
    valor         VARCHAR(255) NOT NULL,
    descripcion   VARCHAR(255)
);

-- Índices para las búsquedas más frecuentes (bandeja y mis solicitudes)
CREATE INDEX idx_sol_area_estado ON solicitud (id_area, id_estado);
CREATE INDEX idx_sol_estudiante  ON solicitud (id_estudiante);
CREATE INDEX idx_hist_solicitud  ON historial_solicitud (id_solicitud);

-- =====================================================================
-- DATOS INICIALES
-- =====================================================================
INSERT INTO rol (nombre, descripcion) VALUES
('ESTUDIANTE', 'Registra y consulta sus solicitudes'),
('PERSONAL',   'Atiende las solicitudes de su área'),
('ADMIN',      'Administra usuarios y catálogos');

INSERT INTO area (nombre) VALUES
('Atención al Estudiante'),
('Secretaría Académica'),
('Tesorería');

INSERT INTO estado_solicitud (codigo, nombre, orden) VALUES
('REGISTRADA',  'Registrada',  1),
('DERIVADA',    'Derivada',    2),
('EN_ATENCION', 'En atención', 3),
('OBSERVADA',   'Observada',   4),
('RESUELTA',    'Resuelta',    5),
('CERRADA',     'Cerrada',     6),
('ANULADA',     'Anulada',     7);

INSERT INTO tipo_solicitud (nombre, requisitos, id_area) VALUES
('Constancia de estudios',   'Estar matriculado en el periodo vigente. Adjuntar copia del DNI.', 2),
('Rectificación de nota',    'Indicar curso, docente y nota a rectificar.',                       2),
('Carta de presentación',    'Indicar empresa y nombre del destinatario.',                        1),
('Devolución de pago',       'Adjuntar voucher de pago.',                                         3);

-- Usuarios de prueba (contraseña en texto plano solo para la demo;
-- cifrarla con BCrypt queda como trabajo pendiente)
INSERT INTO usuario (username, password, nombre, correo, codigo_estudiante, id_rol, id_area) VALUES
('admin',     'admin123', 'Administrador del sistema', 'admin@ies.edu.pe',     NULL,        3, NULL),
('atorres',   'est123',   'Ana Torres Quispe',         'atorres@ies.edu.pe',   'E2026001',  1, NULL),
('lgarcia',   'est123',   'Luis García Rojas',         'lgarcia@ies.edu.pe',   'E2026002',  1, NULL),
('pmendoza',  'per123',   'Patricia Mendoza',          'pmendoza@ies.edu.pe',  NULL,        2, 1),
('cramos',    'per123',   'Carlos Ramos',              'cramos@ies.edu.pe',    NULL,        2, 2),
('jflores',   'per123',   'Julia Flores',              'jflores@ies.edu.pe',   NULL,        2, 3);

INSERT INTO parametro (clave, valor, descripcion) VALUES
('TAMANO_MAX_ADJUNTO_MB', '5', 'Tamaño máximo permitido por archivo'),
('EXTENSIONES_PERMITIDAS', 'pdf,jpg,jpeg,png', 'Tipos de archivo aceptados');

-- Consultas útiles para las evidencias de la sección "Pruebas":
-- SELECT * FROM solicitud;
-- SELECT * FROM historial_solicitud WHERE id_solicitud = 1;
-- SELECT s.codigo_seguimiento, e.nombre AS estado, a.nombre AS area
--   FROM solicitud s JOIN estado_solicitud e ON e.id_estado = s.id_estado
--                    JOIN area a ON a.id_area = s.id_area;
