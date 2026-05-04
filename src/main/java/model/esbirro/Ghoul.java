package model.esbirro;

public class Ghoul extends Esbirro {
    private int dependencia; // Entre 1 y 5

    public Ghoul(String nombre, int salud, int dependencia) {
        super(nombre, salud);
        setDependencia(dependencia);
    }

    public Ghoul(int id, String nombre, int salud, int dependencia) {
        super(id, nombre, salud);
        setDependencia(dependencia);
    }

    public int getDependencia() {
        return dependencia;
    }

    public void setDependencia(int dependencia) {
        if (dependencia < 1 || dependencia > 5) {
            throw new IllegalArgumentException("La dependencia debe estar entre 1 y 5");
        }
        this.dependencia = dependencia;
    }

    @Override
    public String getTipo() {
        return "Ghoul";
    }

    @Override
    public String toString() {
        return super.toString() + ", Dependencia: " + dependencia;
    }
}
