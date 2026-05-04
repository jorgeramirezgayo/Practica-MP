package util;

import model.personaje.*;
import strategy.StrategyFactory;
import model.modificador.Modificador;
import model.enums.TipoModificador;
import java.util.Random;
import java.util.List;

public class CalculadorCombate {
    private static final Random random = new Random();

    public static int calcularModificadorTotal(List<Modificador> modificadoresActivos) {
        int total = 0;
        for (Modificador m : modificadoresActivos) {
            if (m.getTipo() == TipoModificador.FORTALEZA) {
                total += m.getValor();
            } else {
                total -= m.getValor();
            }
        }
        return total;
    }

    /**
     * Calcula el potencial de ataque de un personaje
     */
    public static int calcularPotencialAtaque(Personaje personaje, List<Modificador> modificadoresActivos) {
        return StrategyFactory.obtener(personaje)
                .calcularPotencialAtaque(personaje, modificadoresActivos);
    }

    /**
     * Calcula el potencial de defensa de un personaje
     */
    public static int calcularPotencialDefensa(Personaje personaje, List<Modificador> modificadoresActivos) {
        return StrategyFactory.obtener(personaje)
                .calcularPotencialDefensa(personaje, modificadoresActivos);
    }

    /**
     * Realiza una tirada de dados para ataque o defensa
     * Tira tantos dados como el potencial y cuenta los éxitos (5 o 6)
     */
    public static int tirarDados(int potencial) {
        int exitos = 0;
        for (int i = 0; i < potencial; i++) {
            int dado = random.nextInt(6) + 1; // 1-6
            if (dado >= 5) {
                exitos++;
            }
        }
        return exitos;
    }

    /**
     * Procesa el resultado de un ataque de vampiro
     */
    public static String procesarAtaqueVampiro(Vampiro vampiro, int exitosAtaque, int exitosDefensaRival) {
        // Si gana la ronda (más éxitos), recupera 4 puntos.
        if (exitosAtaque >= exitosDefensaRival) {
            vampiro.recuperarSangre(4);
            return vampiro.getNombre() + " recupera sangre (Sangre: " + vampiro.getPuntosSangre() + ")\n";
        }

        return "";
    }

    /**
     * Procesa cuando el Licántropo recibe daño
     */
    public static String procesarRabiaLicantropo(Licantropo licantropo, int exitosAtaque, int exitosDefensaRival,
            int saludEsbirrosPropiosAntes) {
        // Si el ataque del rival tiene éxito (>=) y no quedan esbirros, sube la rabia
        if (exitosAtaque >= exitosDefensaRival && saludEsbirrosPropiosAntes <= 0) {
            licantropo.incrementarRabia();
            return "Rabia de " + licantropo.getNombre() + " aumenta (Rabia: " + licantropo.getRabia() + ")\n";
        }

        return "";
    }

    /**
     * Procesa cuando el cazador recibe daño
     */
    public static String procesarVoluntadCazador(Cazador cazador, int exitosAtaque, int exitosDefensaRival,
            int saludEsbirrosPropiosAntes) {
        // Si el ataque del rival tiene éxito (>=) y no quedan esbirros, disminuye la
        // voluntad
        if (exitosAtaque >= exitosDefensaRival && saludEsbirrosPropiosAntes <= 0) {
            cazador.decrementarVoluntad();
            return "Voluntad de " + cazador.getNombre() + " disminuye (Voluntad: " + cazador.getVoluntad() + ")\n";
        }

        return "";
    }
}
