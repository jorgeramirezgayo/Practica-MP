import model.habilidad.Don;
import model.habilidad.Talento;
import model.personaje.Licantropo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LicantropoTest {

    private Licantropo licantropo;

    @BeforeEach
    void setUp() {
        licantropo = new Licantropo("Fenrir", 4);
    }

    // ── Constructor ──────────────────────────────────────────────────────────

    @Test
    void constructor_datosValidos_creaCorrectamente() {
        assertEquals("Fenrir", licantropo.getNombre());
        assertEquals(4, licantropo.getPoder());
        assertEquals(0, licantropo.getRabia());
        assertEquals(5, licantropo.getSalud());
    }

    @Test
    void constructor_poderFueraDeLimite_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Licantropo("X", 0));
        assertThrows(IllegalArgumentException.class, () -> new Licantropo("X", 6));
    }

    // ── Rabia ────────────────────────────────────────────────────────────────

    @Test
    void setRabia_valorValido_actualizaCorrectamente() {
        licantropo.setRabia(2);
        assertEquals(2, licantropo.getRabia());
    }

    @Test
    void setRabia_valorNegativo_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> licantropo.setRabia(-1));
    }

    @Test
    void setRabia_valorSuperiorATres_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> licantropo.setRabia(4));
    }

    @Test
    void incrementarRabia_aumentaEnUno() {
        licantropo.setRabia(1);
        licantropo.incrementarRabia();
        assertEquals(2, licantropo.getRabia());
    }

    @Test
    void incrementarRabia_enMaximo_noSuperaElLimite() {
        licantropo.setRabia(3);
        licantropo.incrementarRabia();
        assertEquals(3, licantropo.getRabia()); // no supera 3
    }

    // ── prepararParaCombate ───────────────────────────────────────────────────

    @Test
    void prepararParaCombate_reiniciaSaludYRabia() {
        licantropo.setSalud(1);
        licantropo.setRabia(3);
        licantropo.prepararParaCombate();
        assertEquals(5, licantropo.getSalud());
        assertEquals(0, licantropo.getRabia());
    }

    // ── Habilidad especial ────────────────────────────────────────────────────

    @Test
    void setHabilidadEspecial_donValido_asignaCorrectamente() {
        Don don = new Don("Frenesí", 3, 1, 2);
        licantropo.setHabilidadEspecial(don);
        assertEquals(don, licantropo.getDon());
    }

    @Test
    void setHabilidadEspecial_talentoInvalido_lanzaExcepcion() {
        Talento talento = new Talento("Instinto", 2, 2);
        assertThrows(IllegalArgumentException.class, () -> licantropo.setHabilidadEspecial(talento));
    }
}
