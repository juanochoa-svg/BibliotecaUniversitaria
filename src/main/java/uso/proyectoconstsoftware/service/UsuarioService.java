package uso.proyectoconstsoftware.service;

import uso.proyectoconstsoftware.model.Estudiante;
import uso.proyectoconstsoftware.model.UsuarioBiblioteca;

/**
 * Servicio de alto nivel para construir y administrar usuarios de biblioteca.
 */
public class UsuarioService {

    /**
     * Crea un usuario de biblioteca a partir de los datos del estudiante.
     */
    public void agregarUsuario(Estudiante estudiante) {
        UsuarioBiblioteca usuario = new UsuarioBiblioteca(estudiante);
    }
}
