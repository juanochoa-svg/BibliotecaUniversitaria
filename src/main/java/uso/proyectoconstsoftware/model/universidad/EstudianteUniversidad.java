package uso.proyectoconstsoftware.model.universidad;

/**
 * Representa al estudiante tal como existe en la base institucional.
 */
public class EstudianteUniversidad {
    private final int idEstudianteUniversidad;
    private final String matricula;
    private final String nombre;
    private final String apellidoPaterno;
    private final String apellidoMaterno;
    private final String plantel;
    private final int materiasInscritas;
    private final String correo;

    public EstudianteUniversidad(
            int idEstudianteUniversidad,
            String matricula,
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            String plantel,
            int materiasInscritas,
            String correo
    ) {
        this.idEstudianteUniversidad = idEstudianteUniversidad;
        this.matricula = matricula;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.plantel = plantel;
        this.materiasInscritas = materiasInscritas;
        this.correo = correo;
    }

    public int getIdEstudianteUniversidad() {
        return idEstudianteUniversidad;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public String getPlantel() {
        return plantel;
    }

    public int getMateriasInscritas() {
        return materiasInscritas;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNombreCompleto() {
        return String.join(" ", nombre, apellidoPaterno, apellidoMaterno).trim();
    }
}
