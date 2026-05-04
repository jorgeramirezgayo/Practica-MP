package model.modificador;

import model.enums.TipoModificador;

public class Modificador {
    private int id;
    private String nombre;
    private int valor; // Entre 1 y 5
    private TipoModificador tipo;

    public Modificador(String nombre, int valor, TipoModificador tipo) {
        this.nombre = nombre;
        setValor(valor);
        this.tipo = tipo;
    }

    public Modificador(int id, String nombre, int valor, TipoModificador tipo) {
        this.id = id;
        this.nombre = nombre;
        setValor(valor);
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

    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        if (valor < 1 || valor > 5) {
            throw new IllegalArgumentException("El valor del modificador debe estar entre 1 y 5");
        }
        this.valor = valor;
    }

    public TipoModificador getTipo() {
        return tipo;
    }

    public void setTipo(TipoModificador tipo) {
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return tipo + ": " + nombre + " (valor: " + valor + ")";
    }
}
