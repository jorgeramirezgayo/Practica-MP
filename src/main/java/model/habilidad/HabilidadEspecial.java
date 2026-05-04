package model.habilidad;

public abstract class HabilidadEspecial {
    protected int id;
    protected String nombre;
    protected int valorAtaque; // Entre 1 y 3
    protected int valorDefensa; // Entre 1 y 3

    public HabilidadEspecial(String nombre, int valorAtaque, int valorDefensa) {
        this.nombre = nombre;
        setValorAtaque(valorAtaque);
        setValorDefensa(valorDefensa);
    }

    public HabilidadEspecial(int id, String nombre, int valorAtaque, int valorDefensa) {
        this.id = id;
        this.nombre = nombre;
        setValorAtaque(valorAtaque);
        setValorDefensa(valorDefensa);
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

    public int getValorAtaque() {
        return valorAtaque;
    }

    public void setValorAtaque(int valorAtaque) {
        if (valorAtaque < 1 || valorAtaque > 3) {
            throw new IllegalArgumentException("El valor de ataque debe estar entre 1 y 3");
        }
        this.valorAtaque = valorAtaque;
    }

    public int getValorDefensa() {
        return valorDefensa;
    }

    public void setValorDefensa(int valorDefensa) {
        if (valorDefensa < 1 || valorDefensa > 3) {
            throw new IllegalArgumentException("El valor de defensa debe estar entre 1 y 3");
        }
        this.valorDefensa = valorDefensa;
    }

    public abstract String getTipo();

    @Override
    public String toString() {
        return getTipo() + ": " + nombre + " (Ataque: " + valorAtaque + ", Defensa: " + valorDefensa + ")";
    }
}
