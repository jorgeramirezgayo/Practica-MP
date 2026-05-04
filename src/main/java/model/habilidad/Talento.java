package model.habilidad;

public class Talento extends HabilidadEspecial {

    public Talento(String nombre, int valorAtaque, int valorDefensa) {
        super(nombre, valorAtaque, valorDefensa);
    }

    public Talento(int id, String nombre, int valorAtaque, int valorDefensa) {
        super(id, nombre, valorAtaque, valorDefensa);
    }

    @Override
    public String getTipo() {
        return "Talento";
    }
}
