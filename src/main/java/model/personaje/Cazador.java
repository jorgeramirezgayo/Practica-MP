package model.personaje;

import model.habilidad.Talento;
import model.habilidad.HabilidadEspecial;

public class Cazador extends Personaje {
    private int voluntad; // Entre 0 y 3, empieza en 3 cada combate

    public Cazador(String nombre, int poder) {
        super(nombre, poder);
        this.voluntad = 3;
    }

    public Cazador(Cazador original) {
        super(original);
        this.voluntad = original.voluntad;
    }

    public int getVoluntad() {
        return voluntad;
    }

    public void setVoluntad(int voluntad) {
        if (voluntad < 0 || voluntad > 3) {
            throw new IllegalArgumentException("La voluntad debe estar entre 0 y 3");
        }
        this.voluntad = voluntad;
    }

    public void decrementarVoluntad() {
        if (voluntad > 0) {
            voluntad--;
        }
    }

    @Override
    public void setSalud(int salud) {
        super.setSalud(salud);
    }

    @Override
    public void setHabilidadEspecial(HabilidadEspecial habilidad) {
        if (habilidad != null && !(habilidad instanceof Talento)) {
            throw new IllegalArgumentException("Un cazador solo puede tener Talentos");
        }
        super.setHabilidadEspecial(habilidad);
    }

    public Talento getTalento() {
        return (Talento) habilidadEspecial;
    }

    @Override
    public void prepararParaCombate() {
        this.salud = 5;
        this.voluntad = 3;
    }

    @Override
    public String getTipo() {
        return "Cazador";
    }

    @Override
    public String toString() {
        return super.toString() + ", Voluntad: " + voluntad;
    }
}
