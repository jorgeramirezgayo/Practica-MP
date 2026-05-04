package factory;

import model.esbirro.*;
import model.enums.Lealtad;

public class EsbirroFactory {
    public static Esbirro crearEsbirro(String tipo, String nombre, int salud, Object parametroExtra) {
        return switch (tipo.toUpperCase()) {
            case "HUMANO" -> new EsbirroHumano(nombre, salud, (Lealtad) parametroExtra);
            case "GHOUL" -> new Ghoul(nombre, salud, (Integer) parametroExtra);
            case "DEMONIO" -> new Demonio(nombre, salud, (String) parametroExtra); // descripción pacto
            default -> throw new IllegalArgumentException("Tipo de esbirro no válido");
        };
    }
}
