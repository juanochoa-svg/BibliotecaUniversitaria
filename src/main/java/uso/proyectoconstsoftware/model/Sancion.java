package uso.proyectoconstsoftware.model;

import java.time.LocalDate;

/**
 * Consecuencia de negocio aplicada a un usuario por incumplimientos.
 */
public class Sancion {
    private final int id;
    private final int usuarioId;
    private final int prestamoId;
    private final LocalDate fechaInicio;
    private final int dias;
    private final String motivo;
    private EstadoSancion estado;

    public Sancion(
            int id,
            int usuarioId,
            int prestamoId,
            LocalDate fechaInicio,
            int dias,
            String motivo,
            EstadoSancion estado
    ) {
        if (dias < 0) {
            throw new IllegalArgumentException("Los dias de sancion no pueden ser negativos.");
        }

        this.id = id;
        this.usuarioId = usuarioId;
        this.prestamoId = prestamoId;
        this.fechaInicio = fechaInicio;
        this.dias = dias;
        this.motivo = motivo;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public int getPrestamoId() {
        return prestamoId;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public int getDias() {
        return dias;
    }

    public String getMotivo() {
        return motivo;
    }

    public EstadoSancion getEstado() {
        return estado;
    }

    public LocalDate getFechaFin() {
        return fechaInicio.plusDays(dias);
    }

    public boolean estaActiva(LocalDate hoy) {
        return estado == EstadoSancion.ACTIVA && !hoy.isAfter(getFechaFin());
    }

    public void marcarCumplida(LocalDate hoy) {
        if (hoy.isAfter(getFechaFin())) {
            this.estado = EstadoSancion.CUMPLIDA;
        }
    }
}
