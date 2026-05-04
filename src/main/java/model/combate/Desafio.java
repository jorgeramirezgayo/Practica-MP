package model.combate;

import model.enums.EstadoDesafio;
import model.modificador.Modificador;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Desafio {
    private int id;
    private int idJugadorDesafiante;
    private int idJugadorDesafiado;
    private int oroApostado;
    private EstadoDesafio estado;
    private LocalDateTime fechaCreacion;
    private List<Modificador> modificadoresDesafiante;
    private List<Modificador> modificadoresDesafiado;

    public Desafio(int idJugadorDesafiante, int idJugadorDesafiado, int oroApostado) {
        this.idJugadorDesafiante = idJugadorDesafiante;
        this.idJugadorDesafiado = idJugadorDesafiado;
        this.oroApostado = oroApostado;
        this.estado = EstadoDesafio.PENDIENTE_VALIDACION;
        this.fechaCreacion = LocalDateTime.now();
        this.modificadoresDesafiante = new ArrayList<>();
        this.modificadoresDesafiado = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdJugadorDesafiante() {
        return idJugadorDesafiante;
    }

    public void setIdJugadorDesafiante(int idJugadorDesafiante) {
        this.idJugadorDesafiante = idJugadorDesafiante;
    }

    public int getIdJugadorDesafiado() {
        return idJugadorDesafiado;
    }

    public void setIdJugadorDesafiado(int idJugadorDesafiado) {
        this.idJugadorDesafiado = idJugadorDesafiado;
    }

    public int getOroApostado() {
        return oroApostado;
    }

    public void setOroApostado(int oroApostado) {
        this.oroApostado = oroApostado;
    }

    public EstadoDesafio getEstado() {
        return estado;
    }

    public void setEstado(EstadoDesafio estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public List<Modificador> getModificadoresDesafiante() {
        return modificadoresDesafiante;
    }

    public void setModificadoresDesafiante(List<Modificador> modificadoresDesafiante) {
        this.modificadoresDesafiante = modificadoresDesafiante;
    }

    public List<Modificador> getModificadoresDesafiado() {
        return modificadoresDesafiado;
    }

    public void setModificadoresDesafiado(List<Modificador> modificadoresDesafiado) {
        this.modificadoresDesafiado = modificadoresDesafiado;
    }

    @Override
    public String toString() {
        return "Desafío #" + id + " - Estado: " + estado + ", Oro apostado: " + oroApostado;
    }
}
