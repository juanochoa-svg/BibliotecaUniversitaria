/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package uso.proyectoconstsoftware.service;
import uso.proyectoconstsoftware.model.Estudiante;
import uso.proyectoconstsoftware.model.UsuarioBiblioteca;
/**
 *
 * @author juan
 */
public class UsuarioService {
    public void agregarUsuario(Estudiante estudiante){
        UsuarioBiblioteca usuario = new UsuarioBiblioteca(estudiante);
    }
}
