/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package uso.proyectoconstsoftware.model;

/**
 *
 * @author juan
 */
public class Libro {
    private String titulo, autor, anio, edicion, lugar;
    public Libro(String titulo, String autor, String anio, String edicion, String lugar){
        this.titulo = titulo;
        this.autor = autor;
        this.anio = anio;
        this.edicion = edicion;
        this.lugar = lugar;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public void setAnio(String anio) {
        this.anio = anio;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }
    
    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getAnio() {
        return anio;
    }

    public String getEdicion() {
        return edicion;
    }

    public String getLugar() {
        return lugar;
    }
}
