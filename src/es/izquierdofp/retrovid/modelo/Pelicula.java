package es.izquierdofp.retrovid.modelo;

public class Pelicula {

    private int id;
    private String titulo;
    private String director;
    private int anio;
    private int formatoId;
    private int generoId;
    private int copias;
    private String caratula;

    public Pelicula() {
    }

    public Pelicula(String titulo, String director, int anio, int formatoId, int generoId, int copias, String caratula) {
        this.titulo = titulo;
        this.director = director;
        this.anio = anio;
        this.formatoId = formatoId;
        this.generoId = generoId;
        this.copias = copias;
        this.caratula = caratula;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String v) {
        this.titulo = v;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String v) {
        this.director = v;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int v) {
        this.anio = v;
    }

    public int getFormatoId() {
        return formatoId;
    }

    public void setFormatoId(int v) {
        this.formatoId = v;
    }

    public int getGeneroId() {
        return generoId;
    }

    public void setGeneroId(int v) {
        this.generoId = v;
    }

    public int getCopias() {
        return copias;
    }

    public void setCopias(int v) {
        this.copias = v;
    }

    public String getCaratula() {
        return caratula;
    }

    public void setCaratula(String v) {
        this.caratula = v;
    }
}
