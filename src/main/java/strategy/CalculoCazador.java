package strategy;

import model.habilidad.Talento;
import model.modificador.Modificador;
import model.personaje.Cazador;
import model.personaje.Personaje;
import util.CalculadorCombate;

import java.util.List;

public class CalculoCazador implements EstrategiaCalculo {

    @Override
    public int calcularPotencialAtaque(Personaje personaje, List<Modificador> modificadoresActivos) {
        Cazador cazador = (Cazador) personaje;
        int potencial = cazador.getPoder();

        // La voluntad siempre suma al potencial
        int bonus = cazador.getVoluntad();
        Talento talento = cazador.getTalento();

        if (talento != null) {
            bonus += talento.getValorAtaque();
        }
        potencial += bonus;

        // Modificador de armas activas
        potencial += cazador.getModificadorAtaqueArmas();

        // Modificador de armadura activa (si tiene)
        if (cazador.getArmaduraActiva() != null) {
            potencial += cazador.getArmaduraActiva().getModificadorAtaque();
        }

        // Fortalezas y debilidades presentes
        potencial += CalculadorCombate.calcularModificadorTotal(modificadoresActivos);

        return Math.max(potencial, 0);
    }

    @Override
    public int calcularPotencialDefensa(Personaje personaje, List<Modificador> modificadoresActivos) {
        Cazador cazador = (Cazador) personaje;
        int potencial = cazador.getPoder();

        // La voluntad siempre suma al potencial
        int bonus = cazador.getVoluntad();
        Talento talento = cazador.getTalento();

        if (talento != null) {
            bonus += talento.getValorDefensa();
        }
        potencial += bonus;

        // Modificador de armas activas
        potencial += cazador.getModificadorDefensaArmas();

        // Modificador de armadura activa (si tiene)
        if (cazador.getArmaduraActiva() != null) {
            potencial += cazador.getArmaduraActiva().getModificadorDefensa();
        }

        // Fortalezas y debilidades presentes
        potencial += CalculadorCombate.calcularModificadorTotal(modificadoresActivos);

        return Math.max(potencial, 0);
    }
}
