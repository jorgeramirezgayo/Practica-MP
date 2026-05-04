package view;

import controller.*;
import dao.CombateDAO;
import model.combate.Desafio;
import model.combate.ResultadoCombate;
import model.equipo.Arma;
import model.equipo.Armadura;
import model.personaje.Personaje;
import model.usuario.Jugador;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.sql.SQLException;

public class MenuJugador {
    private AutenticacionController authController;
    private PersonajeController personajeController;
    private DesafioController desafioController;
    private CombateController combateController;

    public MenuJugador(AutenticacionController authController) {
        this.authController = authController;
        this.personajeController = new PersonajeController();
        this.desafioController = new DesafioController();
        this.combateController = new CombateController();
    }

    public void mostrar() {
        Jugador jugador = authController.getJugadorActual();
        Personaje personaje = personajeController.cargarPersonaje(jugador.getId());
        jugador.setPersonaje(personaje);

        mostrarCombatesPendientesDeVer(jugador);

        boolean salir = false;

        while (!salir) {
            // 1. Verificamos si hay un desafío pendiente.
            // El estado debe ser 'PUBLICADO' (el que ya validó el admin)
            Desafio desafioPendiente = desafioController.obtenerDesafioPendiente(jugador.getId());

            if (desafioPendiente != null) {
                // BLOQUEO: Si hay desafío, entramos aquí y NO salimos hasta que se resuelva
                gestionarDesafioPendiente(jugador, desafioPendiente);

                // Tras gestionar, recargamos el personaje por si ha ganado/perdido oro o salud
                personaje = personajeController.cargarPersonaje(jugador.getId());
                jugador.setPersonaje(personaje);

                continue; // Vuelve al inicio del while para comprobar si hay MÁS desafíos
            }

            // 2. SOLO SI NO HAY DESAFÍOS, mostramos el menú normal
            Consola.mostrarTitulo("MENÚ JUGADOR - " + jugador.getNick());

            if (personaje != null) {
                System.out.println("Personaje: " + personaje.getNombre() + " (" + personaje.getTipo() + ")");
                System.out.println("Oro: " + personaje.getOro());
            }

            String[] opciones = {
                    "Registrar personaje",
                    "Ver mi personaje",
                    "Gestionar equipo",
                    "Desafiar a otro jugador",
                    "Consultar historial de combates",
                    "Ver ranking global",
                    "Dar de baja personaje",
                    "Dar de baja cuenta",
                    "Cerrar sesión"
            };

            int opcion = Consola.mostrarMenuYElegir("", opciones);

            switch (opcion) {
                case 1:
                    registrarPersonaje(jugador);
                    break;
                case 2:
                    verPersonaje(jugador);
                    break;
                case 3:
                    gestionarEquipo(jugador);
                    break;
                case 4:
                    desafiarJugador(jugador);
                    break;
                case 5:
                    consultarHistorial(jugador);
                    break;
                case 6:
                    verRanking();
                    break;
                case 7:
                    darDeBajaPersonaje(jugador);
                    break;
                case 8:
                    if (darDeBajaCuenta()) {
                        salir = true;
                    }
                    break;
                case 9:
                    salir = true;
                    break;
            }
        }
    }

    private void gestionarDesafioPendiente(Jugador jugador, Desafio desafio) {
        Consola.mostrarTitulo("¡TIENES UN DESAFÍO PENDIENTE!");

        try {
            Jugador desafiante = (Jugador) new dao.UsuarioDAO().obtenerPorId(desafio.getIdJugadorDesafiante());
            System.out.println("Desafiante: " + desafiante.getNick());
            System.out.println("Oro apostado: " + desafio.getOroApostado());
            System.out.println("\nSi rechazas, pagarás el 10% del oro apostado (" +
                    (int) Math.ceil(desafio.getOroApostado() * 0.1) + " oro).");
        } catch (Exception e) {
            System.err.println("Error al cargar información del desafío.");
        }

        String[] opciones = { "Aceptar desafío", "Rechazar desafío" };
        int opcion = Consola.mostrarMenuYElegir("", opciones);

        if (opcion == 1) {
            // Permitir cambiar equipo antes del combate
            if (Consola.confirmar("¿Quieres cambiar tu equipo antes del combate?")) {
                gestionarEquipo(jugador);
            }

            if (desafioController.aceptarDesafio(jugador, desafio)) {
                // Recargar personaje después del combate
                jugador.setPersonaje(personajeController.cargarPersonaje(jugador.getId()));
            }
        } else {
            desafioController.rechazarDesafio(jugador, desafio);
            jugador.setPersonaje(personajeController.cargarPersonaje(jugador.getId()));
        }

        Consola.pausar();
    }

    private void registrarPersonaje(Jugador jugador) {
        if (jugador.getPersonaje() != null) {
            System.out.println("Ya tienes un personaje registrado.");
            Consola.pausar();
            return;
        }

        Consola.mostrarTitulo("REGISTRAR PERSONAJE");

        String[] tipos = { "Vampiro", "Licántropo", "Cazador" };
        int tipoOpcion = Consola.mostrarMenuYElegir("Elige el tipo de personaje", tipos);
        String tipo = tipos[tipoOpcion - 1];

        String nombre = Consola.leerTexto("Nombre del personaje: ");
        int poder = Consola.leerEnteroEnRango("Poder (1-5): ", 1, 5);

        Integer edad = null;
        if (tipo.equals("Vampiro")) {
            edad = Consola.leerEntero("Edad del vampiro: ");
        }

        if (personajeController.crearPersonaje(jugador, tipo, nombre, poder, edad)) {
            jugador.setPersonaje(personajeController.cargarPersonaje(jugador.getId()));
        }

        Consola.pausar();
    }

    private void verPersonaje(Jugador jugador) {
        if (jugador.getPersonaje() == null) {
            System.out.println("No tienes ningún personaje.");
            Consola.pausar();
            return;
        }

        personajeController.mostrarEstadisticas(jugador.getPersonaje());
        Consola.pausar();
    }

    private void gestionarEquipo(Jugador jugador) {
        if (jugador.getPersonaje() == null) {
            System.out.println("No tienes ningún personaje.");
            Consola.pausar();
            return;
        }

        Personaje personaje = jugador.getPersonaje();

        while (true) {
            Consola.mostrarTitulo("GESTIONAR EQUIPO");

            String[] opciones = {
                    "Activar armas",
                    "Activar armadura",
                    "Volver"
            };

            int opcion = Consola.mostrarMenuYElegir("", opciones);

            switch (opcion) {
                case 1:
                    activarArmas(personaje);
                    break;
                case 2:
                    activarArmadura(personaje);
                    break;
                case 3:
                    return;
            }
        }
    }

    private void activarArmas(Personaje personaje) {
        if (personaje.getArmas().isEmpty()) {
            System.out.println("No tienes armas disponibles.");
            Consola.pausar();
            return;
        }

        System.out.println("\nArmas disponibles:");

        if (personaje.getArmas().isEmpty()) {
            System.out.println("  Ninguna");
        } else {
            System.out.println("0. Ninguna");
            for (int i = 0; i < personaje.getArmas().size(); i++) {

                Arma arma = personaje.getArmas().get(i);

                String activa = personaje.getArmasActivas().contains(arma)
                        ? " [ACTIVA]"
                        : "";

                System.out.println((i + 1) + ". " + arma + activa);
            }
        }

        System.out.println("\nPuedes activar máximo 2 armas de 1 mano, o 1 arma de 2 manos.");
        System.out.println("Introduce los números separados por comas (ej: 1,2):");

        String input = Consola.leerTexto("Armas a activar: ");
        String[] partes = input.split(",");

        List<Integer> indices = new ArrayList<>();
        try {
            for (String parte : partes) {
                indices.add(Integer.parseInt(parte.trim()) - 1);
            }
            personajeController.activarArmas(personaje, indices);
        } catch (NumberFormatException e) {
            System.out.println("Error: formato inválido.");
        }

        Consola.pausar();
    }

    private void activarArmadura(Personaje personaje) {
        if (personaje.getArmaduras().isEmpty()) {
            System.out.println("No tienes armaduras disponibles.");
            Consola.pausar();
            return;
        }

        System.out.println("\nArmaduras disponibles:");

        if (personaje.getArmaduras().isEmpty()) {
            System.out.println("  Ninguna");
        } else {
            System.out.println("0. Ninguna.");
            for (int i = 0; i < personaje.getArmaduras().size(); i++) {
                Armadura armadura = personaje.getArmaduras().get(i);

                // Comprobamos si es la armadura activa
                String activa = armadura == personaje.getArmaduraActiva() ? " [ACTIVA]" : "";

                System.out.println((i + 1) + ". " + armadura + activa);
            }
        }

        int opcion = Consola.leerEnteroEnRango(
                "Elige armadura: ",
                0,
                personaje.getArmaduras().size());

        // Convertimos a índice (-1 = quitar)
        int indice = opcion - 1;

        personajeController.activarArmadura(personaje, indice);
        Consola.pausar();
    }

    private void desafiarJugador(Jugador jugador) {
        if (jugador.getPersonaje() == null) {
            System.out.println("Necesitas un personaje para desafiar.");
            Consola.pausar();
            return;
        }

        Consola.mostrarTitulo("DESAFIAR JUGADOR");

        String nickDesafiado = Consola.leerTexto("Nick del jugador a desafiar: ");
        int oroApostado = Consola.leerEntero("Cantidad de oro a apostar: ");

        desafioController.crearDesafio(jugador, nickDesafiado, oroApostado);
        Consola.pausar();
    }

    private void consultarHistorial(Jugador jugador) {
        Consola.mostrarTitulo("HISTORIAL DE COMBATES");

        List<ResultadoCombate> combates = combateController.obtenerCombatesDeJugador(jugador.getId());

        if (combates == null || combates.isEmpty()) {
            System.out.println("No has participado en ningún combate.");
        } else {
            int oroGanado = combateController.calcularOroGanado(jugador.getId());
            int oroPerdido = combateController.calcularOroPerdido(jugador.getId());

            System.out.println("\nOro ganado total: " + oroGanado);
            System.out.println("Oro perdido total: " + oroPerdido);
            System.out.println("Balance: " + (oroGanado - oroPerdido));

            System.out.println("\nÚltimos combates:");

            for (ResultadoCombate combate : combates) {
                System.out.println("  " + combateController.construirResumenCombate(combate));
            }
        }

        Consola.pausar();
    }

    private void verRanking() {
        Consola.mostrarTitulo("RANKING GLOBAL");
        personajeController.mostrarRanking();
        Consola.pausar();
    }

    private void darDeBajaPersonaje(Jugador jugador) {
        if (jugador.getPersonaje() == null) {
            System.out.println("No tienes ningún personaje.");
            Consola.pausar();
            return;
        }

        if (Consola.confirmar("¿Estás seguro de que quieres eliminar tu personaje?")) {
            personajeController.eliminarPersonaje(jugador);
        }

        Consola.pausar();
    }

    private boolean darDeBajaCuenta() {
        if (Consola.confirmar("¿Estás seguro de que quieres eliminar tu cuenta?")) {
            return authController.eliminarCuenta();
        }
        return false;
    }

    private void mostrarCombatesPendientesDeVer(Jugador jugador) {
        List<ResultadoCombate> combates = combateController.obtenerCombatesDeJugador(jugador.getId());

        if (combates == null || combates.isEmpty()) {
            return;
        }

        List<ResultadoCombate> pendientes = combates.stream()
                .filter(rc -> {
                    if (rc.getIdJugadorDesafiante() == jugador.getId()) {
                        return !rc.isVistoPorDesafiante();
                    } else if (rc.getIdJugadorDesafiado() == jugador.getId()) {
                        return !rc.isVistoPorDesafiado();
                    }
                    return false;
                })
                .collect(Collectors.toList());

        if (pendientes.isEmpty()) {
            return;
        }

        Consola.mostrarTitulo("¡TIENES RESULTADOS DE COMBATES PENDIENTES DE VER!");

        for (ResultadoCombate rc : pendientes) {
            String nickDesafiante = obtenerNick(rc.getIdJugadorDesafiante());
            String nickDesafiado = obtenerNick(rc.getIdJugadorDesafiado());

            // Cargar personajes
            Personaje pDesafiante = null;
            Personaje pDesafiado = null;
            try {
                pDesafiante = personajeController.cargarPersonaje(rc.getIdJugadorDesafiante());
                pDesafiado = personajeController.cargarPersonaje(rc.getIdJugadorDesafiado());
            } catch (Exception e) {
                System.err.println("Error al cargar personajes: " + e.getMessage());
            }

            // Cargar desafío si queremos modificadores
            Desafio desafioCombate = null;
            try {
                desafioCombate = desafioController.obtenerDesafioPorId(rc.getIdDesafio());
            } catch (Exception e) {
                System.err.println("Error al cargar desafío #" + rc.getIdDesafio() + ": " + e.getMessage());
            }

            // Mostrar resultado completo si todo está disponible
            if (pDesafiante != null && pDesafiado != null && desafioCombate != null) {
                combateController.mostrarResultado(rc, desafioCombate, nickDesafiante, nickDesafiado, pDesafiante,
                        pDesafiado);
            } else {
                // Resumen básico si falta algo
                System.out.println("Detalles completos no disponibles (personajes o desafío no cargados).");
                System.out.println("Mantuvieron esbirros: " +
                        (rc.isDesafianteMantuvieronEsbirros() ? nickDesafiante + " sí" : nickDesafiante + " no") + " / "
                        +
                        (rc.isDesafiadoMantuvieronEsbirros() ? nickDesafiado + " sí" : nickDesafiado + " no"));
            }

            // Marcar como visto
            rc.marcarComoVisto(jugador.getId());
            try {
                new CombateDAO().marcarComoVisto(rc.getId(), jugador.getId());
            } catch (SQLException e) {
                System.err.println("Error al marcar como visto: " + e.getMessage());
            }
        }

        Consola.pausar();
    }

    private String obtenerNick(int idJugador) {
        try {
            Jugador j = (Jugador) new dao.UsuarioDAO().obtenerPorId(idJugador);
            return j != null ? j.getNick() : "Jugador desconocido";
        } catch (Exception e) {
            return "Jugador desconocido";
        }
    }
}
