package uso.proyectoconstsoftware.model;

import uso.proyectoconstsoftware.model.estados.EstadoPrestamo;
import java.time.LocalDate;

/**
 * Entidad de dominio que representa un prestamo del catalogo.
 */
public class Prestamo {
    private final int idPrestamo;
    private final int usuarioId;
    private final int libroId;
    private final int numeroDeEjemplar;
    private final LocalDate fechaPrestamo; //fecha en la que se realizó el préstamo
    private final LocalDate fechaLimite; //fecha límite para devolver el libro
    private LocalDate fechaDevolucionReal; //fecha en la que se devolvió el libro
    private EstadoPrestamo estado; //ACTIVO, DEVUELTO, VENCIDO

    public Prestamo(
            int id,
            int usuarioId,
            int libroId,
            int numeroDeEjemplar,
            LocalDate fechaPrestamo,
            LocalDate fechaLimite,
            LocalDate fechaDevolucionReal,
            EstadoPrestamo estado
    ) {
        this.idPrestamo = id;
        this.usuarioId = usuarioId;
        this.libroId = libroId;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaLimite = fechaLimite;
        this.fechaDevolucionReal = fechaDevolucionReal;
        this.estado = estado;
        this.numeroDeEjemplar = numeroDeEjemplar;
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public int getLibroId() {
        return libroId;
    }

    public int getNumeroDeEjemplar() {
        return numeroDeEjemplar;
    }
    
    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public LocalDate getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }

    public boolean estaVencido(LocalDate hoy) {
        return estado == EstadoPrestamo.ACTIVO && hoy.isAfter(fechaLimite);
    }

    public void registrarDevolucion(LocalDate fechaDevolucion) {
        if (estado != EstadoPrestamo.ACTIVO) {
            throw new IllegalStateException("El préstamo no está activo.");
        }

        this.fechaDevolucionReal = fechaDevolucion;
        this.estado = EstadoPrestamo.DEVUELTO;
    }

    public void marcarComoVencido(LocalDate hoy) {
        if (estaVencido(hoy)) {
            this.estado = EstadoPrestamo.VENCIDO;
        }
    }
}
