package model.esbirro;

public class Demonio extends Esbirro {
    private String pacto;

    public Demonio(String nombre, int salud, String pacto) {
        super(nombre, salud);
        this.pacto = pacto;
    }

    public Demonio(int id, String nombre, int salud, String pacto) {
        super(id, nombre, salud);
        this.pacto = pacto;
    }

    public String getPacto() {
        return pacto;
    }

    public void setPacto(String pacto) {
        this.pacto = pacto;
    }

    @Override
    public String getTipo() {
        return "Demonio";
    }

    @Override
    public String toString() {
        String str = super.toString() + ", Pacto: " + pacto;
        if (!esbirros.isEmpty()) {
            str += " (tiene " + esbirros.size() + " esbirros)";
        }
        return str;
    }
}
