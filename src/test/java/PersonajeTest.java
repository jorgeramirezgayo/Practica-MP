import model.esbirro.Demonio;
import model.esbirro.Ghoul;
import model.equipo.Arma;
import model.equipo.Armadura;
import model.enums.TipoArma;
import model.personaje.Cazador;
import model.personaje.Vampiro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PersonajeTest {

    private Vampiro vampiro;

    @BeforeEach
    void setUp() {
        vampiro = new Vampiro("Drácula", 3, 500);
    }

    // ── Oro ───────────────────────────────────────────────────────────────────

    @Test
    void setOro_valorValido_actualizaCorrectamente() {
        vampiro.setOro(100);
        assertEquals(100, vampiro.getOro());
    }

    @Test
    void setOro_valorNegativo_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> vampiro.setOro(-1));
    }

    @Test
    void agregarOro_aumentaCorrectamente() {
        vampiro.setOro(50);
        vampiro.agregarOro(30);
        assertEquals(80, vampiro.getOro());
    }

    @Test
    void quitarOro_cantidadValida_restaCorrectamente() {
        vampiro.setOro(100);
        vampiro.quitarOro(40);
        assertEquals(60, vampiro.getOro());
    }

    @Test
    void quitarOro_dejandoEnCero_esValido() {
        vampiro.setOro(50);
        vampiro.quitarOro(50);
        assertEquals(0, vampiro.getOro());
    }

    @Test
    void quitarOro_resultadoNegativo_lanzaExcepcion() {
        vampiro.setOro(10);
        assertThrows(IllegalArgumentException.class, () -> vampiro.quitarOro(11));
    }

    // ── Salud ─────────────────────────────────────────────────────────────────

    @Test
    void setSalud_valorValido_actualizaCorrectamente() {
        vampiro.setSalud(3);
        assertEquals(3, vampiro.getSalud());
    }

    @Test
    void setSalud_valorNegativo_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> vampiro.setSalud(-1));
    }

    @Test
    void setSalud_valorSuperiorACinco_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> vampiro.setSalud(6));
    }

    // ── Armas activas y modificadores ────────────────────────────────────────

    @Test
    void getModificadorAtaqueArmas_sinArmasActivas_devuelveCero() {
        assertEquals(0, vampiro.getModificadorAtaqueArmas());
    }

    @Test
    void getModificadorAtaqueArmas_conArmasActivas_sumaCorrectamente() {
        Arma espada = new Arma("Espada", 2, 1, TipoArma.UNA_MANO);
        Arma daga = new Arma("Daga", 1, 0, TipoArma.UNA_MANO);
        vampiro.setArmasActivas(List.of(espada, daga));
        assertEquals(3, vampiro.getModificadorAtaqueArmas()); // 2 + 1
    }

    @Test
    void getModificadorDefensaArmas_conArmadura_sumaCorrectamente() {
        Arma escudo = new Arma("Escudo", 1, 2, TipoArma.UNA_MANO);
        vampiro.setArmasActivas(List.of(escudo));
        Armadura armadura = new Armadura("Cota", 3, 0);
        vampiro.setArmaduraActiva(armadura);
        assertEquals(2, vampiro.getModificadorDefensaArmas()); // solo del arma
        assertEquals(3, vampiro.getArmaduraActiva().getModificadorDefensa()); // solo de armadura
    }

    // ── getSaludTotalEsbirros ─────────────────────────────────────────────────

    @Test
    void getSaludTotalEsbirros_sinEsbirros_devuelveCero() {
        assertEquals(0, vampiro.getSaludTotalEsbirros());
    }

    @Test
    void getSaludTotalEsbirros_conEsbirros_sumaCorrectamente() {
        Ghoul ghoul = new Ghoul("Igor", 3, 2);
        Demonio demonio = new Demonio("Asmodeo", 2, "Pacto");
        demonio.agregarEsbirro(new Ghoul("Siervo", 1, 1));
        vampiro.agregarEsbirro(ghoul);
        vampiro.agregarEsbirro(demonio);
        // 3 (ghoul) + 2 (demonio) + 1 (siervo del demonio) = 6
        assertEquals(6, vampiro.getSaludTotalEsbirros());
    }

    // ── clonarEstadoInicial ───────────────────────────────────────────────────

    @Test
    void clonarEstadoInicial_devuelveInstanciaDistintaConMismosDatos() {
        Cazador cazador = new Cazador("Van Helsing", 4);
        Cazador clon = (Cazador) cazador.clonarEstadoInicial();
        assertNotSame(cazador, clon);
        assertEquals(cazador.getNombre(), clon.getNombre());
        assertEquals(cazador.getPoder(), clon.getPoder());
    }
}
