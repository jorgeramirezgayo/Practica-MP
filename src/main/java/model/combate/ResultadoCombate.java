package model.combate;

import model.personaje.Personaje;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ResultadoCombate {
    private int id;
    private int idDesafio;
    private int idJugadorDesafiante;
    private int idJugadorDesafiado;
    private int idJugadorVencedor; // 0 si empate
    private int rondasEmpleadas;
    private LocalDateTime fechaCombate;
    private int oroGanado;
    private List<String> registroRondas; // Descripción de cada ronda
    private boolean desafianteMantuvieronEsbirros;
    private boolean desafiadoMantuvieronEsbirros;
    private boolean vistoPorDesafiante = false;
    private boolean vistoPorDesafiado = false;
    private Personaje personajeInicialDesafiante;
    private Personaje personajeInicialDesafiado;

    public ResultadoCombate() {
        this.registroRondas = new ArrayList<>();
        this.fechaCombate = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdDesafio() {
        return idDesafio;
    }

    public void setIdDesafio(int idDesafio) {
        this.idDesafio = idDesafio;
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

    public int getIdJugadorVencedor() {
        return idJugadorVencedor;
    }

    public void setIdJugadorVencedor(int idJugadorVencedor) {
        this.idJugadorVencedor = idJugadorVencedor;
    }

    public int getRondasEmpleadas() {
        return rondasEmpleadas;
    }

    public void setRondasEmpleadas(int rondasEmpleadas) {
        this.rondasEmpleadas = rondasEmpleadas;
    }

    public LocalDateTime getFechaCombate() {
        return fechaCombate;
    }

    public void setFechaCombate(LocalDateTime fechaCombate) {
        this.fechaCombate = fechaCombate;
    }

    public int getOroGanado() {
        return oroGanado;
    }

    public void setOroGanado(int oroGanado) {
        this.oroGanado = oroGanado;
    }

    public List<String> getRegistroRondas() {
        return registroRondas;
    }

    public void setRegistroRondas(List<String> registroRondas) {
        this.registroRondas = registroRondas;
    }

    public void agregarRegistroRonda(String registro) {
        this.registroRondas.add(registro);
    }

    public boolean isDesafianteMantuvieronEsbirros() {
        return desafianteMantuvieronEsbirros;
    }

    public void setDesafianteMantuvieronEsbirros(boolean desafianteMantuvieronEsbirros) {
        this.desafianteMantuvieronEsbirros = desafianteMantuvieronEsbirros;
    }

    public boolean isDesafiadoMantuvieronEsbirros() {
        return desafiadoMantuvieronEsbirros;
    }

    public void setDesafiadoMantuvieronEsbirros(boolean desafiadoMantuvieronEsbirros) {
        this.desafiadoMantuvieronEsbirros = desafiadoMantuvieronEsbirros;
    }

    public boolean isVistoPorDesafiante() {
        return vistoPorDesafiante;
    }

    public void setVistoPorDesafiante(boolean visto) {
        this.vistoPorDesafiante = visto;
    }

    public boolean isVistoPorDesafiado() {
        return vistoPorDesafiado;
    }

    public void setVistoPorDesafiado(boolean visto) {
        this.vistoPorDesafiado = visto;
    }

    // Método útil para marcar visto según el ID del jugador
    public void marcarComoVisto(int idJugador) {
        if (idJugador == getIdJugadorDesafiante()) {
            this.vistoPorDesafiante = true;
        } else if (idJugador == getIdJugadorDesafiado()) {
            this.vistoPorDesafiado = true;
        }
    }

    public Personaje getPersonajeInicialDesafiante() {
        return personajeInicialDesafiante;
    }

    public void setPersonajeInicialDesafiante(Personaje personajeInicialDesafiante) {
        this.personajeInicialDesafiante = personajeInicialDesafiante;
    }

    public Personaje getPersonajeInicialDesafiado() {
        return personajeInicialDesafiado;
    }

    public void setPersonajeInicialDesafiado(Personaje personajeInicialDesafiado) {
        this.personajeInicialDesafiado = personajeInicialDesafiado;
    }

    public String getResultadoTexto() {
        if (idJugadorVencedor == 0) {
            return "EMPATE";
        }
        return "Vencedor: Jugador #" + idJugadorVencedor;
    }

    @Override
    public String toString() {
        return "Combate #" + id + " - " + getResultadoTexto() +
                " (" + rondasEmpleadas + " rondas, " + oroGanado + " oro)";
    }
}
