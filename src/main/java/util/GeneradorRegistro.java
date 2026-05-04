package util;

import java.util.Random;

public class GeneradorRegistro {
    private static final Random random = new Random();

    /**
     * Genera un número de registro único con formato LNNLL
     * donde L es una letra mayúscula y N es un dígito
     */
    public static String generar() {
        StringBuilder registro = new StringBuilder();
        
        // Primera letra
        registro.append(generarLetra());
        
        // Dos números
        registro.append(random.nextInt(10));
        registro.append(random.nextInt(10));
        
        // Dos letras
        registro.append(generarLetra());
        registro.append(generarLetra());
        
        return registro.toString();
    }

    private static char generarLetra() {
        return (char) ('A' + random.nextInt(26));
    }

    /**
     * Valida que un número de registro tenga el formato correcto LNNLL
     */
    public static boolean validar(String registro) {
        if (registro == null || registro.length() != 5) {
            return false;
        }
        return registro.matches("[A-Z][0-9]{2}[A-Z]{2}");
    }
}
