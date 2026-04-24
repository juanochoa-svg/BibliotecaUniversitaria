package uso.proyectoconstsoftware.model.biblioteca;

import java.util.ArrayList;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.model.Sancion;

/**
 * Representa a un estudiante ya registrado en la base de biblioteca.
 */
public class UsuarioBiblioteca {
    private final int idUsuarioBiblioteca;
    private final int idEstudianteUniversidad;
    private final String matricula;
    private ArrayList<Prestamo> listaDePrestamos;
    private ArrayList<Sancion> listaDeSanciones;
    

    public UsuarioBiblioteca(int id, int idEstudianteUniversidad, String matricula) {
        this.idUsuarioBiblioteca = id;
        this.idEstudianteUniversidad = idEstudianteUniversidad;
        this.matricula = matricula;
        this.listaDePrestamos = new ArrayList<>();
        this.listaDeSanciones = new ArrayList<>();
    }

    public int getIdUsuarioBiblioteca() {
        return idUsuarioBiblioteca;
    }

    public int getIdEstudianteUniversidad() {
        return idEstudianteUniversidad;
    }

    public String getMatricula() {
        return matricula;
    }

    public ArrayList<Prestamo> getListaDePrestamos() {
        return listaDePrestamos;
    }

    public void agregarPrestamo(Prestamo prestamo) {
        if (listaDePrestamos.size() >= 3) {
            throw new IllegalStateException("El alumno ha alcanzado el máximo de préstamos.");
        }
        listaDePrestamos.add(prestamo);
    }
    
    public int getNumeroDePrestamos(){
        return listaDePrestamos.size();
    }

    public ArrayList<Sancion> getListaDeSanciones() {
        return listaDeSanciones;
    }

    public void agregarSancion(Sancion sancion) {
        if (listaDeSanciones.size() >= 3) {
            throw new IllegalStateException("El alumno ha alcanzado el máximo de sanciones.");
        }
        
        listaDeSanciones.add(sancion);
    }    
    
    public int getNumeroDeSanciones(){
        return listaDeSanciones.size();
    }
}
