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

    public int getId() {
        return id;
    }

    public int getLibroId() {
        return libroId;
    }

    public int getNumeroEjemplar() {
        return numeroEjemplar;
    }

    public TipoEjemplar getTipo() {
        return tipo;
    }

    public EstadoLibro getEstado() {
        return estado;
    }

    public Planteles getPlantel() {
        return plantel;
    }

    public String getNota() {
        return nota;
    }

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

    public EstadoLibro registrarDevolucion() {
        if (estado != EstadoLibro.PRESTADO) {
            throw new IllegalStateException("Este ejemplar no ha sido prestado.");
        }

        estado = EstadoLibro.DISPONIBLE;
        return getEstado();
    }

    public EstadoLibro retirar() {
        if (estado == EstadoLibro.PRESTADO) {
            throw new IllegalStateException("Ejemplar en préstamo. No se puede retirar.");
        }

        estado = EstadoLibro.NO_DISPONIBLE;
        nota = "Ejemplar retirado.";
        return getEstado();
    }
}
