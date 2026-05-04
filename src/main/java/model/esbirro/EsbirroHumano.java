package model.esbirro;

import model.enums.Lealtad;

public class EsbirroHumano extends Esbirro {
    private Lealtad lealtad;

    public EsbirroHumano(String nombre, int salud, Lealtad lealtad) {
        super(nombre, salud);
        this.lealtad = lealtad;
    }

    public EsbirroHumano(int id, String nombre, int salud, Lealtad lealtad) {
        super(id, nombre, salud);
        this.lealtad = lealtad;
    }

    public Lealtad getLealtad() {
        return lealtad;
    }

    public void setLealtad(Lealtad lealtad) {
        this.lealtad = lealtad;
    }

    @Override
    public String getTipo() {
        return "Humano";
    }

    @Override
    public String toString() {
        return super.toString() + ", Lealtad: " + lealtad;
    }
}
