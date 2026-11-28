-- =====================================================================
-- XIMASAK - BASE DE DATOS COMPLETA Y CORREGIDA
-- Sistema web de gestion de citas y control de stock
-- Motor: MySQL 8.0.16 o superior
-- Base de datos: bd_ximasak

CREATE DATABASE IF NOT EXISTS bd_ximasak
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE bd_ximasak;
SET NAMES utf8mb4;
SET time_zone = '-05:00';

-- ---------------------------------------------------------------------
-- 1. CLIENTES
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS clientes (
    id_cliente      INT NOT NULL AUTO_INCREMENT,
    nombres         VARCHAR(100) NOT NULL,
    apellidos       VARCHAR(100) NOT NULL,
    dni             VARCHAR(8) NULL,
    telefono        VARCHAR(20) NULL,
    correo          VARCHAR(100) NULL,
    direccion       VARCHAR(255) NULL,
    fecha_registro  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    activo          TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_cliente),
    UNIQUE KEY uq_clientes_dni (dni)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 2. TECNICOS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tecnicos (
    id_tecnico      INT NOT NULL AUTO_INCREMENT,
    nombres         VARCHAR(100) NOT NULL,
    apellidos       VARCHAR(100) NOT NULL,
    especialidad    VARCHAR(100) NULL,
    telefono        VARCHAR(20) NULL,
    correo          VARCHAR(100) NULL,
    activo          TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_tecnico)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 3. USUARIOS
-- Coincide con UsuarioModel.java. id_tecnico es unico porque un tecnico
-- tiene como maximo una cuenta de acceso.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario      INT NOT NULL AUTO_INCREMENT,
    username        VARCHAR(80) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    rol             VARCHAR(20) NOT NULL,
    id_tecnico      INT NULL,
    activo          TINYINT(1) NOT NULL DEFAULT 1,
    ultimo_acceso   DATETIME NULL,
    fecha_registro  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_usuarios_username (username),
    UNIQUE KEY uq_usuarios_id_tecnico (id_tecnico),
    CONSTRAINT fk_usuarios_tecnico FOREIGN KEY (id_tecnico)
        REFERENCES tecnicos (id_tecnico)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 4. AUDITORIA
-- Coincide exactamente con AuditoriaModel.java y sus consultas.
-- fecha_hora la envia AuditoriaService con la zona America/Lima.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS auditoria (
    id_auditoria BIGINT NOT NULL AUTO_INCREMENT,
    username     VARCHAR(80) NOT NULL,
    rol          VARCHAR(20) NOT NULL,
    accion       VARCHAR(40) NOT NULL,
    modulo       VARCHAR(80) NOT NULL,
    descripcion  VARCHAR(500) NULL,
    fecha_hora   DATETIME NOT NULL,
    PRIMARY KEY (id_auditoria),
    KEY idx_auditoria_usuario_fecha (username, fecha_hora),
    KEY idx_auditoria_fecha (fecha_hora)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 5. CATEGORIAS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categorias (
    id_categoria INT NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(100) NOT NULL,
    descripcion  VARCHAR(255) NULL,
    activo       TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_categoria),
    UNIQUE KEY uq_categorias_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 6. PRODUCTOS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS productos (
    id_producto     INT NOT NULL AUTO_INCREMENT,
    codigo          VARCHAR(30) NOT NULL,
    nombre          VARCHAR(100) NOT NULL,
    descripcion     VARCHAR(255) NULL,
    id_categoria    INT NULL,
    marca           VARCHAR(60) NULL,
    nombre_normalizado VARCHAR(100) GENERATED ALWAYS AS
        (LOWER(TRIM(REGEXP_REPLACE(COALESCE(nombre, ''), '[[:space:]]+', ' ')))) STORED,
    marca_normalizada VARCHAR(60) GENERATED ALWAYS AS
        (LOWER(TRIM(REGEXP_REPLACE(COALESCE(marca, ''), '[[:space:]]+', ' ')))) STORED,
    precio_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    stock_actual    INT NOT NULL DEFAULT 0,
    stock_minimo    INT NOT NULL DEFAULT 0,
    activo          TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_producto),
    UNIQUE KEY uq_productos_codigo (codigo),
    UNIQUE KEY uq_productos_nombre_marca (nombre_normalizado, marca_normalizada),
    KEY idx_productos_categoria (id_categoria),
    CONSTRAINT fk_productos_categoria FOREIGN KEY (id_categoria)
        REFERENCES categorias (id_categoria)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_productos_precio CHECK (precio_unitario >= 0),
    CONSTRAINT ck_productos_stock CHECK (stock_actual >= 0 AND stock_minimo >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 7. CITAS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS citas (
    id_cita              INT NOT NULL AUTO_INCREMENT,
    codigo_cita          VARCHAR(20) NULL,
    id_cliente           INT NOT NULL,
    id_tecnico           INT NULL,
    fecha_cita           DATE NOT NULL,
    hora_cita            TIME NOT NULL,
    tipo_servicio        VARCHAR(80) NOT NULL,
    descripcion_problema VARCHAR(255) NULL,
    estado               VARCHAR(20) NOT NULL DEFAULT 'Programada',
    fecha_registro       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_cita),
    UNIQUE KEY uq_citas_codigo (codigo_cita),
    KEY idx_citas_fecha (fecha_cita, hora_cita),
    KEY idx_citas_cliente (id_cliente),
    KEY idx_citas_tecnico (id_tecnico),
    CONSTRAINT fk_citas_cliente FOREIGN KEY (id_cliente)
        REFERENCES clientes (id_cliente)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_citas_tecnico FOREIGN KEY (id_tecnico)
        REFERENCES tecnicos (id_tecnico)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_citas_estado CHECK (estado IN ('Programada','Reprogramada','Atendida','Cancelada'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 8. SERVICIOS TECNICOS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS servicios_tecnicos (
    id_servicio     INT NOT NULL AUTO_INCREMENT,
    id_cita         INT NULL,
    id_cliente      INT NOT NULL,
    id_tecnico      INT NULL,
    equipo          VARCHAR(100) NOT NULL,
    diagnostico     VARCHAR(255) NULL,
    solucion        VARCHAR(255) NULL,
    estado          VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    fecha_inicio    DATETIME NULL,
    fecha_fin       DATETIME NULL,
    costo_servicio  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (id_servicio),
    KEY idx_servicios_cita (id_cita),
    KEY idx_servicios_cliente (id_cliente),
    KEY idx_servicios_tecnico (id_tecnico),
    KEY idx_servicios_estado (estado),
    CONSTRAINT fk_servicios_cita FOREIGN KEY (id_cita)
        REFERENCES citas (id_cita)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_servicios_cliente FOREIGN KEY (id_cliente)
        REFERENCES clientes (id_cliente)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_servicios_tecnico FOREIGN KEY (id_tecnico)
        REFERENCES tecnicos (id_tecnico)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_servicios_estado CHECK (estado IN ('Pendiente','En proceso','Finalizado','Entregado','Cancelado')),
    CONSTRAINT ck_servicios_costo CHECK (costo_servicio >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 9. MOVIMIENTOS DE STOCK
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS movimientos_stock (
    id_movimiento    INT NOT NULL AUTO_INCREMENT,
    id_producto      INT NOT NULL,
    id_servicio      INT NULL,
    tipo_movimiento  VARCHAR(10) NOT NULL,
    cantidad         INT NOT NULL,
    motivo           VARCHAR(150) NULL,
    fecha_movimiento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_registro VARCHAR(80) NULL,
    PRIMARY KEY (id_movimiento),
    KEY idx_movimientos_producto (id_producto),
    KEY idx_movimientos_servicio (id_servicio),
    CONSTRAINT fk_movimientos_producto FOREIGN KEY (id_producto)
        REFERENCES productos (id_producto)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_movimientos_servicio FOREIGN KEY (id_servicio)
        REFERENCES servicios_tecnicos (id_servicio)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_movimientos_tipo CHECK (tipo_movimiento IN ('ENTRADA','SALIDA')),
    CONSTRAINT ck_movimientos_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================================
-- DATOS INICIALES / DEMOSTRACION
-- =====================================================================

INSERT IGNORE INTO clientes (nombres, apellidos, dni, telefono, correo, direccion) VALUES
('Maria',  'Quispe Huaman',  '45872136', '966554321', 'maria.quispe@gmail.com', 'Av. Grau 125 - Puquio'),
('Jose',   'Rojas Cardenas', '41258963', '958741236', 'jrojas@gmail.com',       'Jr. Lima 408 - Puquio'),
('Carmen', 'Palomino Vega',  '47125896', '945123654', 'carmenpv@hotmail.com',   'Av. Progreso 77 - Puquio');

INSERT INTO tecnicos (nombres, apellidos, especialidad, telefono, correo)
SELECT 'Luis', 'Ccahuana Mendoza', 'Redes y fibra optica', '987456123', 'luis.ccahuana@ximasak.com'
WHERE NOT EXISTS (SELECT 1 FROM tecnicos WHERE correo = 'luis.ccahuana@ximasak.com');

INSERT INTO tecnicos (nombres, apellidos, especialidad, telefono, correo)
SELECT 'Diana', 'Taipe Mallqui', 'Equipos moviles', '912345678', 'diana.taipe@ximasak.com'
WHERE NOT EXISTS (SELECT 1 FROM tecnicos WHERE correo = 'diana.taipe@ximasak.com');

INSERT IGNORE INTO categorias (nombre, descripcion) VALUES
('Routers y modems', 'Equipos de conexion a internet'),
('Cables y conectores', 'Cable UTP, fibra, conectores RJ45'),
('Antenas', 'Antenas de recepcion y repetidores'),
('Accesorios', 'Fuentes, soportes y accesorios varios');

INSERT INTO productos (codigo, nombre, descripcion, id_categoria, marca, precio_unitario, stock_actual, stock_minimo)
SELECT 'RT-001', 'Router inalambrico 4 antenas', 'Router doble banda 1200 Mbps',
       (SELECT id_categoria FROM categorias WHERE nombre = 'Routers y modems' LIMIT 1),
       'TP-Link', 165.00, 12, 4
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'RT-001');

INSERT INTO productos (codigo, nombre, descripcion, id_categoria, marca, precio_unitario, stock_actual, stock_minimo)
SELECT 'MD-002', 'Modem fibra optica GPON', 'ONU para red de fibra',
       (SELECT id_categoria FROM categorias WHERE nombre = 'Routers y modems' LIMIT 1),
       'Huawei', 210.50, 6, 3
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'MD-002');

INSERT INTO productos (codigo, nombre, descripcion, id_categoria, marca, precio_unitario, stock_actual, stock_minimo)
SELECT 'CB-003', 'Cable UTP Cat 6 (metro)', 'Cable de red por metro',
       (SELECT id_categoria FROM categorias WHERE nombre = 'Cables y conectores' LIMIT 1),
       'Satra', 2.50, 300, 50
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'CB-003');

INSERT INTO productos (codigo, nombre, descripcion, id_categoria, marca, precio_unitario, stock_actual, stock_minimo)
SELECT 'CN-004', 'Conector RJ45 Cat 6', 'Bolsa por unidad',
       (SELECT id_categoria FROM categorias WHERE nombre = 'Cables y conectores' LIMIT 1),
       'Satra', 0.80, 180, 40
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'CN-004');

INSERT INTO productos (codigo, nombre, descripcion, id_categoria, marca, precio_unitario, stock_actual, stock_minimo)
SELECT 'AN-005', 'Antena sectorial 5 GHz', 'Antena para enlace externo',
       (SELECT id_categoria FROM categorias WHERE nombre = 'Antenas' LIMIT 1),
       'Ubiquiti', 340.00, 3, 2
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'AN-005');

INSERT INTO productos (codigo, nombre, descripcion, id_categoria, marca, precio_unitario, stock_actual, stock_minimo)
SELECT 'AC-006', 'Fuente de poder 12V 2A', 'Fuente para router y camaras',
       (SELECT id_categoria FROM categorias WHERE nombre = 'Accesorios' LIMIT 1),
       'Generico', 25.00, 20, 5
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'AC-006');

INSERT INTO citas (codigo_cita, id_cliente, id_tecnico, fecha_cita, hora_cita, tipo_servicio, descripcion_problema, estado)
SELECT 'CIT-0001', cl.id_cliente, te.id_tecnico, '2026-11-03', '09:00:00',
       'Instalacion de internet', 'Instalacion de router en domicilio', 'Programada'
FROM clientes cl
JOIN tecnicos te ON te.correo = 'luis.ccahuana@ximasak.com'
WHERE cl.dni = '45872136'
  AND NOT EXISTS (SELECT 1 FROM citas WHERE codigo_cita = 'CIT-0001');

INSERT INTO citas (codigo_cita, id_cliente, id_tecnico, fecha_cita, hora_cita, tipo_servicio, descripcion_problema, estado)
SELECT 'CIT-0002', cl.id_cliente, te.id_tecnico, '2026-11-03', '11:30:00',
       'Reparacion de equipo', 'El modem reinicia constantemente', 'Programada'
FROM clientes cl
JOIN tecnicos te ON te.correo = 'diana.taipe@ximasak.com'
WHERE cl.dni = '41258963'
  AND NOT EXISTS (SELECT 1 FROM citas WHERE codigo_cita = 'CIT-0002');

INSERT INTO citas (codigo_cita, id_cliente, id_tecnico, fecha_cita, hora_cita, tipo_servicio, descripcion_problema, estado)
SELECT 'CIT-0003', cl.id_cliente, te.id_tecnico, '2026-10-26', '15:00:00',
       'Mantenimiento', 'Revision de antena sin senal', 'Atendida'
FROM clientes cl
JOIN tecnicos te ON te.correo = 'luis.ccahuana@ximasak.com'
WHERE cl.dni = '47125896'
  AND NOT EXISTS (SELECT 1 FROM citas WHERE codigo_cita = 'CIT-0003');

INSERT INTO servicios_tecnicos
(id_cita, id_cliente, id_tecnico, equipo, diagnostico, solucion, estado, fecha_inicio, fecha_fin, costo_servicio)
SELECT ci.id_cita, ci.id_cliente, ci.id_tecnico, 'Antena sectorial 5 GHz',
       'Conector oxidado por humedad', 'Cambio de conector y sellado', 'Finalizado',
       '2026-10-26 15:10:00', '2026-10-26 16:05:00', 80.00
FROM citas ci
WHERE ci.codigo_cita = 'CIT-0003'
  AND NOT EXISTS (SELECT 1 FROM servicios_tecnicos s WHERE s.id_cita = ci.id_cita AND s.equipo = 'Antena sectorial 5 GHz');

INSERT INTO servicios_tecnicos
(id_cita, id_cliente, id_tecnico, equipo, diagnostico, solucion, estado, fecha_inicio, fecha_fin, costo_servicio)
SELECT ci.id_cita, ci.id_cliente, ci.id_tecnico, 'Modem fibra optica GPON',
       'Fuente de poder defectuosa', NULL, 'En proceso',
       '2026-10-27 09:00:00', NULL, 45.00
FROM citas ci
WHERE ci.codigo_cita = 'CIT-0002'
  AND NOT EXISTS (SELECT 1 FROM servicios_tecnicos s WHERE s.id_cita = ci.id_cita AND s.equipo = 'Modem fibra optica GPON');

INSERT INTO movimientos_stock (id_producto, id_servicio, tipo_movimiento, cantidad, motivo, usuario_registro)
SELECT p.id_producto, NULL, 'ENTRADA', 12, 'Compra a proveedor', 'admin'
FROM productos p
WHERE p.codigo = 'RT-001'
  AND NOT EXISTS (SELECT 1 FROM movimientos_stock m WHERE m.id_producto = p.id_producto AND m.tipo_movimiento = 'ENTRADA' AND m.cantidad = 12 AND m.motivo = 'Compra a proveedor');

INSERT INTO movimientos_stock (id_producto, id_servicio, tipo_movimiento, cantidad, motivo, usuario_registro)
SELECT p.id_producto, s.id_servicio, 'SALIDA', 2, 'Repuesto usado en servicio #1', 'admin'
FROM productos p
JOIN servicios_tecnicos s ON s.equipo = 'Antena sectorial 5 GHz'
JOIN citas ci ON ci.id_cita = s.id_cita AND ci.codigo_cita = 'CIT-0003'
WHERE p.codigo = 'CN-004'
  AND NOT EXISTS (SELECT 1 FROM movimientos_stock m WHERE m.id_producto = p.id_producto AND m.tipo_movimiento = 'SALIDA' AND m.cantidad = 2 AND m.motivo = 'Repuesto usado en servicio #1');

INSERT INTO movimientos_stock (id_producto, id_servicio, tipo_movimiento, cantidad, motivo, usuario_registro)
SELECT p.id_producto, NULL, 'ENTRADA', 20, 'Compra a proveedor', 'admin'
FROM productos p
WHERE p.codigo = 'AC-006'
  AND NOT EXISTS (SELECT 1 FROM movimientos_stock m WHERE m.id_producto = p.id_producto AND m.tipo_movimiento = 'ENTRADA' AND m.cantidad = 20 AND m.motivo = 'Compra a proveedor');

-- =====================================================================
-- VISTAS PARA REPORTES
-- =====================================================================
CREATE OR REPLACE VIEW vw_reporte_citas AS
SELECT c.id_cita,
       c.codigo_cita,
       CONCAT(cl.nombres, ' ', cl.apellidos) AS cliente,
       cl.telefono,
       COALESCE(CONCAT(t.nombres, ' ', t.apellidos), 'Sin asignar') AS tecnico,
       c.fecha_cita,
       c.hora_cita,
       c.tipo_servicio,
       c.estado
FROM citas c
INNER JOIN clientes cl ON cl.id_cliente = c.id_cliente
LEFT JOIN tecnicos t ON t.id_tecnico = c.id_tecnico;

CREATE OR REPLACE VIEW vw_reporte_inventario AS
SELECT p.id_producto,
       p.codigo,
       p.nombre,
       COALESCE(ca.nombre, 'Sin categoria') AS categoria,
       p.marca,
       p.precio_unitario,
       p.stock_actual,
       p.stock_minimo,
       CAST(p.stock_actual * p.precio_unitario AS DECIMAL(12,2)) AS valorizado,
       CASE WHEN p.stock_actual = 0 THEN 'Sin stock'
            WHEN p.stock_actual <= p.stock_minimo THEN 'Stock bajo'
            ELSE 'Disponible' END AS situacion
FROM productos p
LEFT JOIN categorias ca ON ca.id_categoria = p.id_categoria;

CREATE OR REPLACE VIEW vw_reporte_servicios AS
SELECT s.id_servicio,
       CONCAT(cl.nombres, ' ', cl.apellidos) AS cliente,
       COALESCE(CONCAT(t.nombres, ' ', t.apellidos), 'Sin asignar') AS tecnico,
       s.equipo,
       s.diagnostico,
       s.estado,
       s.fecha_inicio,
       s.fecha_fin,
       s.costo_servicio
FROM servicios_tecnicos s
INNER JOIN clientes cl ON cl.id_cliente = s.id_cliente
LEFT JOIN tecnicos t ON t.id_tecnico = s.id_tecnico;

-- =====================================================================
-- COMPROBACIONES
-- =====================================================================
SELECT 'Base de datos bd_ximasak preparada.' AS mensaje;
SHOW TABLES;
DESCRIBE usuarios;
DESCRIBE auditoria;
