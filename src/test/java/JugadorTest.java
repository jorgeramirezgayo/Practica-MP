import model.usuario.Jugador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class JugadorTest {

    private Jugador testPlayer;

    @BeforeEach
    void setUp() {
        testPlayer = new Jugador("Pepito Perez", "darkFlameDestroyer55", "password123");
    }

    @Test
    void passwordCorrecto() {
        // Limite inferior
        assertDoesNotThrow(() -> testPlayer.setPassword("password"));
        // Dentro de rango
        assertDoesNotThrow(() -> testPlayer.setPassword("password12"));
        // Limite superior
        assertDoesNotThrow(() -> testPlayer.setPassword("password1234"));
        // Fuera de rango (limite inferior)
        assertThrows(IllegalArgumentException.class, () -> testPlayer.setPassword("1234"));
        // Fuera de rango (limite superior)
        assertThrows(IllegalArgumentException.class, () -> testPlayer.setPassword("1234123412341234"));
    }

    @Test
    void inicializacionCorrecta() {
        assertEquals("Pepito Perez", testPlayer.getNombre());
        assertEquals("darkFlameDestroyer55", testPlayer.getNick());
        assertEquals("password123", testPlayer.getPassword());
        assertFalse(testPlayer.isBloqueado());
        assertNull(testPlayer.getPersonaje());
        assertEquals("Jugador: darkFlameDestroyer55 (Pepito Perez) [null]", testPlayer.toString());
        // El número de registro lo asigna GeneradorRegistro en UsuarioDAO
        assertNull(testPlayer.getNumeroRegistro());
    }

}
