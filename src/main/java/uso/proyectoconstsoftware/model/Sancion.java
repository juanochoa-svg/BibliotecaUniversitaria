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

    /**
     * Crea una instancia de Sancion con los datos proporcionados.
     *
     * @param id identificador del registro.
     * @param usuarioId valor de usuarioId usado por la operacion.
     * @param prestamoId valor de prestamoId usado por la operacion.
     * @param fechaInicio fecha inicial de la sancion.
     * @param dias valor de dias usado por la operacion.
     * @param motivo valor de motivo usado por la operacion.
     * @param estado estado que se aplicara o consultara.
     */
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

    /**
     * Obtiene el valor de idSancion.
     *
     * @return valor numerico solicitado.
     */
    public int getIdSancion() {
        return idSancion;
    }

    /**
     * Obtiene el valor de idUsuario.
     *
     * @return valor numerico solicitado.
     */
    public int getIdUsuario() {
        return idUsuario;
    }

    /**
     * Obtiene el valor de idPrestamo.
     *
     * @return valor numerico solicitado.
     */
    public int getIdPrestamo() {
        return idPrestamo;
    }

    /**
     * Obtiene el valor de fechaInicio.
     *
     * @return resultado de la operacion.
     */
    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    /**
     * Obtiene el valor de dias.
     *
     * @return valor numerico solicitado.
     */
    public int getDias() {
        return dias;
    }

    /**
     * Obtiene el valor de motivo.
     *
     * @return texto resultante.
     */
    public String getMotivo() {
        return motivo;
    }

    /**
     * Obtiene el valor de estado.
     *
     * @return resultado de la operacion.
     */
    public EstadoSancion getEstado() {
        return estado;
    }

    /**
     * Obtiene el valor de fechaFin.
     *
     * @return resultado de la operacion.
     */
    public LocalDate getFechaFin() {
        return fechaInicio.plusDays(dias);
    }

    /**
     * Indica si se cumple la condicion evaluada por este metodo.
     *
     * @param hoy fecha actual usada para evaluar el estado.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
    public boolean estaActiva(LocalDate hoy) {
        return estado == EstadoSancion.ACTIVA && !hoy.isAfter(getFechaFin());
    }

    /**
     * Marca el objeto con el estado correspondiente.
     *
     * @param hoy fecha actual usada para evaluar el estado.
     */
    public void marcarCumplida(LocalDate hoy) {
        if (hoy.isAfter(getFechaFin())) {
            this.estado = EstadoSancion.CUMPLIDA;
        }
    }
}
