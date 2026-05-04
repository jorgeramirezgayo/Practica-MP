package controller;

import dao.PersonajeDAO;
import model.personaje.*;
import model.equipo.*;
import model.esbirro.Esbirro;
import model.modificador.Modificador;
import model.combate.Desafio;
import model.enums.TipoArma;
import model.usuario.Jugador;
import model.dto.RankingDTO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PersonajeController {
    private PersonajeDAO personajeDAO;

    public PersonajeController() {
        this.personajeDAO = new PersonajeDAO();
    }

    public boolean crearPersonaje(Jugador jugador, String tipo, String nombre, int poder, Integer edadVampiro) {
        try {
            Personaje personaje;

            switch (tipo.toUpperCase()) {
                case "VAMPIRO":
                    if (edadVampiro == null) {
                        System.out.println("Error: Se requiere la edad para un vampiro.");
                        return false;
                    }
                    personaje = new Vampiro(nombre, poder, edadVampiro);
                    break;

                case "LICÁNTROPO":
                case "LICANTROPO":
                    personaje = new Licantropo(nombre, poder);
                    break;

                case "CAZADOR":
                    personaje = new Cazador(nombre, poder);
                    break;

                default:
                    System.out.println("Error: Tipo de personaje no válido.");
                    return false;
            }

            personajeDAO.insertar(personaje, jugador.getId());
            jugador.setPersonaje(personaje);

            System.out.println("Personaje creado exitosamente: " + personaje.getNombre());
            return true;
        } catch (Exception e) {
            System.err.println("Error al crear personaje: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarPersonaje(Jugador jugador) {
        try {
            if (jugador.getPersonaje() == null) {
                System.out.println("Error: No tienes ningún personaje.");
                return false;
            }

            personajeDAO.eliminar(jugador.getPersonaje().getId());
            jugador.setPersonaje(null);
            System.out.println("Personaje eliminado exitosamente.");
            return true;
        } catch (Exception e) {
            System.err.println("Error al eliminar personaje: " + e.getMessage());
            return false;
        }
    }

    public Personaje cargarPersonaje(int idJugador) {
        try {
            return personajeDAO.obtenerPorJugador(idJugador);
        } catch (Exception e) {
            System.err.println("Error al cargar personaje: " + e.getMessage());
            return null;
        }
    }

    public boolean actualizarPersonaje(Personaje personaje) {
        try {
            personajeDAO.actualizar(personaje);
            return true;
        } catch (Exception e) {
            System.err.println("Error al actualizar personaje: " + e.getMessage());
            return false;
        }
    }

    public boolean activarArmas(Personaje personaje, List<Integer> indicesArmas) {
        try {
            List<Arma> armas = personaje.getArmas();
            List<Arma> armasActivas = personaje.getArmasActivas();

            // Validar selección
            for (int indice : indicesArmas) {
                if (indice < 0 || indice >= armas.size()) {
                    System.out.println("Error: Índice de arma inválido.");
                    return false;
                }
            }

            // Verificar restricciones de dos manos
            boolean hayDosManos = false;
            for (int indice : indicesArmas) {
                if (armas.get(indice).getTipo() == TipoArma.DOS_MANOS) {
                    hayDosManos = true;
                    break;
                }
            }

            if (hayDosManos && indicesArmas.size() > 1) {
                System.out.println("Error: No puedes tener activa un arma de dos manos con otras armas.");
                return false;
            }

            if (!hayDosManos && indicesArmas.size() > 2) {
                System.out.println("Error: Solo puedes tener activas máximo 2 armas de una mano.");
                return false;
            }

            // Activar armas
            armasActivas.clear();
            for (int indice : indicesArmas) {
                armasActivas.add(armas.get(indice));
            }

            PersonajeDAO personajeDAO = new PersonajeDAO();
            personajeDAO.actualizarArmasActivas(personaje.getId(), armasActivas);

            System.out.println("Armas activadas correctamente.");
            return true;
        } catch (Exception e) {
            System.err.println("Error al activar armas: " + e.getMessage());
            return false;
        }
    }

    public boolean activarArmadura(Personaje personaje, int indice) {
        try {
            Armadura armaduraSeleccionada = null;

            // Si indice >= 0 → activar esa armadura
            if (indice >= 0) {
                List<Armadura> armaduras = personaje.getArmaduras();
                if (indice >= armaduras.size()) {
                    System.out.println("Error: Índice inválido.");
                    return false;
                }
                armaduraSeleccionada = armaduras.get(indice);
            }
            // Si indice == -1 → armaduraSeleccionada queda null → desactivar

            personaje.setArmaduraActiva(armaduraSeleccionada);

            PersonajeDAO dao = new PersonajeDAO();
            dao.actualizarArmaduraActiva(personaje.getId(), armaduraSeleccionada);

            if (armaduraSeleccionada != null) {
                System.out.println("Armadura activada: " + armaduraSeleccionada.getNombre());
            } else {
                System.out.println("Armadura desactivada (sin protección equipada).");
            }

            return true;

        } catch (SQLException e) {
            System.err.println("Error al guardar estado de armadura: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
            return false;
        }
    }

    public boolean tieneEquipoActivo(Personaje personaje) {
        return !personaje.getArmasActivas().isEmpty() && personaje.getArmaduraActiva() != null;
    }

    public void mostrarEstadisticas(Personaje personaje) {
        System.out.println("\n=== Estadísticas de " + personaje.getNombre() + " ===");
        System.out.println("Tipo: " + personaje.getTipo());
        System.out.println("Poder: " + personaje.getPoder());
        System.out.println("Salud: " + personaje.getSalud());
        System.out.println("Oro: " + personaje.getOro());

        if (personaje instanceof Vampiro) {
            Vampiro v = (Vampiro) personaje;
            System.out.println("Edad: " + v.getEdad());
            System.out.println("Puntos de sangre: " + v.getPuntosSangre());
        } else if (personaje instanceof Licantropo) {
            Licantropo l = (Licantropo) personaje;
            System.out.println("Rabia: " + l.getRabia());
        } else if (personaje instanceof Cazador) {
            Cazador c = (Cazador) personaje;
            System.out.println("Voluntad: " + c.getVoluntad());
        }

        System.out.println("\nHabilidad especial:");
        if (personaje.getHabilidadEspecial() != null) {
            System.out.println("  " + personaje.getHabilidadEspecial());
        } else {
            System.out.println("  Ninguna");
        }

        System.out.println("\nArmas:");
        if (personaje.getArmas().isEmpty()) {
            System.out.println("  Ninguna");
        } else {
            for (int i = 0; i < personaje.getArmas().size(); i++) {
                Arma arma = personaje.getArmas().get(i);
                String activa = personaje.getArmasActivas().contains(arma) ? " [ACTIVA]" : "";
                System.out.println("  " + (i + 1) + ". " + arma + activa);
            }
        }

        System.out.println("\nArmaduras:");
        if (personaje.getArmaduras().isEmpty()) {
            System.out.println("  Ninguna");
        } else {
            for (int i = 0; i < personaje.getArmaduras().size(); i++) {
                Armadura armadura = personaje.getArmaduras().get(i);
                String activa = armadura == personaje.getArmaduraActiva() ? " [ACTIVA]" : "";
                System.out.println("  " + (i + 1) + ". " + armadura + activa);
            }
        }

        // Esbirros detallados
        System.out.println("\nEsbirros:");
        if (personaje.getEsbirros().isEmpty()) {
            System.out.println("  Ninguno");
        } else {
            for (int i = 0; i < personaje.getEsbirros().size(); i++) {
                Esbirro e = personaje.getEsbirros().get(i);
                System.out.println("  " + (i + 1) + ". " + e +
                        " | Salud total: " + e.getSaludTotal());
            }
            System.out.println("  → Salud total de esbirros: "
                    + personaje.getSaludTotalEsbirros());
        }

        // Modificadores detallados
        System.out.println("\nModificadores:");
        if (personaje.getModificadores().isEmpty()) {
            System.out.println("  Ninguno");
        } else {
            for (int i = 0; i < personaje.getModificadores().size(); i++) {
                Modificador m = personaje.getModificadores().get(i);
                System.out.println("  " + (i + 1) + ". " + m);
            }
        }
    }

    public void activarModificadores(Desafio desafio, List<Integer> indices, boolean esDesafiante) {
        try {
            List<Modificador> disponibles;
            if (esDesafiante) {
                disponibles = personajeDAO.obtenerModificadoresPorJugador(desafio.getIdJugadorDesafiante());
            } else {
                disponibles = personajeDAO.obtenerModificadoresPorJugador(desafio.getIdJugadorDesafiado());
            }

            List<Modificador> seleccionados = new ArrayList<>();
            for (int i : indices) {
                if (i >= 0 && i < disponibles.size()) {
                    seleccionados.add(disponibles.get(i));
                }
            }

            if (esDesafiante) {
                desafio.getModificadoresDesafiante().addAll(seleccionados);
            } else {
                desafio.getModificadoresDesafiado().addAll(seleccionados);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener modificadores del jugador: " + e.getMessage());
        }
    }

    public void mostrarRanking() {
        try {
            List<RankingDTO> ranking = personajeDAO.obtenerRanking();

            // Salto de línea intencional
            System.out.println("");

            for (int i = 0; i < ranking.size(); i++) {
                RankingDTO r = ranking.get(i);
                System.out.println((i + 1) + ". "
                        + r.getNick() + " - "
                        + r.getNombrePersonaje()
                        + " (" + r.getOro() + " oro)");
            }

        } catch (Exception e) {
            System.err.println("Error al obtener el ranking: " + e.getMessage());
        }
    }
}
