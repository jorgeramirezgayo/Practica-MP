package model.personaje;

import model.habilidad.Don;
import model.habilidad.HabilidadEspecial;

public class Licantropo extends Personaje {
    private int rabia; // Entre 0 y 3, empieza en 0 cada combate

    public Licantropo(String nombre, int poder) {
        super(nombre, poder);
        this.rabia = 0;
    }

    public Licantropo(Licantropo original) {
        super(original);
        this.rabia = original.rabia;
    }

    public int getRabia() {
        return rabia;
    }

    public void setRabia(int rabia) {
        if (rabia < 0 || rabia > 3) {
            throw new IllegalArgumentException("La rabia debe estar entre 0 y 3");
        }
        this.rabia = rabia;
    }

    public void incrementarRabia() {
        if (rabia < 3) {
            rabia++;
        }
    }

    @Override
    public void setSalud(int salud) {
        super.setSalud(salud);
    }

    @Override
    public void setHabilidadEspecial(HabilidadEspecial habilidad) {
        if (habilidad != null && !(habilidad instanceof Don)) {
            throw new IllegalArgumentException("Un licántropo solo puede tener Dones");
        }
        super.setHabilidadEspecial(habilidad);
    }

    public Don getDon() {
        return (Don) habilidadEspecial;
    }

    @Override
    public void prepararParaCombate() {
        this.salud = 5;
        this.rabia = 0;
    }

    @Override
    public String getTipo() {
        return "Licántropo";
    }

    @Override
    public String toString() {
        return super.toString() + ", Rabia: " + rabia;
    }
}
