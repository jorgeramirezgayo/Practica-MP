package strategy;

import model.habilidad.Disciplina;
import model.modificador.Modificador;
import model.personaje.Personaje;
import model.personaje.Vampiro;
import util.CalculadorCombate;
import java.util.List;

public class CalculoVampiro implements EstrategiaCalculo {

    @Override
    public int calcularPotencialAtaque(Personaje personaje, List<Modificador> modificadoresActivos) {
        Vampiro vampiro = (Vampiro) personaje;
        int potencial = vampiro.getPoder();

        Disciplina disciplina = vampiro.getDisciplina();
        if (disciplina != null && vampiro.getPuntosSangre() >= disciplina.getCosteSangre()) {
            potencial += disciplina.getValorAtaque();
            vampiro.consumirSangre(disciplina.getCosteSangre());
        }
        if (vampiro.getPuntosSangre() >= 5) {
            potencial += 2;
        }

        potencial += vampiro.getModificadorAtaqueArmas();
        if (vampiro.getArmaduraActiva() != null) {
            potencial += vampiro.getArmaduraActiva().getModificadorAtaque();
        }
        potencial += CalculadorCombate.calcularModificadorTotal(modificadoresActivos);

        return Math.max(potencial, 0);
    }

    @Override
    public int calcularPotencialDefensa(Personaje personaje, List<Modificador> modificadoresActivos) {
        Vampiro vampiro = (Vampiro) personaje;
        int potencial = vampiro.getPoder();

        Disciplina disciplina = vampiro.getDisciplina();
        if (disciplina != null && vampiro.getPuntosSangre() >= disciplina.getCosteSangre()) {
            potencial += disciplina.getValorDefensa();
        }

        potencial += vampiro.getModificadorDefensaArmas();
        if (vampiro.getArmaduraActiva() != null) {
            potencial += vampiro.getArmaduraActiva().getModificadorDefensa();
        }
        potencial += CalculadorCombate.calcularModificadorTotal(modificadoresActivos);

        return Math.max(potencial, 0);
    }
}
