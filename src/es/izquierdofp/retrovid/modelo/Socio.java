package es.izquierdofp.retrovid.modelo;

public class Socio {

    private int id;
    private String nombre;
    private String email;
    private String telefono;
    private String alta;
    private boolean vip;
    private String foto;

    public Socio() {
    }

    public Socio(String nombre, String email, String telefono, String alta, boolean vip, String foto) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.alta = alta;
        this.vip = vip;
        this.foto = foto;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String v) {
        this.email = v;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String v) {
        this.telefono = v;
    }

    public String getAlta() {
        return alta;
    }

    public void setAlta(String v) {
        this.alta = v;
    }

    public boolean isVip() {
        return vip;
    }

    public void setVip(boolean v) {
        this.vip = v;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String v) {
        this.foto = v;
    }
}
