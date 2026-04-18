package uso.proyectoconstsoftware.model.biblioteca;

import java.time.LocalDate;

/**
 * Representa a un estudiante ya registrado en la base de biblioteca.
 */
public class UsuarioBiblioteca {
    private final int idUsuarioBiblioteca;
    private final int idEstudianteUniversidad;
    private final String matricula;
    private final boolean activo;
    private final LocalDate fechaRegistro;

    public UsuarioBiblioteca(int id, int idEstudianteUniversidad, String matricula, boolean activo, LocalDate fechaRegistro) {
        this.idUsuarioBiblioteca = id;
        this.idEstudianteUniversidad = idEstudianteUniversidad;
        this.matricula = matricula;
        this.activo = activo;
        this.fechaRegistro = fechaRegistro;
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

    public boolean isActivo() {
        return activo;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }
}
