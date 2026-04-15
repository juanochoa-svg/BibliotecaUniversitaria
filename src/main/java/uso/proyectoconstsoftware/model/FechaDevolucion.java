package uso.proyectoconstsoftware.model;

/**
 * Representa una fecha simple de devolución para un préstamo.
 */
public class FechaDevolucion {
    private int dia, mes, anio;

    /**
     * Guarda la fecha de devolución en formato día, mes y año.
     */
    public FechaDevolucion(int dia, int mes, int anio) {
        this.dia = dia;
        this.mes = mes;
        this.anio = anio;
    }

    public void setDia(int dia) {
        this.dia = dia;
    }

    public void setMes(int mes) {
        this.mes = mes;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public int getDia() {
        return dia;
    }

    public int getMes() {
        return mes;
    }

    public int getAnio() {
        return anio;
    }
}
