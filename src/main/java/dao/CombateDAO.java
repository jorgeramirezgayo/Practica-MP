package dao;

import model.combate.ResultadoCombate;
import util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CombateDAO implements DAO<ResultadoCombate> {
    private Connection connection;

    public CombateDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    @Override
    public int insertar(ResultadoCombate combate) throws Exception {
        String sql = "INSERT INTO combates (id_desafio, id_jugador_desafiante, id_jugador_desafiado, " +
                "id_jugador_vencedor, rondas_empleadas, fecha_combate, oro_ganado, " +
                "desafiante_mantuvo_esbirros, desafiado_mantuvo_esbirros, visto_por_desafiante, visto_por_desafiado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, combate.getIdDesafio());
            stmt.setInt(2, combate.getIdJugadorDesafiante());
            stmt.setInt(3, combate.getIdJugadorDesafiado());

            if (combate.getIdJugadorVencedor() == 0) {
                stmt.setNull(4, Types.INTEGER);
            } else {
                stmt.setInt(4, combate.getIdJugadorVencedor());
            }

            stmt.setInt(5, combate.getRondasEmpleadas());
            stmt.setTimestamp(6, Timestamp.valueOf(combate.getFechaCombate()));
            stmt.setInt(7, combate.getOroGanado());
            stmt.setBoolean(8, combate.isDesafianteMantuvieronEsbirros());
            stmt.setBoolean(9, combate.isDesafiadoMantuvieronEsbirros());
            stmt.setBoolean(10, combate.isVistoPorDesafiante());
            stmt.setBoolean(11, combate.isVistoPorDesafiado());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                combate.setId(id);

                // Insertar registros de rondas
                insertarRegistrosRondas(id, combate.getRegistroRondas());

                return id;
            }
        }
        return -1;
    }

    private void insertarRegistrosRondas(int idCombate, List<String> registros) throws SQLException {
        String sql = "INSERT INTO combate_rondas (id_combate, numero_ronda, descripcion) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < registros.size(); i++) {
                stmt.setInt(1, idCombate);
                stmt.setInt(2, i + 1);
                stmt.setString(3, registros.get(i));
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    @Override
    public void actualizar(ResultadoCombate combate) throws Exception {
        String sql = "UPDATE combates SET id_jugador_vencedor = ?, rondas_empleadas = ?, " +
                "oro_ganado = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            if (combate.getIdJugadorVencedor() == 0) {
                stmt.setNull(1, Types.INTEGER);
            } else {
                stmt.setInt(1, combate.getIdJugadorVencedor());
            }
            stmt.setInt(2, combate.getRondasEmpleadas());
            stmt.setInt(3, combate.getOroGanado());
            stmt.setInt(4, combate.getId());
            stmt.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws Exception {
        // Primero eliminar rondas
        String sqlRondas = "DELETE FROM combate_rondas WHERE id_combate = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sqlRondas)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }

        // Luego eliminar combate
        String sql = "DELETE FROM combates WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public ResultadoCombate obtenerPorId(int id) throws Exception {
        String sql = "SELECT * FROM combates WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                ResultadoCombate combate = construirCombate(rs);
                cargarRegistrosRondas(combate);
                return combate;
            }
        }
        return null;
    }

    @Override
    public List<ResultadoCombate> obtenerTodos() throws Exception {
        List<ResultadoCombate> combates = new ArrayList<>();
        String sql = "SELECT * FROM combates ORDER BY fecha_combate DESC";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ResultadoCombate combate = construirCombate(rs);
                cargarRegistrosRondas(combate);
                combates.add(combate);
            }
        }
        return combates;
    }

    public List<ResultadoCombate> obtenerPorJugador(int idJugador) throws Exception {
        List<ResultadoCombate> combates = new ArrayList<>();
        String sql = "SELECT * FROM combates WHERE id_jugador_desafiante = ? OR id_jugador_desafiado = ? " +
                "ORDER BY fecha_combate DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idJugador);
            stmt.setInt(2, idJugador);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ResultadoCombate combate = construirCombate(rs);
                cargarRegistrosRondas(combate);
                combates.add(combate);
            }
        }
        return combates;
    }

    private ResultadoCombate construirCombate(ResultSet rs) throws SQLException {
        ResultadoCombate combate = new ResultadoCombate();

        combate.setId(rs.getInt("id"));
        combate.setIdDesafio(rs.getInt("id_desafio"));
        combate.setIdJugadorDesafiante(rs.getInt("id_jugador_desafiante"));
        combate.setIdJugadorDesafiado(rs.getInt("id_jugador_desafiado"));

        int idVencedor = rs.getInt("id_jugador_vencedor");
        combate.setIdJugadorVencedor(rs.wasNull() ? 0 : idVencedor);

        combate.setRondasEmpleadas(rs.getInt("rondas_empleadas"));
        combate.setFechaCombate(rs.getTimestamp("fecha_combate").toLocalDateTime());
        combate.setOroGanado(rs.getInt("oro_ganado"));
        combate.setDesafianteMantuvieronEsbirros(rs.getBoolean("desafiante_mantuvo_esbirros"));
        combate.setDesafiadoMantuvieronEsbirros(rs.getBoolean("desafiado_mantuvo_esbirros"));
        combate.setVistoPorDesafiante(rs.getBoolean("visto_por_desafiante"));
        combate.setVistoPorDesafiado(rs.getBoolean("visto_por_desafiado"));

        return combate;
    }

    private void cargarRegistrosRondas(ResultadoCombate combate) throws SQLException {
        String sql = "SELECT descripcion FROM combate_rondas WHERE id_combate = ? ORDER BY numero_ronda";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, combate.getId());
            ResultSet rs = stmt.executeQuery();

            List<String> registros = new ArrayList<>();
            while (rs.next()) {
                registros.add(rs.getString("descripcion"));
            }
            combate.setRegistroRondas(registros);
        }
    }

    public int calcularOroGanado(int idJugador) throws SQLException {
        String sql = "SELECT SUM(oro_ganado) FROM combates WHERE id_jugador_vencedor = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idJugador);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public int calcularOroPerdido(int idJugador) throws SQLException {
        String sql = "SELECT SUM(oro_ganado) FROM combates WHERE " +
                "(id_jugador_desafiante = ? OR id_jugador_desafiado = ?) AND id_jugador_vencedor != ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idJugador);
            stmt.setInt(2, idJugador);
            stmt.setInt(3, idJugador);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public void marcarComoVisto(int idCombate, int idJugador) throws SQLException {
        try {
            ResultadoCombate combate = obtenerPorId(idCombate);
            if (combate == null) {
                return;
            }

            String columna;
            if (idJugador == combate.getIdJugadorDesafiante()) {
                columna = "visto_por_desafiante";
            } else if (idJugador == combate.getIdJugadorDesafiado()) {
                columna = "visto_por_desafiado";
            } else {
                return;
            }

            String sql = "UPDATE combates SET " + columna + " = TRUE WHERE id = ?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, idCombate);
                stmt.executeUpdate();
            }
        } catch (Exception e) {
            // Puedes loguear o relanzar como SQLException
            System.err.println("Error al marcar combate como visto: " + e.getMessage());
            throw new SQLException("Fallo al marcar visto", e);
        }
    }
}
