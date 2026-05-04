import model.habilidad.Disciplina;
import model.habilidad.Don;
import model.habilidad.Talento;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HabilidadEspecialTest {

    // ── Disciplina ────────────────────────────────────────────────────────────

    @Test
    void disciplina_datosValidos_creaCorrectamente() {
        Disciplina d = new Disciplina("Dominación", 2, 1, 2);
        assertEquals("Dominación", d.getNombre());
        assertEquals(2, d.getValorAtaque());
        assertEquals(1, d.getValorDefensa());
        assertEquals(2, d.getCosteSangre());
    }

    @Test
    void disciplina_ataqueInvalido_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Disciplina("X", 0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Disciplina("X", 4, 1, 1));
    }

    @Test
    void disciplina_defensaInvalida_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Disciplina("X", 1, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Disciplina("X", 1, 4, 1));
    }

    @Test
    void disciplina_costeSangreInvalido_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Disciplina("X", 1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Disciplina("X", 1, 1, 4));
    }

    // ── Don ───────────────────────────────────────────────────────────────────

    @Test
    void don_datosValidos_creaCorrectamente() {
        Don don = new Don("Frenesí", 3, 2, 1);
        assertEquals("Frenesí", don.getNombre());
        assertEquals(3, don.getValorAtaque());
        assertEquals(2, don.getValorDefensa());
        assertEquals(1, don.getRabiaMinima());
    }

    @Test
    void don_rabiaMinimaInvalida_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Don("X", 1, 1, -1));
        assertThrows(IllegalArgumentException.class, () -> new Don("X", 1, 1, 4));
    }

    @Test
    void don_ataqueInvalido_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Don("X", 4, 1, 1));
    }

    // ── Talento ───────────────────────────────────────────────────────────────

    @Test
    void talento_datosValidos_creaCorrectamente() {
        Talento t = new Talento("Instinto", 2, 3);
        assertEquals("Instinto", t.getNombre());
        assertEquals(2, t.getValorAtaque());
        assertEquals(3, t.getValorDefensa());
    }

    @Test
    void talento_ataqueInvalido_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Talento("X", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Talento("X", 4, 1));
    }

    @Test
    void talento_defensaInvalida_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Talento("X", 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Talento("X", 1, 4));
    }
}
