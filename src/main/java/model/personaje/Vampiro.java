package model.personaje;

import model.esbirro.Esbirro;
import model.esbirro.EsbirroHumano;
import model.habilidad.Disciplina;
import model.habilidad.HabilidadEspecial;

public class Vampiro extends Personaje {
    private int puntosSangre; // Máximo 10
    private int edad;

    public Vampiro(String nombre, int poder, int edad) {
        super(nombre, poder);
        this.edad = edad;
        this.puntosSangre = 0; // Empieza con sangre en 0
    }

    public Vampiro(Vampiro original) {
        super(original);
        this.puntosSangre = original.puntosSangre;
        this.edad = original.edad;
    }

    public int getPuntosSangre() {
        return puntosSangre;
    }

    public void setPuntosSangre(int puntosSangre) {
        if (puntosSangre < 0 || puntosSangre > 10) {
            throw new IllegalArgumentException("Los puntos de sangre deben estar entre 0 y 10");
        }
        this.puntosSangre = puntosSangre;
    }

    public void consumirSangre(int cantidad) {
        setPuntosSangre(this.puntosSangre - cantidad);
    }

    public void recuperarSangre(int cantidad) {
        int nuevoPuntos = Math.min(this.puntosSangre + cantidad, 10);
        setPuntosSangre(nuevoPuntos);
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    @Override
    public void setHabilidadEspecial(HabilidadEspecial habilidad) {
        if (habilidad != null && !(habilidad instanceof Disciplina)) {
            throw new IllegalArgumentException("Un vampiro solo puede tener Disciplinas");
        }
        super.setHabilidadEspecial(habilidad);
    }

    public Disciplina getDisciplina() {
        return (Disciplina) habilidadEspecial;
    }

    @Override
    public void agregarEsbirro(Esbirro esbirro) {
        if (esbirro instanceof EsbirroHumano) {
            throw new IllegalArgumentException("REGLA DE SANGRE: Un vampiro no puede tener esbirros humanos.");
        }
        super.agregarEsbirro(esbirro);
    }

    @Override
    public void prepararParaCombate() {
        this.salud = 5;
        this.puntosSangre = 10;
    }

    @Override
    public String getTipo() {
        return "Vampiro";
    }

    @Override
    public String toString() {
        return super.toString() + ", Edad: " + edad + ", Sangre: " + puntosSangre;
    }
}
