/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package uso.proyectoconstsoftware.model;

/**
 *
 * @author juan
 */
public class Sancion {
    private FechaDevolucion fechaDevolucion, fechaFinSancion;
    private int diasSancion;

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
