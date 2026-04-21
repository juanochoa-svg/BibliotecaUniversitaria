# Clases de usuarios

```mermaid
classDiagram
    direction LR

    class EstudianteUniversidad {
        -int idEstudianteUniversidad
        -String matricula
        -String nombre
        -String apellidoPaterno
        -String apellidoMaterno
        -String plantel
        -int materiasInscritas
        -String correo
        +getNombreCompleto() String
    }

    class UsuarioBiblioteca {
        -int idUsuarioBiblioteca
        -int idEstudianteUniversidad
        -String matricula
        -boolean activo
        -LocalDate fechaRegistro
    }

    class EstudianteRepository {
        +listarTodos() List~EstudianteUniversidad~
        +buscarPorId(int) Optional~EstudianteUniversidad~
        +buscarPorMatricula(String) Optional~EstudianteUniversidad~
        +buscarPorNombre(String) List~EstudianteUniversidad~
    }

    class UsuarioRepository {
        +guardar(UsuarioBiblioteca) UsuarioBiblioteca
        +buscarPorId(int) Optional~UsuarioBiblioteca~
        +buscarPorMatricula(String) Optional~UsuarioBiblioteca~
        +existePorMatricula(String) boolean
        +listarTodos() List~UsuarioBiblioteca~
    }

    class RegistroUsuarioService {
        +buscarEstudiantesPorNombre(String) List~EstudianteUniversidad~
        +registrarDesdeMatricula(String) UsuarioBiblioteca
        +registrarDesdeEstudiante(EstudianteUniversidad) UsuarioBiblioteca
    }

    class AgregarUsuariosController {
        +initialize()
        -buscar()
        -registrarEstudiante(EstudianteUniversidad)
    }

    class BaseDatosUsuariosController {
        +initialize()
        -buscar()
        -cargarUsuarios()
    }

    UsuarioBiblioteca --> EstudianteUniversidad : idEstudianteUniversidad
    RegistroUsuarioService --> EstudianteRepository
    RegistroUsuarioService --> UsuarioRepository
    AgregarUsuariosController --> EstudianteRepository
    AgregarUsuariosController --> RegistroUsuarioService
    BaseDatosUsuariosController --> UsuarioRepository
    BaseDatosUsuariosController --> EstudianteRepository
```

## Flujo principal

1. `AgregarUsuariosController` lista estudiantes desde `EstudianteRepository`.
2. Al hacer click derecho, llama a `RegistroUsuarioService`.
3. `RegistroUsuarioService` valida materias inscritas y evita duplicados.
4. `UsuarioRepository` registra al estudiante en `usuarios_biblioteca`.
5. `BaseDatosUsuariosController` muestra los usuarios registrados.
