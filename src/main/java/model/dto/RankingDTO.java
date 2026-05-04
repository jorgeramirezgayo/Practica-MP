package model.dto;

public class RankingDTO {
    private String nick;
    private String nombrePersonaje;
    private int oro;

    public RankingDTO(String nick, String nombrePersonaje, int oro) {
        this.nick = nick;
        this.nombrePersonaje = nombrePersonaje;
        this.oro = oro;
    }

    public String getNick() {
        return nick;
    }

    public String getNombrePersonaje() {
        return nombrePersonaje;
    }

    public int getOro() {
        return oro;
    }
}
