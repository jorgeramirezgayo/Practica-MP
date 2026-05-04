package model.personaje;

import model.equipo.Arma;
import model.equipo.Armadura;
import model.esbirro.Esbirro;
import model.habilidad.HabilidadEspecial;
import model.modificador.Modificador;

import java.util.ArrayList;
import java.util.List;

public abstract class Personaje {
    protected int id;
    protected String nombre;
    protected HabilidadEspecial habilidadEspecial;
    protected List<Arma> armas;
    protected List<Arma> armasActivas;
    protected List<Armadura> armaduras;
    protected Armadura armaduraActiva;
    protected List<Esbirro> esbirros;
    protected int oro;
    protected int salud; // Entre 0 y 5
    protected int poder; // Entre 1 y 5
    protected List<Modificador> modificadores;

    public Personaje(String nombre, int poder) {
        this.nombre = nombre;
        setPoder(poder);
        this.salud = 5; // Empieza con salud máxima
        this.oro = 0;
        this.armas = new ArrayList<>();
        this.armasActivas = new ArrayList<>();
        this.armaduras = new ArrayList<>();
        this.esbirros = new ArrayList<>();
        this.modificadores = new ArrayList<>();
    }

    protected Personaje(Personaje original) {
        this.id = original.id;
        this.nombre = original.nombre;
        this.habilidadEspecial = original.habilidadEspecial;
        this.armas = new ArrayList<>(original.armas);
        this.armasActivas = new ArrayList<>(original.armasActivas);
        this.armaduras = new ArrayList<>(original.armaduras);
        this.armaduraActiva = original.armaduraActiva;
        this.esbirros = new ArrayList<>(original.esbirros);
        this.oro = original.oro;
        this.salud = original.salud;
        this.poder = original.poder;
        this.modificadores = new ArrayList<>(original.modificadores);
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

    public HabilidadEspecial getHabilidadEspecial() {
        return habilidadEspecial;
    }

    public void setHabilidadEspecial(HabilidadEspecial habilidadEspecial) {
        this.habilidadEspecial = habilidadEspecial;
    }

    public List<Arma> getArmas() {
        return armas;
    }

    public void setArmas(List<Arma> armas) {
        this.armas = armas;
    }

    public void agregarArma(Arma arma) {
        this.armas.add(arma);
    }

    public List<Arma> getArmasActivas() {
        return armasActivas;
    }

    public void setArmasActivas(List<Arma> armasActivas) {
        this.armasActivas = armasActivas;
    }

    public List<Armadura> getArmaduras() {
        return armaduras;
    }

    public void setArmaduras(List<Armadura> armaduras) {
        this.armaduras = armaduras;
    }

    public void agregarArmadura(Armadura armadura) {
        this.armaduras.add(armadura);
    }

    public Armadura getArmaduraActiva() {
        return armaduraActiva;
    }

    public void setArmaduraActiva(Armadura armaduraActiva) {
        this.armaduraActiva = armaduraActiva;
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

    public int getOro() {
        return oro;
    }

    public void setOro(int oro) {
        if (oro < 0) {
            throw new IllegalArgumentException("El oro no puede ser negativo");
        }
        this.oro = oro;
    }

    public void agregarOro(int cantidad) {
        setOro(this.oro + cantidad);
    }

    public void quitarOro(int cantidad) {
        setOro(this.oro - cantidad);
    }

    public int getSalud() {
        return salud;
    }

    public void setSalud(int salud) {
        if (salud < 0 || salud > 5) {
            throw new IllegalArgumentException("La salud debe estar entre 0 y 5");
        }
        this.salud = salud;
    }

    public int getPoder() {
        return poder;
    }

    public void setPoder(int poder) {
        if (poder < 1 || poder > 5) {
            throw new IllegalArgumentException("El poder debe estar entre 1 y 5");
        }
        this.poder = poder;
    }

    public List<Modificador> getModificadores() {
        return modificadores;
    }

    public void setModificadores(List<Modificador> modificadores) {
        this.modificadores = modificadores;
    }

    public void agregarModificador(Modificador modificador) {
        this.modificadores.add(modificador);
    }

    // Calcula la salud total de todos los esbirros
    public int getSaludTotalEsbirros() {
        int total = 0;
        for (Esbirro esbirro : esbirros) {
            total += esbirro.getSaludTotal();
        }
        return total;
    }

    // Obtiene el modificador total de ataque de las armas activas
    public int getModificadorAtaqueArmas() {
        int total = 0;
        for (Arma arma : armasActivas) {
            total += arma.getModificadorAtaque();
        }
        return total;
    }

    // Obtiene el modificador total de defensa de las armas activas
    public int getModificadorDefensaArmas() {
        int total = 0;
        for (Arma arma : armasActivas) {
            total += arma.getModificadorDefensa();
        }
        return total;
    }

    // Reinicia el estado del personaje para un nuevo combate
    public abstract void prepararParaCombate();

    public Personaje clonarEstadoInicial() {
        if (this instanceof Vampiro) {
            return new Vampiro((Vampiro) this);
        } else if (this instanceof Licantropo) {
            return new Licantropo((Licantropo) this);
        } else if (this instanceof Cazador) {
            return new Cazador((Cazador) this);
        }
        throw new UnsupportedOperationException("Tipo de personaje no soportado para clonación");
    }

    // Obtiene el tipo de personaje
    public abstract String getTipo();

    @Override
    public String toString() {
        return getTipo() + ": " + nombre +
                " (Poder: " + poder + ", Salud: " + salud + ", Oro: " + oro + ")";
    }
}
