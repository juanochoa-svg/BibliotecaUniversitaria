package uso.proyectoconstsoftware.model;

import java.time.LocalDate;

/**
 * Entidad de dominio que representa un prestamo del catalogo.
 */
public class Prestamo {
    private final int id;
    private final int usuarioId;
    private final int libroId;
    private final LocalDate fechaPrestamo;
    private final LocalDate fechaLimite;
    private LocalDate fechaDevolucionReal;
    private EstadoPrestamo estado;

    public Prestamo(
            int id,
            int usuarioId,
            int libroId,
            LocalDate fechaPrestamo,
            LocalDate fechaLimite,
            LocalDate fechaDevolucionReal,
            EstadoPrestamo estado
    ) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.libroId = libroId;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaLimite = fechaLimite;
        this.fechaDevolucionReal = fechaDevolucionReal;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public int getLibroId() {
        return libroId;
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
