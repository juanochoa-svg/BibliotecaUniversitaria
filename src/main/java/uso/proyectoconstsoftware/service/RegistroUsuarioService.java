package uso.proyectoconstsoftware.service;

import java.time.LocalDate;
import java.util.List;
import uso.proyectoconstsoftware.model.biblioteca.UsuarioBiblioteca;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.repository.biblioteca.UsuarioRepository;
import uso.proyectoconstsoftware.repository.universidad.EstudianteRepository;

/**
 * Caso de uso para buscar estudiantes institucionales y registrarlos en biblioteca.
 */
public class RegistroUsuarioService {
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;

    public RegistroUsuarioService() {
        this(new EstudianteRepository(), new UsuarioRepository());
    }

    public RegistroUsuarioService(EstudianteRepository estudianteRepository, UsuarioRepository usuarioRepository) {
        this.estudianteRepository = estudianteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<EstudianteUniversidad> buscarEstudiantesPorNombre(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Debes capturar un criterio de busqueda.");
        }

        return estudianteRepository.buscarPorNombre(texto.trim());
    }

    public UsuarioBiblioteca registrarDesdeMatricula(String matricula) {
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("La matricula es obligatoria.");
        }

        EstudianteUniversidad estudiante = estudianteRepository.buscarPorMatricula(matricula.trim())
                .orElseThrow(() -> new IllegalArgumentException("El estudiante no existe en la base universitaria."));

        return registrarDesdeEstudiante(estudiante);
    }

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
                estudiante.getMatricula(),
                true,
                LocalDate.now()
        );

        return usuarioRepository.guardar(usuario);
    }
}
