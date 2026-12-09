package es.izquierdofp.retrovid.modelo;

public class Alquiler {

    private int id;
    private int socioId;
    private int peliculaId;
    private String fechaAlquiler;
    private String fechaPrevista;
    private String fechaDevolucion;

    public Alquiler() {
    }

    public Alquiler(int socioId, int peliculaId, String fechaAlquiler, String fechaPrevista, String fechaDevolucion) {
        this.socioId = socioId;
        this.peliculaId = peliculaId;
        this.fechaAlquiler = fechaAlquiler;
        this.fechaPrevista = fechaPrevista;
        this.fechaDevolucion = fechaDevolucion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSocioId() {
        return socioId;
    }

    public void setSocioId(int v) {
        this.socioId = v;
    }

    public int getPeliculaId() {
        return peliculaId;
    }

    public void setPeliculaId(int v) {
        this.peliculaId = v;
    }

    public String getFechaAlquiler() {
        return fechaAlquiler;
    }

    public void setFechaAlquiler(String v) {
        this.fechaAlquiler = v;
    }

    public String getFechaPrevista() {
        return fechaPrevista;
    }

    public void setFechaPrevista(String v) {
        this.fechaPrevista = v;
    }

    public String getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(String v) {
        this.fechaDevolucion = v;
    }
}
