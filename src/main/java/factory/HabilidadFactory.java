package factory;

import model.habilidad.*;

public class HabilidadFactory {
    public static HabilidadEspecial crearHabilidad(String tipo, String nombre, int atk, int def, int especial) {
        return switch (tipo.toUpperCase()) {
            case "DISCIPLINA" -> new Disciplina(nombre, atk, def, especial); // especial = coste sangre
            case "DON" -> new Don(nombre, atk, def, especial); // especial = rabia mínima
            case "TALENTO" -> new Talento(nombre, atk, def);
            default -> throw new IllegalArgumentException("Habilidad desconocida");
        };
    }
}
