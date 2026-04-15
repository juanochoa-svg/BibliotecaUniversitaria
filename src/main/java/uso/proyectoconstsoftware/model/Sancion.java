package uso.proyectoconstsoftware.model;

/**
 * Describe el periodo de sanción aplicado a un usuario por retrasos.
 */
public class Sancion {
    private FechaDevolucion fechaDevolucion, fechaFinSancion;
    private int diasSancion;

    /**
     * Registra cuándo ocurrió el retraso y cuándo termina la penalización.
     */
    public Sancion(FechaDevolucion fechaDevolucion, FechaDevolucion fechaFinSancion, int diasSancion) {
        this.fechaDevolucion = fechaDevolucion;
        this.fechaFinSancion = fechaFinSancion;
        this.diasSancion = diasSancion;
    }

    public void setFechaDevolucion(FechaDevolucion fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public void setFechaFinSancion(FechaDevolucion fechaFinSancion) {
        this.fechaFinSancion = fechaFinSancion;
    }

    public void setDiasSancion(int diasSancion) {
        this.diasSancion = diasSancion;
    }

    public FechaDevolucion getFechaDevolucion() {
        return fechaDevolucion;
    }

    public FechaDevolucion getFechaFinSancion() {
        return fechaFinSancion;
    }

    public int getDiasSancion() {
        return diasSancion;
    }
}
