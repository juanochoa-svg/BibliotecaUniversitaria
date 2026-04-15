package uso.proyectoconstsoftware.model;

/**
 * Relaciona a un usuario con un libro prestado y su fecha límite de entrega.
 */
public class Prestamo {
    private UsuarioBiblioteca usuario;
    private Libro libro;
    private Boolean estatus;
    private FechaDevolucion fecha;

    /**
     * Construye un préstamo con su estado y fecha comprometida de devolución.
     */
    public Prestamo(UsuarioBiblioteca usuario, Libro libro, Boolean estatus, FechaDevolucion fecha) {
        this.usuario = usuario;
        this.libro = libro;
        this.estatus = estatus;
        this.fecha = fecha;
    }

    public void setUsuario(UsuarioBiblioteca usuario) {
        this.usuario = usuario;
    }

    public void setLibro(Libro libro) {
        this.libro = libro;
    }

    public void setEstatus(Boolean estatus) {
        this.estatus = estatus;
    }

    public void setFecha(FechaDevolucion fecha) {
        this.fecha = fecha;
    }

    public UsuarioBiblioteca getUsuario() {
        return usuario;
    }

    public Libro getLibro() {
        return libro;
    }

    public Boolean getEstatus() {
        return estatus;
    }

    public FechaDevolucion getFecha() {
        return fecha;
    }
}
