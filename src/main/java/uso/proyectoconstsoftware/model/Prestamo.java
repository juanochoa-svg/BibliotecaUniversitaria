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

    /**
     * Crea una instancia de Prestamo con los datos proporcionados.
     *
     * @param id identificador del registro.
     * @param usuarioId valor de usuarioId usado por la operacion.
     * @param libroId valor de libroId usado por la operacion.
     * @param numeroDeEjemplar valor de numeroDeEjemplar usado por la operacion.
     * @param fechaPrestamo valor de fechaPrestamo usado por la operacion.
     * @param fechaLimite valor de fechaLimite usado por la operacion.
     * @param fechaDevolucionReal valor de fechaDevolucionReal usado por la operacion.
     * @param estado estado que se aplicara o consultara.
     */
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

    /**
     * Obtiene el valor de idPrestamo.
     *
     * @return valor numerico solicitado.
     */
    public int getIdPrestamo() {
        return idPrestamo;
    }

    /**
     * Obtiene el valor de usuarioId.
     *
     * @return valor numerico solicitado.
     */
    public int getUsuarioId() {
        return usuarioId;
    }

    /**
     * Obtiene el valor de libroId.
     *
     * @return valor numerico solicitado.
     */
    public int getLibroId() {
        return libroId;
    }

    /**
     * Obtiene el valor de numeroDeEjemplar.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDeEjemplar() {
        return numeroDeEjemplar;
    }
    
    /**
     * Obtiene el valor de fechaPrestamo.
     *
     * @return resultado de la operacion.
     */
    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    /**
     * Obtiene el valor de fechaLimite.
     *
     * @return resultado de la operacion.
     */
    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    /**
     * Obtiene el valor de fechaDevolucionReal.
     *
     * @return resultado de la operacion.
     */
    public LocalDate getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }

    /**
     * Obtiene el valor de estado.
     *
     * @return resultado de la operacion.
     */
    public EstadoPrestamo getEstado() {
        return estado;
    }

    /**
     * Indica si se cumple la condicion evaluada por este metodo.
     *
     * @param hoy fecha actual usada para evaluar el estado.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
    public boolean estaVencido(LocalDate hoy) {
        return estado == EstadoPrestamo.ACTIVO && hoy.isAfter(fechaLimite);
    }

    /**
     * Registra la operacion solicitada en el dominio.
     *
     * @param fechaDevolucion fecha real de devolucion.
     */
    public void registrarDevolucion(LocalDate fechaDevolucion) {
        if (estado != EstadoPrestamo.ACTIVO) {
            throw new IllegalStateException("El préstamo no está activo.");
        }

        this.fechaDevolucionReal = fechaDevolucion;
        this.estado = EstadoPrestamo.DEVUELTO;
    }

    /**
     * Marca el objeto con el estado correspondiente.
     *
     * @param hoy fecha actual usada para evaluar el estado.
     */
    public void marcarComoVencido(LocalDate hoy) {
        if (estaVencido(hoy)) {
            this.estado = EstadoPrestamo.VENCIDO;
        }
    }
}
