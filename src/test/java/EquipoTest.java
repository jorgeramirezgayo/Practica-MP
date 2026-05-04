import model.equipo.Arma;
import model.equipo.Armadura;
import model.enums.TipoArma;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EquipoTest {

    // ── Arma ──────────────────────────────────────────────────────────────────

    @Test
    void arma_datosValidos_unaMano_creaCorrectamente() {
        Arma arma = new Arma("Espada", 3, 1, TipoArma.UNA_MANO);
        assertEquals("Espada", arma.getNombre());
        assertEquals(3, arma.getModificadorAtaque());
        assertEquals(1, arma.getModificadorDefensa());
        assertEquals(TipoArma.UNA_MANO, arma.getTipo());
    }

    @Test
    void arma_datosValidos_dosManos_creaCorrectamente() {
        Arma arma = new Arma("Mandoble", 3, 0, TipoArma.DOS_MANOS);
        assertEquals(TipoArma.DOS_MANOS, arma.getTipo());
        assertEquals(0, arma.getModificadorDefensa()); // defensa puede ser 0
    }

    @Test
    void arma_ataqueInvalido_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Arma("X", 0, 0, TipoArma.UNA_MANO)); // ataque mínimo es 1
        assertThrows(IllegalArgumentException.class,
                () -> new Arma("X", 4, 0, TipoArma.UNA_MANO)); // ataque máximo es 3
    }

    @Test
    void arma_defensaInvalida_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Arma("X", 1, -1, TipoArma.UNA_MANO)); // defensa mínima es 0
        assertThrows(IllegalArgumentException.class,
                () -> new Arma("X", 1, 4, TipoArma.UNA_MANO)); // defensa máxima es 3
    }

    @Test
    void arma_setModificadorAtaque_fueraDeLimite_lanzaExcepcion() {
        Arma arma = new Arma("Espada", 2, 0, TipoArma.UNA_MANO);
        assertThrows(IllegalArgumentException.class, () -> arma.setModificadorAtaque(0));
        assertThrows(IllegalArgumentException.class, () -> arma.setModificadorAtaque(4));
    }

    // ── Armadura ──────────────────────────────────────────────────────────────

    @Test
    void armadura_datosValidos_creaCorrectamente() {
        Armadura armadura = new Armadura("Cota de malla", 3, 1);
        assertEquals("Cota de malla", armadura.getNombre());
        assertEquals(3, armadura.getModificadorDefensa());
        assertEquals(1, armadura.getModificadorAtaque());
    }

    @Test
    void armadura_sinBonusAtaque_creaCorrectamente() {
        Armadura armadura = new Armadura("Escudo", 2, 0);
        assertEquals(0, armadura.getModificadorAtaque()); // ataque puede ser 0
    }

    @Test
    void armadura_defensaInvalida_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Armadura("X", 0, 0)); // defensa mínima es 1
        assertThrows(IllegalArgumentException.class,
                () -> new Armadura("X", 4, 0)); // defensa máxima es 3
    }

    @Test
    void armadura_ataqueInvalido_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Armadura("X", 1, -1)); // ataque mínimo es 0
        assertThrows(IllegalArgumentException.class,
                () -> new Armadura("X", 1, 4)); // ataque máximo es 3
    }
}
