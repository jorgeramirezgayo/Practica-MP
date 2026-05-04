import model.esbirro.Demonio;
import model.esbirro.EsbirroHumano;
import model.esbirro.Ghoul;
import model.habilidad.Disciplina;
import model.habilidad.Don;
import model.personaje.Vampiro;
import model.enums.Lealtad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VampiroTest {

    private Vampiro vampiro;

    @BeforeEach
    void setUp() {
        vampiro = new Vampiro("Drácula", 3, 500);
    }

    // ── Constructor ──────────────────────────────────────────────────────────

    @Test
    void constructor_datosValidos_creaCorrectamente() {
        assertEquals("Drácula", vampiro.getNombre());
        assertEquals(3, vampiro.getPoder());
        assertEquals(500, vampiro.getEdad());
        assertEquals(0, vampiro.getPuntosSangre());
        assertEquals(5, vampiro.getSalud());
    }

    @Test
    void constructor_poderFueraDeLimite_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Vampiro("X", 0, 100));
        assertThrows(IllegalArgumentException.class, () -> new Vampiro("X", 6, 100));
    }

    // ── Puntos de sangre ─────────────────────────────────────────────────────

    @Test
    void setPuntosSangre_valorValido_actualizaCorrectamente() {
        vampiro.setPuntosSangre(5);
        assertEquals(5, vampiro.getPuntosSangre());
    }

    @Test
    void setPuntosSangre_valorNegativo_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> vampiro.setPuntosSangre(-1));
    }

    @Test
    void setPuntosSangre_valorSuperiorADiez_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> vampiro.setPuntosSangre(11));
    }

    @Test
    void consumirSangre_cantidadValida_restaCorrecto() {
        vampiro.setPuntosSangre(8);
        vampiro.consumirSangre(3);
        assertEquals(5, vampiro.getPuntosSangre());
    }

    @Test
    void recuperarSangre_noSuperaElMaximo() {
        vampiro.setPuntosSangre(8);
        vampiro.recuperarSangre(5);
        assertEquals(10, vampiro.getPuntosSangre()); // tope en 10
    }

    // ── prepararParaCombate ───────────────────────────────────────────────────

    @Test
    void prepararParaCombate_reiniciaSaludYSangre() {
        vampiro.setSalud(2);
        vampiro.setPuntosSangre(3);
        vampiro.prepararParaCombate();
        assertEquals(5, vampiro.getSalud());
        assertEquals(10, vampiro.getPuntosSangre());
    }

    // ── Habilidad especial ────────────────────────────────────────────────────

    @Test
    void setHabilidadEspecial_disciplinaValida_asignaCorrectamente() {
        Disciplina d = new Disciplina("Dominación", 2, 1, 2);
        vampiro.setHabilidadEspecial(d);
        assertEquals(d, vampiro.getDisciplina());
    }

    @Test
    void setHabilidadEspecial_donInvalido_lanzaExcepcion() {
        Don don = new Don("Frenesí", 3, 1, 2);
        assertThrows(IllegalArgumentException.class, () -> vampiro.setHabilidadEspecial(don));
    }

    // ── Esbirros ──────────────────────────────────────────────────────────────

    @Test
    void agregarEsbirro_ghoul_seAnadeCorrecto() {
        Ghoul ghoul = new Ghoul("Igor", 2, 3);
        vampiro.agregarEsbirro(ghoul);
        assertEquals(1, vampiro.getEsbirros().size());
    }

    @Test
    void agregarEsbirro_humano_lanzaExcepcionReglaDeSangre() {
        EsbirroHumano humano = new EsbirroHumano("Van Helsing Jr.", 2, Lealtad.BAJA);
        assertThrows(IllegalArgumentException.class, () -> vampiro.agregarEsbirro(humano));
    }

    @Test
    void agregarEsbirro_demonio_seAnadeCorrecto() {
        Demonio demonio = new Demonio("Asmodeo", 3, "Pacto eterno");
        vampiro.agregarEsbirro(demonio);
        assertEquals(1, vampiro.getEsbirros().size());
    }
}
