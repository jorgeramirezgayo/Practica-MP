package model.equipo;

import model.enums.TipoArma;

public class Arma {
    private int id;
    private String nombre;
    private int modificadorAtaque; // Entre 1 y 3
    private int modificadorDefensa; // Entre 1 y 3 (puede ser 0)
    private TipoArma tipo;

    public Arma(String nombre, int modificadorAtaque, int modificadorDefensa, TipoArma tipo) {
        this.nombre = nombre;
        setModificadorAtaque(modificadorAtaque);
        setModificadorDefensa(modificadorDefensa);
        this.tipo = tipo;
    }

    public Arma(int id, String nombre, int modificadorAtaque, int modificadorDefensa, TipoArma tipo) {
        this.id = id;
        this.nombre = nombre;
        setModificadorAtaque(modificadorAtaque);
        setModificadorDefensa(modificadorDefensa);
        this.tipo = tipo;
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

    public int getModificadorAtaque() {
        return modificadorAtaque;
    }

    public void setModificadorAtaque(int modificadorAtaque) {
        if (modificadorAtaque < 1 || modificadorAtaque > 3) {
            throw new IllegalArgumentException("El modificador de ataque debe estar entre 1 y 3");
        }
        this.modificadorAtaque = modificadorAtaque;
    }

    public int getModificadorDefensa() {
        return modificadorDefensa;
    }

    public void setModificadorDefensa(int modificadorDefensa) {
        if (modificadorDefensa < 0 || modificadorDefensa > 3) {
            throw new IllegalArgumentException("El modificador de defensa debe estar entre 0 y 3");
        }
        this.modificadorDefensa = modificadorDefensa;
    }

    public TipoArma getTipo() {
        return tipo;
    }

    public void setTipo(TipoArma tipo) {
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return nombre + " (" + tipo + ") - Ataque: +" + modificadorAtaque + 
               ", Defensa: +" + modificadorDefensa;
    }
}
