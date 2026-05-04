package model.usuario;

public class Administrador extends Usuario {

    public Administrador(String nombre, String nick, String password) {
        super(nombre, nick, password);
    }

    @Override
    public String getTipo() {
        return "Administrador";
    }
}
