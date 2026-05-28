package uso.proyectoconstsoftware.model;

import uso.proyectoconstsoftware.model.estados.TipoEjemplar;
import uso.proyectoconstsoftware.model.estados.EstadoLibro;
import uso.proyectoconstsoftware.model.estados.Planteles;

/**
 * Representa una copia fisica de un titulo dentro de una biblioteca.
 */
public class EjemplarLibro {
    private int id; //Identifica al ejemplar físico 
    private int libroId; //Identifica a qué título pertenece ese ejemplar
    private int numeroEjemplar;
    private TipoEjemplar tipo; //De consulta o de préstamo
    private EstadoLibro estado; //Prestado, Disponible, No disponible
    private Planteles plantel;
    private String nota;

    /**
     * Crea una instancia de EjemplarLibro con los datos proporcionados.
     *
     * @param id identificador del registro.
     * @param libroId valor de libroId usado por la operacion.
     * @param numeroEjemplar valor de numeroEjemplar usado por la operacion.
     * @param tipo tipo de ejemplar.
     * @param estado estado que se aplicara o consultara.
     * @param plantel plantel universitario asociado.
     * @param nota nota descriptiva del ejemplar.
     */
    public EjemplarLibro(
            int id,
            int libroId,
            int numeroEjemplar,
            TipoEjemplar tipo,
            EstadoLibro estado,
            Planteles plantel,
            String nota) {
        this.id = id;
        this.libroId = libroId;
        this.numeroEjemplar = numeroEjemplar;
        this.tipo = tipo;
        this.estado = estado;
        this.plantel = plantel;
        this.nota = nota;
    }

    /**
     * Obtiene el valor de id.
     *
     * @return valor numerico solicitado.
     */
    public int getId() {
        return id;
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
     * Obtiene el valor de numeroEjemplar.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroEjemplar() {
        return numeroEjemplar;
    }

    /**
     * Obtiene el valor de tipo.
     *
     * @return resultado de la operacion.
     */
    public TipoEjemplar getTipo() {
        return tipo;
    }

    /**
     * Obtiene el valor de estado.
     *
     * @return resultado de la operacion.
     */
    public EstadoLibro getEstado() {
        return estado;
    }

    /**
     * Obtiene el valor de plantel.
     *
     * @return resultado de la operacion.
     */
    public Planteles getPlantel() {
        return plantel;
    }

    /**
     * Obtiene el valor de nota.
     *
     * @return texto resultante.
     */
    public String getNota() {
        return nota;
    }

    /**
     * Registra la operacion solicitada en el dominio.
     *
     * @return resultado de la operacion.
     */
    public EstadoLibro registrarPrestamo() {
        if (tipo != TipoEjemplar.PRESTAMO) {
            throw new IllegalStateException("Ejemplar de consulta. No disponible para préstamo.");
        }

        if (estado != EstadoLibro.DISPONIBLE) {
            throw new IllegalStateException("Ejemplar no disponible.");
        }

        estado = EstadoLibro.PRESTADO;
        return getEstado();
    }

    /**
     * Registra la operacion solicitada en el dominio.
     *
     * @return resultado de la operacion.
     */
    public EstadoLibro registrarDevolucion() {
        if (estado != EstadoLibro.PRESTADO) {
            throw new IllegalStateException("Este ejemplar no ha sido prestado.");
        }

        estado = EstadoLibro.DISPONIBLE;
        return getEstado();
    }

    /**
     * Retira el elemento del flujo disponible.
     *
     * @return resultado de la operacion.
     */
    public EstadoLibro retirar() {
        if (estado == EstadoLibro.PRESTADO) {
            throw new IllegalStateException("Ejemplar en préstamo. No se puede retirar.");
        }

        estado = EstadoLibro.NO_DISPONIBLE;
        nota = "Ejemplar retirado.";
        return getEstado();
    }
}
