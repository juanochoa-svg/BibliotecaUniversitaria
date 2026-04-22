package uso.proyectoconstsoftware.model;

/**
 * Representa una copia fisica de un titulo dentro de una biblioteca.
 */
public class EjemplarLibro {
    private int id;
    private int libroId;
    private int numeroEjemplar;
    private TipoEjemplar tipo;
    private EstadoLibro estado;
    private String plantel;
    private String nota;

    public EjemplarLibro(
            int id,
            int libroId,
            int numeroEjemplar,
            TipoEjemplar tipo,
            EstadoLibro estado,
            String plantel,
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

    public String getPlantel() {
        return plantel;
    }

    public String getNota() {
        return nota;
    }

    public EstadoLibro registrarPrestamo() {
        if (tipo != TipoEjemplar.PRESTAMO) {
            throw new IllegalStateException("Solo los ejemplares de prestamo pueden prestarse.");
        }

        if (estado != EstadoLibro.DISPONIBLE) {
            throw new IllegalStateException("Solo se puede prestar un ejemplar disponible.");
        }

        estado = EstadoLibro.PRESTADO;
        return getEstado();
    }

    public EstadoLibro registrarDevolucion() {
        if (estado != EstadoLibro.PRESTADO) {
            throw new IllegalStateException("Solo se puede devolver un ejemplar prestado.");
        }

        estado = EstadoLibro.DISPONIBLE;
        return getEstado();
    }

    public EstadoLibro retirar() {
        if (estado == EstadoLibro.PRESTADO) {
            throw new IllegalStateException("No se puede retirar un ejemplar prestado.");
        }

        estado = EstadoLibro.NO_DISPONIBLE;
        return getEstado();
    }
}
