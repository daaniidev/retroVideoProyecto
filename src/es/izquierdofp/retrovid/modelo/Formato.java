package es.izquierdofp.retrovid.modelo;

public class Formato {

    private int id;
    private String nombre;

    public Formato() {
    }

    public Formato(String nombre) {
        this.nombre = nombre;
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

    public void setNombre(String v) {
        this.nombre = v;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
