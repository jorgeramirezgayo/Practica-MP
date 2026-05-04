package strategy;

import model.personaje.Cazador;
import model.personaje.Licantropo;
import model.personaje.Personaje;
import model.personaje.Vampiro;

public class StrategyFactory {
    public static EstrategiaCalculo obtener(Personaje personaje) {
        if (personaje instanceof Vampiro)
            return new CalculoVampiro();
        if (personaje instanceof Licantropo)
            return new CalculoLicantropo();
        if (personaje instanceof Cazador)
            return new CalculoCazador();
        throw new IllegalArgumentException("Tipo desconocido: " + personaje.getClass().getSimpleName());
    }
}
