-- Script de datos de prueba para el Sistema de Combate de Criaturas

USE criaturas_db;

-- Usuarios de prueba
-- Contraseña: "password1" para todos (8 caracteres)

-- Administradores
INSERT INTO usuarios (nombre, nick, password, tipo, bloqueado) VALUES
('Admin Principal', 'admin', 'password1', 'ADMINISTRADOR', FALSE),
('Admin Secundario', 'admin2', 'password1', 'ADMINISTRADOR', FALSE);

-- Jugadores
INSERT INTO usuarios (nombre, nick, password, tipo, numero_registro, bloqueado) VALUES
('Juan Pérez', 'dracula', 'password1', 'JUGADOR', 'A12BC', FALSE),
('María García', 'wolfgirl', 'password1', 'JUGADOR', 'B34DE', FALSE),
('Carlos López', 'hunter01', 'password1', 'JUGADOR', 'C56FG', FALSE),
('Ana Martínez', 'nightblade', 'password1', 'JUGADOR', 'D78HI', FALSE),
('Pedro Sánchez', 'moonhowl', 'password1', 'JUGADOR', 'E90JK', FALSE);

-- Personajes (asociados a jugadores)

-- Vampiro de dracula (id_jugador = 3)
INSERT INTO personajes (id_jugador, nombre, tipo, poder, salud, oro, puntos_sangre, edad) VALUES
(3, 'Vlad el Oscuro', 'VAMPIRO', 4, 5, 100, 10, 500);

-- Licántropo de wolfgirl (id_jugador = 4)
INSERT INTO personajes (id_jugador, nombre, tipo, poder, salud, oro, rabia) VALUES
(4, 'Luna Salvaje', 'LICÁNTROPO', 4, 5, 100, 0);

-- Cazador de hunter01 (id_jugador = 5)
INSERT INTO personajes (id_jugador, nombre, tipo, poder, salud, oro, voluntad) VALUES
(5, 'Marcus Steel', 'CAZADOR', 4, 5, 100, 3);

-- Vampiro de nightblade (id_jugador = 6)
INSERT INTO personajes (id_jugador, nombre, tipo, poder, salud, oro, puntos_sangre, edad) VALUES
(6, 'Selene Nocturna', 'VAMPIRO', 3, 5, 80, 10, 300);

-- Licántropo de moonhowl (id_jugador = 7)
INSERT INTO personajes (id_jugador, nombre, tipo, poder, salud, oro, rabia) VALUES
(7, 'Fenrir el Grande', 'LICÁNTROPO', 5, 5, 120, 0);

-- Asignar habilidades a personajes
INSERT INTO personaje_habilidades (id_personaje, id_habilidad) VALUES
(1, 1),  -- Vlad -> Garras Vampíricas
(2, 4),  -- Luna -> Furia Bestial
(3, 7),  -- Marcus -> Puntería Perfecta
(4, 2),  -- Selene -> Dominio Mental
(5, 5);  -- Fenrir -> Resistencia Salvaje

-- Asignar armas a personajes
INSERT INTO personaje_armas (id_personaje, id_arma, activa) VALUES
(1, 1, TRUE),  -- Vlad -> Espada Corta (activa)
(1, 2, FALSE), -- Vlad -> Daga Plateada
(2, 3, TRUE),  -- Luna -> Hacha de Batalla (activa)
(2, 4, FALSE), -- Luna -> Lanza Larga
(3, 1, TRUE),  -- Marcus -> Espada Corta (activa)
(3, 2, TRUE),  -- Marcus -> Daga Plateada (activa)
(4, 2, TRUE),  -- Selene -> Daga Plateada (activa)
(5, 5, TRUE);  -- Fenrir -> Martillo de Guerra (activa)

-- Asignar armaduras a personajes
INSERT INTO personaje_armaduras (id_personaje, id_armadura, activa) VALUES
(1, 2, TRUE),  -- Vlad -> Cota de Mallas
(1, 1, FALSE), -- Vlad -> Armadura de Cuero
(2, 3, TRUE),  -- Luna -> Armadura Completa
(3, 4, TRUE),  -- Marcus -> Armadura Bendita
(4, 1, TRUE),  -- Selene -> Armadura de Cuero
(5, 2, TRUE);  -- Fenrir -> Cota de Mallas

-- Asignar modificadores a personajes
INSERT INTO personaje_modificadores (id_personaje, id_modificador) VALUES
(1, 1),  -- Vlad -> Luz Solar (debilidad)
(1, 5),  -- Vlad -> Noche Oscura (fortaleza)
(2, 4),  -- Luna -> Luna Llena (fortaleza)
(3, 6),  -- Marcus -> Fe Inquebrantable (fortaleza)
(4, 1),  -- Selene -> Luz Solar (debilidad)
(4, 2),  -- Selene -> Plata (debilidad)
(5, 4);  -- Fenrir -> Luna Llena (fortaleza)

-- Esbirros de ejemplo
INSERT INTO esbirros (nombre, tipo, salud, lealtad) VALUES
('Renfield', 'HUMANO', 2, 'ALTA'),
('Servant 1', 'HUMANO', 1, 'NORMAL');

INSERT INTO esbirros (nombre, tipo, salud, dependencia) VALUES
('Ghoul Guardian', 'GHOUL', 3, 4),
('Ghoul Scout', 'GHOUL', 2, 3);

INSERT INTO esbirros (nombre, tipo, salud, pacto) VALUES
('Belial', 'DEMONIO', 3, 'Servir a cambio de almas'),
('Asmodeus', 'DEMONIO', 2, 'Servir a cambio de poder');

-- Asignar esbirros a personajes (Nota: Vampiros NO pueden tener esbirros humanos)
INSERT INTO personaje_esbirros (id_personaje, id_esbirro) VALUES
(1, 3),  -- Vlad -> Ghoul Guardian
(1, 5),  -- Vlad -> Belial
(2, 1),  -- Luna -> Renfield (humano)
(2, 4),  -- Luna -> Ghoul Scout
(3, 2),  -- Marcus -> Servant 1 (humano)
(4, 6),  -- Selene -> Asmodeus
(5, 3);  -- Fenrir -> Ghoul Guardian (compartido, en BD real sería copia)

-- Nota: En la implementación real, los esbirros deberían ser únicos por personaje
-- Este script simplifica compartiendo algunos esbirros

-- Resumen de usuarios de prueba:
-- 
-- ADMINISTRADORES:
-- - Usuario: admin    / Contraseña: password1
-- - Usuario: admin2   / Contraseña: password1
--
-- JUGADORES:
-- - Usuario: dracula    / Contraseña: password1 / Personaje: Vlad el Oscuro (Vampiro)
-- - Usuario: wolfgirl   / Contraseña: password1 / Personaje: Luna Salvaje (Licántropo)
-- - Usuario: hunter01   / Contraseña: password1 / Personaje: Marcus Steel (Cazador)
-- - Usuario: nightblade / Contraseña: password1 / Personaje: Selene Nocturna (Vampiro)
-- - Usuario: moonhowl   / Contraseña: password1 / Personaje: Fenrir el Grande (Licántropo)

COMMIT;

SELECT 'Datos de prueba cargados exitosamente' AS Status;
SELECT '------------------------------------' AS '';
SELECT 'CREDENCIALES DE PRUEBA:' AS '';
SELECT 'Administrador: admin / password1' AS '';
SELECT 'Jugadores: dracula, wolfgirl, hunter01, nightblade, moonhowl' AS '';
SELECT 'Contraseña para todos: password1' AS '';
