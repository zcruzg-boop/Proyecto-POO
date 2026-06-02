-- schema.sql
-- Base de datos para CompuTech Repair

CREATE DATABASE IF NOT EXISTS computech_reparaciones;
USE computech_reparaciones;

-- Tabla de personas (base para clientes y técnicos)
CREATE TABLE personas (
    cedula VARCHAR(20) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(15),
    direccion VARCHAR(200),
    email VARCHAR(100) UNIQUE,
    fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP,
    tipo_persona ENUM('CLIENTE', 'TECNICO') NOT NULL
);

-- Tabla de clientes
CREATE TABLE clientes (
    cedula VARCHAR(20) PRIMARY KEY,
    tipo_cliente ENUM('NATURAL', 'EMPRESA') NOT NULL DEFAULT 'NATURAL',
    FOREIGN KEY (cedula) REFERENCES personas(cedula) ON DELETE CASCADE
);

-- Tabla de técnicos
CREATE TABLE tecnicos (
    cedula VARCHAR(20) PRIMARY KEY,
    fecha_ingreso DATE NOT NULL,
    horario_trabajo VARCHAR(50),
    FOREIGN KEY (cedula) REFERENCES personas(cedula) ON DELETE CASCADE
);

-- Tabla de especialidades
CREATE TABLE especialidades (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

-- Tabla de especialidades por técnico
CREATE TABLE tecnico_especialidades (
    tecnico_cedula VARCHAR(20),
    especialidad_id INT,
    PRIMARY KEY (tecnico_cedula, especialidad_id),
    FOREIGN KEY (tecnico_cedula) REFERENCES tecnicos(cedula) ON DELETE CASCADE,
    FOREIGN KEY (especialidad_id) REFERENCES especialidades(id) ON DELETE CASCADE
);

-- Tabla de equipos
CREATE TABLE equipos (
    id VARCHAR(8) PRIMARY KEY,
    tipo ENUM('COMPUTADOR_PORTATIL', 'COMPUTADOR_ESCRITORIO', 'IMPRESORA', 'SERVIDOR', 'TABLET', 'OTRO') NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    numero_serie VARCHAR(50) UNIQUE NOT NULL,
    especificaciones TEXT,
    fecha_ingreso DATETIME DEFAULT CURRENT_TIMESTAMP,
    cliente_cedula VARCHAR(20) NOT NULL,
    FOREIGN KEY (cliente_cedula) REFERENCES clientes(cedula) ON DELETE CASCADE
);

-- Tabla de repuestos
CREATE TABLE repuestos (
    codigo VARCHAR(10) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    categoria ENUM('DISCO_DURO', 'MEMORIA_RAM', 'FUENTE_PODER', 'TARJETA_MADRE', 
                   'PROCESADOR', 'TARJETA_VIDEO', 'PANTALLA', 'TECLADO', 
                   'BATERIA', 'CABLE_CONECTOR', 'VENTILADOR', 'OTRO') NOT NULL,
    marca VARCHAR(50),
    proveedor VARCHAR(100),
    precio_compra DECIMAL(12,2) NOT NULL,
    precio_venta DECIMAL(12,2) NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 5,
    ubicacion_bodega VARCHAR(50)
);

-- Tabla de órdenes de reparación
CREATE TABLE ordenes_reparacion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha_ingreso DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    problema_reportado TEXT NOT NULL,
    estado ENUM('RECIBIDO', 'EN_DIAGNOSTICO', 'EN_REPARACION', 'ESPERANDO_REPUESTOS', 
                'LISTO_PARA_ENTREGAR', 'ENTREGADO', 'CANCELADO') NOT NULL DEFAULT 'RECIBIDO',
    diagnostico TEXT,
    tiempo_estimado DECIMAL(5,2),
    cliente_cedula VARCHAR(20) NOT NULL,
    equipo_id VARCHAR(8) NOT NULL,
    FOREIGN KEY (cliente_cedula) REFERENCES clientes(cedula),
    FOREIGN KEY (equipo_id) REFERENCES equipos(id)
);

-- Tabla de técnicos asignados a órdenes
CREATE TABLE orden_tecnicos (
    orden_id INT,
    tecnico_cedula VARCHAR(20),
    PRIMARY KEY (orden_id, tecnico_cedula),
    FOREIGN KEY (orden_id) REFERENCES ordenes_reparacion(id) ON DELETE CASCADE,
    FOREIGN KEY (tecnico_cedula) REFERENCES tecnicos(cedula)
);

-- Tabla de bitácora
CREATE TABLE bitacora (
    id INT AUTO_INCREMENT PRIMARY KEY,
    orden_id INT NOT NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    descripcion TEXT NOT NULL,
    tiempo_invertido DECIMAL(5,2) DEFAULT 0,
    tecnico_cedula VARCHAR(20),
    observaciones TEXT,
    FOREIGN KEY (orden_id) REFERENCES ordenes_reparacion(id) ON DELETE CASCADE,
    FOREIGN KEY (tecnico_cedula) REFERENCES tecnicos(cedula)
);

-- Tabla de repuestos utilizados en órdenes
CREATE TABLE orden_repuestos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    orden_id INT NOT NULL,
    repuesto_codigo VARCHAR(10) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (orden_id) REFERENCES ordenes_reparacion(id) ON DELETE CASCADE,
    FOREIGN KEY (repuesto_codigo) REFERENCES repuestos(codigo)
);

-- Tabla de facturas
CREATE TABLE facturas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    orden_id INT NOT NULL,
    cliente_cedula VARCHAR(20) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    iva DECIMAL(12,2) NOT NULL DEFAULT 0,
    total DECIMAL(12,2) NOT NULL,
    forma_pago ENUM('EFECTIVO', 'TARJETA_CREDITO', 'TARJETA_DEBITO', 'TRANSFERENCIA') NOT NULL,
    valor_mano_obra DECIMAL(10,2) NOT NULL,
    horas_mano_obra DECIMAL(5,2) NOT NULL,
    FOREIGN KEY (orden_id) REFERENCES ordenes_reparacion(id),
    FOREIGN KEY (cliente_cedula) REFERENCES clientes(cedula)
);

-- Tabla de usuarios del sistema
CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    rol ENUM('ADMINISTRADOR', 'TECNICO', 'RECEPCIONISTA') NOT NULL,
    persona_cedula VARCHAR(20),
    activo BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (persona_cedula) REFERENCES personas(cedula)
);

-- Datos de prueba iniciales
INSERT INTO especialidades (nombre) VALUES 
('Hardware'), ('Software'), ('Redes'), ('Impresoras'), ('Recuperación de Datos');