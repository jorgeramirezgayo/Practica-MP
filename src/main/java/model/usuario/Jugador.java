package model.usuario;

import model.personaje.Personaje;
import java.time.LocalDateTime;

public class Jugador extends Usuario {
    private String numeroRegistro; // Formato LNNLL
    private Personaje personaje;
    private LocalDateTime ultimaDerrota;

    public Jugador(String nombre, String nick, String password) {
        super(nombre, nick, password);
        this.numeroRegistro = null;
    }

    public Jugador(String nombre, String nick, String password, String numeroRegistro) {
        super(nombre, nick, password);
        this.numeroRegistro = numeroRegistro;
    }

    public String getNumeroRegistro() {
        return numeroRegistro;
    }

    public void setNumeroRegistro(String numeroRegistro) {
        this.numeroRegistro = numeroRegistro;
    }

    public Personaje getPersonaje() {
        return personaje;
    }

    public void setPersonaje(Personaje personaje) {
        this.personaje = personaje;
    }

    public LocalDateTime getUltimaDerrota() {
        return ultimaDerrota;
    }

    public void setUltimaDerrota(LocalDateTime ultimaDerrota) {
        this.ultimaDerrota = ultimaDerrota;
    }

    public boolean puedeSerDesafiado() {
        if (ultimaDerrota == null) {
            return true;
        }
        LocalDateTime limite = LocalDateTime.now().minusHours(24);
        return ultimaDerrota.isBefore(limite);
    }

    @Override
    public String getTipo() {
        return "Jugador";
    }

    @Override
    public String toString() {
        return super.toString() + " [" + numeroRegistro + "]" +
                (personaje != null ? " - " + personaje.getNombre() : "");
    }
}
