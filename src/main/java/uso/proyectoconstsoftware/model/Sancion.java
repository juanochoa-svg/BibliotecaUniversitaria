package uso.proyectoconstsoftware.model;

import uso.proyectoconstsoftware.model.estados.EstadoSancion;
import java.time.LocalDate;

/**
 * Consecuencia de negocio aplicada a un usuario por incumplimientos.
 */
public class Sancion {
    private final int idSancion;
    private final int idUsuario;
    private final int idPrestamo;
    private final LocalDate fechaInicio; //Fecha en la que se devolvió el libro
    private final int dias;
    private final String motivo; //Nota sobre el motivo de esa sanción
    private EstadoSancion estado; //ACTIVA, CUMPLIDA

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

        this.idSancion = id;
        this.idUsuario = usuarioId;
        this.idPrestamo = prestamoId;
        this.fechaInicio = fechaInicio;
        this.dias = dias;
        this.motivo = motivo;
        this.estado = estado;
    }

    public int getIdSancion() {
        return idSancion;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public int getIdPrestamo() {
        return idPrestamo;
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
