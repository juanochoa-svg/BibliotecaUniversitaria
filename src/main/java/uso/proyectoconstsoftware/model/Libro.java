package uso.proyectoconstsoftware.model;

public class Libro {
    private int id;
    private String titulo;
    private String autor;
    private String anio;
    private String edicion;
    private String lugar;
    private int ejemplaresTotales;
    private int prestados;
    private int disponibles;

    public Libro() {
    }

    public Libro(String titulo, String autor, String anio, String edicion, String lugar) {
        this(titulo, autor, anio, edicion, lugar, 1, 0, 1);
    }

    public Libro(int id, String titulo, String autor, String anio, String edicion, String lugar) {
        this(id, titulo, autor, anio, edicion, lugar, 1, 0, 1);
    }

    public Libro(
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar,
            int ejemplaresTotales,
            int prestados,
            int disponibles) {
        this(0, titulo, autor, anio, edicion, lugar, ejemplaresTotales, prestados, disponibles);
    }

    public Libro(
            int id,
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar,
            int ejemplaresTotales,
            int prestados,
            int disponibles) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.anio = anio;
        this.edicion = edicion;
        this.lugar = lugar;
        this.ejemplaresTotales = ejemplaresTotales;
        this.prestados = prestados;
        this.disponibles = disponibles;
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

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getAnio() {
        return anio;
    }

    public void setAnio(String anio) {
        this.anio = anio;
    }

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public int getEjemplaresTotales() {
        return ejemplaresTotales;
    }

    public void setEjemplaresTotales(int ejemplaresTotales) {
        this.ejemplaresTotales = ejemplaresTotales;
    }

    public int getPrestados() {
        return prestados;
    }

    public void setPrestados(int prestados) {
        this.prestados = prestados;
    }

    public int getDisponibles() {
        return disponibles;
    }

    public void setDisponibles(int disponibles) {
        this.disponibles = disponibles;
    }

}
