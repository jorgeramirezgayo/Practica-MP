import controller.AutenticacionController;
import controller.AdministradorController;
import model.usuario.Jugador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AdminControllerTest {

    private AdministradorController adm;
    private AutenticacionController aut;

    @BeforeEach
    void setUp() {
        adm = new AdministradorController();
        aut = new AutenticacionController();
    }

    @Test
    void bloqueoUsuario() {
        String nombre = "Susana Mendez";
        String nick = "DauntlessDuchess77";
        String password = "passwordOK";
        aut.registrarJugador(nombre, nick, password);

        assertTrue(adm.bloquearUsuario(nick));
        assertFalse(adm.bloquearUsuario(nick)); // El usuario ya está bloqueado

        // Finalización de usuario de prueba
        adm.desbloquearUsuario(nick);
        aut.iniciarSesion(nick, password);
        aut.eliminarCuenta();
    }

    @Test
    void desbloqueoUsuario() {
        String nombre = "Felicia Jimenez";
        String nick = "PrincessFeli03";
        String password = "passwordOK";
        aut.registrarJugador(nombre, nick, password);
        adm.bloquearUsuario(nick);

        assertTrue(adm.desbloquearUsuario(nick));
        assertFalse(adm.desbloquearUsuario(nick));

        // Finalización de usuario de prueba
        aut.iniciarSesion(nick, password);
        aut.eliminarCuenta();
    }

    @Test
    void bloqueoDesbloqueoNulo() {
        assertFalse(adm.bloquearUsuario("noExiste23"));
        assertFalse(adm.desbloquearUsuario("noExiste23"));
    }

    @Test
    void bloqueoDesbloqueoAdmin() {
        String nombre = "Adelia Minguez";
        String nick = "AdminTemporal";
        String password = "passwordOK";
        aut.registrarAdministrador(nombre, nick, password);

        assertFalse(adm.bloquearUsuario(nick));
        assertFalse(adm.desbloquearUsuario(nick));

        aut.iniciarSesion(nick, password);
        aut.eliminarCuenta();
    }

    @Test
    void listadoJugadores() {
        List<Jugador> listaJugadores = adm.listarJugadores();
        assertNotNull(listaJugadores);
        assertFalse(listaJugadores.isEmpty());
    }

}
