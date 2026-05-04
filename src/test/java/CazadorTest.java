import model.habilidad.Disciplina;
import model.habilidad.Talento;
import model.personaje.Cazador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CazadorTest {

    private Cazador cazador;

    @BeforeEach
    void setUp() {
        cazador = new Cazador("Van Helsing", 3);
    }

    // ── Constructor ──────────────────────────────────────────────────────────

    @Test
    void constructor_datosValidos_creaCorrectamente() {
        assertEquals("Van Helsing", cazador.getNombre());
        assertEquals(3, cazador.getPoder());
        assertEquals(3, cazador.getVoluntad()); // empieza en 3
        assertEquals(5, cazador.getSalud());
    }

    @Test
    void constructor_poderFueraDeLimite_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Cazador("X", 0));
        assertThrows(IllegalArgumentException.class, () -> new Cazador("X", 6));
    }

    // ── Voluntad ─────────────────────────────────────────────────────────────

    @Test
    void setVoluntad_valorValido_actualizaCorrectamente() {
        cazador.setVoluntad(1);
        assertEquals(1, cazador.getVoluntad());
    }

    @Test
    void setVoluntad_valorNegativo_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> cazador.setVoluntad(-1));
    }

    @Test
    void setVoluntad_valorSuperiorATres_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> cazador.setVoluntad(4));
    }

    @Test
    void decrementarVoluntad_disminuyeEnUno() {
        cazador.setVoluntad(2);
        cazador.decrementarVoluntad();
        assertEquals(1, cazador.getVoluntad());
    }

    @Test
    void decrementarVoluntad_enCero_noVaANegativo() {
        cazador.setVoluntad(0);
        cazador.decrementarVoluntad();
        assertEquals(0, cazador.getVoluntad()); // no baja de 0
    }

    // ── prepararParaCombate ───────────────────────────────────────────────────

    @Test
    void prepararParaCombate_reiniciaSaludYVoluntad() {
        cazador.setSalud(1);
        cazador.setVoluntad(0);
        cazador.prepararParaCombate();
        assertEquals(5, cazador.getSalud());
        assertEquals(3, cazador.getVoluntad());
    }

    // ── Habilidad especial ────────────────────────────────────────────────────

    @Test
    void setHabilidadEspecial_talentoValido_asignaCorrectamente() {
        Talento talento = new Talento("Instinto", 2, 2);
        cazador.setHabilidadEspecial(talento);
        assertEquals(talento, cazador.getTalento());
    }

    @Test
    void setHabilidadEspecial_disciplinaInvalida_lanzaExcepcion() {
        Disciplina disciplina = new Disciplina("Dominación", 2, 1, 2);
        assertThrows(IllegalArgumentException.class, () -> cazador.setHabilidadEspecial(disciplina));
    }
}
