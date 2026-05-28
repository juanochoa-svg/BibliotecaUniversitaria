package uso.proyectoconstsoftware.service;

import java.util.List;
import uso.proyectoconstsoftware.model.UsuarioBiblioteca;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.repository.UsuarioRepository;
import uso.proyectoconstsoftware.repository.universidad.EstudianteRepository;

/**
 * Caso de uso para buscar estudiantes institucionales y registrarlos en biblioteca.
 */
public class RegistroUsuarioService {
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Crea una instancia de RegistroUsuarioService con los datos proporcionados.
     */
    public RegistroUsuarioService() {
        this(new EstudianteRepository(), new UsuarioRepository());
    }

    /**
     * Crea una instancia de RegistroUsuarioService con los datos proporcionados.
     *
     * @param estudianteRepository valor de estudianteRepository usado por la operacion.
     * @param usuarioRepository valor de usuarioRepository usado por la operacion.
     */
    public RegistroUsuarioService(EstudianteRepository estudianteRepository, UsuarioRepository usuarioRepository) {
        this.estudianteRepository = estudianteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param texto texto usado como criterio de busqueda.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<EstudianteUniversidad> buscarEstudiantesPorNombre(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Debes capturar un criterio de busqueda.");
        }

        return estudianteRepository.buscarPorNombre(texto.trim());
    }

    /**
     * Registra la operacion solicitada en el dominio.
     *
     * @param matricula matricula del estudiante.
     *
     * @return resultado de la operacion.
     */
    public UsuarioBiblioteca registrarDesdeMatricula(String matricula) {
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("La matricula es obligatoria.");
        }

        EstudianteUniversidad estudiante = estudianteRepository.buscarPorMatricula(matricula.trim())
                .orElseThrow(() -> new IllegalArgumentException("El estudiante no existe en la base universitaria."));

        return registrarDesdeEstudiante(estudiante);
    }

    /**
     * Registra la operacion solicitada en el dominio.
     *
     * @param estudiante valor de estudiante usado por la operacion.
     *
     * @return resultado de la operacion.
     */
    public UsuarioBiblioteca registrarDesdeEstudiante(EstudianteUniversidad estudiante) {
        if (estudiante == null) {
            throw new IllegalArgumentException("Debes seleccionar un estudiante.");
        }

        if (estudiante.getMateriasInscritas() <= 0) {
            throw new IllegalArgumentException("El estudiante debe tener al menos una materia inscrita.");
        }

        if (usuarioRepository.existePorMatricula(estudiante.getMatricula())) {
            throw new IllegalStateException("El estudiante ya esta registrado en biblioteca.");
        }

        UsuarioBiblioteca usuario = new UsuarioBiblioteca(
                0,
                estudiante.getIdEstudianteUniversidad(),
                estudiante.getMatricula()
        );

        return usuarioRepository.guardar(usuario);
    }
}
