package util;

public class Validador {

    /**
     * Valida que un valor esté en un rango
     */
    public static boolean validarRango(int valor, int min, int max) {
        return valor >= min && valor <= max;
    }

    /**
     * Valida que una cadena no sea nula ni vacía
     */
    public static boolean validarCadenaNoVacia(String cadena) {
        return cadena != null && !cadena.trim().isEmpty();
    }

    /**
     * Valida el formato de la contraseña (8-12 caracteres)
     */
    public static boolean validarPassword(String password) {
        return password != null && password.length() >= 8 && password.length() <= 12;
    }

    /**
     * Valida que un número no sea negativo
     */
    public static boolean validarNoNegativo(int valor) {
        return valor >= 0;
    }

    /**
     * Valida el formato del número de registro LNNLL
     */
    public static boolean validarNumeroRegistro(String registro) {
        return registro != null && registro.matches("[A-Z][0-9]{2}[A-Z]{2}");
    }
}
