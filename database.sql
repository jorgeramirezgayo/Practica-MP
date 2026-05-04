-- Script de creación de base de datos para el Sistema de Combate de Criaturas

DROP DATABASE IF EXISTS criaturas_db;
CREATE DATABASE criaturas_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE criaturas_db;

-- Tabla de usuarios (jugadores y administradores)
CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    nick VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(12) NOT NULL,
    tipo ENUM('JUGADOR', 'ADMINISTRADOR') NOT NULL,
    numero_registro CHAR(5) UNIQUE,
    bloqueado BOOLEAN DEFAULT FALSE,
    ultima_derrota TIMESTAMP NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_nick (nick),
    INDEX idx_tipo (tipo)
) ENGINE=InnoDB;

-- Tabla de personajes
CREATE TABLE personajes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_jugador INT,
    nombre VARCHAR(100) NOT NULL,
    tipo ENUM('VAMPIRO', 'LICÁNTROPO', 'CAZADOR') NOT NULL,
    poder INT NOT NULL CHECK (poder BETWEEN 1 AND 5),
    salud INT NOT NULL DEFAULT 5 CHECK (salud BETWEEN 0 AND 5),
    oro INT NOT NULL DEFAULT 0 CHECK (oro >= 0),
    -- Campos específicos de Vampiro
    puntos_sangre INT CHECK (puntos_sangre BETWEEN 0 AND 10),
    edad INT,
    -- Campos específicos de Licántropo
    rabia INT CHECK (rabia BETWEEN 0 AND 3),
    -- Campos específicos de Cazador
    voluntad INT CHECK (voluntad BETWEEN 0 AND 3),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_jugador) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_jugador (id_jugador),
    INDEX idx_tipo (tipo)
) ENGINE=InnoDB;

-- Tabla de habilidades especiales
CREATE TABLE habilidades (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    tipo ENUM('DISCIPLINA', 'DON', 'TALENTO') NOT NULL,
    valor_ataque INT NOT NULL CHECK (valor_ataque BETWEEN 1 AND 3),
    valor_defensa INT NOT NULL CHECK (valor_defensa BETWEEN 1 AND 3),
    -- Específico de Disciplina
    coste_sangre INT CHECK (coste_sangre BETWEEN 1 AND 3),
    -- Específico de Don
    rabia_minima INT CHECK (rabia_minima BETWEEN 0 AND 3),
    INDEX idx_tipo (tipo)
) ENGINE=InnoDB;

-- Relación personajes-habilidades (un personaje tiene una habilidad)
CREATE TABLE personaje_habilidades (
    id_personaje INT,
    id_habilidad INT,
    PRIMARY KEY (id_personaje, id_habilidad),
    FOREIGN KEY (id_personaje) REFERENCES personajes(id) ON DELETE CASCADE,
    FOREIGN KEY (id_habilidad) REFERENCES habilidades(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Tabla de armas
CREATE TABLE armas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    tipo ENUM('UNA_MANO', 'DOS_MANOS') NOT NULL,
    modificador_ataque INT NOT NULL CHECK (modificador_ataque BETWEEN 1 AND 3),
    modificador_defensa INT NOT NULL DEFAULT 0 CHECK (modificador_defensa BETWEEN 0 AND 3)
) ENGINE=InnoDB;

-- Relación personajes-armas
CREATE TABLE personaje_armas (
    id_personaje INT,
    id_arma INT,
    activa BOOLEAN DEFAULT FALSE,
    PRIMARY KEY (id_personaje, id_arma),
    FOREIGN KEY (id_personaje) REFERENCES personajes(id) ON DELETE CASCADE,
    FOREIGN KEY (id_arma) REFERENCES armas(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Tabla de armaduras
CREATE TABLE armaduras (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    modificador_defensa INT NOT NULL CHECK (modificador_defensa BETWEEN 1 AND 3),
    modificador_ataque INT NOT NULL DEFAULT 0 CHECK (modificador_ataque BETWEEN 0 AND 3)
) ENGINE=InnoDB;

-- Relación personajes-armaduras
CREATE TABLE personaje_armaduras (
    id_personaje INT,
    id_armadura INT,
    activa BOOLEAN DEFAULT FALSE,
    PRIMARY KEY (id_personaje, id_armadura),
    FOREIGN KEY (id_personaje) REFERENCES personajes(id) ON DELETE CASCADE,
    FOREIGN KEY (id_armadura) REFERENCES armaduras(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Tabla de modificadores (debilidades y fortalezas)
CREATE TABLE modificadores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    valor INT NOT NULL CHECK (valor BETWEEN 1 AND 5),
    tipo ENUM('DEBILIDAD', 'FORTALEZA') NOT NULL
) ENGINE=InnoDB;

-- Relación personajes-modificadores
CREATE TABLE personaje_modificadores (
    id_personaje INT,
    id_modificador INT,
    PRIMARY KEY (id_personaje, id_modificador),
    FOREIGN KEY (id_personaje) REFERENCES personajes(id) ON DELETE CASCADE,
    FOREIGN KEY (id_modificador) REFERENCES modificadores(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Tabla de esbirros
CREATE TABLE esbirros (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    tipo ENUM('HUMANO', 'GHOUL', 'DEMONIO') NOT NULL,
    salud INT NOT NULL CHECK (salud BETWEEN 0 AND 3),
    -- Específico de Humano
    lealtad ENUM('ALTA', 'NORMAL', 'BAJA'),
    -- Específico de Ghoul
    dependencia INT CHECK (dependencia BETWEEN 1 AND 5),
    -- Específico de Demonio
    pacto TEXT,
    id_esbirro_padre INT NULL,
    FOREIGN KEY (id_esbirro_padre) REFERENCES esbirros(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Relación personajes-esbirros
CREATE TABLE personaje_esbirros (
    id_personaje INT,
    id_esbirro INT,
    PRIMARY KEY (id_personaje, id_esbirro),
    FOREIGN KEY (id_personaje) REFERENCES personajes(id) ON DELETE CASCADE,
    FOREIGN KEY (id_esbirro) REFERENCES esbirros(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Tabla de desafíos
CREATE TABLE desafios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_jugador_desafiante INT NOT NULL,
    id_jugador_desafiado INT NOT NULL,
    oro_apostado INT NOT NULL CHECK (oro_apostado >= 0),
    estado ENUM('PENDIENTE_VALIDACION', 'PUBLICADO', 'ACEPTADO', 'RECHAZADO', 'CANCELADO', 'COMPLETADO') NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_jugador_desafiante) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (id_jugador_desafiado) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_estado (estado),
    INDEX idx_desafiado (id_jugador_desafiado)
) ENGINE=InnoDB;

CREATE TABLE desafio_modificador (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_desafio INT NOT NULL,
    id_personaje INT NOT NULL,
    id_modificador INT NOT NULL,
    FOREIGN KEY (id_desafio) REFERENCES desafios(id) ON DELETE CASCADE,
    FOREIGN KEY (id_personaje) REFERENCES personajes(id) ON DELETE CASCADE,
    FOREIGN KEY (id_modificador) REFERENCES modificadores(id) ON DELETE CASCADE,
    UNIQUE KEY uq_desafio_personaje_modificador (id_desafio, id_personaje, id_modificador)
) ENGINE=InnoDB;

-- Tabla de combates (historial)
CREATE TABLE combates (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_desafio INT NOT NULL,
    id_jugador_desafiante INT NOT NULL,
    id_jugador_desafiado INT NOT NULL,
    id_jugador_vencedor INT NULL,
    rondas_empleadas INT NOT NULL,
    fecha_combate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    oro_ganado INT NOT NULL DEFAULT 0,
    desafiante_mantuvo_esbirros BOOLEAN DEFAULT FALSE,
    desafiado_mantuvo_esbirros BOOLEAN DEFAULT FALSE,
    visto_por_desafiante BOOLEAN DEFAULT FALSE,
    visto_por_desafiado BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (id_desafio) REFERENCES desafios(id) ON DELETE CASCADE,
    FOREIGN KEY (id_jugador_desafiante) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (id_jugador_desafiado) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (id_jugador_vencedor) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_vencedor (id_jugador_vencedor),
    INDEX idx_fecha (fecha_combate)
) ENGINE=InnoDB;

-- Tabla de registro de rondas de combate
CREATE TABLE combate_rondas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_combate INT NOT NULL,
    numero_ronda INT NOT NULL,
    descripcion TEXT NOT NULL,
    FOREIGN KEY (id_combate) REFERENCES combates(id) ON DELETE CASCADE,
    INDEX idx_combate (id_combate)
) ENGINE=InnoDB;

-- Datos de ejemplo para habilidades
INSERT INTO habilidades (nombre, tipo, valor_ataque, valor_defensa, coste_sangre) VALUES
('Garras Vampíricas', 'DISCIPLINA', 3, 1, 2),
('Dominio Mental', 'DISCIPLINA', 2, 2, 1),
('Sangre Ancestral', 'DISCIPLINA', 3, 2, 3);

INSERT INTO habilidades (nombre, tipo, valor_ataque, valor_defensa, rabia_minima) VALUES
('Furia Bestial', 'DON', 3, 1, 2),
('Resistencia Salvaje', 'DON', 2, 3, 1),
('Aullido de Guerra', 'DON', 2, 2, 0);

INSERT INTO habilidades (nombre, tipo, valor_ataque, valor_defensa) VALUES
('Puntería Perfecta', 'TALENTO', 3, 1),
('Determinación Férrea', 'TALENTO', 2, 3),
('Reflejos Sobrenaturales', 'TALENTO', 2, 2);

-- Datos de ejemplo para armas
INSERT INTO armas (nombre, tipo, modificador_ataque, modificador_defensa) VALUES
('Espada Corta', 'UNA_MANO', 2, 0),
('Daga Plateada', 'UNA_MANO', 1, 1),
('Hacha de Batalla', 'DOS_MANOS', 3, 0),
('Lanza Larga', 'DOS_MANOS', 2, 1),
('Martillo de Guerra', 'DOS_MANOS', 3, 0);

-- Datos de ejemplo para armaduras
INSERT INTO armaduras (nombre, modificador_defensa, modificador_ataque) VALUES
('Armadura de Cuero', 1, 0),
('Cota de Mallas', 2, 0),
('Armadura Completa', 3, 0),
('Armadura Bendita', 2, 1);

-- Datos de ejemplo para modificadores
INSERT INTO modificadores (nombre, valor, tipo) VALUES
('Luz Solar', 5, 'DEBILIDAD'),
('Plata', 3, 'DEBILIDAD'),
('Fuego Sagrado', 4, 'DEBILIDAD'),
('Luna Llena', 3, 'FORTALEZA'),
('Noche Oscura', 2, 'FORTALEZA'),
('Fe Inquebrantable', 3, 'FORTALEZA');

-- Vista para ranking de jugadores (por oro total)
CREATE VIEW ranking_jugadores AS
SELECT 
    u.nick,
    p.nombre AS personaje,
    p.tipo,
    p.oro,
    COUNT(DISTINCT c.id) AS combates_totales,
    COUNT(DISTINCT CASE WHEN c.id_jugador_vencedor = u.id THEN c.id END) AS victorias
FROM usuarios u
LEFT JOIN personajes p ON u.id = p.id_jugador
LEFT JOIN combates c ON u.id = c.id_jugador_desafiante OR u.id = c.id_jugador_desafiado
WHERE u.tipo = 'JUGADOR'
GROUP BY u.id, u.nick, p.nombre, p.tipo, p.oro
ORDER BY p.oro DESC, victorias DESC;

COMMIT;
