import model.esbirro.Demonio;
import model.esbirro.EsbirroHumano;
import model.esbirro.Ghoul;
import model.enums.Lealtad;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EsbirroTest {

    // ── EsbirroHumano ─────────────────────────────────────────────────────────

    @Test
    void esbirroHumano_datosValidos_creaCorrectamente() {
        EsbirroHumano h = new EsbirroHumano("Renfield", 2, Lealtad.ALTA);
        assertEquals("Renfield", h.getNombre());
        assertEquals(2, h.getSalud());
        assertEquals(Lealtad.ALTA, h.getLealtad());
        assertEquals("Humano", h.getTipo());
    }

    @Test
    void esbirroHumano_saludInvalida_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new EsbirroHumano("X", 0, Lealtad.NORMAL)); // mínimo es 1 (0 sería muerto)
        assertThrows(IllegalArgumentException.class,
                () -> new EsbirroHumano("X", 4, Lealtad.NORMAL)); // máximo es 3
    }

    @Test
    void esbirroHumano_getSaludTotal_devuelveSoloSuSalud() {
        EsbirroHumano h = new EsbirroHumano("Renfield", 2, Lealtad.ALTA);
        assertEquals(2, h.getSaludTotal()); // hoja: no tiene esbirros propios
    }

    // ── Ghoul ─────────────────────────────────────────────────────────────────

    @Test
    void ghoul_datosValidos_creaCorrectamente() {
        Ghoul g = new Ghoul("Igor", 3, 4);
        assertEquals("Igor", g.getNombre());
        assertEquals(3, g.getSalud());
        assertEquals(4, g.getDependencia());
        assertEquals("Ghoul", g.getTipo());
    }

    @Test
    void ghoul_dependenciaInvalida_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Ghoul("X", 1, 0)); // mínimo 1
        assertThrows(IllegalArgumentException.class, () -> new Ghoul("X", 1, 6)); // máximo 5
    }

    @Test
    void ghoul_getSaludTotal_devuelveSoloSuSalud() {
        Ghoul g = new Ghoul("Igor", 3, 4);
        assertEquals(3, g.getSaludTotal());
    }

    // ── Demonio (Composite) ───────────────────────────────────────────────────

    @Test
    void demonio_sinEsbirros_getSaludTotalDevuelveSuSalud() {
        Demonio d = new Demonio("Asmodeo", 3, "Pacto eterno");
        assertEquals(3, d.getSaludTotal());
    }

    @Test
    void demonio_conEsbirrosHoja_getSaludTotalSumaCorrectamente() {
        Demonio d = new Demonio("Asmodeo", 3, "Pacto eterno");
        d.agregarEsbirro(new Ghoul("Igor", 2, 3));
        d.agregarEsbirro(new Ghoul("Boris", 1, 5));
        // 3 (demonio) + 2 (Igor) + 1 (Boris) = 6
        assertEquals(6, d.getSaludTotal());
    }

    @Test
    void demonio_conEsbirrosDemonioAnidados_getSaludTotalEsRecursivo() {
        Demonio hijo = new Demonio("Belcebú", 2, "Pacto menor");
        hijo.agregarEsbirro(new Ghoul("Siervo", 1, 2));

        Demonio padre = new Demonio("Asmodeo", 3, "Pacto eterno");
        padre.agregarEsbirro(hijo);
        padre.agregarEsbirro(new EsbirroHumano("Renfield", 2, Lealtad.BAJA));

        // 3 (padre) + 2 (hijo) + 1 (siervo del hijo) + 2 (Renfield) = 8
        assertEquals(8, padre.getSaludTotal());
    }

    @Test
    void demonio_saludInvalida_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Demonio("X", 4, "Pacto")); // máximo 3
    }
}
