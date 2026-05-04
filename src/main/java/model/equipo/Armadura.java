package model.equipo;

public class Armadura {
    private int id;
    private String nombre;
    private int modificadorDefensa; // Entre 1 y 3
    private int modificadorAtaque; // Entre 0 y 3 (puede ser 0)

    public Armadura(String nombre, int modificadorDefensa, int modificadorAtaque) {
        this.nombre = nombre;
        setModificadorDefensa(modificadorDefensa);
        setModificadorAtaque(modificadorAtaque);
    }

    public Armadura(int id, String nombre, int modificadorDefensa, int modificadorAtaque) {
        this.id = id;
        this.nombre = nombre;
        setModificadorDefensa(modificadorDefensa);
        setModificadorAtaque(modificadorAtaque);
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

    public int getModificadorDefensa() {
        return modificadorDefensa;
    }

    public void setModificadorDefensa(int modificadorDefensa) {
        if (modificadorDefensa < 1 || modificadorDefensa > 3) {
            throw new IllegalArgumentException("El modificador de defensa debe estar entre 1 y 3");
        }
        this.modificadorDefensa = modificadorDefensa;
    }

    public int getModificadorAtaque() {
        return modificadorAtaque;
    }

    public void setModificadorAtaque(int modificadorAtaque) {
        if (modificadorAtaque < 0 || modificadorAtaque > 3) {
            throw new IllegalArgumentException("El modificador de ataque debe estar entre 0 y 3");
        }
        this.modificadorAtaque = modificadorAtaque;
    }

    @Override
    public String toString() {
        return nombre + " - Defensa: +" + modificadorDefensa + 
               ", Ataque: +" + modificadorAtaque;
    }
}
