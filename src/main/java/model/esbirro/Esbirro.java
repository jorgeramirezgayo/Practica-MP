package model.esbirro;

import java.util.ArrayList;
import java.util.List;

public abstract class Esbirro {
    protected int id;
    protected String nombre;
    protected int salud; // Entre 1 y 3
    protected List<Esbirro> esbirros; // Solo para demonios, pero lo ponemos aquí para simplicidad

    public Esbirro(String nombre, int salud) {
        this.nombre = nombre;
        setSalud(salud);
        this.esbirros = new ArrayList<>();
    }

    public Esbirro(int id, String nombre, int salud) {
        this.id = id;
        this.nombre = nombre;
        setSalud(salud);
        this.esbirros = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getSalud() {
        return salud;
    }

    public void setSalud(int salud) {
        if (salud < 1 || salud > 3) {
            throw new IllegalArgumentException("La salud del esbirro debe estar entre 1 y 3");
        }
        this.salud = salud;
    }

    public List<Esbirro> getEsbirros() {
        return esbirros;
    }

    public void setEsbirros(List<Esbirro> esbirros) {
        this.esbirros = esbirros;
    }

    public void agregarEsbirro(Esbirro esbirro) {
        this.esbirros.add(esbirro);
    }

    // Calcula la salud total recursivamente (para demonios con esbirros)
    public int getSaludTotal() {
        int total = this.salud;
        for (Esbirro esbirro : esbirros) {
            total += esbirro.getSaludTotal();
        }
        return total;
    }

    public abstract String getTipo();

    @Override
    public String toString() {
        return getTipo() + ": " + nombre + " (Salud: " + salud + ")";
    }
}
