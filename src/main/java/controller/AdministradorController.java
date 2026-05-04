package controller;

import dao.UsuarioDAO;
import dao.PersonajeDAO;
import model.usuario.*;
import model.personaje.Personaje;
import model.habilidad.HabilidadEspecial;
import model.equipo.Arma;
import model.equipo.Armadura;
import model.modificador.Modificador;
import model.esbirro.Esbirro;

import java.util.List;
import java.util.ArrayList;

public class AdministradorController {
    private UsuarioDAO usuarioDAO;
    private PersonajeDAO personajeDAO;

    public AdministradorController() {
        this.usuarioDAO = new UsuarioDAO();
        this.personajeDAO = new PersonajeDAO();
    }

    public boolean bloquearUsuario(String nick) {
        try {
            Usuario usuario = usuarioDAO.obtenerPorNick(nick);

            if (usuario == null) {
                System.out.println("Error: Usuario no encontrado.");
                return false;
            }

            if (usuario instanceof Administrador) {
                System.out.println("No se puede bloquear a otro administrador.");
                return false;
            }

            Jugador jugador = (Jugador) usuario;

            if (jugador.isBloqueado()) {
                System.out.println("El jugador ya está bloqueado.");
                return false;
            }

            jugador.setBloqueado(true);
            usuarioDAO.actualizar(jugador);

            System.out.println("Jugador bloqueado: " + nick);
            return true;

        } catch (Exception e) {
            System.err.println("Error al bloquear usuario: " + e.getMessage());
            return false;
        }
    }

    public boolean desbloquearUsuario(String nick) {
        try {
            Jugador jugador = (Jugador) usuarioDAO.obtenerPorNick(nick);
            if (jugador == null) {
                System.out.println("Error: Jugador no encontrado.");
                return false;
            }

            if (!jugador.isBloqueado()) {
                System.out.println("El jugador no está bloqueado.");
                return false;
            }

            jugador.setBloqueado(false);
            usuarioDAO.actualizar(jugador);
            System.out.println("Jugador desbloqueado: " + nick);
            return true;
        } catch (Exception e) {
            System.err.println("Error al desbloquear usuario: " + e.getMessage());
            return false;
        }
    }

    public List<Jugador> listarJugadores() {
        try {
            return usuarioDAO.obtenerTodosJugadores();
        } catch (Exception e) {
            System.err.println("Error al listar jugadores: " + e.getMessage());
            return null;
        }
    }

    public Personaje obtenerPersonajeDeJugador(String nick) {
        try {
            Jugador jugador = (Jugador) usuarioDAO.obtenerPorNick(nick);
            if (jugador == null) {
                System.out.println("Error: Jugador no encontrado.");
                return null;
            }

            return personajeDAO.obtenerPorJugador(jugador.getId());
        } catch (Exception e) {
            System.err.println("Error al obtener personaje: " + e.getMessage());
            return null;
        }
    }

    public boolean editarPersonaje(Personaje personaje) {
        try {
            personajeDAO.actualizar(personaje);
            System.out.println("Personaje actualizado exitosamente.");
            return true;
        } catch (Exception e) {
            System.err.println("Error al editar personaje: " + e.getMessage());
            return false;
        }
    }

    public List<HabilidadEspecial> obtenerHabilidadesDisponiblesPara(String tipoPersonaje) {
        List<HabilidadEspecial> habilidades = new ArrayList<>();

        try {
            habilidades = personajeDAO.obtenerHabilidadesDisponiblesPara(tipoPersonaje);
        } catch (Exception e) {
            System.err.println("Error al obtener habilidades disponibles para "
                    + tipoPersonaje + ": " + e.getMessage());
        }

        return habilidades;
    }

    public void cambiarHabilidad(int idPersonaje, int idHabilidad) {
        try {
            personajeDAO.cambiarHabilidad(idPersonaje, idHabilidad);
        } catch (Exception e) {
            System.err
                    .println("Error al cambiar habilidad: " + e.getMessage());
        }
    }

    public void eliminarHabilidadPersonaje(int idPersonaje) {
        try {
            personajeDAO.eliminarHabilidadPersonaje(idPersonaje);
        } catch (Exception e) {
            System.err.println("Error al eliminar habilidad del personaje: " + e.getMessage());
        }
    }

    public void eliminarEsbirrosHumanosDePersonaje(int idPersonaje) {
        try {
            personajeDAO.eliminarEsbirrosHumanosDePersonaje(idPersonaje);
        } catch (Exception e) {
            System.err.println("Error al eliminar esbirros humanos: " + e.getMessage());
        }
    }

    public void actualizarTipoPersonaje(int idPersonaje, String nuevoTipo) {
        try {
            personajeDAO.actualizarTipoPersonaje(idPersonaje, nuevoTipo);
        } catch (Exception e) {
            System.err.println("Error al actualizar tipo de personaje: " + e.getMessage());
        }
    }

    public List<Arma> obtenerArmasNoPoseidas(int idPersonaje) {
        List<Arma> armas = new ArrayList<>();

        try {
            armas = personajeDAO.obtenerArmasNoPoseidas(idPersonaje);
        } catch (Exception e) {
            System.err
                    .println("Error al obtener armas en no posesión: " + e.getMessage());
        }

        return armas;
    }

    public List<Armadura> obtenerArmadurasNoPoseidas(int idPersonaje) {
        List<Armadura> armaduras = new ArrayList<>();

        try {
            armaduras = personajeDAO.obtenerArmadurasNoPoseidas(idPersonaje);
        } catch (Exception e) {
            System.err
                    .println("Error al obtener armaduras en no posesión: " + e.getMessage());
        }

        return armaduras;
    }

    public List<Esbirro> obtenerEsbirrosNoPoseidos(int idPersonaje) {
        List<Esbirro> esbirros = new ArrayList<>();

        try {
            esbirros = personajeDAO.obtenerEsbirrosNoAsignados(idPersonaje);
        } catch (Exception e) {
            System.err.println("Error al obtener esbirros no poseídos: " + e.getMessage());
        }

        return esbirros;
    }

    public List<Modificador> obtenerModificadoresNoPoseidos(int idPersonaje) {
        List<Modificador> modificadores = new ArrayList<>();

        try {
            modificadores = personajeDAO.obtenerModificadoresNoPoseidos(idPersonaje);
        } catch (Exception e) {
            System.err.println("Error al obtener modificadores no poseídos: " + e.getMessage());
        }

        return modificadores;
    }

    public void agregarArmaAPersonaje(Personaje personaje, Arma arma) {
        try {
            personajeDAO.agregarArmaAPersonaje(personaje.getId(), arma.getId());
            personaje.getArmas().add(arma);
        } catch (Exception e) {
            System.err
                    .println("Error al agregar arma: " + e.getMessage());
        }
    }

    public void agregarArmaduraAPersonaje(Personaje personaje, Armadura armadura) {
        try {
            personajeDAO.agregarArmaduraAPersonaje(personaje.getId(), armadura.getId());
            personaje.getArmaduras().add(armadura);
        } catch (Exception e) {
            System.err
                    .println("Error al agregar armadura: " + e.getMessage());
        }
    }

    public void agregarEsbirroAPersonaje(Personaje personaje, Esbirro esbirro) {
        try {
            personajeDAO.agregarEsbirroAPersonaje(personaje.getId(), esbirro.getId());
            personaje.getEsbirros().add(esbirro);
            System.out.println("Esbirro agregado correctamente.");
        } catch (Exception e) {
            System.out.println("Error al agregar el esbirro: " + e.getMessage());
        }
    }

    public void agregarModificadorAPersonaje(Personaje personaje, Modificador modificador) {
        try {
            personajeDAO.agregarModificadorAPersonaje(personaje.getId(), modificador.getId());
            personaje.getModificadores().add(modificador);
        } catch (Exception e) {
            System.err
                    .println("Error al agregar modificador: " + e.getMessage());
        }
    }

    public void eliminarArmaDePersonaje(Personaje personaje, Arma arma) {
        try {
            personajeDAO.eliminarArmaDePersonaje(personaje.getId(), arma.getId());
            personaje.getArmas().removeIf(a -> a.getId() == arma.getId());
            personaje.getArmasActivas().removeIf(a -> a.getId() == arma.getId());
        } catch (Exception e) {
            System.err
                    .println("Error al eliminar arma: " + e.getMessage());
        }
    }

    public void eliminarArmaduraDePersonaje(Personaje personaje, Armadura armadura) {
        try {
            personajeDAO.eliminarArmaduraDePersonaje(personaje.getId(), armadura.getId());
            personaje.getArmaduras().removeIf(a -> a.getId() == armadura.getId());

            // Si era la armadura activa → quitarla
            if (personaje.getArmaduraActiva() != null && personaje.getArmaduraActiva().getId() == armadura.getId()) {
                personaje.setArmaduraActiva(null);
            }
        } catch (Exception e) {
            System.err
                    .println("Error al eliminar armadura: " + e.getMessage());
        }
    }

    public void eliminarEsbirroDePersonaje(Personaje personaje, Esbirro esbirro) {
        try {
            personajeDAO.eliminarEsbirroDePersonaje(personaje.getId(), esbirro.getId());
            personaje.getEsbirros().removeIf(e -> e.getId() == esbirro.getId());
            System.out.println("Esbirro eliminado correctamente.");
        } catch (Exception e) {
            System.out.println("Error al eliminar el esbirro: " + e.getMessage());
        }
    }

    public void eliminarModificadorDePersonaje(Personaje personaje, Modificador modificador) {
        try {
            personajeDAO.eliminarModificadorDePersonaje(personaje.getId(), modificador.getId());
            personaje.getModificadores().removeIf(a -> a.getId() == modificador.getId());
        } catch (Exception e) {
            System.err
                    .println("Error al eliminar modificador: " + e.getMessage());
        }
    }
}
