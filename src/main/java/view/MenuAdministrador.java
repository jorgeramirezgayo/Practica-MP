package view;

import controller.*;
import model.combate.Desafio;
import model.modificador.Modificador;
import model.personaje.*;
import model.personaje.Vampiro;
import model.habilidad.HabilidadEspecial;
import model.equipo.Arma;
import model.equipo.Armadura;
import model.esbirro.Esbirro;
import model.usuario.Jugador;

import java.util.List;
import java.sql.SQLException;
import java.util.ArrayList;

public class MenuAdministrador {
    private AutenticacionController authController;
    private AdministradorController adminController;
    private DesafioController desafioController;
    private PersonajeController personajeController;

    public MenuAdministrador(AutenticacionController authController) {
        this.authController = authController;
        this.adminController = new AdministradorController();
        this.desafioController = new DesafioController();
        this.personajeController = new PersonajeController();
    }

    public void mostrar() {
        boolean salir = false;

        while (!salir) {
            Consola.mostrarTitulo("MENÚ ADMINISTRADOR");

            String[] opciones = {
                    "Validar desafíos pendientes",
                    "Gestionar jugadores",
                    "Editar personaje",
                    "Dar de baja cuenta",
                    "Cerrar sesión"
            };

            int opcion = Consola.mostrarMenuYElegir("", opciones);

            switch (opcion) {
                case 1:
                    validarDesafios();
                    break;
                case 2:
                    gestionarJugadores();
                    break;
                case 3:
                    editarPersonaje();
                    break;
                case 4:
                    if (darDeBajaCuenta()) {
                        salir = true;
                    }
                    break;
                case 5:
                    salir = true;
                    break;
            }
        }
    }

    private void validarDesafios() {
        Consola.mostrarTitulo("VALIDAR DESAFÍOS");

        List<Desafio> desafios = desafioController.obtenerDesafiosPendientesValidacion();

        if (desafios == null || desafios.isEmpty()) {
            System.out.println("No hay desafíos pendientes de validación.");
            Consola.pausar();
            return;
        }

        for (Desafio desafio : desafios) {
            try {
                dao.UsuarioDAO usuarioDAO = new dao.UsuarioDAO();
                Jugador desafiante = (Jugador) usuarioDAO.obtenerPorId(desafio.getIdJugadorDesafiante());
                Jugador desafiado = (Jugador) usuarioDAO.obtenerPorId(desafio.getIdJugadorDesafiado());

                System.out.println("\n--- Desafío #" + desafio.getId() + " ---");
                System.out.println("Desafiante: " + desafiante.getNick());
                System.out.println("Desafiado: " + desafiado.getNick());
                System.out.println("Oro apostado: " + desafio.getOroApostado());

                // Mostrar personajes
                dao.PersonajeDAO personajeDAO = new dao.PersonajeDAO();
                Personaje pDesafiante = personajeDAO.obtenerPorJugador(desafiante.getId());
                Personaje pDesafiado = personajeDAO.obtenerPorJugador(desafiado.getId());

                System.out.println("\n=== Personaje desafiante ===");
                personajeController.mostrarEstadisticas(pDesafiante);
                System.out.println("\n=== Personaje desafiado ===");
                personajeController.mostrarEstadisticas(pDesafiado);

                // =========================
                // MODIFICADORES DESAFIANTE
                // =========================
                desafio.getModificadoresDesafiante().clear();

                while (true) {

                    String inputDesafiante = Consola
                            .leerTexto("\nSelecciona modificadores del DESAFIANTE (ej: 1,3) o Enter para ninguno: ");

                    if (inputDesafiante.isBlank()) {
                        break;
                    }

                    try {
                        List<Modificador> disponibles = personajeDAO
                                .obtenerModificadoresPorJugador(desafio.getIdJugadorDesafiante());

                        int max = disponibles.size();

                        String[] partes = inputDesafiante.split(",");
                        List<Integer> indices = new ArrayList<>();

                        for (String parte : partes) {

                            int indice = Integer.parseInt(parte.trim()) - 1;

                            if (indice < 0 || indice >= max) {
                                throw new IllegalArgumentException();
                            }

                            indices.add(indice);
                        }

                        personajeController.activarModificadores(desafio, indices, true);
                        break;

                    } catch (NumberFormatException e) {
                        System.out.println("Formato inválido. Usa números separados por comas.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Número fuera de rango.");
                    } catch (SQLException e) {
                        System.out.println("Error al obtener modificadores.");
                        break; // aquí sí salimos porque es error técnico
                    }
                }

                // =========================
                // MODIFICADORES DESAFIADO
                // =========================
                desafio.getModificadoresDesafiado().clear();

                while (true) {

                    String inputDesafiado = Consola
                            .leerTexto("\nSelecciona modificadores del DESAFIADO (ej: 1,3) o Enter para ninguno: ");

                    if (inputDesafiado.isBlank()) {
                        break;
                    }

                    try {

                        List<Modificador> disponibles = personajeDAO
                                .obtenerModificadoresPorJugador(desafio.getIdJugadorDesafiado());

                        int max = disponibles.size();

                        String[] partes = inputDesafiado.split(",");
                        List<Integer> indices = new ArrayList<>();

                        for (String parte : partes) {

                            int indice = Integer.parseInt(parte.trim()) - 1;

                            if (indice < 0 || indice >= max) {
                                throw new IllegalArgumentException();
                            }

                            indices.add(indice);
                        }

                        personajeController.activarModificadores(desafio, indices, false);
                        break;

                    } catch (NumberFormatException e) {
                        System.out.println("Formato inválido. Usa números separados por comas.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Número fuera de rango.");
                    } catch (SQLException e) {
                        System.out.println("Error al obtener modificadores.");
                        break;
                    }
                }

                if (Consola.confirmar("\n¿Validar este desafío?")) {
                    dao.DesafioDAO desafioDAO = new dao.DesafioDAO();
                    desafioDAO.guardarModificadoresActivos(desafio);

                    desafioController.validarDesafio(desafio);

                    System.out.println("Desafío validado y publicado.");
                } else {
                    System.out.println("Desafío no validado.");
                }

            } catch (Exception e) {
                System.err.println("Error al procesar desafío: " + e.getMessage());
            }
        }

        Consola.pausar();
    }

    private void gestionarJugadores() {
        while (true) {
            Consola.mostrarTitulo("GESTIÓN DE JUGADORES");

            String[] opciones = {
                    "Listar todos los jugadores",
                    "Bloquear jugador",
                    "Desbloquear jugador",
                    "Volver"
            };

            int opcion = Consola.mostrarMenuYElegir("", opciones);

            switch (opcion) {
                case 1:
                    listarJugadores();
                    break;
                case 2:
                    bloquearJugador();
                    break;
                case 3:
                    desbloquearJugador();
                    break;
                case 4:
                    return;
            }
        }
    }

    private void listarJugadores() {
        Consola.mostrarTitulo("LISTA DE JUGADORES");

        List<Jugador> jugadores = adminController.listarJugadores();

        if (jugadores == null || jugadores.isEmpty()) {
            System.out.println("No hay jugadores registrados.");
        } else {
            for (Jugador j : jugadores) {
                String bloqueado = j.isBloqueado() ? " [BLOQUEADO]" : "";
                System.out.println("- " + j.getNick() + " (" + j.getNombre() + ") " +
                        j.getNumeroRegistro() + bloqueado);
            }
        }

        Consola.pausar();
    }

    private void bloquearJugador() {
        String nick = Consola.leerTexto("Nick del jugador a bloquear: ");
        adminController.bloquearUsuario(nick);
        Consola.pausar();
    }

    private void desbloquearJugador() {
        String nick = Consola.leerTexto("Nick del jugador a desbloquear: ");
        adminController.desbloquearUsuario(nick);
        Consola.pausar();
    }

    private void editarPersonaje() {
        Consola.mostrarTitulo("EDITAR PERSONAJE");

        String nick = Consola.leerTexto("Nick del jugador: ");
        Jugador jugador = null;

        try {
            jugador = (Jugador) new dao.UsuarioDAO().obtenerPorNick(nick);
        } catch (Exception e) {
            System.err.println("Error al obtener jugador por nick '" + nick + "': " + e.getMessage());
            Consola.pausar();
            return;
        }

        if (jugador == null) {
            System.out.println("No se encontró ningún jugador con el nick '" + nick + "'.");
            Consola.pausar();
            return;
        }

        Personaje personaje = personajeController.cargarPersonaje(jugador.getId());

        if (personaje == null) {
            System.out.println("Jugador no encontrado o no tiene personaje.");
            Consola.pausar();
            return;
        }

        boolean salir = false;
        while (!salir) {

            personajeController.mostrarEstadisticas(personaje);

            System.out.println("\n¿Qué deseas editar?");
            String[] opciones = {
                    "Cambiar nombre",
                    "Cambiar oro",
                    "Cambiar tipo",
                    "Cambiar poder",
                    "Cambiar salud",
                    "Cambiar edad (solo vampiros)",
                    "Cambiar habilidad especial",
                    "Gestionar armas",
                    "Gestionar armaduras",
                    "Gestionar esbirros",
                    "Gestionar modificadores",
                    "Volver"
            };

            int opcion = Consola.mostrarMenuYElegir("", opciones);

            try {
                switch (opcion) {
                    case 1:
                        String nuevoNombre = Consola.leerTexto("Nuevo nombre: ");
                        personaje.setNombre(nuevoNombre);
                        adminController.editarPersonaje(personaje);
                        System.out.println("Nombre cambiada correctamente.");
                        break;
                    case 2:
                        int nuevoOro = Consola.leerEntero("Nuevo oro: ");
                        if (nuevoOro >= 0) {
                            personaje.setOro(nuevoOro);
                            adminController.editarPersonaje(personaje);
                            System.out.println("Oro cambiada correctamente.");
                        }
                        break;
                    case 3:
                        // Tipo
                        cambiarTipoPersonaje(personaje);
                        // Recargamos el personaje
                        personaje = personajeController.cargarPersonaje(jugador.getId());
                        jugador.setPersonaje(personaje);

                        switch (personaje.getTipo()) {
                            case "Vampiro":
                                ((Vampiro) personaje).setPuntosSangre(10);
                                ((Vampiro) personaje).setEdad(500);
                                break;
                            case "Licántropo":
                                ((Licantropo) personaje).setRabia(0);
                                break;
                            case "Cazador":
                                ((Cazador) personaje).setVoluntad(3);
                                break;
                        }

                        adminController.editarPersonaje(personaje);
                        break;
                    case 4:
                        int nuevoPoder = Consola.leerEnteroEnRango("Nuevo poder (1-5): ", 1, 5);
                        personaje.setPoder(nuevoPoder);
                        adminController.editarPersonaje(personaje);
                        System.out.println("Poder cambiado correctamente.");
                        break;
                    case 5:
                        int nuevaSalud = Consola.leerEnteroEnRango("Nueva salud (0-5): ", 0, 5);
                        personaje.setSalud(nuevaSalud);
                        adminController.editarPersonaje(personaje);
                        System.out.println("Salud cambiada correctamente.");
                        break;
                    case 6:
                        // Edad
                        if (personaje.getTipo().equals("Vampiro")) {
                            int nuevaEdad = Consola.leerEntero("Nueva edad: ");
                            if (nuevaEdad > 0) {
                                ((Vampiro) personaje).setEdad(nuevaEdad);
                                adminController.editarPersonaje(personaje);
                                System.out.println("Edad cambiada correctamente.");
                            } else {
                                System.out.println("Introduzca una edad válida.");
                            }
                        } else {
                            System.out.println("Opción solo para Vampiros.");
                        }
                        break;
                    case 7:
                        // Habilidad especial
                        cambiarHabilidadEspecial(personaje);
                        break;
                    case 8:
                        // Gestionar armas
                        gestionarArmas(personaje);
                        break;
                    case 9:
                        // Gestionar armaduras
                        gestionarArmaduras(personaje);
                        break;
                    case 10:
                        // Gestionar esbirros
                        gestionarEsbirros(personaje);
                        break;
                    case 11:
                        // Gestionar modificadores
                        gestionarModificadores(personaje);
                        break;
                    case 12:
                        salir = true;
                        break;
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                Consola.pausar();
            }
        }

    }

    private void cambiarTipoPersonaje(Personaje personaje) throws SQLException {
        System.out.println("\nTipo actual: " + personaje.getTipo());

        String[] opciones = {
                "Vampiro",
                "Licántropo",
                "Cazador",
                "Volver"
        };

        int eleccion = Consola.mostrarMenuYElegir("Cambiar a:", opciones);
        if (eleccion == 0)
            return;

        String nuevoTipoStr;
        switch (eleccion) {
            case 1:
                nuevoTipoStr = "Vampiro";
                break;
            case 2:
                nuevoTipoStr = "Licántropo";
                break;
            case 3:
                nuevoTipoStr = "Cazador";
                break;
            default:
                return;
        }

        if (nuevoTipoStr.equals(personaje.getTipo())) {
            System.out.println("El personaje ya es de tipo " + nuevoTipoStr + ".");
            return;
        }

        if (!Consola.confirmar(
                "Cambiar el tipo eliminará la habilidad actual y ajustará esbirros/campos específicos. ¿Continuar?")) {
            return;
        }

        // 1. Resetear campos específicos del tipo anterior
        if (personaje instanceof Vampiro) {
            ((Vampiro) personaje).setPuntosSangre(0);
            ((Vampiro) personaje).setEdad(0);
        } else if (personaje instanceof Licantropo) {
            ((Licantropo) personaje).setRabia(0);
        } else if (personaje instanceof Cazador) {
            ((Cazador) personaje).setVoluntad(0);
        }

        // Inicializar campos del tipo nuevo
        switch (nuevoTipoStr) {
            case "VAMPIRO":
                if (!(personaje instanceof Vampiro)) {
                    ((Vampiro) personaje).setPuntosSangre(10);
                    ((Vampiro) personaje).setEdad(500);
                }
                break;

            case "LICÁNTROPO":
                if (!(personaje instanceof Licantropo)) {
                    ((Licantropo) personaje).setRabia(0);
                }
                break;

            case "CAZADOR":
                if (!(personaje instanceof Cazador)) {
                    ((Cazador) personaje).setVoluntad(3);
                }
                break;
        }

        // 2. Eliminar habilidad especial (si existe)
        if (personaje.getHabilidadEspecial() != null) {
            adminController.eliminarHabilidadPersonaje(personaje.getId());
            personaje.setHabilidadEspecial(null);
            System.out.println("Habilidad eliminada");
        }

        // 3. Manejar esbirros si nuevo tipo es Vampiro
        if ("Vampiro".equals(nuevoTipoStr)) {
            List<Esbirro> esbirros = personaje.getEsbirros();
            boolean hayHumanos = esbirros.stream().anyMatch(e -> "Humano".equals(e.getTipo()));

            if (hayHumanos) {
                System.out.println("Los vampiros no pueden tener esbirros humanos, se eliminarán automáticamente.");
                // Eliminar humanos de la lista en memoria
                esbirros.removeIf(e -> "Humano".equals(e.getTipo()));
                // Eliminar en BD
                adminController.eliminarEsbirrosHumanosDePersonaje(personaje.getId());
            }
        }

        // 4. Actualizar en base de datos el tipo
        adminController.actualizarTipoPersonaje(personaje.getId(), nuevoTipoStr);

        System.out.println("Tipo cambiado a " + nuevoTipoStr + ".");
    }

    private void cambiarHabilidadEspecial(Personaje personaje) throws SQLException {
        List<HabilidadEspecial> disponibles = adminController
                .obtenerHabilidadesDisponiblesPara(personaje.getTipo());
        if (disponibles.isEmpty()) {
            System.out.println("No hay habilidades disponibles para este tipo.");
            Consola.pausar();
            return;
        }
        System.out.println("\nHabilidades disponibles:");
        for (int i = 0; i < disponibles.size(); i++) {
            System.out.println((i + 1) + ". " + disponibles.get(i));
        }

        int indice = Consola.leerEnteroEnRango("Elige habilidad (0 para cancelar): ", 0,
                disponibles.size());
        if (indice == 0)
            return;

        HabilidadEspecial nuevaHabilidad = disponibles.get(indice - 1);
        adminController.cambiarHabilidad(personaje.getId(), nuevaHabilidad.getId());
        personaje.setHabilidadEspecial(nuevaHabilidad);
        System.out.println("Habilidad cambiada correctamente.");
    }

    private void gestionarArmas(Personaje personaje) throws SQLException {
        boolean salirArmas = false;
        while (!salirArmas) {
            System.out.println("\nArmas actuales:");
            List<Arma> armas = personaje.getArmas();
            if (!armas.isEmpty()) {
                for (int i = 0; i < armas.size(); i++) {
                    String activa = personaje.getArmasActivas().contains(armas.get(i)) ? " [ACTIVA]"
                            : "";
                    System.out.println("  " + (i + 1) + ". " + armas.get(i) + activa);
                }
            } else {
                System.out.println("El personaje no tiene armas.");
            }

            String[] ops = { "Agregar arma", "Quitar arma", "Cambiar activas", "Volver" };
            int op = Consola.mostrarMenuYElegir("", ops);

            switch (op) {
                case 1:
                    List<Arma> dispArmas = adminController
                            .obtenerArmasNoPoseidas(personaje.getId());
                    if (dispArmas.isEmpty()) {
                        System.out.println("No hay armas disponibles.");
                        break;
                    }
                    System.out.println("\nAgregar arma:");
                    System.out.println("0. Cancelar");
                    for (int i = 0; i < dispArmas.size(); i++) {
                        System.out.println((i + 1) + ". " + dispArmas.get(i));
                    }

                    int selA = Consola.leerEntero("Agregar: ");

                    if (selA == 0) {
                        break;
                    } else if (selA >= 1 && selA <= dispArmas.size()) {
                        Arma nuevaArma = dispArmas.get(selA - 1);
                        adminController.agregarArmaAPersonaje(personaje, nuevaArma);
                    } else {
                        System.out.println("Error: Índice de arma inválido.");
                    }

                    break;
                case 2:
                    if (armas.isEmpty()) {
                        System.out.println("No hay armas.");
                        break;
                    }

                    int selQ = Consola.leerEntero("Quitar: ");

                    if (selQ == 0) {
                        break;
                    } else if (selQ >= 1 && selQ <= personaje.getArmas().size()) {
                        Arma armaAEliminar = armas.get(selQ - 1);
                        adminController.eliminarArmaDePersonaje(personaje, armaAEliminar);
                    } else {
                        System.out.println("Error: Índice de arma inválido.");
                    }

                    break;
                case 3:
                    System.out.println("Introduce índices activos separados por coma (ej 1,2): ");
                    String input = Consola.leerTexto("");
                    List<Integer> indices = new ArrayList<>();
                    if (!input.isEmpty()) {
                        for (String s : input.split(",")) {
                            try {
                                indices.add(Integer.parseInt(s.trim()) - 1);
                            } catch (Exception ignored) {
                            }
                        }
                    }
                    personajeController.activarArmas(personaje, indices);
                    break;
                case 4:
                    salirArmas = true;
                    break;
            }
        }
    }

    private void gestionarArmaduras(Personaje personaje) throws SQLException {
        boolean salir = false;
        while (!salir) {
            System.out.println("\nArmaduras actuales:");
            List<Armadura> armaduras = personaje.getArmaduras();
            if (!armaduras.isEmpty()) {
                Armadura armaduraActiva = personaje.getArmaduraActiva();
                for (int i = 0; i < armaduras.size(); i++) {
                    Armadura armadura = armaduras.get(i);
                    String activa = (armaduraActiva != null &&
                            armadura.getId() == armaduraActiva.getId())
                                    ? " [ACTIVA]"
                                    : "";
                    System.out.println("  " + (i + 1) + ". " + armaduras.get(i) + activa);
                }
            } else {
                System.out.println("El personaje no tiene armaduras.");
            }

            String[] ops = { "Agregar armadura", "Quitar armadura", "Cambiar activa", "Volver" };
            int op = Consola.mostrarMenuYElegir("", ops);

            switch (op) {
                case 1:
                    List<Armadura> dispArmaduras = adminController
                            .obtenerArmadurasNoPoseidas(personaje.getId());
                    if (dispArmaduras.isEmpty()) {
                        System.out.println("No hay armaduras disponibles.");
                        break;
                    }
                    System.out.println("\nAgregar armadura:");
                    System.out.println("0. Cancelar");
                    for (int i = 0; i < dispArmaduras.size(); i++) {
                        System.out.println((i + 1) + ". " + dispArmaduras.get(i));
                    }

                    int selA = Consola.leerEntero("Agregar: ");

                    if (selA == 0) {
                        break;
                    } else if (selA >= 1 && selA <= dispArmaduras.size()) {
                        Armadura nuevaArmadura = dispArmaduras.get(selA - 1);
                        adminController.agregarArmaduraAPersonaje(personaje, nuevaArmadura);
                    } else {
                        System.out.println("Error: Índice de armadura inválido.");
                    }

                    break;
                case 2:
                    if (armaduras.isEmpty()) {
                        System.out.println("No hay armaduras.");
                        break;
                    }

                    int selQ = Consola.leerEntero("Quitar: ");

                    if (selQ == 0) {
                        break;
                    } else if (selQ >= 1 && selQ <= personaje.getArmaduras().size()) {
                        Armadura armaduraAEliminar = armaduras.get(selQ - 1);
                        adminController.eliminarArmaduraDePersonaje(personaje, armaduraAEliminar);
                    } else {
                        System.out.println("Error: Índice de arma inválido.");
                    }

                    break;
                case 3:
                    int opcion = Consola.leerEnteroEnRango(
                            "Elige armadura: ",
                            0,
                            personaje.getArmaduras().size());

                    // Convertimos a índice (-1 = quitar)
                    int indice = opcion - 1;

                    personajeController.activarArmadura(personaje, indice);
                    break;
                case 4:
                    salir = true;
                    break;
            }
        }
    }

    private void gestionarEsbirros(Personaje personaje) throws SQLException {
        boolean salir = false;
        while (!salir) {
            System.out.println("\nEsbirros actuales:");
            List<Esbirro> esbirros = personaje.getEsbirros();
            if (!esbirros.isEmpty()) {
                for (int i = 0; i < esbirros.size(); i++) {
                    System.out.println("  " + (i + 1) + ". " + esbirros.get(i));
                }
            } else {
                System.out.println("El personaje no tiene esbirros.");
            }

            String[] ops = { "Agregar esbirro", "Quitar esbirro", "Volver" };
            int op = Consola.mostrarMenuYElegir("", ops);

            switch (op) {
                case 1:
                    List<Esbirro> dispEsbirros = adminController.obtenerEsbirrosNoPoseidos(personaje.getId());
                    if (dispEsbirros.isEmpty()) {
                        System.out.println("No hay esbirros disponibles.");
                        Consola.pausar();
                        break;
                    }
                    System.out.println("\nEsbirros disponibles para agregar:");
                    System.out.println("0. Cancelar");
                    for (int i = 0; i < dispEsbirros.size(); i++) {
                        System.out.println((i + 1) + ". " + dispEsbirros.get(i));
                    }

                    int selA = Consola.leerEntero("Agregar: ");

                    if (selA == 0) {
                        break;
                    } else if (selA >= 1 && selA <= dispEsbirros.size()) {
                        Esbirro nuevoEsbirro = dispEsbirros.get(selA - 1);
                        // Validación extra: vampiros no pueden tener humanos
                        if ("Vampiro".equals(personaje.getTipo()) && "Humano".equals(nuevoEsbirro.getTipo())) {
                            System.out.println("Los vampiros no pueden tener esbirros humanos.");
                        } else {
                            adminController.agregarEsbirroAPersonaje(personaje, nuevoEsbirro);
                        }
                    } else {
                        System.out.println("Error: Índice de esbirro inválido.");
                    }
                    Consola.pausar();
                    break;

                case 2:
                    if (esbirros.isEmpty()) {
                        System.out.println("No hay esbirros para quitar.");
                        Consola.pausar();
                        break;
                    }

                    System.out.print("Quitar esbirro número: ");
                    int selQ = Consola.leerEntero("");

                    if (selQ == 0) {
                        break;
                    } else if (selQ >= 1 && selQ <= esbirros.size()) {
                        Esbirro esbirroAEliminar = esbirros.get(selQ - 1);
                        adminController.eliminarEsbirroDePersonaje(personaje, esbirroAEliminar);
                    } else {
                        System.out.println("Error: Índice inválido.");
                    }
                    Consola.pausar();
                    break;

                case 3:
                    salir = true;
                    break;

                default:
                    System.out.println("Opción inválida.");
                    Consola.pausar();
            }
        }
    }

    private void gestionarModificadores(Personaje personaje) throws SQLException {
        boolean salir = false;
        while (!salir) {
            System.out.println("\nModificadores actuales:");
            List<Modificador> modificadores = personaje.getModificadores();
            if (!modificadores.isEmpty()) {
                for (int i = 0; i < modificadores.size(); i++) {
                    System.out.println("  " + (i + 1) + ". " + modificadores.get(i));
                }
            } else {
                System.out.println("El personaje no tiene modificadores.");
            }

            String[] ops = { "Agregar modificador", "Quitar modificador", "Volver" };
            int op = Consola.mostrarMenuYElegir("", ops);

            switch (op) {
                case 1:
                    List<Modificador> dispModificadores = adminController
                            .obtenerModificadoresNoPoseidos(personaje.getId());
                    if (dispModificadores.isEmpty()) {
                        System.out.println("No hay modificadores disponibles.");
                        break;
                    }
                    System.out.println("\nAgregar modificador:");
                    System.out.println("0. Cancelar");
                    for (int i = 0; i < dispModificadores.size(); i++) {
                        System.out.println((i + 1) + ". " + dispModificadores.get(i));
                    }

                    int selA = Consola.leerEntero("Agregar: ");

                    if (selA == 0) {
                        break;
                    } else if (selA >= 1 && selA <= dispModificadores.size()) {
                        Modificador nuevoModificador = dispModificadores.get(selA - 1);
                        adminController.agregarModificadorAPersonaje(personaje, nuevoModificador);
                    } else {
                        System.out.println("Error: Índice de modificador inválido.");
                    }

                    break;
                case 2:
                    if (modificadores.isEmpty()) {
                        System.out.println("No hay modificadores.");
                        break;
                    }

                    int selQ = Consola.leerEntero("Quitar: ");

                    if (selQ == 0) {
                        break;
                    } else if (selQ >= 1 && selQ <= personaje.getModificadores().size()) {
                        Modificador modificadorAEliminar = modificadores.get(selQ - 1);
                        adminController.eliminarModificadorDePersonaje(personaje, modificadorAEliminar);
                    } else {
                        System.out.println("Error: Índice de modificador inválido.");
                    }

                    break;
                case 3:
                    salir = true;
                    break;
            }
        }
    }

    private boolean darDeBajaCuenta() {
        if (Consola.confirmar("¿Estás seguro de que quieres eliminar tu cuenta de administrador?")) {
            return authController.eliminarCuenta();
        }
        return false;
    }
}
