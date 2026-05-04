package model.habilidad;

public class Don extends HabilidadEspecial {
    private int rabiaMinima; // Valor entre 0 y 3

    public Don(String nombre, int valorAtaque, int valorDefensa, int rabiaMinima) {
        super(nombre, valorAtaque, valorDefensa);
        setRabiaMinima(rabiaMinima);
    }

    public Don(int id, String nombre, int valorAtaque, int valorDefensa, int rabiaMinima) {
        super(id, nombre, valorAtaque, valorDefensa);
        setRabiaMinima(rabiaMinima);
    }

    public int getRabiaMinima() {
        return rabiaMinima;
    }

    public void setRabiaMinima(int rabiaMinima) {
        if (rabiaMinima < 0 || rabiaMinima > 3) {
            throw new IllegalArgumentException("La rabia mínima debe estar entre 0 y 3");
        }
        this.rabiaMinima = rabiaMinima;
    }

    @Override
    public String getTipo() {
        return "Don";
    }

    @Override
    public String toString() {
        return super.toString() + ", Rabia mínima: " + rabiaMinima;
    }
}
