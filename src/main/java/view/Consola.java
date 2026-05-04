package view;

import java.util.Scanner;

public class Consola {
    private static Scanner scanner = new Scanner(System.in);

    public static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    public static int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Error: Debes introducir un número válido.");
            }
        }
    }

    public static int leerEnteroEnRango(String mensaje, int min, int max) {
        while (true) {
            int valor = leerEntero(mensaje);
            if (valor >= min && valor <= max) {
                return valor;
            }
            System.out.println("Error: El valor debe estar entre " + min + " y " + max + ".");
        }
    }

    public static boolean confirmar(String mensaje) {
        System.out.print(mensaje + " (s/n): ");
        String respuesta = scanner.nextLine().trim().toLowerCase();
        return respuesta.equals("s") || respuesta.equals("si") || respuesta.equals("sí");
    }

    public static void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    public static void mostrarError(String mensaje) {
        System.err.println("ERROR: " + mensaje);
    }

    public static void limpiarPantalla() {
        // En sistemas Unix/Linux
        System.out.print("\033[H\033[2J");
        System.out.flush();

        // Alternativa simple: imprimir líneas en blanco
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }

    public static void pausar() {
        System.out.println("\nPresiona ENTER para continuar...");
        scanner.nextLine();
    }

    public static void mostrarTitulo(String titulo) {
        // Si el título es nulo o está vacío, no imprimas nada
        if (titulo == null || titulo.trim().isEmpty()) {
            return;
        }

        int longitud = titulo.length() + 4;
        String linea = "=".repeat(longitud);

        System.out.println("\n" + linea);
        System.out.println("  " + titulo);
        System.out.println(linea);
    }

    public static void mostrarMenu(String[] opciones) {
        System.out.println();
        for (int i = 0; i < opciones.length; i++) {
            System.out.println((i + 1) + ". " + opciones[i]);
        }
    }

    public static int mostrarMenuYElegir(String titulo, String[] opciones) {
        mostrarTitulo(titulo);
        mostrarMenu(opciones);
        return leerEnteroEnRango("Elige una opción: ", 1, opciones.length);
    }

    public static void cerrarScanner() {
        scanner.close();
    }
}
