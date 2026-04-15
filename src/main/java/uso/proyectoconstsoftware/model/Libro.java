package uso.proyectoconstsoftware.model;

/**
 * Contiene la información bibliográfica básica de un libro.
 */
public class Libro {
    private String titulo, autor, anio, edicion, lugar;

    /**
     * Construye un libro con los metadatos usados por el catálogo.
     */
    public Libro(String titulo, String autor, String anio, String edicion, String lugar) {
        this.titulo = titulo;
        this.autor = autor;
        this.anio = anio;
        this.edicion = edicion;
        this.lugar = lugar;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public void setAnio(String anio) {
        this.anio = anio;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getAnio() {
        return anio;
    }

    public String getEdicion() {
        return edicion;
    }

    public String getLugar() {
        return lugar;
    }
}
