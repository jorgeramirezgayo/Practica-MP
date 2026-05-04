package view;

import controller.AutenticacionController;

public class MenuPrincipal {
    private AutenticacionController authController;
    private MenuJugador menuJugador;
    private MenuAdministrador menuAdministrador;

    public MenuPrincipal() {
        this.authController = new AutenticacionController();
        this.menuJugador = new MenuJugador(authController);
        this.menuAdministrador = new MenuAdministrador(authController);
    }

    public void mostrar() {
        boolean salir = false;

        while (!salir) {
            Consola.mostrarTitulo("SISTEMA DE COMBATE DE CRIATURAS");

            String[] opciones = {
                    "Iniciar sesión",
                    "Registrarse como jugador",
                    "Registrarse como administrador",
                    "Salir"
            };

            int opcion = Consola.mostrarMenuYElegir("MENÚ PRINCIPAL", opciones);

            switch (opcion) {
                case 1:
                    iniciarSesion();
                    break;
                case 2:
                    registrarJugador();
                    break;
                case 3:
                    registrarAdministrador();
                    break;
                case 4:
                    salir = true;
                    System.out.println("\n¡Hasta pronto!");
                    break;
            }
        }
    }

    private void iniciarSesion() {
        Consola.mostrarTitulo("INICIAR SESIÓN");

        String nick = Consola.leerTexto("Nick: ");
        String password = Consola.leerTexto("Contraseña: ");

        if (authController.iniciarSesion(nick, password)) {
            if (authController.esJugador()) {
                menuJugador.mostrar();
            } else if (authController.esAdministrador()) {
                menuAdministrador.mostrar();
            }
            authController.cerrarSesion();
        } else {
            Consola.pausar();
        }
    }

    private void registrarJugador() {
        Consola.mostrarTitulo("REGISTRO DE JUGADOR");

        String nombre = "";
        while (nombre.trim().isEmpty()) {
            nombre = Consola.leerTexto("Nombre: ");
            if (nombre.trim().isEmpty()) {
                System.out.println("El nombre no puede estar vacío.");
            }
        }

        String nick = "";
        while (nick.trim().isEmpty()) {
            nick = Consola.leerTexto("Nick: ");
            if (nick.trim().isEmpty()) {
                System.out.println("El nick no puede estar vacío.");
            }
        }

        String password = "";
        while (password.length() < 8 || password.length() > 12) {
            password = Consola.leerTexto("Contraseña (8-12 caracteres): ");
            if (password.length() < 8 || password.length() > 12) {
                System.out.println("La contraseña debe tener entre 8 y 12 caracteres.");
            }
        }

        authController.registrarJugador(nombre, nick, password);
        Consola.pausar();
    }

    private void registrarAdministrador() {
        Consola.mostrarTitulo("REGISTRO DE ADMINISTRADOR");

        String nombre = "";
        while (nombre.trim().isEmpty()) {
            nombre = Consola.leerTexto("Nombre: ");
            if (nombre.trim().isEmpty()) {
                System.out.println("El nombre no puede estar vacío.");
            }
        }

        String nick = "";
        while (nick.trim().isEmpty()) {
            nick = Consola.leerTexto("Nick: ");
            if (nick.trim().isEmpty()) {
                System.out.println("El nick no puede estar vacío.");
            }
        }

        String password = "";
        while (password.length() < 8 || password.length() > 12) {
            password = Consola.leerTexto("Contraseña (8-12 caracteres): ");
            if (password.length() < 8 || password.length() > 12) {
                System.out.println("La contraseña debe tener entre 8 y 12 caracteres.");
            }
        }

        authController.registrarAdministrador(nombre, nick, password);
        Consola.pausar();
    }
}
