package uso.proyectoconstsoftware.model.universidad;
import uso.proyectoconstsoftware.model.estados.Planteles;

/**
 * Representa al estudiante tal como existe en la base institucional.
 */
public class EstudianteUniversidad {
    private final int idEstudianteUniversidad;
    private final String matricula;
    private final String nombre;
    private final String apellidoPaterno;
    private final String apellidoMaterno;
    private final Planteles plantel;
    private final int materiasInscritas;
    private final String correo;

    /**
     * Crea una instancia de EstudianteUniversidad con los datos proporcionados.
     *
     * @param idEstudianteUniversidad valor de idEstudianteUniversidad usado por la operacion.
     * @param matricula matricula del estudiante.
     * @param nombre nombre usado para la busqueda.
     * @param apellidoPaterno valor de apellidoPaterno usado por la operacion.
     * @param apellidoMaterno valor de apellidoMaterno usado por la operacion.
     * @param plantel plantel universitario asociado.
     * @param materiasInscritas valor de materiasInscritas usado por la operacion.
     * @param correo valor de correo usado por la operacion.
     */
    public EstudianteUniversidad(
            int idEstudianteUniversidad,
            String matricula,
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            Planteles plantel,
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

    /**
     * Obtiene el valor de idEstudianteUniversidad.
     *
     * @return valor numerico solicitado.
     */
    public int getIdEstudianteUniversidad() {
        return idEstudianteUniversidad;
    }

    /**
     * Obtiene el valor de matricula.
     *
     * @return texto resultante.
     */
    public String getMatricula() {
        return matricula;
    }

    /**
     * Obtiene el valor de nombre.
     *
     * @return texto resultante.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene el valor de apellidoPaterno.
     *
     * @return texto resultante.
     */
    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    /**
     * Obtiene el valor de apellidoMaterno.
     *
     * @return texto resultante.
     */
    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    /**
     * Obtiene el valor de plantel.
     *
     * @return resultado de la operacion.
     */
    public Planteles getPlantel() {
        return plantel;
    }

    /**
     * Obtiene el valor de materiasInscritas.
     *
     * @return valor numerico solicitado.
     */
    public int getMateriasInscritas() {
        return materiasInscritas;
    }

    /**
     * Obtiene el valor de correo.
     *
     * @return texto resultante.
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Obtiene el valor de nombreCompleto.
     *
     * @return texto resultante.
     */
    public String getNombreCompleto() {
        return String.join(" ", nombre, apellidoPaterno, apellidoMaterno).trim();
    }
}
