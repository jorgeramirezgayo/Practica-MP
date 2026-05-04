package dao;

import model.personaje.*;
import model.habilidad.*;
import model.equipo.*;
import model.esbirro.*;
import model.modificador.Modificador;
import model.enums.*;
import model.dto.RankingDTO;
import util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonajeDAO implements DAO<Personaje> {
    private Connection connection;

    public PersonajeDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    @Override
    public int insertar(Personaje personaje) throws Exception {
        throw new UnsupportedOperationException(
                "Usa insertar(Personaje, int idJugador)");
    }

    public int insertar(Personaje personaje, int idJugador) throws Exception {
        String sql = "INSERT INTO personajes (id_jugador, nombre, tipo, poder, salud, oro, " +
                "puntos_sangre, edad, rabia, voluntad) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, idJugador);
            stmt.setString(2, personaje.getNombre());
            stmt.setString(3, personaje.getTipo().toUpperCase());
            stmt.setInt(4, personaje.getPoder());
            stmt.setInt(5, personaje.getSalud());
            stmt.setInt(6, personaje.getOro());

            // Campos específicos según el tipo
            if (personaje instanceof Vampiro) {
                Vampiro vampiro = (Vampiro) personaje;
                stmt.setInt(7, vampiro.getPuntosSangre());
                stmt.setInt(8, vampiro.getEdad());
                stmt.setNull(9, Types.INTEGER);
                stmt.setNull(10, Types.INTEGER);
            } else if (personaje instanceof Licantropo) {
                Licantropo licantropo = (Licantropo) personaje;
                stmt.setNull(7, Types.INTEGER);
                stmt.setNull(8, Types.INTEGER);
                stmt.setInt(9, licantropo.getRabia());
                stmt.setNull(10, Types.INTEGER);
            } else if (personaje instanceof Cazador) {
                Cazador cazador = (Cazador) personaje;
                stmt.setNull(7, Types.INTEGER);
                stmt.setNull(8, Types.INTEGER);
                stmt.setNull(9, Types.INTEGER);
                stmt.setInt(10, cazador.getVoluntad());
            }

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                personaje.setId(id);
                return id;
            }
        }
        return -1;
    }

    @Override
    public void actualizar(Personaje personaje) throws Exception {
        String sql = "UPDATE personajes SET nombre = ?, poder = ?, salud = ?, oro = ?, " +
                "puntos_sangre = ?, edad = ?, rabia = ?, voluntad = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, personaje.getNombre());
            stmt.setInt(2, personaje.getPoder());
            stmt.setInt(3, personaje.getSalud());
            stmt.setInt(4, personaje.getOro());

            if (personaje instanceof Vampiro) {
                Vampiro vampiro = (Vampiro) personaje;
                stmt.setInt(5, vampiro.getPuntosSangre());
                stmt.setInt(6, vampiro.getEdad());
                stmt.setNull(7, Types.INTEGER);
                stmt.setNull(8, Types.INTEGER);
            } else if (personaje instanceof Licantropo) {
                Licantropo licantropo = (Licantropo) personaje;
                stmt.setNull(5, Types.INTEGER);
                stmt.setNull(6, Types.INTEGER);
                stmt.setInt(7, licantropo.getRabia());
                stmt.setNull(8, Types.INTEGER);
            } else if (personaje instanceof Cazador) {
                Cazador cazador = (Cazador) personaje;
                stmt.setNull(5, Types.INTEGER);
                stmt.setNull(6, Types.INTEGER);
                stmt.setNull(7, Types.INTEGER);
                stmt.setInt(8, cazador.getVoluntad());
            }

            stmt.setInt(9, personaje.getId());
            stmt.executeUpdate();
        }
    }

    public void actualizarTipoPersonaje(int idPersonaje, String nuevoTipo) throws SQLException {
        String sql = "UPDATE personajes SET tipo = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, nuevoTipo);
            stmt.setInt(2, idPersonaje);
            stmt.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws Exception {
        String sql = "DELETE FROM personajes WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Personaje obtenerPorId(int id) throws Exception {
        String sql = "SELECT * FROM personajes WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return construirPersonaje(rs);
            }
        }
        return null;
    }

    public Personaje obtenerPorJugador(int idJugador) throws Exception {
        String sql = "SELECT * FROM personajes WHERE id_jugador = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idJugador);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Personaje personaje = construirPersonaje(rs);
                // Cargar relaciones
                cargarHabilidad(personaje);
                cargarArmas(personaje);
                cargarArmaduras(personaje);
                cargarModificadores(personaje);
                cargarEsbirros(personaje);
                return personaje;
            }
        }
        return null;
    }

    @Override
    public List<Personaje> obtenerTodos() throws Exception {
        List<Personaje> personajes = new ArrayList<>();
        String sql = "SELECT * FROM personajes";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                personajes.add(construirPersonaje(rs));
            }
        }
        return personajes;
    }

    private Personaje construirPersonaje(ResultSet rs) throws SQLException {
        String tipoStr = rs.getString("tipo");
        // Convertimos el String de la BD al Enum de nuestra Factory
        // Ojo: Si en la BD es "LICÁNTROPO", asegúrate de normalizarlo a "LICANTROPO"
        String tipoNormalizado = tipoStr.toUpperCase().replace("Á", "A");
        factory.PersonajeFactory.TipoPersonaje tipoEnum = factory.PersonajeFactory.TipoPersonaje
                .valueOf(tipoNormalizado);

        String nombre = rs.getString("nombre");
        int poder = rs.getInt("poder");
        int edad = (tipoEnum == factory.PersonajeFactory.TipoPersonaje.VAMPIRO) ? rs.getInt("edad") : 0;

        // Llamada a tu Factory
        Personaje personaje = factory.PersonajeFactory.crearPersonaje(tipoEnum, nombre, poder, edad);

        // Datos comunes
        personaje.setId(rs.getInt("id"));
        personaje.setSalud(rs.getInt("salud"));
        personaje.setOro(rs.getInt("oro"));

        // Datos específicos (sobrescribir los valores por defecto de la factory con los
        // de la BD)
        if (personaje instanceof Vampiro) {
            ((Vampiro) personaje).setPuntosSangre(rs.getInt("puntos_sangre"));
        } else if (personaje instanceof Licantropo) {
            ((Licantropo) personaje).setRabia(rs.getInt("rabia"));
        } else if (personaje instanceof Cazador) {
            ((Cazador) personaje).setVoluntad(rs.getInt("voluntad"));
        }

        return personaje;
    }

    private void cargarHabilidad(Personaje personaje) throws SQLException {
        String sql = "SELECT h.*, ph.id_habilidad FROM personaje_habilidades ph " +
                "JOIN habilidades h ON ph.id_habilidad = h.id WHERE ph.id_personaje = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personaje.getId());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String tipo = rs.getString("tipo");
                HabilidadEspecial habilidad;

                switch (tipo.toUpperCase()) {
                    case "DISCIPLINA":
                        habilidad = new Disciplina(
                                rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getInt("valor_ataque"),
                                rs.getInt("valor_defensa"),
                                rs.getInt("coste_sangre"));
                        break;
                    case "DON":
                        habilidad = new Don(
                                rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getInt("valor_ataque"),
                                rs.getInt("valor_defensa"),
                                rs.getInt("rabia_minima"));
                        break;
                    case "TALENTO":
                        habilidad = new Talento(
                                rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getInt("valor_ataque"),
                                rs.getInt("valor_defensa"));
                        break;
                    default:
                        return;
                }

                personaje.setHabilidadEspecial(habilidad);
            }
        }
    }

    public void eliminarHabilidadPersonaje(int idPersonaje) throws SQLException {
        String sql = "DELETE FROM personaje_habilidades WHERE id_personaje = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.executeUpdate();
        }
    }

    private void cargarArmas(Personaje personaje) throws SQLException {
        String sql = "SELECT a.*, pa.activa FROM personaje_armas pa " +
                "JOIN armas a ON pa.id_arma = a.id WHERE pa.id_personaje = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personaje.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Arma arma = new Arma(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("modificador_ataque"),
                        rs.getInt("modificador_defensa"),
                        TipoArma.valueOf(rs.getString("tipo")));

                personaje.agregarArma(arma);

                if (rs.getBoolean("activa")) {
                    personaje.getArmasActivas().add(arma);
                }
            }
        }
    }

    /**
     * Actualiza el estado 'activa' de todas las armas de un personaje
     * según la lista de armas que deben estar activas.
     */
    public void actualizarArmasActivas(int idPersonaje, List<Arma> armasActivas) throws SQLException {
        // 1. Poner TODAS las armas del personaje como NO activas
        String sqlDesactivar = "UPDATE personaje_armas SET activa = FALSE WHERE id_personaje = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sqlDesactivar)) {
            stmt.setInt(1, idPersonaje);
            stmt.executeUpdate();
        }

        // 2. Si hay armas activas → activar solo esas
        if (!armasActivas.isEmpty()) {
            String sqlActivar = "UPDATE personaje_armas SET activa = TRUE " +
                    "WHERE id_personaje = ? AND id_arma = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sqlActivar)) {
                for (Arma arma : armasActivas) {
                    stmt.setInt(1, idPersonaje);
                    stmt.setInt(2, arma.getId());
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }
        }
    }

    private void cargarArmaduras(Personaje personaje) throws SQLException {
        String sql = "SELECT a.*, pa.activa FROM personaje_armaduras pa " +
                "JOIN armaduras a ON pa.id_armadura = a.id WHERE pa.id_personaje = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personaje.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Armadura armadura = new Armadura(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("modificador_defensa"),
                        rs.getInt("modificador_ataque"));

                personaje.agregarArmadura(armadura);

                if (rs.getBoolean("activa")) {
                    personaje.setArmaduraActiva(armadura);
                }
            }
        }
    }

    /**
     * Actualiza el estado 'activa' de la armadura de un personaje.
     * Solo una armadura puede estar activa a la vez.
     */
    public void actualizarArmaduraActiva(int idPersonaje, Armadura armaduraActiva) throws SQLException {
        // Desactivar todas
        try (PreparedStatement stmt = connection.prepareStatement(
                "UPDATE personaje_armaduras SET activa = FALSE WHERE id_personaje = ?")) {
            stmt.setInt(1, idPersonaje);
            stmt.executeUpdate();
        }

        // Activar la seleccionada (si existe)
        if (armaduraActiva != null) {
            try (PreparedStatement stmt = connection.prepareStatement(
                    "UPDATE personaje_armaduras SET activa = TRUE WHERE id_personaje = ? AND id_armadura = ?")) {
                stmt.setInt(1, idPersonaje);
                stmt.setInt(2, armaduraActiva.getId());
                stmt.executeUpdate();
            }
        }
    }

    private void cargarModificadores(Personaje personaje) throws SQLException {
        String sql = "SELECT m.* FROM personaje_modificadores pm " +
                "JOIN modificadores m ON pm.id_modificador = m.id WHERE pm.id_personaje = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personaje.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Modificador modificador = new Modificador(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("valor"),
                        TipoModificador.valueOf(rs.getString("tipo")));

                personaje.agregarModificador(modificador);
            }
        }
    }

    public List<Modificador> obtenerModificadoresNoPoseidos(int idPersonaje) throws SQLException {
        String sql = """
                    SELECT m.*
                    FROM modificadores m
                    LEFT JOIN personaje_modificadores pm
                        ON pm.id_modificador = m.id
                       AND pm.id_personaje = ?
                    WHERE pm.id_modificador IS NULL
                    ORDER BY m.tipo, m.nombre
                """;

        List<Modificador> lista = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Modificador mod = new Modificador(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("valor"),
                            TipoModificador.valueOf(rs.getString("tipo")));
                    lista.add(mod);
                }
            }
        }
        return lista;
    }

    public List<Modificador> obtenerModificadoresPorJugador(int idJugador) throws SQLException {
        String sql = "SELECT m.* FROM personaje_modificadores pm " +
                "JOIN personajes p ON pm.id_personaje = p.id " +
                "JOIN modificadores m ON pm.id_modificador = m.id " +
                "WHERE p.id_jugador = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idJugador);
            ResultSet rs = stmt.executeQuery();

            List<Modificador> modificadores = new ArrayList<>();
            while (rs.next()) {
                Modificador m = new Modificador(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("valor"),
                        TipoModificador.valueOf(rs.getString("tipo")));
                modificadores.add(m);
            }
            return modificadores;
        }
    }

    private void cargarEsbirros(Personaje personaje) throws SQLException {
        String sql = "SELECT e.* FROM personaje_esbirros pe " +
                "JOIN esbirros e ON pe.id_esbirro = e.id WHERE pe.id_personaje = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personaje.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Esbirro esbirro = construirEsbirro(rs);
                personaje.agregarEsbirro(esbirro);
            }
        }
    }

    private Esbirro construirEsbirro(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        Esbirro esbirro;

        switch (tipo.toUpperCase()) {
            case "HUMANO":
                esbirro = new EsbirroHumano(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("salud"),
                        Lealtad.valueOf(rs.getString("lealtad")));
                break;
            case "GHOUL":
                esbirro = new Ghoul(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("salud"),
                        rs.getInt("dependencia"));
                break;
            case "DEMONIO":
                esbirro = new Demonio(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("salud"),
                        rs.getString("pacto"));
                break;
            default:
                throw new IllegalArgumentException("Tipo de esbirro desconocido: " + tipo);
        }

        if (esbirro instanceof Demonio) {
            // Buscamos si este demonio tiene "hijos" en la misma tabla
            String sqlHijos = "SELECT * FROM esbirros WHERE id_esbirro_padre = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sqlHijos)) {
                stmt.setInt(1, esbirro.getId());
                ResultSet rsHijos = stmt.executeQuery();
                while (rsHijos.next()) {
                    esbirro.agregarEsbirro(construirEsbirro(rsHijos)); // Recursividad
                }
            }
        }

        return esbirro;
    }

    public List<RankingDTO> obtenerRanking() throws SQLException {

        List<RankingDTO> ranking = new ArrayList<>();

        String sql = "SELECT p.nombre, p.oro, u.nick " +
                "FROM personajes p " +
                "JOIN usuarios u ON p.id_jugador = u.id " +
                "ORDER BY p.oro DESC";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                RankingDTO dto = new RankingDTO(
                        rs.getString("nick"),
                        rs.getString("nombre"),
                        rs.getInt("oro"));

                ranking.add(dto);
            }
        }

        return ranking;
    }

    public List<HabilidadEspecial> obtenerHabilidadesDisponiblesPara(String tipoPersonaje) throws SQLException {
        String tipoHabilidadRequerida;
        switch (tipoPersonaje.toUpperCase()) {
            case "VAMPIRO":
                tipoHabilidadRequerida = "DISCIPLINA";
                break;
            case "LICÁNTROPO":
            case "LICANTROPO":
                tipoHabilidadRequerida = "DON";
                break;
            case "CAZADOR":
                tipoHabilidadRequerida = "TALENTO";
                break;
            default:
                throw new IllegalArgumentException("Tipo de personaje no soportado: " + tipoPersonaje);
        }

        String sql = "SELECT * FROM habilidades WHERE tipo = ? ORDER BY nombre";

        List<HabilidadEspecial> lista = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, tipoHabilidadRequerida);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String tipo = rs.getString("tipo");
                HabilidadEspecial h = switch (tipo.toUpperCase()) {
                    case "DISCIPLINA" -> new Disciplina(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("valor_ataque"),
                            rs.getInt("valor_defensa"),
                            rs.getInt("coste_sangre"));
                    case "DON" -> new Don(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("valor_ataque"),
                            rs.getInt("valor_defensa"),
                            rs.getInt("rabia_minima"));
                    case "TALENTO" -> new Talento(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("valor_ataque"),
                            rs.getInt("valor_defensa"));
                    default -> null;
                };
                if (h != null) {
                    h.setId(rs.getInt("id")); // Asegúrate de que la clase base tenga setId
                    lista.add(h);
                }
            }
        }
        return lista;
    }

    public void cambiarHabilidad(int idPersonaje, int idHabilidad) throws SQLException {
        // Primero borramos la existente (máximo una por personaje)
        try (PreparedStatement stmt = connection
                .prepareStatement("DELETE FROM personaje_habilidades WHERE id_personaje = ?")) {
            stmt.setInt(1, idPersonaje);
            stmt.executeUpdate();
        }
        // Luego insertamos la nueva
        try (PreparedStatement stmt = connection
                .prepareStatement("INSERT INTO personaje_habilidades (id_personaje, id_habilidad) VALUES (?, ?)")) {
            stmt.setInt(1, idPersonaje);
            stmt.setInt(2, idHabilidad);
            stmt.executeUpdate();
        }
    }

    public void agregarArmaAPersonaje(int idPersonaje, int idArma) throws SQLException {
        String sql = "INSERT INTO personaje_armas (id_personaje, id_arma, activa) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.setInt(2, idArma);
            stmt.setBoolean(3, false); // Por defecto no está activa hasta que el jugador la elija
            stmt.executeUpdate();
        }
    }

    public void eliminarArmaDePersonaje(int idPersonaje, int idArma) throws SQLException {
        String sql = "DELETE FROM personaje_armas WHERE id_personaje = ? AND id_arma = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.setInt(2, idArma);
            stmt.executeUpdate();
        }
    }

    public void agregarArmaduraAPersonaje(int idPersonaje, int idArmadura) throws SQLException {
        String sql = "INSERT INTO personaje_armaduras (id_personaje, id_armadura, activa) " +
                "VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.setInt(2, idArmadura);
            stmt.setBoolean(3, false); // Por defecto NO activa
            stmt.executeUpdate();
        }
    }

    public void eliminarArmaduraDePersonaje(int idPersonaje, int idArmadura) throws SQLException {
        String sql = "DELETE FROM personaje_armaduras WHERE id_personaje = ? AND id_armadura = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.setInt(2, idArmadura);
            stmt.executeUpdate();
        }
    }

    public void agregarEsbirroAPersonaje(int idPersonaje, int idEsbirro) throws SQLException {
        String sql = """
                    INSERT IGNORE INTO personaje_esbirros
                        (id_personaje, id_esbirro)
                    VALUES (?, ?)
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.setInt(2, idEsbirro);
            int filas = stmt.executeUpdate();

            if (filas == 0) {
                System.out.println("Nota: El esbirro ya estaba asignado (no se insertó duplicado).");
            }
        }
    }

    public void eliminarEsbirroDePersonaje(int idPersonaje, int idEsbirro) throws SQLException {
        String sql = """
                    DELETE FROM personaje_esbirros
                     WHERE id_personaje = ?
                       AND id_esbirro = ?
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.setInt(2, idEsbirro);

            int filas = stmt.executeUpdate();

            if (filas == 0) {
                System.out.println("Nota: El esbirro no estaba asignado (no se eliminó nada).");
            }
        }
    }

    public void eliminarEsbirrosHumanosDePersonaje(int idPersonaje) throws SQLException {
        String sql = """
                    DELETE pe
                    FROM personaje_esbirros pe
                    JOIN esbirros e ON pe.id_esbirro = e.id
                    WHERE pe.id_personaje = ?
                      AND e.tipo = 'HUMANO'
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.executeUpdate();
        }
    }

    public void agregarModificadorAPersonaje(int idPersonaje, int idModificador) throws SQLException {
        String sql = """
                    INSERT IGNORE INTO personaje_modificadores
                        (id_personaje, id_modificador)
                    VALUES (?, ?)
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.setInt(2, idModificador);
            int filas = stmt.executeUpdate();

            if (filas == 0) {
                System.out.println("Nota: El modificador ya estaba asignado (no se insertó duplicado).");
            }
        }
    }

    public void eliminarModificadorDePersonaje(int idPersonaje, int idModificador) throws SQLException {
        String sql = """
                    DELETE FROM personaje_modificadores
                     WHERE id_personaje = ?
                       AND id_modificador = ?
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            stmt.setInt(2, idModificador);

            int filas = stmt.executeUpdate();

            if (filas == 0) {
                System.out.println("Nota: El modificador no estaba asignado (no se eliminó nada).");
            }
        }
    }

    /**
     * Obtiene todas las armas que el personaje NO tiene asignadas
     */
    public List<Arma> obtenerArmasNoPoseidas(int idPersonaje) throws SQLException {
        String sql = """
                    SELECT a.*
                    FROM armas a
                    LEFT JOIN personaje_armas pa
                        ON pa.id_arma = a.id
                       AND pa.id_personaje = ?
                    WHERE pa.id_arma IS NULL
                    ORDER BY a.nombre
                """;

        List<Arma> lista = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Arma arma = new Arma(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("modificador_ataque"),
                            rs.getInt("modificador_defensa"),
                            TipoArma.valueOf(rs.getString("tipo")));
                    lista.add(arma);
                }
            }
        }
        return lista;
    }

    /**
     * Obtiene todas las armaduras que el personaje NO tiene asignadas
     */
    public List<Armadura> obtenerArmadurasNoPoseidas(int idPersonaje) throws SQLException {
        String sql = """
                    SELECT a.*
                    FROM armaduras a
                    LEFT JOIN personaje_armaduras pa
                        ON pa.id_armadura = a.id
                       AND pa.id_personaje = ?
                    WHERE pa.id_armadura IS NULL
                    ORDER BY a.nombre
                """;

        List<Armadura> lista = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Armadura armadura = new Armadura(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("modificador_defensa"),
                            rs.getInt("modificador_ataque"));
                    lista.add(armadura);
                }
            }
        }
        return lista;
    }

    /**
     * Obtiene todos los modificadores (debilidades y fortalezas)
     * que el personaje NO tiene asignados
     */
    public List<Modificador> obtenerModificadoresNoAsignados(int idPersonaje) throws SQLException {
        String sql = """
                    SELECT m.*
                    FROM modificadores m
                    LEFT JOIN personaje_modificadores pm
                        ON pm.id_modificador = m.id
                       AND pm.id_personaje = ?
                    WHERE pm.id_modificador IS NULL
                    ORDER BY m.tipo, m.nombre
                """;

        List<Modificador> lista = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Modificador mod = new Modificador(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("valor"),
                            TipoModificador.valueOf(rs.getString("tipo")));
                    lista.add(mod);
                }
            }
        }
        return lista;
    }

    /**
     * Obtiene todos los esbirros raíz (sin padre) que el personaje NO tiene
     * asignados.
     * 
     * Nota: solo devolvemos esbirros con id_esbirro_padre IS NULL para evitar
     * asignar directamente esbirros que ya son subordinados de otro demonio.
     * Si deseas permitir asignar cualquier esbirro (incluso subordinados),
     * simplemente elimina la condición AND e.id_esbirro_padre IS NULL
     */
    public List<Esbirro> obtenerEsbirrosNoAsignados(int idPersonaje) throws SQLException {
        String sql = """
                    SELECT e.*
                    FROM esbirros e
                    LEFT JOIN personaje_esbirros pe
                        ON pe.id_esbirro = e.id
                       AND pe.id_personaje = ?
                    WHERE pe.id_esbirro IS NULL
                      AND e.id_esbirro_padre IS NULL
                    ORDER BY e.tipo, e.nombre
                """;

        List<Esbirro> lista = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idPersonaje);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Esbirro esbirro = construirEsbirro(rs);
                    lista.add(esbirro);
                }
            }
        }
        return lista;
    }
}
