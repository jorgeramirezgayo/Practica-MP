package factory;

import model.personaje.*;

public class PersonajeFactory {
    public enum TipoPersonaje {
        VAMPIRO, LICANTROPO, CAZADOR
    }

    public static Personaje crearPersonaje(TipoPersonaje tipo, String nombre, int poder, int edad) {
        return switch (tipo) {
            case VAMPIRO -> new Vampiro(nombre, poder, edad);
            case LICANTROPO -> new Licantropo(nombre, poder); // Inicializa Rabia a 0
            case CAZADOR -> new Cazador(nombre, poder); // Inicializa Voluntad a 3
            default -> throw new IllegalArgumentException("Tipo de personaje no válido");
        };
    }
}
