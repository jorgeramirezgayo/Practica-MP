package controller;

import dao.DesafioDAO;
import dao.CombateDAO;
import dao.UsuarioDAO;
import dao.PersonajeDAO;
import model.combate.Desafio;
import model.combate.ResultadoCombate;
import model.enums.EstadoDesafio;
import model.personaje.Personaje;
import model.usuario.Jugador;

import java.util.List;

public class DesafioController {
    private DesafioDAO desafioDAO;
    private CombateDAO combateDAO;
    private UsuarioDAO usuarioDAO;
    private PersonajeDAO personajeDAO;
    private CombateController combateController;

    public DesafioController() {
        this.desafioDAO = new DesafioDAO();
        this.combateDAO = new CombateDAO();
        this.usuarioDAO = new UsuarioDAO();
        this.personajeDAO = new PersonajeDAO();
        this.combateController = new CombateController();
    }

    public boolean crearDesafio(Jugador desafiante, String nickDesafiado, int oroApostado) {
        try {
            Personaje personajeDesafiante = personajeDAO.obtenerPorJugador(desafiante.getId());
            if (personajeDesafiante == null) {
                System.out.println("Error: No tienes un personaje.");
                return false;
            }

            // Validar que el desafiante tiene suficiente oro
            if (personajeDesafiante.getOro() < oroApostado) {
                System.out.println("Error: No tienes suficiente oro.");
                return false;
            }

            if (oroApostado < 0) {
                System.out.println("Error: La cantidad apostada no puede ser negativa.");
                return false;
            }

            // Buscar al jugador desafiado
            Jugador desafiado = (Jugador) usuarioDAO.obtenerPorNick(nickDesafiado);
            if (desafiado == null) {
                System.out.println("Error: Jugador no encontrado.");
                return false;
            }

            if (desafiado.getId() == desafiante.getId()) {
                System.out.println("Error: No puedes desafiarte a ti mismo.");
                return false;
            }

            // Verificar que el desafiado puede ser desafiado (no ha perdido en las últimas
            // 24h)
            if (!desafiado.puedeSerDesafiado()) {
                System.out.println("Error: Este jugador perdió un combate en las últimas 24 horas.");
                return false;
            }

            // Verificar si ya existe un desafío pendiente entre estos jugadores
            if (desafioDAO.existeDesafioPendienteEntre(desafiante.getId(), desafiado.getId())) {
                System.out.println("Error: Ya existe un desafío pendiente con este jugador.");
                return false;
            }

            // Verificar que el desafiado tiene personaje
            Personaje personajeDesafiado = personajeDAO.obtenerPorJugador(desafiado.getId());
            if (personajeDesafiado == null) {
                System.out.println("Error: El jugador desafiado no tiene personaje.");
                return false;
            }

            // Verificar que ambos tienen equipo activo
            if (personajeDesafiante.getArmasActivas().isEmpty() || personajeDesafiante.getArmaduraActiva() == null) {
                System.out.println("Error: Debes tener armas y armadura activas.");
                return false;
            }

            if (personajeDesafiado.getArmasActivas().isEmpty() || personajeDesafiado.getArmaduraActiva() == null) {
                System.out.println("Error: El jugador desafiado no tiene equipo activo.");
                return false;
            }

            // Crear el desafío
            Desafio desafio = new Desafio(desafiante.getId(), desafiado.getId(), oroApostado);
            desafioDAO.insertar(desafio);

            System.out.println("Desafío creado exitosamente. Esperando validación del administrador.");
            return true;
        } catch (Exception e) {
            System.err.println("Error al crear desafío: " + e.getMessage());
            return false;
        }
    }

    public boolean aceptarDesafio(Jugador jugador, Desafio desafio) {
        try {
            Personaje personajeDesafiado = personajeDAO.obtenerPorJugador(jugador.getId());
            Personaje personajeDesafiante = personajeDAO.obtenerPorJugador(desafio.getIdJugadorDesafiante());

            if (personajeDesafiado == null) {
                System.out.println("Error: No tienes un personaje. Desafío cancelado.");
                desafio.setEstado(EstadoDesafio.CANCELADO);
                desafioDAO.actualizar(desafio);
                return false;
            }

            if (personajeDesafiante == null) {
                System.out.println("Error: El desafiante no tiene un personaje. Desafío cancelado.");
                desafio.setEstado(EstadoDesafio.CANCELADO);
                desafioDAO.actualizar(desafio);
                return false;
            }

            if (personajeDesafiado.getOro() < desafio.getOroApostado()) {
                System.out.println("Error: No tienes suficiente oro. Desafío cancelado.");
                desafio.setEstado(EstadoDesafio.CANCELADO);
                desafioDAO.actualizar(desafio);
                return false;
            }

            if (personajeDesafiante.getOro() < desafio.getOroApostado()) {
                System.out.println("Error: El desafiante no tiene suficiente oro. Desafío cancelado.");
                desafio.setEstado(EstadoDesafio.CANCELADO);
                desafioDAO.actualizar(desafio);
                return false;
            }

            if (personajeDesafiado.getArmasActivas().isEmpty() || personajeDesafiado.getArmaduraActiva() == null) {
                System.out.println("Error: Debes tener armas y armadura activas.");
                desafio.setEstado(EstadoDesafio.CANCELADO);
                desafioDAO.actualizar(desafio);
                return false;
            }

            if (personajeDesafiante.getArmasActivas().isEmpty() || personajeDesafiante.getArmaduraActiva() == null) {
                System.out.println("Error: El jugador desafiante no tiene equipo activo.");
                desafio.setEstado(EstadoDesafio.CANCELADO);
                desafioDAO.actualizar(desafio);
                return false;
            }

            int saludInicialDesafiante = personajeDesafiante.getSalud();
            int saludInicialDesafiado = personajeDesafiado.getSalud();

            // Realizar combate
            ResultadoCombate resultado = combateController.realizarCombate(desafio, personajeDesafiante,
                    personajeDesafiado);

            // Actualizar oro
            if (resultado.getIdJugadorVencedor() == desafio.getIdJugadorDesafiante()) {
                // Desafiante gana
                personajeDesafiante.agregarOro(resultado.getOroGanado());
                personajeDesafiado.quitarOro(resultado.getOroGanado());

                // Registrar derrota del desafiado
                jugador.setUltimaDerrota(java.time.LocalDateTime.now());
                usuarioDAO.actualizar(jugador);
            } else if (resultado.getIdJugadorVencedor() == desafio.getIdJugadorDesafiado()) {
                // Desafiado gana
                personajeDesafiado.agregarOro(resultado.getOroGanado());
                personajeDesafiante.quitarOro(resultado.getOroGanado());

                // Registrar derrota del desafiante
                Jugador desafiante = (Jugador) usuarioDAO.obtenerPorId(desafio.getIdJugadorDesafiante());
                desafiante.setUltimaDerrota(java.time.LocalDateTime.now());
                usuarioDAO.actualizar(desafiante);
            }
            // Si es empate, nadie pierde oro ni se registra derrota

            // Restaurar salud inicial DESPUÉS del combate
            personajeDesafiante.setSalud(saludInicialDesafiante);
            personajeDesafiado.setSalud(saludInicialDesafiado);

            // Actualizar personajes
            personajeDAO.actualizar(personajeDesafiante);
            personajeDAO.actualizar(personajeDesafiado);

            // Guardar combate
            combateController.guardarCombate(resultado);
            resultado.marcarComoVisto(jugador.getId());
            combateDAO.marcarComoVisto(resultado.getId(), jugador.getId());

            // Actualizar estado del desafío
            desafio.setEstado(EstadoDesafio.COMPLETADO);
            desafioDAO.actualizar(desafio);

            // Mostrar resultado
            Jugador desafianteJugador = (Jugador) usuarioDAO.obtenerPorId(desafio.getIdJugadorDesafiante());
            combateController.mostrarResultado(resultado, desafio, desafianteJugador.getNick(), jugador.getNick(),
                    personajeDesafiante, personajeDesafiado);

            return true;
        } catch (Exception e) {
            System.err.println("Error al aceptar desafío: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean rechazarDesafio(Jugador jugador, Desafio desafio) {
        try {
            // El desafiado paga el 10% del oro apostado
            int penalizacion = (int) Math.ceil(desafio.getOroApostado() * 0.1);

            Personaje personajeDesafiado = personajeDAO.obtenerPorJugador(jugador.getId());
            Personaje personajeDesafiante = personajeDAO.obtenerPorJugador(desafio.getIdJugadorDesafiante());

            // Transferir penalización
            if (personajeDesafiado.getOro() >= penalizacion) {
                personajeDesafiado.quitarOro(penalizacion);
                personajeDesafiante.agregarOro(penalizacion);
            } else {
                // Si no tiene suficiente oro, pierde todo
                int oroDisponible = personajeDesafiado.getOro();
                personajeDesafiado.setOro(0);
                personajeDesafiante.agregarOro(oroDisponible);
            }

            personajeDAO.actualizar(personajeDesafiado);
            personajeDAO.actualizar(personajeDesafiante);

            // Actualizar estado del desafío
            desafio.setEstado(EstadoDesafio.RECHAZADO);
            desafioDAO.actualizar(desafio);

            System.out.println("Desafío rechazado. Penalización pagada: " + penalizacion + " oro.");
            return true;
        } catch (Exception e) {
            System.err.println("Error al rechazar desafío: " + e.getMessage());
            return false;
        }
    }

    public Desafio obtenerDesafioPendiente(int idJugador) {
        try {
            return desafioDAO.obtenerDesafioPendiente(idJugador);
        } catch (Exception e) {
            System.err.println("Error al obtener desafío pendiente: " + e.getMessage());
            return null;
        }
    }

    public List<Desafio> obtenerDesafiosPendientesValidacion() {
        try {
            return desafioDAO.obtenerPendientesValidacion();
        } catch (Exception e) {
            System.err.println("Error al obtener desafíos pendientes: " + e.getMessage());
            return null;
        }
    }

    public boolean validarDesafio(Desafio desafio) {
        try {
            desafio.setEstado(EstadoDesafio.PUBLICADO);
            desafioDAO.actualizar(desafio);
            return true;
        } catch (Exception e) {
            System.err.println("Error al validar desafío: " + e.getMessage());
            return false;
        }
    }

    public List<Desafio> obtenerDesafiosDeJugador(int idJugador) {
        try {
            return desafioDAO.obtenerPorJugador(idJugador);
        } catch (Exception e) {
            System.err.println("Error al obtener desafíos: " + e.getMessage());
            return null;
        }
    }

    public Desafio obtenerDesafioPorId(int idDesafio) {
        try {
            return desafioDAO.obtenerPorId(idDesafio);
        } catch (Exception e) {
            System.err.println("Error al cargar desafío ID " + idDesafio + ": " + e.getMessage());
            return null;
        }
    }
}
