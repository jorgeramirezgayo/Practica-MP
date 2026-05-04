package dao;

import model.usuario.*;
import util.DatabaseManager;
import util.GeneradorRegistro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO implements DAO<Usuario> {
    private Connection connection;

    public UsuarioDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    @Override
    public int insertar(Usuario usuario) throws Exception {
        String sql;

        if (usuario instanceof Jugador) {
            sql = "INSERT INTO usuarios (nombre, nick, password, tipo, numero_registro, bloqueado) VALUES (?, ?, ?, 'JUGADOR', ?, ?)";
        } else {
            sql = "INSERT INTO usuarios (nombre, nick, password, tipo, bloqueado) VALUES (?, ?, ?, 'ADMINISTRADOR', ?)";
        }

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getNick());
            stmt.setString(3, usuario.getPassword());

            if (usuario instanceof Jugador) {
                Jugador jugador = (Jugador) usuario;
                // Generar número de registro si no existe
                if (jugador.getNumeroRegistro() == null) {
                    String numeroRegistro;
                    do {
                        numeroRegistro = GeneradorRegistro.generar();
                    } while (existeNumeroRegistro(numeroRegistro));
                    jugador.setNumeroRegistro(numeroRegistro);
                }
                stmt.setString(4, jugador.getNumeroRegistro());
                stmt.setBoolean(5, usuario.isBloqueado());
            } else {
                stmt.setBoolean(4, usuario.isBloqueado());
            }

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                usuario.setId(id);
                return id;
            }
        }
        return -1;
    }

    @Override
    public void actualizar(Usuario usuario) throws Exception {
        String sql;

        if (usuario instanceof Jugador) {
            sql = "UPDATE usuarios SET nombre = ?, nick = ?, password = ?, bloqueado = ?, ultima_derrota = ? WHERE id = ?";
        } else {
            sql = "UPDATE usuarios SET nombre = ?, nick = ?, password = ?, bloqueado = ? WHERE id = ?";
        }

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getNick());
            stmt.setString(3, usuario.getPassword());
            stmt.setBoolean(4, usuario.isBloqueado());

            if (usuario instanceof Jugador) {
                Jugador jugador = (Jugador) usuario;

                if (jugador.getUltimaDerrota() != null) {
                    stmt.setTimestamp(5, Timestamp.valueOf(jugador.getUltimaDerrota()));
                } else {
                    stmt.setNull(5, Types.TIMESTAMP);
                }

                stmt.setInt(6, usuario.getId());
            } else {
                stmt.setInt(5, usuario.getId());
            }

            stmt.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws Exception {
        String sql = "DELETE FROM usuarios WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Usuario obtenerPorId(int id) throws Exception {
        String sql = "SELECT * FROM usuarios WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return construirUsuario(rs);
            }
        }
        return null;
    }

    public Usuario obtenerPorNick(String nick) throws Exception {
        String sql = "SELECT * FROM usuarios WHERE nick = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, nick);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return construirUsuario(rs);
            }
        }
        return null;
    }

    @Override
    public List<Usuario> obtenerTodos() throws Exception {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuarios";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                usuarios.add(construirUsuario(rs));
            }
        }
        return usuarios;
    }

    public List<Jugador> obtenerTodosJugadores() throws Exception {
        List<Jugador> jugadores = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE tipo = 'JUGADOR'";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                jugadores.add((Jugador) construirUsuario(rs));
            }
        }
        return jugadores;
    }

    private Usuario construirUsuario(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        Usuario usuario;

        if ("JUGADOR".equals(tipo)) {
            Jugador jugador = new Jugador(
                    rs.getString("nombre"),
                    rs.getString("nick"),
                    rs.getString("password"),
                    rs.getString("numero_registro"));

            Timestamp ultimaDerrota = rs.getTimestamp("ultima_derrota");
            if (ultimaDerrota != null) {
                jugador.setUltimaDerrota(ultimaDerrota.toLocalDateTime());
            }

            usuario = jugador;
        } else {
            usuario = new Administrador(
                    rs.getString("nombre"),
                    rs.getString("nick"),
                    rs.getString("password"));
        }

        usuario.setId(rs.getInt("id"));
        usuario.setBloqueado(rs.getBoolean("bloqueado"));

        return usuario;
    }

    private boolean existeNumeroRegistro(String numeroRegistro) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE numero_registro = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, numeroRegistro);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public boolean autenticar(String nick, String password) throws Exception {
        Usuario usuario = obtenerPorNick(nick);
        return usuario != null && usuario.getPassword().equals(password);
    }
}
