package es.izquierdofp.retrovid.modelo;

public class Valoracion {

    private int id;
    private int peliculaId;
    private int socioId;
    private int puntuacion;
    private String comentario;
    private String fecha;

    public Valoracion() {
    }

    public Valoracion(int peliculaId, int socioId, int puntuacion, String comentario, String fecha) {
        this.peliculaId = peliculaId;
        this.socioId = socioId;
        this.puntuacion = puntuacion;
        this.comentario = comentario;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPeliculaId() {
        return peliculaId;
    }

    public void setPeliculaId(int v) {
        this.peliculaId = v;
    }

    public int getSocioId() {
        return socioId;
    }

    public void setSocioId(int v) {
        this.socioId = v;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(int v) {
        this.puntuacion = v;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String v) {
        this.comentario = v;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String v) {
        this.fecha = v;
    }
}
