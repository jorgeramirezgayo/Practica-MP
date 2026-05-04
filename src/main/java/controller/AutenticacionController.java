package controller;

import dao.UsuarioDAO;
import model.usuario.Administrador;
import model.usuario.Jugador;
import model.usuario.Usuario;

public class AutenticacionController {
    private UsuarioDAO usuarioDAO;
    private Usuario usuarioActual;

    public AutenticacionController() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public boolean registrarJugador(String nombre, String nick, String password) {
        try {
            // Verificar que el nick no existe
            if (usuarioDAO.obtenerPorNick(nick) != null) {
                System.out.println("Error: El nick ya está en uso.");
                return false;
            }

            Jugador jugador = new Jugador(nombre, nick, password);
            usuarioDAO.insertar(jugador);
            System.out.println("Jugador registrado exitosamente con número: " + jugador.getNumeroRegistro());
            return true;
        } catch (Exception e) {
            System.err.println("Error al registrar jugador: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarAdministrador(String nombre, String nick, String password) {
        try {
            // Verificar que el nick no existe
            if (usuarioDAO.obtenerPorNick(nick) != null) {
                System.out.println("Error: El nick ya está en uso.");
                return false;
            }

            Administrador admin = new Administrador(nombre, nick, password);
            usuarioDAO.insertar(admin);
            System.out.println("Administrador registrado exitosamente.");
            return true;
        } catch (Exception e) {
            System.err.println("Error al registrar administrador: " + e.getMessage());
            return false;
        }
    }

    public boolean iniciarSesion(String nick, String password) {
        try {
            Usuario usuario = usuarioDAO.obtenerPorNick(nick);

            if (usuario == null) {
                System.out.println("Error: Usuario no encontrado.");
                return false;
            }

            if (!usuario.getPassword().equals(password)) {
                System.out.println("Error: Contraseña incorrecta.");
                return false;
            }

            if (usuario.isBloqueado()) {
                System.out.println("Error: Usuario bloqueado. Contacte con un administrador.");
                return false;
            }

            this.usuarioActual = usuario;
            System.out.println("Sesión iniciada como: " + usuario.getNick());
            return true;
        } catch (Exception e) {
            System.err.println("Error al iniciar sesión: " + e.getMessage());
            return false;
        }
    }

    public void cerrarSesion() {
        if (usuarioActual != null) {
            System.out.println("Sesión cerrada para: " + usuarioActual.getNick());
            usuarioActual = null;
        }
    }

    public boolean eliminarCuenta() {
        if (usuarioActual == null) {
            return false;
        }

        try {
            int id = usuarioActual.getId();
            String nick = usuarioActual.getNick();
            usuarioDAO.eliminar(id);
            usuarioActual = null;
            System.out.println("Cuenta eliminada: " + nick);
            return true;
        } catch (Exception e) {
            System.err.println("Error al eliminar cuenta: " + e.getMessage());
            return false;
        }
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
    public void setUsuarioActual(Usuario u) {
        this.usuarioActual = u;
    }

    public boolean esJugador() {
        return usuarioActual instanceof Jugador;
    }

    public boolean esAdministrador() {
        return usuarioActual instanceof Administrador;
    }

    public Jugador getJugadorActual() {
        if (esJugador()) {
            return (Jugador) usuarioActual;
        }
        return null;
    }

    public Administrador getAdministradorActual() {
        if (esAdministrador()) {
            return (Administrador) usuarioActual;
        }
        return null;
    }
}
