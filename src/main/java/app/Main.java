package app;

import view.MenuPrincipal;
import util.DatabaseManager;

public class Main {
    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  SISTEMA DE COMBATE DE CRIATURAS FANTÁSTICAS");
        System.out.println("==============================================\n");

        // Verificar conexión a la base de datos
        DatabaseManager dbManager = DatabaseManager.getInstance();
        if (dbManager.getConnection() == null) {
            System.err.println("Error: No se pudo conectar a la base de datos.");
            System.err.println("Verifica que MySQL esté ejecutándose y que la base de datos 'criaturas_db' exista.");
            System.err.println("Ejecuta el script 'database.sql' para crear la base de datos.");
            return;
        }

        // Iniciar la aplicación
        MenuPrincipal menuPrincipal = new MenuPrincipal();
        menuPrincipal.mostrar();

        // Cerrar conexión al salir
        dbManager.closeConnection();
        System.out.println("\nConexión cerrada. ¡Hasta pronto!");
    }
}
