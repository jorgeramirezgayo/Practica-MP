package dao;

import model.combate.Desafio;
import model.enums.EstadoDesafio;
import model.modificador.Modificador;
import model.enums.TipoModificador;
import util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DesafioDAO implements DAO<Desafio> {
    private Connection connection;

    public DesafioDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    @Override
    public int insertar(Desafio desafio) throws Exception {
        String sql = "INSERT INTO desafios (id_jugador_desafiante, id_jugador_desafiado, " +
                "oro_apostado, estado, fecha_creacion) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, desafio.getIdJugadorDesafiante());
            stmt.setInt(2, desafio.getIdJugadorDesafiado());
            stmt.setInt(3, desafio.getOroApostado());
            stmt.setString(4, desafio.getEstado().name());
            stmt.setTimestamp(5, Timestamp.valueOf(desafio.getFechaCreacion()));

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                desafio.setId(id);
                return id;
            }
        }
        return -1;
    }

    @Override
    public void actualizar(Desafio desafio) throws Exception {
        String sql = "UPDATE desafios SET estado = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, desafio.getEstado().name());
            stmt.setInt(2, desafio.getId());
            stmt.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws Exception {
        String sql = "DELETE FROM desafios WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Desafio obtenerPorId(int id) throws Exception {
        String sql = "SELECT * FROM desafios WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return construirDesafio(rs);
            }
        }
        return null;
    }

    /**
     * BUSCA SI EL JUGADOR TIENE UN DESAFÍO QUE YA HA SIDO VALIDADO POR EL ADMIN
     * Este es el método que usa el MenuJugador para bloquear la pantalla.
     */
    public Desafio obtenerDesafioPendiente(int idJugador) throws Exception {
        // Buscamos desafíos donde el usuario es el desafiado y el admin ya los ha
        // 'PUBLICADO'
        String sql = "SELECT * FROM desafios WHERE id_jugador_desafiado = ? AND estado = 'PUBLICADO' " +
                "ORDER BY fecha_creacion LIMIT 1";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idJugador);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return construirDesafio(rs);
            }
        }
        return null;
    }

    public List<Desafio> obtenerPendientesValidacion() throws Exception {
        List<Desafio> desafios = new ArrayList<>();
        String sql = "SELECT * FROM desafios WHERE estado = 'PENDIENTE_VALIDACION' ORDER BY fecha_creacion";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                desafios.add(construirDesafio(rs));
            }
        }
        return desafios;
    }

    public List<Desafio> obtenerPorJugador(int idJugador) throws Exception {
        List<Desafio> desafios = new ArrayList<>();
        String sql = "SELECT * FROM desafios WHERE id_jugador_desafiante = ? OR id_jugador_desafiado = ? " +
                "ORDER BY fecha_creacion DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idJugador);
            stmt.setInt(2, idJugador);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                desafios.add(construirDesafio(rs));
            }
        }
        return desafios;
    }

    @Override
    public List<Desafio> obtenerTodos() throws Exception {
        List<Desafio> desafios = new ArrayList<>();
        String sql = "SELECT * FROM desafios ORDER BY fecha_creacion DESC";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                desafios.add(construirDesafio(rs));
            }
        }
        return desafios;
    }

    private Desafio construirDesafio(ResultSet rs) throws SQLException {
        Desafio desafio = new Desafio(
                rs.getInt("id_jugador_desafiante"),
                rs.getInt("id_jugador_desafiado"),
                rs.getInt("oro_apostado"));

        desafio.setId(rs.getInt("id"));
        // Importante: El Enum en Java debe coincidir con el String en la BD
        desafio.setEstado(EstadoDesafio.valueOf(rs.getString("estado")));
        desafio.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());

        try {
            cargarModificadores(desafio);
        } catch (SQLException e) {
            System.err.println("Error al cargar modificadores del desafío " + desafio.getId() + ": " + e.getMessage());
            // Puedes decidir si lanzar excepción o dejar listas vacías
        }

        return desafio;
    }

    public void cargarModificadores(Desafio desafio) throws SQLException {
        String sql = "SELECT m.* FROM modificadores m " +
                "INNER JOIN desafio_modificador dm ON m.id = dm.id_modificador " +
                "WHERE dm.id_desafio = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, desafio.getId());
            ResultSet rs = stmt.executeQuery();

            List<Modificador> todosMods = new ArrayList<>();
            while (rs.next()) {
                Modificador m = new Modificador(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("valor"),
                        TipoModificador.valueOf(rs.getString("tipo")));
                // Si tienes más campos en Modificador, añádelos aquí
                todosMods.add(m);
            }

            // Ahora separar por personaje (desafiante vs desafiado)
            int idPersonajeDesafiante = obtenerIdPersonajePorJugador(desafio.getIdJugadorDesafiante());
            int idPersonajeDesafiado = obtenerIdPersonajePorJugador(desafio.getIdJugadorDesafiado());

            List<Modificador> modsDesafiante = new ArrayList<>();
            List<Modificador> modsDesafiado = new ArrayList<>();

            // Volver a consultar con id_personaje para separar
            String sqlSep = "SELECT m.* FROM modificadores m " +
                    "INNER JOIN desafio_modificador dm ON m.id = dm.id_modificador " +
                    "WHERE dm.id_desafio = ? AND dm.id_personaje = ?";

            try (PreparedStatement stmtSep = connection.prepareStatement(sqlSep)) {
                stmtSep.setInt(1, desafio.getId());

                stmtSep.setInt(2, idPersonajeDesafiante);
                ResultSet rsD = stmtSep.executeQuery();
                while (rsD.next()) {
                    Modificador m = construirModificador(rsD);
                    modsDesafiante.add(m);
                }

                stmtSep.setInt(2, idPersonajeDesafiado);
                rsD = stmtSep.executeQuery();
                while (rsD.next()) {
                    Modificador m = construirModificador(rsD);
                    modsDesafiado.add(m);
                }
            }

            desafio.setModificadoresDesafiante(modsDesafiante);
            desafio.setModificadoresDesafiado(modsDesafiado);
        }
    }

    private Modificador construirModificador(ResultSet rs) throws SQLException {
        Modificador m = new Modificador(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getInt("valor"),
                TipoModificador.valueOf(rs.getString("tipo")));
        return m;
    }

    public void guardarModificadoresActivos(Desafio desafio) throws Exception {
        // Obtener los IDs de personajes desde los IDs de jugadores
        int idPersonajeDesafiante = obtenerIdPersonajePorJugador(desafio.getIdJugadorDesafiante());
        int idPersonajeDesafiado = obtenerIdPersonajePorJugador(desafio.getIdJugadorDesafiado());

        // Primero borra los modificadores anteriores
        String deleteSql = "DELETE FROM desafio_modificador WHERE id_desafio = ?";
        try (PreparedStatement deleteStmt = connection.prepareStatement(deleteSql)) {
            deleteStmt.setInt(1, desafio.getId());
            deleteStmt.executeUpdate();
        }

        // Luego inserta los nuevos
        String sql = "INSERT INTO desafio_modificador (id_desafio, id_personaje, id_modificador) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            // Desafiante
            for (Modificador m : desafio.getModificadoresDesafiante()) {
                stmt.setInt(1, desafio.getId());
                stmt.setInt(2, idPersonajeDesafiante);
                stmt.setInt(3, m.getId());
                stmt.addBatch();
            }
            // Desafiado
            for (Modificador m : desafio.getModificadoresDesafiado()) {
                stmt.setInt(1, desafio.getId());
                stmt.setInt(2, idPersonajeDesafiado);
                stmt.setInt(3, m.getId());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private int obtenerIdPersonajePorJugador(int idJugador) throws SQLException {
        String sql = "SELECT id FROM personajes WHERE id_jugador = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idJugador);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
            throw new SQLException("No se encontró personaje para el jugador con ID: " + idJugador);
        }
    }

    // Método para verificar si existe un desafío pendiente entre dos jugadores y
    // evitar duplicidad
    public boolean existeDesafioPendienteEntre(int idDesafiante, int idDesafiado) throws Exception {
        String sql = "SELECT COUNT(*) FROM desafios WHERE id_jugador_desafiante = ? AND id_jugador_desafiado = ? " +
                "AND estado IN ('PENDIENTE_VALIDACION', 'PUBLICADO')";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idDesafiante);
            stmt.setInt(2, idDesafiado);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }
}
