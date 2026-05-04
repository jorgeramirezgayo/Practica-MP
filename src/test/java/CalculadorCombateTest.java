import util.CalculadorCombate;

import model.enums.TipoArma;
import model.enums.TipoModificador;
import model.equipo.Arma;
import model.equipo.Armadura;
import model.habilidad.Disciplina;
import model.habilidad.Don;
import model.habilidad.Talento;
import model.modificador.Modificador;
import model.personaje.Cazador;
import model.personaje.Licantropo;
import model.personaje.Vampiro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalculadorCombateTest {

    private Vampiro vampiro;
    private Licantropo licantropo;
    private Cazador cazador;

    @BeforeEach
    void setUp() {
        vampiro = new Vampiro("Drácula", 3, 500);
        vampiro.prepararParaCombate(); // salud=5, sangre=10

        licantropo = new Licantropo("Fenrir", 3);
        licantropo.prepararParaCombate(); // salud=5, rabia=0

        cazador = new Cazador("Van Helsing", 3);
        cazador.prepararParaCombate(); // salud=5, voluntad=3
    }

    // ── calcularModificadorTotal ──────────────────────────────────────────────

    @Test
    void calcularModificadorTotal_sinModificadores_devuelveCero() {
        assertEquals(0, CalculadorCombate.calcularModificadorTotal(List.of()));
    }

    @Test
    void calcularModificadorTotal_soloFortalezas_sumaPositiva() {
        List<Modificador> mods = List.of(
                new Modificador("Luna llena", 3, TipoModificador.FORTALEZA),
                new Modificador("Rabia ancestral", 2, TipoModificador.FORTALEZA));
        assertEquals(5, CalculadorCombate.calcularModificadorTotal(mods));
    }

    @Test
    void calcularModificadorTotal_soloDebilidades_sumaNegativa() {
        List<Modificador> mods = List.of(
                new Modificador("Luz solar", 4, TipoModificador.DEBILIDAD),
                new Modificador("Plata", 2, TipoModificador.DEBILIDAD));
        assertEquals(-6, CalculadorCombate.calcularModificadorTotal(mods));
    }

    @Test
    void calcularModificadorTotal_fortalezasYDebilidades_sumaNetaCorrecta() {
        List<Modificador> mods = List.of(
                new Modificador("Luna llena", 3, TipoModificador.FORTALEZA),
                new Modificador("Plata", 1, TipoModificador.DEBILIDAD));
        assertEquals(2, CalculadorCombate.calcularModificadorTotal(mods)); // 3 - 1
    }

    // ── calcularPotencialAtaque — Vampiro ─────────────────────────────────────

    @Test
    void calcularPotencialAtaque_vampiroSinHabilidadNiEquipo_devuelvePoder() {
        // Sin disciplina, sin armas, sin modificadores
        // sangre=10 >= 5, así que bonus +2
        // potencial = poder(3) + bonus_sangre(2) = 5
        int potencial = CalculadorCombate.calcularPotencialAtaque(vampiro, List.of());
        assertEquals(5, potencial);
    }

    @Test
    void calcularPotencialAtaque_vampiroConDisciplinaYSangreSuficiente_incluyeBonus() {
        Disciplina d = new Disciplina("Dominación", 2, 1, 2);
        vampiro.setHabilidadEspecial(d);
        vampiro.setPuntosSangre(10);

        // poder(3) + disciplina_ataque(2) + bonus_sangre_post_consumo (10-2=8 >= 5, +2)
        // = 7
        int potencial = CalculadorCombate.calcularPotencialAtaque(vampiro, List.of());
        assertEquals(7, potencial);
    }

    @Test
    void calcularPotencialAtaque_vampiroSinSangreSuficiente_noPuedaUsarDisciplina() {
        Disciplina d = new Disciplina("Dominación", 2, 1, 3);
        vampiro.setHabilidadEspecial(d);
        vampiro.setPuntosSangre(2); // menos que el coste (3)

        // No puede usar disciplina. sangre(2) < 5, sin bonus.
        // potencial = poder(3) = 3
        int potencial = CalculadorCombate.calcularPotencialAtaque(vampiro, List.of());
        assertEquals(3, potencial);
    }

    @Test
    void calcularPotencialAtaque_vampiroConSangreIgualACinco_recibeBonusDos() {
        vampiro.setPuntosSangre(5);
        // poder(3) + bonus_sangre(2) = 5
        int potencial = CalculadorCombate.calcularPotencialAtaque(vampiro, List.of());
        assertEquals(5, potencial);
    }

    @Test
    void calcularPotencialAtaque_vampiroConSangreMenorACinco_sinBonusSangre() {
        Disciplina d = new Disciplina("Dominación", 1, 1, 1);
        vampiro.setHabilidadEspecial(d);
        vampiro.setPuntosSangre(1); // consumirá 1, quedará 0 < 5

        // poder(3) + disciplina(1), post-consumo sangre=0 < 5, sin bonus
        int potencial = CalculadorCombate.calcularPotencialAtaque(vampiro, List.of());
        assertEquals(4, potencial);
    }

    @Test
    void calcularPotencialAtaque_vampiroConEquipo_sumaModificadoresEquipo() {
        vampiro.setPuntosSangre(3); // < 5, sin bonus sangre
        Arma espada = new Arma("Espada", 2, 0, TipoArma.UNA_MANO);
        vampiro.setArmasActivas(List.of(espada));

        // poder(3) + arma(2) = 5
        int potencial = CalculadorCombate.calcularPotencialAtaque(vampiro, List.of());
        assertEquals(5, potencial);
    }

    @Test
    void calcularPotencialAtaque_vampiroConModificadores_aplicaNetoDeMods() {
        vampiro.setPuntosSangre(3); // < 5, sin bonus sangre
        List<Modificador> mods = List.of(
                new Modificador("Oscuridad", 2, TipoModificador.FORTALEZA),
                new Modificador("Luz solar", 1, TipoModificador.DEBILIDAD));
        // poder(3) + neto_mods(+1) = 4
        int potencial = CalculadorCombate.calcularPotencialAtaque(vampiro, mods);
        assertEquals(4, potencial);
    }

    // ── calcularPotencialAtaque — Licántropo ──────────────────────────────────

    @Test
    void calcularPotencialAtaque_licantropoSinDonNiEquipo_poderMasRabia() {
        licantropo.setRabia(2);
        // poder(3) + rabia(2) = 5
        int potencial = CalculadorCombate.calcularPotencialAtaque(licantropo, List.of());
        assertEquals(5, potencial);
    }

    @Test
    void calcularPotencialAtaque_licantropoConDonYRabiaSuficiente_incluyeDon() {
        Don don = new Don("Frenesí", 3, 1, 2);
        licantropo.setHabilidadEspecial(don);
        licantropo.setRabia(2); // >= rabiaMinima(2)

        // poder(3) + rabia(2) + don_ataque(3) = 8
        int potencial = CalculadorCombate.calcularPotencialAtaque(licantropo, List.of());
        assertEquals(8, potencial);
    }

    @Test
    void calcularPotencialAtaque_licantropoConDonYRabiaInsuficiente_noUsaDon() {
        Don don = new Don("Frenesí", 3, 1, 3);
        licantropo.setHabilidadEspecial(don);
        licantropo.setRabia(1); // < rabiaMinima(3)

        // poder(3) + rabia(1) = 4 (sin don)
        int potencial = CalculadorCombate.calcularPotencialAtaque(licantropo, List.of());
        assertEquals(4, potencial);
    }

    // ── calcularPotencialAtaque — Cazador ─────────────────────────────────────

    @Test
    void calcularPotencialAtaque_cazadorSinTalentoNiEquipo_poderMasVoluntad() {
        // poder(3) + voluntad(3) = 6
        int potencial = CalculadorCombate.calcularPotencialAtaque(cazador, List.of());
        assertEquals(6, potencial);
    }

    @Test
    void calcularPotencialAtaque_cazadorConTalento_incluyeTalento() {
        Talento talento = new Talento("Instinto", 2, 1);
        cazador.setHabilidadEspecial(talento);
        cazador.setVoluntad(2);

        // poder(3) + voluntad(2) + talento(2) = 7
        int potencial = CalculadorCombate.calcularPotencialAtaque(cazador, List.of());
        assertEquals(7, potencial);
    }

    @Test
    void calcularPotencialAtaque_cazadorConVoluntadCero_sinBonusVoluntad() {
        cazador.setVoluntad(0);
        // poder(3) + voluntad(0) = 3
        int potencial = CalculadorCombate.calcularPotencialAtaque(cazador, List.of());
        assertEquals(3, potencial);
    }

    // ── calcularPotencialDefensa ──────────────────────────────────────────────

    @Test
    void calcularPotencialDefensa_vampiroConArmadura_sumaDefensaArmadura() {
        vampiro.setPuntosSangre(3); // < 5, sin bonus sangre
        Armadura armadura = new Armadura("Capa reforzada", 2, 0);
        vampiro.setArmaduraActiva(armadura);

        // poder(3) + armadura(2) = 5
        int potencial = CalculadorCombate.calcularPotencialDefensa(vampiro, List.of());
        assertEquals(5, potencial);
    }

    @Test
    void calcularPotencialDefensa_licantropoConRabiaYDon_sumaDefensaDon() {
        Don don = new Don("Piel de acero", 1, 3, 1);
        licantropo.setHabilidadEspecial(don);
        licantropo.setRabia(2);

        // poder(3) + rabia(2) + don_defensa(3) = 8
        int potencial = CalculadorCombate.calcularPotencialDefensa(licantropo, List.of());
        assertEquals(8, potencial);
    }

    @Test
    void calcularPotencialDefensa_resultadoNuncaEsNegativo() {
        cazador.setVoluntad(0);
        // Debilidad grande
        List<Modificador> mods = List.of(
                new Modificador("Maldición", 5, TipoModificador.DEBILIDAD));
        // poder(3) + voluntad(0) - debilidad(5) = -2 → clamp a 0
        int potencial = CalculadorCombate.calcularPotencialDefensa(cazador, mods);
        assertEquals(0, potencial);
    }

    // ── tirarDados ────────────────────────────────────────────────────────────

    @Test
    void tirarDados_potencialCero_siempreDevuelveCero() {
        assertEquals(0, CalculadorCombate.tirarDados(0));
    }

    @RepeatedTest(50)
    void tirarDados_resultadoSiempreEntreCeroYPotencial() {
        int potencial = 6;
        int exitos = CalculadorCombate.tirarDados(potencial);
        assertTrue(exitos >= 0 && exitos <= potencial,
                "Los éxitos deben estar entre 0 y el potencial, fue: " + exitos);
    }

    // ── procesarAtaqueVampiro ─────────────────────────────────────────────────

    @Test
    void procesarAtaqueVampiro_ataqueExitoso_recuperaSangre() {
        vampiro.setPuntosSangre(2);
        CalculadorCombate.procesarAtaqueVampiro(vampiro, 3, 1); // ataque > defensa
        assertEquals(6, vampiro.getPuntosSangre()); // 2 + 4
    }

    @Test
    void procesarAtaqueVampiro_ataqueExitoso_noSuperaMaximoDeSangre() {
        vampiro.setPuntosSangre(8);
        CalculadorCombate.procesarAtaqueVampiro(vampiro, 3, 1); // ataque > defensa
        assertEquals(10, vampiro.getPuntosSangre()); // tope en 10
    }

    @Test
    void procesarAtaqueVampiro_ataqueFallado_noRecuperaSangre() {
        vampiro.setPuntosSangre(2);
        CalculadorCombate.procesarAtaqueVampiro(vampiro, 1, 3); // ataque < defensa
        assertEquals(2, vampiro.getPuntosSangre()); // sin cambio
    }

    // ── procesarRabiaLicantropo ───────────────────────────────────────────────

    @Test
    void procesarRabiaLicantropo_recibeDanoSinEsbirros_aumentaRabia() {
        licantropo.setRabia(1);
        CalculadorCombate.procesarRabiaLicantropo(licantropo, 3, 1, 0); // rival ataca con éxito, sin esbirros
        assertEquals(2, licantropo.getRabia());
    }

    @Test
    void procesarRabiaLicantropo_recibeDanoConEsbirrosVivos_noAumentaRabia() {
        licantropo.setRabia(1);
        CalculadorCombate.procesarRabiaLicantropo(licantropo, 3, 1, 5); // hay esbirros vivos
        assertEquals(1, licantropo.getRabia()); // sin cambio
    }

    @Test
    void procesarRabiaLicantropo_rivalFalla_noAumentaRabia() {
        licantropo.setRabia(1);
        CalculadorCombate.procesarRabiaLicantropo(licantropo, 1, 3, 0); // rival no hace daño
        assertEquals(1, licantropo.getRabia()); // sin cambio
    }

    // ── procesarVoluntadCazador ───────────────────────────────────────────────

    @Test
    void procesarVoluntadCazador_recibeDanoSinEsbirros_disminuyeVoluntad() {
        cazador.setVoluntad(3);
        CalculadorCombate.procesarVoluntadCazador(cazador, 3, 1, 0);
        assertEquals(2, cazador.getVoluntad());
    }

    @Test
    void procesarVoluntadCazador_recibeDanoConEsbirrosVivos_noDisminuyeVoluntad() {
        cazador.setVoluntad(3);
        CalculadorCombate.procesarVoluntadCazador(cazador, 3, 1, 4); // hay esbirros
        assertEquals(3, cazador.getVoluntad()); // sin cambio
    }

    @Test
    void procesarVoluntadCazador_rivalFalla_noDisminuyeVoluntad() {
        cazador.setVoluntad(3);
        CalculadorCombate.procesarVoluntadCazador(cazador, 1, 3, 0);
        assertEquals(3, cazador.getVoluntad()); // sin cambio
    }
}
