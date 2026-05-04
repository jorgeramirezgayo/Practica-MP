package strategy;

import model.modificador.Modificador;
import model.personaje.Personaje;
import java.util.List;

public interface EstrategiaCalculo {
    int calcularPotencialAtaque(Personaje personaje, List<Modificador> modificadoresActivos);

    int calcularPotencialDefensa(Personaje personaje, List<Modificador> modificadoresActivos);
}
