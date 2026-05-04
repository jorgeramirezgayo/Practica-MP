package model.habilidad;

public class Disciplina extends HabilidadEspecial {
    private int costeSangre; // Entre 1 y 3

    public Disciplina(String nombre, int valorAtaque, int valorDefensa, int costeSangre) {
        super(nombre, valorAtaque, valorDefensa);
        setCosteSangre(costeSangre);
    }

    public Disciplina(int id, String nombre, int valorAtaque, int valorDefensa, int costeSangre) {
        super(id, nombre, valorAtaque, valorDefensa);
        setCosteSangre(costeSangre);
    }

    public int getCosteSangre() {
        return costeSangre;
    }

    public void setCosteSangre(int costeSangre) {
        if (costeSangre < 1 || costeSangre > 3) {
            throw new IllegalArgumentException("El coste de sangre debe estar entre 1 y 3");
        }
        this.costeSangre = costeSangre;
    }

    @Override
    public String getTipo() {
        return "Disciplina";
    }

    @Override
    public String toString() {
        return super.toString() + ", Coste sangre: " + costeSangre;
    }
}
