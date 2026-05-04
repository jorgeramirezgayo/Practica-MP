import controller.AdministradorController;
import controller.AutenticacionController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AutenticadorTest {

    private AutenticacionController aut;
    private AdministradorController adm;

    @BeforeEach

    void setUp() {
        aut = new AutenticacionController();
        adm = new AdministradorController();

    }

    @Test
    void registroCorrectoJugador() {
        String nombre = "Pepa Perez";
        String nick = "Pepita95";
        String password = "passwordOK";

        assertTrue(aut.registrarJugador(nombre,nick,password));

        aut.iniciarSesion(nick,password);
        aut.eliminarCuenta();
    }
    @Test
    void registroCorrectoAdmin() {
        String nombre = "Admi Nistrador";
        String nick = "Admin Temporal";
        String password = "passwordOK";

        assertTrue(aut.registrarAdministrador(nombre, nick, password));

        aut.iniciarSesion(nick, password);
        aut.eliminarCuenta();
    }
    @Test
    void tipoCorrectoJugador() {
        String nombreJugador = "Jaime Rodriguez";
        String nickJugador = "GamerBoy777";
        String passwordJugador = "passwordOK";
        aut.registrarJugador(nombreJugador, nickJugador, passwordJugador);
        aut.iniciarSesion(nickJugador,passwordJugador);

        assertTrue(aut.esJugador());
        assertFalse(aut.esAdministrador());

        aut.eliminarCuenta();
    }
    @Test
    void tipoCorectoAdmin() {
        String nombreAdmin = "Guillermo Gonzalez";
        String nickAdmin = "Admin Temporal";
        String passwordAdmin = "passwordOK";
        aut.registrarAdministrador(nombreAdmin,nickAdmin,passwordAdmin);
        aut.iniciarSesion(nickAdmin,passwordAdmin);

        assertTrue(aut.esAdministrador());
        assertFalse(aut.esJugador());

        aut.eliminarCuenta();
    }
    @Test
    void registroNickYaExiste() {
        String nombre = "Luisa García";
        String nick = "wolfgirl";
        String password = "passwordOK";

        assertFalse(aut.registrarJugador(nombre,nick,password));

        aut.iniciarSesion(nick,password);
        aut.eliminarCuenta();
        }
    @Test
    void registroNickYaExisteAdmin() {
        String nombre = "Adelia Min";
        String nick = "admin";
        String password = "passwordOK";

        assertFalse(aut.registrarAdministrador(nombre,nick,password));

        aut.iniciarSesion(nick,password);
        aut.eliminarCuenta();
    }
    @Test
    void iniciarSesionCorrecto() {
        String nombre = "Carlos Fernandez";
        String nick = "F3rnSlicer";
        String password = "passwordOK1";
        aut.registrarJugador(nombre,nick,password);

        assertTrue(aut.iniciarSesion(nick,password));

        aut.eliminarCuenta();
        }

    @Test
    void iniciarSesionNoExisteUsuario() {
        String nombre = "Carlos Fernandez";
        String nick = "F3rnSlicer";
        String password = "passwordOK2";
        aut.registrarJugador(nombre,nick,password);

        assertFalse(aut.iniciarSesion("NoExiste04",password));

        aut.iniciarSesion(nick,password);
        aut.eliminarCuenta();
    }
    @Test
    void iniciarSesionContraseñaIncorrecta() {
        String nombre = "Carlos Fernandez";
        String nick = "F3rnSlicer";
        String password = "passwordOK";
        aut.registrarJugador(nombre,nick,password);

        assertFalse(aut.iniciarSesion(nick,"passwordERR"));

        aut.iniciarSesion(nick,password);
        aut.eliminarCuenta();
    }
    @Test
    void eliminarCuentaDefinitivamente() {
        String nombre = "Damian Velazquez";
        String nick = "ElCondenado00";
        String password = "passwordOK";
        aut.registrarJugador(nombre, nick, password);
        aut.iniciarSesion(nick, password);

        assertTrue(aut.eliminarCuenta());
        assertFalse(aut.eliminarCuenta());
    }

    @Test
    void iniciarSesionSiBloqueado() {
        String nombre = "Carlos Fernandez";
        String nick = "F3rnSlicery";
        String password = "passwordOK";
        aut.registrarJugador(nombre, nick, password);
        adm.bloquearUsuario(nick);

        assertFalse(aut.iniciarSesion(nick,password));

        adm.desbloquearUsuario(nick);

        assertTrue(aut.iniciarSesion(nick,password));

        aut.eliminarCuenta();

        aut.registrarJugador("","","passwordOOP");
    }

}
