package uso.proyectoconstsoftware.model;

/**
 * Separa el nombre completo del estudiante en sus componentes principales.
 */
public class NombreEstudiante {
    private String apellidoPaterno, apellidoMaterno, nombre;

    /**
     * Guarda las partes del nombre para usarlas en formularios y reportes.
     */
    public NombreEstudiante(String apellidoPaterno, String apellidoMaterno, String nombre) {
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.nombre = nombre;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public String getNombre() {
        return nombre;
    }
}
