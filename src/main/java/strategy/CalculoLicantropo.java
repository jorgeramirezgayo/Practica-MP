package strategy;

import model.habilidad.Don;
import model.modificador.Modificador;
import model.personaje.Licantropo;
import model.personaje.Personaje;
import util.CalculadorCombate;

import java.util.List;

public class CalculoLicantropo implements EstrategiaCalculo {

    @Override
    public int calcularPotencialAtaque(Personaje personaje, List<Modificador> modificadoresActivos) {
        Licantropo licantropo = (Licantropo) personaje;
        int potencial = licantropo.getPoder();

        // La rabia siempre suma al potencial
        int bonus = licantropo.getRabia();
        Don don = licantropo.getDon();

        // Solo usa el don si tiene la rabia mínima necesaria
        if (don != null && licantropo.getRabia() >= don.getRabiaMinima()) {
            bonus += don.getValorAtaque();
        }
        potencial += bonus;

        // Modificador de armas activas
        potencial += licantropo.getModificadorAtaqueArmas();

        // Modificador de armadura activa (si tiene)
        if (licantropo.getArmaduraActiva() != null) {
            potencial += licantropo.getArmaduraActiva().getModificadorAtaque();
        }

        // Fortalezas y debilidades presentes
        potencial += CalculadorCombate.calcularModificadorTotal(modificadoresActivos);

        return Math.max(potencial, 0);
    }

    @Override
    public int calcularPotencialDefensa(Personaje personaje, List<Modificador> modificadoresActivos) {
        Licantropo licantropo = (Licantropo) personaje;
        int potencial = licantropo.getPoder();

        // La rabia siempre suma al potencial
        int bonus = licantropo.getRabia();
        Don don = licantropo.getDon();

        // Solo usa el don si tiene la rabia mínima necesaria
        if (don != null && licantropo.getRabia() >= don.getRabiaMinima()) {
            bonus += don.getValorDefensa();
        }
        potencial += bonus;

        // Modificador de armas activas
        potencial += licantropo.getModificadorDefensaArmas();

        // Modificador de armadura activa (si tiene)
        if (licantropo.getArmaduraActiva() != null) {
            potencial += licantropo.getArmaduraActiva().getModificadorDefensa();
        }

        // Fortalezas y debilidades presentes
        potencial += CalculadorCombate.calcularModificadorTotal(modificadoresActivos);

        return Math.max(potencial, 0);
    }
}
