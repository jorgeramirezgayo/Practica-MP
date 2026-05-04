package controller;

import dao.CombateDAO;
import dao.UsuarioDAO;
import model.combate.ResultadoCombate;
import model.combate.Desafio;
import model.usuario.Jugador;
import model.personaje.*;
import model.equipo.*;
import model.esbirro.*;
import model.modificador.Modificador;
import util.CalculadorCombate;

import java.util.List;

public class CombateController {
    private CombateDAO combateDAO;

    public CombateController() {
        this.combateDAO = new CombateDAO();
    }

    public ResultadoCombate realizarCombate(Desafio desafio, Personaje desafiante, Personaje desafiado) {
        ResultadoCombate resultado = new ResultadoCombate();
        resultado.setIdDesafio(desafio.getId());
        resultado.setIdJugadorDesafiante(desafio.getIdJugadorDesafiante());
        resultado.setIdJugadorDesafiado(desafio.getIdJugadorDesafiado());

        // Preparar personajes para el combate
        desafiante.prepararParaCombate();
        desafiado.prepararParaCombate();

        // Guardar copias del estado inicial para mostrar después
        Personaje inicialDesafiante = desafiante.clonarEstadoInicial();
        Personaje inicialDesafiado = desafiado.clonarEstadoInicial();

        // Calcular salud total (personaje + esbirros)
        int saludDesafiante = desafiante.getSalud();
        int saludEsbirrosDesafiante = desafiante.getSaludTotalEsbirros();

        int saludDesafiado = desafiado.getSalud();
        int saludEsbirrosDesafiado = desafiado.getSaludTotalEsbirros();

        int ronda = 0;

        // Bucle de combate
        while (saludDesafiante > 0 && saludDesafiado > 0) {
            ronda++;
            int saludEsbirrosDesafianteAntes = saludEsbirrosDesafiante;
            int saludEsbirrosDesafiadoAntes = saludEsbirrosDesafiado;

            StringBuilder registroRonda = new StringBuilder();

            String habilidadDesafiante = "";

            if (desafiante instanceof Vampiro) {
                Vampiro vampiro = (Vampiro) desafiante;
                habilidadDesafiante = "Sangre: " + vampiro.getPuntosSangre();
            } else if (desafiante instanceof Licantropo) {
                Licantropo licantropo = (Licantropo) desafiante;
                habilidadDesafiante = "Rabia: " + licantropo.getRabia();
            } else if (desafiante instanceof Cazador) {
                Cazador cazador = (Cazador) desafiante;
                habilidadDesafiante = "Voluntad: " + cazador.getVoluntad();
            }

            String habilidadDesafiado = "";

            if (desafiado instanceof Vampiro) {
                Vampiro vampiro = (Vampiro) desafiado;
                habilidadDesafiado = "Sangre: " + vampiro.getPuntosSangre();
            } else if (desafiado instanceof Licantropo) {
                Licantropo licantropo = (Licantropo) desafiado;
                habilidadDesafiado = "Rabia: " + licantropo.getRabia();
            } else if (desafiado instanceof Cazador) {
                Cazador cazador = (Cazador) desafiado;
                habilidadDesafiado = "Voluntad: " + cazador.getVoluntad();
            }

            registroRonda.append("=== RONDA ").append(ronda).append(" ===\n");

            // Calcular potenciales
            int potencialAtaqueDesafiante = CalculadorCombate.calcularPotencialAtaque(desafiante,
                    desafio.getModificadoresDesafiante());
            int potencialDefensaDesafiante = CalculadorCombate.calcularPotencialDefensa(desafiante,
                    desafio.getModificadoresDesafiante());

            int potencialAtaqueDesafiado = CalculadorCombate.calcularPotencialAtaque(desafiado,
                    desafio.getModificadoresDesafiado());
            int potencialDefensaDesafiado = CalculadorCombate.calcularPotencialDefensa(desafiado,
                    desafio.getModificadoresDesafiado());

            registroRonda.append(desafiante.getNombre())
                    .append(" - Salud: ").append(desafiante.getSalud())
                    .append(", Salud esbirros: ").append(saludEsbirrosDesafiante)
                    .append(", Ataque: ").append(potencialAtaqueDesafiante)
                    .append(", Defensa: ").append(potencialDefensaDesafiante)
                    .append(", ").append(habilidadDesafiante)
                    .append("\n");
            registroRonda.append(desafiado.getNombre())
                    .append(" - Salud: ").append(desafiado.getSalud())
                    .append(", Salud esbirros: ").append(saludEsbirrosDesafiado)
                    .append(", Ataque: ").append(potencialAtaqueDesafiado)
                    .append(", Defensa: ").append(potencialDefensaDesafiado)
                    .append(", ").append(habilidadDesafiado)
                    .append("\n");

            // Tirar dados
            int exitosAtaqueDesafiante = CalculadorCombate.tirarDados(potencialAtaqueDesafiante);
            int exitosDefensaDesafiante = CalculadorCombate.tirarDados(potencialDefensaDesafiante);

            int exitosAtaqueDesafiado = CalculadorCombate.tirarDados(potencialAtaqueDesafiado);
            int exitosDefensaDesafiado = CalculadorCombate.tirarDados(potencialDefensaDesafiado);

            registroRonda.append("\nDados - ").append(desafiante.getNombre())
                    .append(": Ataque ").append(exitosAtaqueDesafiante)
                    .append(", Defensa ").append(exitosDefensaDesafiante).append("\n");
            registroRonda.append("Dados - ").append(desafiado.getNombre())
                    .append(": Ataque ").append(exitosAtaqueDesafiado)
                    .append(", Defensa ").append(exitosDefensaDesafiado).append("\n");

            registroRonda.append("\n");
            // Resolver ataques
            // Un ataque tiene éxito si los éxitos de ataque son SUPERIORES o IGUALES a los
            // de defensa del rival
            if (exitosAtaqueDesafiante >= exitosDefensaDesafiado) {
                if (saludEsbirrosDesafiado > 0) {
                    saludEsbirrosDesafiado--;
                    registroRonda
                            .append(exitosAtaqueDesafiante + " >= " + exitosDefensaDesafiado + " ")
                            .append(desafiante.getNombre())
                            .append(" daña a un esbirro de ")
                            .append(desafiado.getNombre())
                            .append(" (Salud esbirros " + desafiado.getNombre() + ": ")
                            .append(saludEsbirrosDesafiado)
                            .append(")\n");
                } else {
                    saludDesafiado--;
                    desafiado.setSalud(saludDesafiado);
                    registroRonda
                            .append(exitosAtaqueDesafiante + " >= " + exitosDefensaDesafiado + " ")
                            .append(desafiante.getNombre()).append(" hiere a ").append(desafiado.getNombre())
                            .append(" (Salud: ").append(saludDesafiado).append(")\n");
                }
            }

            if (exitosAtaqueDesafiado >= exitosDefensaDesafiante) {
                if (saludEsbirrosDesafiante > 0) {
                    saludEsbirrosDesafiante--;
                    registroRonda
                            .append(exitosAtaqueDesafiado + " >= " + exitosDefensaDesafiante + " ")
                            .append(desafiado.getNombre())
                            .append(" daña a un esbirro de ")
                            .append(desafiante.getNombre())
                            .append(" (Salud esbirros " + desafiante.getNombre() + ": ")
                            .append(saludEsbirrosDesafiante)
                            .append(")\n");
                } else {
                    saludDesafiante--;
                    desafiante.setSalud(saludDesafiante);
                    registroRonda
                            .append(exitosAtaqueDesafiado + " >= " + exitosDefensaDesafiante + " ")
                            .append(desafiado.getNombre()).append(" hiere a ").append(desafiante.getNombre())
                            .append(" (Salud: ").append(saludDesafiante).append(")\n");
                }
            }

            // Efectos post-ataque
            StringBuilder efectos = new StringBuilder();

            // Vampiros recuperan sangre
            if (desafiante instanceof Vampiro) {
                efectos.append(CalculadorCombate.procesarAtaqueVampiro((Vampiro) desafiante, exitosAtaqueDesafiante,
                        exitosDefensaDesafiado));
            }
            if (desafiado instanceof Vampiro) {
                efectos.append(CalculadorCombate.procesarAtaqueVampiro((Vampiro) desafiado, exitosAtaqueDesafiado,
                        exitosDefensaDesafiante));
            }

            // Licántropos aumentan rabia
            if (desafiante instanceof Licantropo) {
                efectos.append(
                        CalculadorCombate.procesarRabiaLicantropo((Licantropo) desafiante, exitosAtaqueDesafiado,
                                exitosDefensaDesafiante, saludEsbirrosDesafianteAntes));
            }
            if (desafiado instanceof Licantropo) {
                efectos.append(
                        CalculadorCombate.procesarRabiaLicantropo((Licantropo) desafiado, exitosAtaqueDesafiante,
                                exitosDefensaDesafiado, saludEsbirrosDesafiadoAntes));
            }

            // Cazadores disminuyen voluntad
            if (desafiante instanceof Cazador) {
                efectos.append(CalculadorCombate.procesarVoluntadCazador((Cazador) desafiante, exitosAtaqueDesafiado,
                        exitosDefensaDesafiante, saludEsbirrosDesafianteAntes));
            }
            if (desafiado instanceof Cazador) {
                efectos.append(CalculadorCombate.procesarVoluntadCazador((Cazador) desafiado, exitosAtaqueDesafiante,
                        exitosDefensaDesafiado, saludEsbirrosDesafiadoAntes));
            }

            // Solo agregar salto de línea si hay efectos
            if (efectos.length() > 0) {
                registroRonda.append("\n").append(efectos);
            }

            resultado.agregarRegistroRonda(registroRonda.toString());

            // Evitar bucles infinitos
            if (ronda > 100) {
                registroRonda.append("\nCombate demasiado largo, declarado empate.");
                saludDesafiante = 0;
                saludDesafiado = 0;
            }
        }

        // Determinar resultado
        resultado.setRondasEmpleadas(ronda);
        resultado.setDesafianteMantuvieronEsbirros(saludEsbirrosDesafiante > 0);
        resultado.setDesafiadoMantuvieronEsbirros(saludEsbirrosDesafiado > 0);

        if (saludDesafiante > 0) {
            // Desafiante gana
            resultado.setIdJugadorVencedor(desafio.getIdJugadorDesafiante());
            resultado.setOroGanado(desafio.getOroApostado());
        } else if (saludDesafiado > 0) {
            // Desafiado gana
            resultado.setIdJugadorVencedor(desafio.getIdJugadorDesafiado());
            resultado.setOroGanado(desafio.getOroApostado());
        } else {
            // Empate
            resultado.setIdJugadorVencedor(0);
            resultado.setOroGanado(0);
        }

        resultado.setPersonajeInicialDesafiante(inicialDesafiante);
        resultado.setPersonajeInicialDesafiado(inicialDesafiado);

        return resultado;
    }

    public boolean guardarCombate(ResultadoCombate combate) {
        try {
            combateDAO.insertar(combate);
            return true;
        } catch (Exception e) {
            System.err.println("Error al guardar combate: " + e.getMessage());
            return false;
        }
    }

    public List<ResultadoCombate> obtenerCombatesDeJugador(int idJugador) {
        try {
            return combateDAO.obtenerPorJugador(idJugador);
        } catch (Exception e) {
            System.err.println("Error al obtener combates: " + e.getMessage());
            return null;
        }
    }

    public void mostrarResultado(ResultadoCombate combate, Desafio desafio, String nombreDesafiante,
            String nombreDesafiado,
            Personaje personajeDesafiante, Personaje personajeDesafiado) {
        System.out.println("\n========================================");
        System.out.println("         RESULTADO DEL COMBATE");
        System.out.println("========================================");
        System.out.println(nombreDesafiante + " vs " + nombreDesafiado);

        if (personajeDesafiante != null) {
            mostrarEstadisticasPersonaje(personajeDesafiante, desafio, nombreDesafiante, true);
        } else {
            System.out.println("\nEstadísticas del desafiante no disponibles.");
        }

        if (personajeDesafiado != null) {
            mostrarEstadisticasPersonaje(personajeDesafiado, desafio, nombreDesafiado, false);
        } else {
            System.out.println("\nEstadísticas del desafiado no disponibles.");
        }

        System.out.println("\n=== REGISTRO DEL COMBATE ===");
        for (String registro : combate.getRegistroRondas()) {
            System.out.println(registro);
        }

        if (combate.getIdJugadorVencedor() == 0) {
            System.out.println(personajeDesafiante.getNombre() + " ha sido derrotado.");
            System.out.println(personajeDesafiado.getNombre() + " ha sido derrotado.");
            System.out.println("\n\u001B[33m¡EMPATE! Nadie gana oro.\u001B[0m");
        } else if (combate.getIdJugadorVencedor() == combate.getIdJugadorDesafiante()) {
            System.out.println(personajeDesafiado.getNombre() + " ha sido derrotado.");
            System.out.println("\n\u001B[33m¡VICTORIA DE " + nombreDesafiante.toUpperCase() + "!\u001B[0m");
            System.out.println("Oro ganado: " + combate.getOroGanado());
        } else {
            System.out.println(personajeDesafiante.getNombre() + " ha sido derrotado.");
            System.out.println("\n\u001B[33m¡VICTORIA DE " + nombreDesafiado.toUpperCase() + "!\u001B[0m");
            System.out.println("Oro ganado: " + combate.getOroGanado());
        }

        System.out.println("========================================");
    }

    private void mostrarEstadisticasPersonaje(Personaje personaje, Desafio desafio, String nombreJugador,
            boolean esDesafiante) {
        if (personaje == null) {
            System.out.println("\n=== Estadísticas de " + nombreJugador + " (no disponibles) ===");
            System.out.println("  Personaje no cargado o eliminado.");
            return;
        }

        System.out.println("\n=== Estadísticas de " + personaje.getNombre() + " (" + nombreJugador + ") ===");

        System.out.println("Tipo: " + personaje.getClass().getSimpleName());
        System.out.println("Salud: " + personaje.getSalud());
        System.out.println("Salud Esbirros: " + personaje.getSaludTotalEsbirros());
        System.out.println("Poder: " + personaje.getPoder());

        // Atributo especial según tipo
        if (personaje instanceof Vampiro) {
            Vampiro v = (Vampiro) personaje;
            System.out.println("Sangre: " + v.getPuntosSangre());
        } else if (personaje instanceof Licantropo) {
            Licantropo l = (Licantropo) personaje;
            System.out.println("Rabia: " + l.getRabia());
        } else if (personaje instanceof Cazador) {
            Cazador c = (Cazador) personaje;
            System.out.println("Voluntad: " + c.getVoluntad());
        }

        // Habilidad especial
        if (personaje.getHabilidadEspecial() != null) {
            System.out.println("\nHabilidad especial:");
            System.out.println("  Don: " + personaje.getHabilidadEspecial().getNombre() +
                    " (Ataque: " + personaje.getHabilidadEspecial().getValorAtaque() +
                    ", Defensa: " + personaje.getHabilidadEspecial().getValorDefensa() + ")");
        }

        // Armas
        System.out.println("\nArmas:");
        int i = 1;
        for (Arma arma : personaje.getArmasActivas()) {
            System.out.println("  " + i++ + ". " + arma.getNombre() +
                    " (" + arma.getTipo() + ")" +
                    " - Ataque: +" + arma.getModificadorAtaque() +
                    ", Defensa: +" + arma.getModificadorDefensa());
        }

        // Armadura
        if (personaje.getArmaduras() != null && !personaje.getArmaduras().isEmpty()) {
            System.out.println("\nArmaduras:");
            System.out.println("  " + 1 + ". " + personaje.getArmaduraActiva().getNombre() +
                    " - Ataque: +" + personaje.getArmaduraActiva().getModificadorAtaque() +
                    ", Defensa: +" + personaje.getArmaduraActiva().getModificadorDefensa());
        }

        // Esbirros
        if (!personaje.getEsbirros().isEmpty()) {
            System.out.println("\nEsbirros:");

            for (i = 0; i < personaje.getEsbirros().size(); i++) {
                Esbirro e = personaje.getEsbirros().get(i);
                System.out.println("  " + (i + 1) + ". " + e +
                        " | Salud total: " + e.getSaludTotal());
            }
        }

        // Modificadores
        System.out.println("\nModificadores activos:");

        if (desafio == null) {
            System.out.println("  No disponibles (desafío no cargado).");
        } else {
            List<Modificador> mods = esDesafiante ? desafio.getModificadoresDesafiante()
                    : desafio.getModificadoresDesafiado();

            if (mods != null && !mods.isEmpty()) {
                i = 1;
                for (Modificador m : mods) {
                    System.out.println("  " + i++ + ". " + m.getTipo() + ": " + m.getNombre() +
                            " (valor: " + m.getValor() + ")");
                }
            } else {
                System.out.println("  Sin modificadores activos.");
            }
        }
    }

    public int calcularOroGanado(int idJugador) {
        try {
            return combateDAO.calcularOroGanado(idJugador);
        } catch (Exception e) {
            System.err.println("Error al calcular oro ganado: " + e.getMessage());
            return 0;
        }
    }

    public int calcularOroPerdido(int idJugador) {
        try {
            return combateDAO.calcularOroPerdido(idJugador);
        } catch (Exception e) {
            System.err.println("Error al calcular oro perdido: " + e.getMessage());
            return 0;
        }
    }

    public String construirResumenCombate(ResultadoCombate combate) {
        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();

            if (combate.getIdJugadorVencedor() == 0) {
                return "Combate #" + combate.getId()
                        + " - EMPATE ("
                        + combate.getRondasEmpleadas()
                        + " rondas, "
                        + combate.getOroGanado()
                        + " oro)";
            }

            Jugador ganador = (Jugador) usuarioDAO.obtenerPorId(combate.getIdJugadorVencedor());

            return "Combate #" + combate.getId()
                    + " - Vencedor: " + ganador.getNick()
                    + " (" + combate.getRondasEmpleadas()
                    + " rondas, "
                    + combate.getOroGanado()
                    + " oro)";

        } catch (Exception e) {
            return "Combate #" + combate.getId();
        }
    }
}
