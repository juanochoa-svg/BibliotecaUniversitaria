package uso.proyectoconstsoftware.model;

/**
 * Representa una copia fisica de un libro dentro del catalogo.
 */
public class EjemplarLibro extends Libro {
    private int numEjemplar;
    private EstadoLibro estado;

    public EjemplarLibro(
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar,
            EstadoLibro estado,
            int numEjemplar) {
        super(titulo, autor, anio, edicion, lugar);
        this.estado = estado;
        this.numEjemplar = numEjemplar;
    }

    public EjemplarLibro(
            int id,
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar,
            EstadoLibro estado,
            int numEjemplar) {
        super(id, titulo, autor, anio, edicion, lugar);
        this.estado = estado;
        this.numEjemplar = numEjemplar;
    }

    public int getNumEjemplar() {
        return numEjemplar;
    }

    public void setNumEjemplar(int numEjemplar) {
        this.numEjemplar = numEjemplar;
    }

    public EstadoLibro getEstado() {
        return estado;
    }

    private void setEstado(EstadoLibro estado) {
        this.estado = estado;
    }

    public EstadoLibro registrarPrestamo() {
        if (estado != EstadoLibro.DISPONIBLE) {
            throw new IllegalStateException("Solo se puede prestar un ejemplar disponible.");
        }

        setEstado(EstadoLibro.PRESTADO);
        return getEstado();
    }

    public EstadoLibro registrarDevolucion() {
        if (estado != EstadoLibro.PRESTADO) {
            throw new IllegalStateException("Solo se puede devolver un ejemplar prestado.");
        }

        setEstado(EstadoLibro.DISPONIBLE);
        return getEstado();
    }

    public EstadoLibro quitarLibro() {
        if (estado == EstadoLibro.PRESTADO) {
            throw new IllegalStateException("No se puede retirar un ejemplar prestado.");
        }

        setEstado(EstadoLibro.NO_DISPONIBLE);
        return getEstado();
    }
}
