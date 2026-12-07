DROP TABLE IF EXISTS devoluciones CASCADE;
DROP TABLE IF EXISTS coincidencias CASCADE;
DROP TABLE IF EXISTS reportes CASCADE;
DROP TABLE IF EXISTS objetos CASCADE;
DROP TABLE IF EXISTS catalogos CASCADE;
DROP TABLE IF EXISTS areas CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;

CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(150) UNIQUE NOT NULL,
    contrasena VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('USUARIO', 'ADMINISTRADOR')),
    activo BOOLEAN DEFAULT TRUE
);

CREATE TABLE areas (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) UNIQUE NOT NULL,
    activo BOOLEAN DEFAULT TRUE
);

CREATE TABLE catalogos (
    id SERIAL PRIMARY KEY,
    tipo VARCHAR(50) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    UNIQUE(tipo, nombre)
);

CREATE TABLE objetos (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    categoria VARCHAR(50) NOT NULL,
    ubicacion VARCHAR(150) NOT NULL,
    fecha_evento DATE NOT NULL,
    caracteristicas TEXT,
    color VARCHAR(50),
    marca VARCHAR(50),
    color_custom VARCHAR(100),
    marca_custom VARCHAR(100),
    lugar_custom VARCHAR(100),
    foto_url VARCHAR(500)
);

CREATE TABLE reportes (
    id SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    id_objeto INT NOT NULL REFERENCES objetos(id) ON DELETE CASCADE,
    id_area INT REFERENCES areas(id) ON DELETE SET NULL,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('PERDIDO', 'ENCONTRADO')),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(30) NOT NULL
);

CREATE TABLE coincidencias (
    id SERIAL PRIMARY KEY,
    id_reporte_perdido INT NOT NULL REFERENCES reportes(id) ON DELETE CASCADE,
    id_reporte_encontrado INT NOT NULL REFERENCES reportes(id) ON DELETE CASCADE,
    puntaje INT NOT NULL,
    caracteristicas TEXT
);

CREATE TABLE devoluciones (
    id SERIAL PRIMARY KEY,
    id_reporte_perdido INT NOT NULL REFERENCES reportes(id),
    id_reporte_encontrado INT NOT NULL REFERENCES reportes(id),
    id_solicitante INT NOT NULL REFERENCES usuarios(id),
    estado VARCHAR(30) NOT NULL,
    observaciones TEXT,
    fecha_solicitud TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_entrega TIMESTAMP
);

INSERT INTO usuarios (nombre, correo, contrasena, rol) VALUES 
('Administrador FindIt UNSA', 'admin@unsa.edu.pe', 'admin123', 'ADMINISTRADOR'),
('Ana Estudiante', 'ana@unsa.edu.pe', '1234', 'USUARIO');

INSERT INTO areas (nombre) VALUES 
('Ingeniería'), 
('Sociales'), 
('Biomédicas');

INSERT INTO catalogos (tipo, nombre) VALUES 
('COLOR', 'Negro'), ('COLOR', 'Blanco'), ('COLOR', 'Azul'), ('COLOR', 'Rojo'), ('COLOR', 'Gris'), ('COLOR', 'Verde'),
('MARCA', 'HP'), ('MARCA', 'Samsung'), ('MARCA', 'Lenovo'), ('MARCA', 'Genérica'),
('LUGAR', 'Biblioteca'), ('LUGAR', 'Cafetería'), ('LUGAR', 'Laboratorios'), ('LUGAR', 'Patio Central'), ('LUGAR', 'Aulas'),
('CATEGORIA', 'Mochila'), ('CATEGORIA', 'Celular'), ('CATEGORIA', 'Documento'), ('CATEGORIA', 'Accesorio'), ('CATEGORIA', 'Dispositivo Electrónico');
