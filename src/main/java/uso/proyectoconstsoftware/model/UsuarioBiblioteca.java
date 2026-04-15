package uso.proyectoconstsoftware.model;

/**
 * Representa a un usuario activo de biblioteca junto con su préstamo y sanción vigentes.
 */
public class UsuarioBiblioteca {
    private Estudiante usuario;
    private Prestamo prestamo;
    private Sancion sancion;

    /**
     * El usuario inicia sin préstamo ni sanción registrados.
     */
    public UsuarioBiblioteca(Estudiante usuario) {
        this.usuario = usuario;
        this.prestamo = null;
        this.sancion = null;
    }

    public void setUsuario(Estudiante usuario) {
        this.usuario = usuario;
    }

    public void setPrestamo(Prestamo prestamo) {
        this.prestamo = prestamo;
    }

    public void setSancion(Sancion sancion) {
        this.sancion = sancion;
    }

    public Estudiante getUsuario() {
        return usuario;
    }

    public Prestamo getPrestamo() {
        return prestamo;
    }

    public Sancion getSancion() {
        return sancion;
    }
}
