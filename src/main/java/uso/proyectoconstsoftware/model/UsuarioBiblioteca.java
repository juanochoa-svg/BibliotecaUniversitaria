/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package uso.proyectoconstsoftware.model;

/**
 *
 * @author juan
 * La siguiente clase sirve para almacenar los datos de los usuarios activos de 
 * la biblioteca. El atributo usuario es un objeto del tipo Estudiante que 
 * guarda la información de un usuario en particular (nombre, matrícula, 
 * plantel,correo institucional, materias inscritas). Los atributos prestamo y 
 * sancion son del tipo Prestamo y Sancion respectivamente. 
 * El primero guarda la siguiente información: Los datos del usuario(la información
 * de la clase Estudiante, información de un préstamo y de las sanciones en caso 
 * de existir alguna), datos del libro, estatus del préstamo(vigente = 1 y 
 * vencido = 0) y fecha límite de devolución).
 * El segundo almacena la información de la sanción en caso de existir. 
 * Cuando un objeto de tipo UsuarioBiblioteca se crea, se inicializa únicamente 
 * con el parámetro usuario de tipo Estudiante, los demás datos apuntan a null.
 */
public class UsuarioBiblioteca {
    private Estudiante usuario;
    private Prestamo prestamo;
    private Sancion sancion;

    public UsuarioBiblioteca(Estudiante usuario) {
        this.usuario = usuario;
        this.prestamo = null;
        this.sancion = null;
    }

    public void setUsuario(Estudiante usuario) {
        this.usuario = usuario;
    }

    public void setPrestamo(Prestamo prestamo) {
        this.prestamo = prestamo;
    }

    public void setSancion(Sancion sancion) {
        this.sancion = sancion;
    }

    public Estudiante getUsuario() {
        return usuario;
    }

    public Prestamo getPrestamo() {
        return prestamo;
    }

    public Sancion getSancion() {
        return sancion;
    }
    
    
}
